# MeshKidsChat – Projektstand & Kontext (v2.10 / versionCode 35)

## Aktueller Stand
- **App-Name:** MeshKidsChat
- **Version:** `2.10` (`versionCode = 35`, `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Kotlin + Jetpack Compose)
- **Transport:** Umschaltbar zwischen **BLE** (Nordic UART Service `6E400001-...`, sicherer `as? BluetoothManager` / `bluetoothManager?.adapter`, Android-13+-`onCharacteristicChanged(..., value: ByteArray)`) und **WLAN (TCP)** mit editierbarem Host-/DynDNS-Feld sowie editierbarem Port (vorbelegt mit `5000`).
- **Akku & Protokoll:**
  - Getrennte Konstanten-Objekte `MeshCoreCmd` und `MeshCoreResp`, mit `MeshCoreResp.BATT_AND_STORAGE = 0x0C` (Little Endian mV) und `MeshCoreCmd.GET_BATT_AND_STORAGE = 0x14`.
  - LiPo-Stützstellenkurve (`3,30 V`–`4,20 V`), Verfallszeit nach `180_000 ms` inkl. sauberem Reset von `_deviceBatteryUpdatedAtMs`, kompaktes TopBar-Symbol neben dem Zahnrad sowie Diagnose-Dialog beim Antippen.
  - Kontextbezogenes `Log.d`/`Log.w(TAG, ...)` in allen bisher stillen `catch`-Blöcken (`MeshCoreBleManager`, `ParentPinManager`, `MeshCoreForegroundService`), jeweils mit eigener Meldung; keine PIN-Daten im Log.
  - `handleIncomingFrame()`: `OK` → `Log.v`, `ERR` → `Log.w` (inkl. Fehlercode), echte unbekannte Opcodes → `Log.d`.
