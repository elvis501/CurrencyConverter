# Currency Converter

A lightweight Android currency converter app with a clean Material Design 3 UI that fetches live exchange rates.

## Features

- Convert between USD, EUR, BAM, GBP, and RSD
- Live exchange rates fetched from [open.er-api.com](https://open.er-api.com) on app start
- Loading, error, and retry states for network handling
- Swap currencies with one tap
- Offline fallback with hardcoded rates if the network is unavailable

## Supported Currencies

| Code | Currency |
|------|----------|
| USD  | US Dollar |
| EUR  | Euro |
| BAM  | Bosnia-Herzegovina Convertible Mark |
| GBP  | British Pound Sterling |
| RSD  | Serbian Dinar |

## Tech Stack

- **Language:** Kotlin
- **UI:** Material Design 3 (MaterialCardView, TextInputLayout, FloatingActionButton, CircularProgressIndicator)
- **Networking:** `HttpURLConnection` (no external libraries)
- **JSON parsing:** `org.json.JSONObject` (built-in Android)
- **Threading:** `Thread` + `runOnUiThread` (no coroutines)
- **Min SDK:** 24 · **Target SDK:** 35
- **Architecture:** Single-activity, no external dependencies

## Screenshots

| Loading | Converter | Result |
|---------|-----------|--------|
| *(coming soon)* | *(coming soon)* | *(coming soon)* |

## Getting Started

1. Clone the repo
2. Open in Android Studio
3. Run on an emulator or physical device (API 24+)

No API key required — the exchange rate API is free and open.

## Rates Source

Live rates are provided by [Open Exchange Rates API (open.er-api.com)](https://open.er-api.com), base currency USD.
