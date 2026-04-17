# Novus POS — Android Terminal Simulator

A learning-focused Android **point-of-sale (POS) terminal app** that simulates the full card-payment experience end-to-end — from amount entry, through card read and PIN capture, all the way to a printable receipt. Built as a frontend-only project (no backend) with modern Android architecture.

---

## Features

- **Amount Entry** — large touch-friendly numpad with live formatting
- **Transaction Types** — Sale, Refund, Balance Inquiry
- **Payment Methods** — Credit/Debit or Contactless (TAP / SWIPE / INSERT tabs)
- **Card Entry** — simulated card read or manual entry with auto card-type detection (Visa / Mastercard / Amex / Discover)
- **Secure PIN Entry** — dedicated PIN pad with masked input
- **Transaction Processing** — simulated "bank authorisation" with approval/decline logic
- **Receipt Screen** — merchant info, transaction details, void option, print/email (simulated)
- **Transaction History** — filterable list (All / Today / Approved / Declined) with daily summary
- **Settings** — PIN-guarded screen to edit merchant name, merchant ID, terminal ID, and settings PIN

---

## Transaction Simulation Rules

| Amount Range       | Outcome                          |
|--------------------|----------------------------------|
| `< $100`           | Always **APPROVED**              |
| `$100 – $1000`     | **80% approved / 20% declined**  |
| `> $1000`          | Always **DECLINED**              |

---

## Tech Stack

| Layer                | Library / Tool                                    |
|----------------------|---------------------------------------------------|
| Language             | Kotlin 2.0.21                                     |
| Architecture         | MVVM + Repository pattern                         |
| UI                   | ViewBinding, Material Design 3 (dark theme)      |
| Persistence          | Room 2.6.1 (via KSP)                              |
| Async                | Kotlin Coroutines 1.8.1 + Flow                    |
| Lifecycle            | ViewModel + LiveData 2.8.7                        |
| Build                | Android Gradle Plugin 8.13.2                      |
| Min SDK / Target     | 24 / 36                                           |

---

## Project Structure

```
com.example.posappv2/
├── core/                    Constants, Extensions, Utils
├── data/
│   ├── database/            Room entities, DAOs, AppDatabase
│   └── repository/          TransactionRepository, SettingsRepository
├── requestmodel/            TransactionRequest
├── responsemodel/           TransactionResponse
├── viewmodels/              All ViewModels + ViewModelFactory
├── ui/
│   ├── CardEntryActivity
│   ├── PinEntryActivity
│   ├── ProcessingActivity
│   ├── ReceiptActivity
│   ├── HistoryActivity
│   ├── SettingsActivity
│   └── adapters/TransactionAdapter
└── MainActivity
```

---

## Screen Flow

```
MainActivity → CardEntryActivity → PinEntryActivity → ProcessingActivity → ReceiptActivity
```

Each screen finishes itself after navigating forward, keeping the back stack clean (`MainActivity → ReceiptActivity`).

---

## Default Settings

| Field            | Value         |
|------------------|---------------|
| Merchant Name    | Novus Store   |
| Merchant ID      | M123456       |
| Terminal ID      | T001          |
| Settings PIN     | `1234`        |

The database is pre-populated on first launch via a Room `Callback`.

---

## Getting Started

### Prerequisites
- Android Studio (Hedgehog or newer)
- JDK 11+
- Android SDK 36

### Build & Run
```bash
./gradlew assembleDebug
```
Then install the APK from `app/build/outputs/apk/debug/` or open the project in Android Studio and press **Run**.

---

## Notes

This app is **frontend-only and for learning purposes** — there is no network, no real card processing, and no real payment integration. All approval/decline behaviour is simulated locally using the rules above.
