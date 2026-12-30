package com.example.bdelectricity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import java.text.NumberFormat
import java.util.Locale

data class Tariff(
    val name: String,
    val rate: Double,
    val demandRate: Double,
    val slabRates: List<Pair<Int, Double>> = emptyList()
)

private val tariffs = listOf(
    Tariff("আবাসিক (LT-A)", 0.0, 42.0, listOf(
        75 to 6.18, 200 to 8.50, 300 to 9.10,
        400 to 9.62, 600 to 15.01, Int.MAX_VALUE to 17.35
    )),
    Tariff("সেচ/কৃষি পাম্প (LT-B)", 6.04, 42.0),
    Tariff("ক্ষুদ্র শিল্প—ফ্ল্যাট (LT-C1)", 12.73, 48.0),
    Tariff("ক্ষুদ্র শিল্প—অফ-পীক (LT-C1)", 11.45, 48.0),
    Tariff("ক্ষুদ্র শিল্প—পীক (LT-C1)", 15.27, 48.0),
    Tariff("নির্মাণ (LT-C2)", 18.09, 120.0),
    Tariff("শিক্ষা/ধর্মীয়/দাতব্য/হাসপাতাল (LT-D1)", 9.05, 60.0),
    Tariff("রাস্তার বাতি/পানির পাম্প (LT-D2)", 11.46, 90.0),
    Tariff("EV চার্জিং—ফ্ল্যাট (LT-D3)", 11.36, 90.0),
    Tariff("EV চার্জিং—অফ-পীক (LT-D3)", 10.22, 90.0),
    Tariff("EV চার্জিং—সুপার অফ-পীক (LT-D3)", 9.09, 90.0),
    Tariff("EV চার্জিং—পীক (LT-D3)", 14.20, 90.0),
    Tariff("বাণিজ্যিক/অফিস—ফ্ল্যাট (LT-E)", 15.36, 90.0),
    Tariff("বাণিজ্যিক/অফিস—অফ-পীক (LT-E)", 13.82, 90.0),
    Tariff("বাণিজ্যিক/অফিস—পীক (LT-E)", 18.43, 90.0)
)

private fun energyCharge(units: Double, tariff: Tariff): Double {
    if (units <= 0) return 0.0
    if (tariff.slabRates.isEmpty()) return units * tariff.rate
    var remaining = units
    var previousLimit = 0
    var total = 0.0
    for ((limit, rate) in tariff.slabRates) {
        val slabUnits = if (limit == Int.MAX_VALUE) remaining else minOf(remaining, (limit - previousLimit).toDouble())
        if (slabUnits > 0) total += slabUnits * rate
        remaining -= slabUnits
        if (remaining <= 0) break
        previousLimit = limit
    }
    return total
}

