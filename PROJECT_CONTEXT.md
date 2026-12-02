# MeshKidsChat – Projektstand & Kontext (v2.10 / versionCode 38)

## Aktueller Stand
- **App-Name:** MeshKidsChat
- **Version:** `2.10` (`versionCode = 38`, `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Kotlin + Jetpack Compose)
- **Transport:** Umschaltbar zwischen **BLE** (Nordic UART Service `6E400001-...`, sicherer `as? BluetoothManager` / `bluetoothManager?.adapter`, Android-13+-`onCharacteristicChanged(..., value: ByteArray)`) und **WLAN (TCP)** mit editierbarem Host-/DynDNS-Feld sowie editierbarem Port (vorbelegt mit `5000`).
- **Akku & Protokoll:**
  - Getrennte Konstanten-Objekte `MeshCoreCmd` und `MeshCoreResp`, mit `MeshCoreResp.BATT_AND_STORAGE = 0x0C` (Little Endian mV) und `MeshCoreCmd.GET_BATT_AND_STORAGE = 0x14`.
  - LiPo-Stützstellenkurve (`3,30 V`–`4,20 V`), Verfallszeit nach `180_000 ms` inkl. sauberem Reset von `_deviceBatteryUpdatedAtMs`, kompaktes TopBar-Symbol neben dem Zahnrad sowie Diagnose-Dialog beim Antippen.
  - Kontextbezogenes `Log.d`/`Log.w(TAG, ...)` in allen bisher stillen `catch`-Blöcken (`MeshCoreBleManager`, `ParentPinManager`, `MeshCoreForegroundService`), jeweils mit eigener Meldung; keine PIN-Daten im Log.
  - `handleIncomingFrame()`: `OK` → `Log.v`, `ERR` → `Log.w` (inkl. Fehlercode), echte unbekannte Opcodes → `Log.d`.
- **Autostart nach Neustart:** `BootReceiver` (`BOOT_COMPLETED`, `QUICKBOOT_POWERON`, Permission `RECEIVE_BOOT_COMPLETED`) startet den `MeshCoreForegroundService` mit `EXTRA_FROM_BOOT`; der Service stößt sofort `autoConnectIfSaved()` an, der Reconnect-Watchdog des Managers übernimmt danach. Kein Autostart bei manuellem „Trennen“ oder ohne gespeichertes Ziel. Hinweis: Manche Hersteller (Xiaomi, Huawei, Samsung „Schlafende Apps“) blockieren Boot-Receiver, wenn die App nicht von der Akku-Optimierung ausgenommen bzw. für Autostart freigegeben ist.
- **Roomserver (Knotentyp 3) – Login:**
  - Beim Freischalten im Admin-Bereich wird das Roomserver-Passwort abgefragt. Vorbelegt ist das übliche Gastpasswort `hello` (`DEFAULT_ROOM_GUEST_PASSWORD`); ein bereits gespeichertes Passwort wird stattdessen angezeigt. Es kann geändert, geleert (= ohne Passwort) oder über „Gespeichertes Passwort löschen“ entfernt werden (Roomserver bleibt freigegeben, meldet sich aber nicht mehr an), mit AES-256-GCM über den Android Keystore verschlüsselt (`SecretStore`) und unter `room_pw_<prefix>` in den Preferences abgelegt. Beim Abschalten wird es gelöscht. Max. 15 Bytes (Firmware-Limit).
  - Login per `MeshCoreCmd.SEND_LOGIN` (`0x1A`): `[0x1A][32 Byte Schlüssel][Passwort][0x00]`. Dafür speichert `MeshContact` jetzt den vollständigen Schlüssel (`fullPubKeyHex`, aus dem `CONTACT`-Frame, im Kontakt-Cache als `fullKey`).
  - Antworten: `PUSH_LOGIN_SUCCESS` (`0x85`) / `PUSH_LOGIN_FAIL` (`0x86`), Zuordnung über das 6-Byte-Präfix ab Offset 2. Timeout 45 s. Status je Roomserver in `roomLogin` (`LOGGING_IN` / `LOGGED_IN` / `FAILED`), Anzeige im Admin-Bereich mit Button „Passwort / Anmelden“.
  - Automatischer Login nach jedem Kontakt-Sync (`END_OF_CONTACTS`, `0x04`) für alle freigegebenen Roomserver; Status wird bei Verbindungsverlust zurückgesetzt.
  - Senden an einen Roomserver nur im Status `LOGGED_IN`; sonst wird die Nachricht nicht gesendet und mit `DeliveryStatus.ROOM_NOT_LOGGED_IN` markiert („Nicht gesendet – nicht am Roomserver angemeldet“) und ein Login angestoßen.
  - Empfang: Roomserver-Beiträge (`txt_type 2`) enthalten 4 Byte Autor-Präfix vor dem Text; der Autor wird als Absendername aufgelöst.
  - `Zugestellt` bedeutet weiterhin „ACK vom Zielknoten empfangen“. Die Opcodes `0x1A`, `0x85`, `0x86` stammen aus dem MeshCore-Companion-Protokoll und sind am Gerät noch zu bestätigen (unbekannte Opcodes werden mit `Log.d` protokolliert).
