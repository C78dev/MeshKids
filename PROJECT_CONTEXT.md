# MeshKidsChat – Projektstand & Kontext (v2.10 / versionCode 29)

## Aktueller Stand
- **App-Name:** MeshKidsChat
- **Version:** `2.10` (`versionCode = 30`, `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Kotlin + Jetpack Compose)
- **Transport:** Umschaltbar zwischen **BLE** (Nordic UART Service `6E400001-...`) und **WLAN (TCP)** mit editierbarem Host-/DynDNS-Feld sowie editierbarem Port (vorbelegt mit `5000`).
- **Akku & Protokoll:** Auswertung von `RESP_BATT_AND_STORAGE` (`0x0C`) in mV (Little Endian), LiPo-Stützstellenkurve (`3,30 V`–`4,20 V`), Verfallszeit nach `180_000 ms`, Diagnose-Dialog bei Klick auf das Batteriesymbol und getrennte Konstanten-Objekte (`MeshCoreCmd` / `MeshCoreResp`).