private fun money(value: Double): String =
    "৳ " + NumberFormat.getNumberInstance(Locale("en", "BD")).format(value)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ElectricityCalculator() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElectricityCalculator() {
    var provider by remember { mutableStateOf("DPDC") }
    var meter by remember { mutableStateOf("পোস্টপেইড") }
    var tariffIndex by remember { mutableIntStateOf(0) }
    var unitsText by remember { mutableStateOf("250") }
    var loadText by remember { mutableStateOf("2") }
    var rentText by remember { mutableStateOf("0") }
    var vatText by remember { mutableStateOf("5") }
    var lifeline by remember { mutableStateOf(false) }
    var calculate by remember { mutableStateOf(false) }

    val tariff = tariffs[tariffIndex]
    val units = unitsText.toDoubleOrNull() ?: 0.0
    val load = loadText.toDoubleOrNull() ?: 0.0
    val rent = rentText.toDoubleOrNull() ?: 0.0
    val vatRate = (vatText.toDoubleOrNull() ?: 0.0) / 100.0
    val energy = if (tariffIndex == 0 && lifeline) {
        val first = minOf(units, 50.0) * 5.32
        first + energyCharge((units - 50.0).coerceAtLeast(0.0), tariff)
    } else energyCharge(units, tariff)
    val demand = load * tariff.demandRate
    val net = energy + demand + rent
    val rebate = if (meter == "প্রিপেইড") net * 0.005 else 0.0
    val taxable = (net - rebate).coerceAtLeast(0.0)
    val vat = taxable * vatRate
    val total = taxable + vat

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF145DA0))) {
        Scaffold(topBar = {
            TopAppBar(title = { Text("বিদ্যুৎ বিল ক্যালকুলেটর", fontWeight = FontWeight.Bold) })
        }) { padding ->
            Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("বাংলাদেশের বিদ্যুৎ ট্যারিফ অনুযায়ী আনুমানিক বিল", style = MaterialTheme.typography.bodyMedium)
                Text("বিতরণ সংস্থা", fontWeight = FontWeight.SemiBold)
                SimpleDropdown(provider, listOf("DPDC", "DESCO", "BPDB", "পল্লী বিদ্যুৎ (BREB)", "NESCO", "WZPDCL", "অন্যান্য")) { provider = it }
                Text("মিটারের ধরন", fontWeight = FontWeight.SemiBold)
                SimpleDropdown(meter, listOf("পোস্টপেইড", "প্রিপেইড")) { meter = it }
                Text("গ্রাহক শ্রেণি / ট্যারিফ", fontWeight = FontWeight.SemiBold)
                SimpleDropdown(tariff.name, tariffs.map { it.name }) { selected -> tariffIndex = tariffs.indexOfFirst { it.name == selected }.coerceAtLeast(0) }
                if (tariffIndex == 0) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Checkbox(checked = lifeline, onCheckedChange = { lifeline = it })
                        Column {
                            Text("লাইফলাইন গ্রাহক", fontWeight = FontWeight.Medium)
                            Text("শুধু অনুমোদিত লাইফলাইন সংযোগ হলে নির্বাচন করুন", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                NumberField("ব্যবহৃত ইউনিট (kWh)", unitsText) { unitsText = it }
                NumberField("অনুমোদিত লোড (kW)", loadText) { loadText = it }
                NumberField("মিটার ভাড়া/অন্যান্য চার্জ (৳)", rentText) { rentText = it }
                NumberField("ভ্যাট (%)", vatText) { vatText = it }
                Button(onClick = { calculate = true }, modifier = Modifier.fillMaxWidth()) { Text("বিল হিসাব করুন") }

                if (calculate) {
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("বিলের বিবরণ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            ResultRow("বিদ্যুৎ ব্যবহার", "${units} kWh")
                            ResultRow("এনার্জি চার্জ", money(energy))
                            ResultRow("ডিমান্ড চার্জ", money(demand))
                            ResultRow("মিটার ভাড়া/অন্যান্য", money(rent))
                            if (rebate > 0) ResultRow("প্রিপেইড রিবেট (0.5%)", "- ${money(rebate)}")
                            ResultRow("ভ্যাট", money(vat))
                            HorizontalDivider()
                            ResultRow("মোট আনুমানিক বিল", money(total), true)
                        }
                    }
                }
                Text(
                    "সতর্কতা: এটি প্রাথমিক সংস্করণ। বর্তমানে LT শ্রেণির নির্বাচিত ট্যারিফ যুক্ত আছে। ভ্যাট, মিটার ভাড়া, অন্যান্য চার্জ এবং প্রিপেইড কর্তন গ্রাহকের সংস্থা/মিটার/বিল মাস অনুযায়ী যাচাই করতে হবে। চূড়ান্ত বিলের জন্য বিতরণ সংস্থার বিল অনুসরণ করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Text("ট্যারিফ ডেটা: BERC Retail Tariff 2026, কার্যকর জুন ২০২৬।", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun NumberField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onValue, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdown(selected: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selected, onValueChange = {}, readOnly = true,
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = {
                    onSelected(option); expanded = false
                })
            }
        }
    }
}

@Composable
fun ResultRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)
    }
}
