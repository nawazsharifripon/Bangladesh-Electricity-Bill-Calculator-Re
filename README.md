# Bangladesh Electricity Bill Calculator (Starter)

প্রাথমিক Android app starter project — Kotlin + Jetpack Compose.

## Build
GitHub Actions workflow: `.github/workflows/build-apk.yml`
Repository-তে push করলে অথবা Actions থেকে `Build Android APK` manually চালালে debug APK তৈরি হবে।

## বর্তমান প্রাথমিক সংস্করণ
- DPDC, DESCO, BPDB, BREB, NESCO, WZPDCL provider selector
- Postpaid / prepaid selector
- LT-A আবাসিক progressive slab calculation
- নির্বাচিত LT flat-rate tariff options
- Demand charge, manually entered meter rent/other charge, editable VAT
- Prepaid rebate estimate (0.5%)

## গুরুত্বপূর্ণ সীমাবদ্ধতা
এটি MVP starter, সরকারি বিলের বিকল্প নয়। BERC tariff 2026-এর সব voltage level, সব tariff condition, VAT/other charge rules এবং provider-specific prepaid deductions এখনও সম্পূর্ণভাবে যাচাই/বাস্তবায়িত হয়নি। Final release-এর আগে tariff annexures এবং utility-specific rules যাচাই করে test cases যোগ করতে হবে।

Official reference:
https://prepaid.desco.org.bd/tariffs-and-documents

Tariff order reference (June 2026):
https://prepaid.desco.org.bd/api/public/documents/retail-electricity-tariff-re-determination-notification/download
