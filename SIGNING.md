# Signierung & Verteilung (MeshKidsChat) – Kurzfassung für Windows

Ausführliche Schritt-für-Schritt-Anleitung für Einsteiger: siehe Dokument „MeshKidsChat – Einrichtung und Veröffentlichung unter Windows“.

Android installiert ein Update nur, wenn die neue APK mit **demselben privaten Schlüssel** signiert ist wie die
installierte. **Der Schlüssel darf nie ins Repository, nie weitergegeben und muss mehrfach gesichert werden.**

## Einmalig

1. Schlüssel erzeugen (PowerShell, Java 17 muss installiert sein):

       cd C:\MeshKidsSchluessel
       keytool -genkeypair -v -keystore meshkids-release.jks -storetype PKCS12 -alias meshkids -keyalg RSA -keysize 4096 -validity 36500

   Schlüssel- und Keystore-Passwort sind identisch (einfach Enter bei der Frage nach dem Schlüsselpasswort).

2. Datei `meshkids-release.jks` sichern (Passwortmanager + USB-Stick). Verlust = alle Nutzer müssen neu installieren.

3. Base64 in die Zwischenablage kopieren (PowerShell):

       [Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\MeshKidsSchluessel\meshkids-release.jks")) | Set-Clipboard

4. GitHub → Repository → Settings → Secrets and variables → Actions → New repository secret:

   | Name                          | Inhalt                       |
   |-------------------------------|------------------------------|
   | `MESHKIDS_KEYSTORE_BASE64`    | Zwischenablage aus Schritt 3 |
   | `MESHKIDS_KEYSTORE_PASSWORD`  | Passwort                     |
   | `MESHKIDS_KEY_ALIAS`          | `meshkids`                   |
   | `MESHKIDS_KEY_PASSWORD`       | dasselbe Passwort            |

## Neue Version veröffentlichen

1. In `app/build.gradle.kts` `versionCode` um 1 erhöhen und `versionName` setzen (z. B. `"3.1"`).
2. GitHub → Releases → „Draft a new release“ → Tag `v3.1` (immer `v` + versionName) → Titel und Beschreibung →
   „Publish release“.
3. Der Workflow baut die signierte APK und hängt `MeshKidsChat-v3.1.apk` samt Prüfsummen an das Release an.
4. Nutzer laden die APK von der Release-Seite und installieren sie über die alte Version (Daten bleiben erhalten).

## Regeln

- `applicationId` (`de.meshkidschat.app`) nie ändern.
- `versionCode` bei jeder Version erhöhen.
- Nur die signierte Release-APK verteilen, nie Debug-Builds.
- Pull Requests erhalten keine Secrets; sie werden nur kompiliert.
