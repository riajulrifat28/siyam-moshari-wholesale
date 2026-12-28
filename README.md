# সিয়াম মশারি হাউজ — Siyam Moshari Wholesale Order App

An offline-first Android wholesale mosquito net (মশারি) order-taking app built in **Kotlin**, **Jetpack Compose (Material 3)**, and **Room (SQLite)** for Farhan's wholesale shop in **Rupganj (রূপগঞ্জ), Bangladesh**.

## Features (সম্পূর্ণ বাংলা ইউআই)

1. **পণ্য তালিকা (Product Catalog)**
   - Browse mosquito nets by size (কিং ৭x৭ ফুট, কুইন ৬x৭ ফুট, ডাবল ৫x৭ ফুট, সিঙ্গেল ৪x৭ ফুট), mesh quality (প্রিমিয়াম প্যারাসুট নেট, চাইনিজ ফাইন নেট, কটন সুতি জাল, ম্যাজিক ফোল্ডিং নেট), and color chip.
   - Displays piece rate (`একক দর`), wholesale rate (`পাইকারি দর`), and bonus offer badge (`১০টি কিনলে ১টি ফ্রি`).
   - Search bar, mesh-quality filter chips, and Add / Edit / Delete product support.

2. **নতুন অর্ডার (Order Entry with Automatic Wholesale Logic)**
   - Select an existing wholesale buyer or quick-add a new buyer without leaving the screen.
   - Pick product quantities with `-` / `+`, quick `+১০`, or direct numeric input.
   - **Automatic wholesale pricing** (`WholesalePricingCalculator`):
     - Switches automatically from piece price to wholesale price once quantity reaches the product's minimum wholesale threshold (default: 10 pieces).
     - Automatically calculates bonus pieces (default: **buy 10, get 1 free**, scaling across multiples: 20 → 2 free, 30 → 3 free).
     - Live breakdown of regular subtotal, wholesale savings in ৳, free bonus pieces, total delivered pieces, and payable grand total.

3. **ক্রেতা তালিকা (Customer List)**
   - Save regular wholesale buyers with name, phone number, optional shop name, and area (defaults to `রূপগঞ্জ`, with quick chips for ভুলতা, গাউছিয়া, তারাবো, মুড়াপাড়া, কাঞ্চন).
   - Search by name, phone, shop, or area; full Add / Edit / Delete support.

4. **অর্ডার ইতিহাস (Order History)**
   - Branded sales summary header (total orders, total sales in ৳, total free pieces given).
   - Expandable order cards listed newest-first with Bengali date/time, buyer details, itemized breakdown (paid qty, free qty, applied rate, line total), notes, and delete support.

5. **Offline Local Storage (Room / SQLite)**
   - Zero backend required. Pre-seeded on first launch with 8 realistic Bangladeshi mosquito net SKUs, 5 Rupganj wholesale buyers, and 1 sample order so the app is immediately usable.

## Brand Palette

| Role | Name | Hex |
| --- | --- | --- |
| Primary | Deep Teal | `#0E6E6A` |
| Background | Cream | `#F3EEE4` |
| Secondary / Offer Badge | Gold | `#C9892D` |
| Text / Dark Surface | Deep Ink | `#16332F` |

## Tech Stack & Project Structure

- **Language**: Kotlin 2.0.21
- **UI**: Jetpack Compose (BOM `2024.10.01`), Material 3, Navigation Compose
- **Architecture**: MVVM (`MoshariViewModel` + `StateFlow` + `MoshariRepository`)
- **Database**: Room 2.6.1 with KSP (`com.google.devtools.ksp`)
- **Build**: Gradle Kotlin DSL (`*.gradle.kts`) + Version Catalog (`gradle/libs.versions.toml`)
- **Package**: `com.siyammoshari.app`

```
app/src/main/java/com/siyammoshari/app/
├── MoshariApplication.kt
├── MainActivity.kt
├── data/
│   ├── entity/          # ProductEntity, CustomerEntity, OrderEntity, OrderItemEntity, OrderWithItems
│   ├── dao/             # ProductDao, CustomerDao, OrderDao
│   ├── db/              # AppDatabase, SeedData
│   └── repository/      # MoshariRepository
├── domain/
│   ├── WholesalePricingCalculator.kt
│   └── BengaliFormatter.kt
├── viewmodel/
│   └── MoshariViewModel.kt
└── ui/
    ├── theme/           # Color.kt, Type.kt, Theme.kt
    ├── navigation/      # Screen.kt
    ├── components/      # CommonComponents.kt
    ├── screens/         # ProductCatalogScreen, OrderEntryScreen, CustomerListScreen, OrderHistoryScreen
    └── SiyamMoshariApp.kt
```

## Setup & Run Instructions (Android Studio)

1. **Prerequisites**:
   - **Android Studio Ladybug (2024.2)** or newer
   - **JDK 17** (bundled with Android Studio)
   - **Android SDK 35** (minSdk 24 / Android 7.0+)
2. **Clone the repository**:
   ```bash
   git clone https://github.com/riajulrifat28/siyam-moshari-wholesale.git
   ```
3. **Open in Android Studio**:
   - Choose **File → Open** and select the cloned `siyam-moshari-wholesale` folder.
   - Wait for Gradle Sync to download dependencies (Android Studio uses `gradle/wrapper/gradle-wrapper.properties` with Gradle 8.11.1 automatically).
4. **Run on Emulator or Physical Android Device**:
   - Select an Android emulator or USB-connected phone (Android 7.0+) and click **Run (▶)**.
5. **Run Unit Tests**:
   - In Android Studio, right-click `app/src/test/java/com/siyammoshari/app/domain` and choose **Run Tests**, or run `./gradlew testDebugUnitTest` from a terminal with Gradle installed.
