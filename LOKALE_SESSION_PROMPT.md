Ich möchte an meiner Android-App „Einmaleins-Held“ lokal auf diesem PC weiterarbeiten. Mein Android-Handy (Xiaomi Redmi Note 10 5G) ist per USB angeschlossen. Bitte richte alles ein, was dafür nötig ist, und installiere die Test-App am Ende auf dem Handy. Erkläre mir jeden Schritt kurz und einfach auf Deutsch. Ich bin kein Programmierer.

## Das Projekt

- GitHub: https://github.com/Hozan-Ahmad/multi_app (öffentlich, Hauptzweig `main`)
- Lern-App für Kinder: Einmaleins üben, Profile für mehrere Kinder, Fortschritts-Tafel, Tagesziel. Dividieren und weitere Übungen sollen bald dazukommen.
- Kotlin, nur Android-Bordmittel (keine AndroidX-Bibliotheken), die Oberfläche wird im Code gebaut (`Ui.kt`). Die Texte in der App sind auf Deutsch und kindgerecht.
- Gradle Wrapper 8.14.3, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compileSdk/targetSdk 35, minSdk 24, Java 17.
- Paketname: `com.multiapp.einmaleins` (echte App), `com.multiapp.einmaleins.test` (Test-App „Mathe-Held Test“ aus `assembleDebug`)
- Tests: `./gradlew test` (JUnit in `app/src/test`)
- Echte Versionen signiert nur GitHub beim Veröffentlichen, mit dem neuen geheimen und dem alten Schlüssel (`tools/apk-signieren.sh`). Lokal gebaute Versionen lassen sich nicht über die echte App installieren.
- Automatische Updates: Jeder Pull Request und jeder Push auf `main` wird von GitHub Actions (`.github/workflows/build.yml`) nur getestet und gebaut. Erst der Knopf „Run workflow“ (Actions → APK bauen, Branch `main`) veröffentlicht ein Release `v<Laufnummer>` mit `einmaleins-held.apk`. Die App prüft beim Start das neueste Release und bietet das Update an. Die Versionsnummer (versionCode) kommt aus der Umgebungsvariable `VERSION_CODE`. Fehlt sie, ist sie 1.

## Bitte einrichten

Stelle zuerst fest, welches Betriebssystem dieser PC hat, und prüfe, was schon installiert ist. Installiere nur, was fehlt. Frag mich, bevor du etwas installierst, das Administratorrechte braucht.

1. **Git**, falls es fehlt.
2. **JDK 17** (zum Beispiel Eclipse Temurin 17).
3. **Android SDK ohne Android Studio**: die „Command-line tools“ von Google. Installiere damit `platform-tools` (enthält adb), `platforms;android-35` und `build-tools;35.0.0`, und nimm die Lizenzen an (`sdkmanager --licenses`). Setze `ANDROID_HOME` und nimm `platform-tools` in den PATH auf.
4. **Projekt klonen** in einen normalen Ordner, zum Beispiel `Dokumente\multi_app` und nicht in einen versteckten Ordner. Lege `local.properties` mit `sdk.dir=...` an. Diese Datei wird nicht hochgeladen.
5. **Prüfen**: `./gradlew test` und `./gradlew assembleDebug` (unter Windows `gradlew.bat`) müssen erfolgreich sein.
6. **Handy verbinden**: Führe mich durch das Einschalten von USB-Debugging. Bei Xiaomi geht das so: Einstellungen → Über das Telefon → 7× auf „MIUI-Version“ (bzw. „OS-Version“) tippen, dann Zusätzliche Einstellungen → Entwickleroptionen → „USB-Debugging“ **und** „Über USB installieren“ einschalten. Danach muss `adb devices` das Handy als `device` anzeigen. Auf dem Handy die Rückfrage „USB-Debugging zulassen?“ bestätigen.
7. **Test-App installieren**: Baue mit `./gradlew assembleDebug` und installiere mit `adb install -r app/build/outputs/apk/debug/app-debug.apk`. „Mathe-Held Test“ erscheint als eigene App neben der echten und hat eigene Daten. Die echte App bekommt ihre Updates nur über GitHub.

## Regeln für die Arbeit an der App

- **Die App nie deinstallieren** und nie `adb uninstall` oder `pm clear` benutzen. Dabei würden die Sterne und der Fortschritt meiner Kinder gelöscht. Immer `adb install -r` verwenden.
- Den alten Signierschlüssel `app/einmaleins.keystore` nicht ändern oder löschen, und den neuen geheimen Schlüssel nie ins Projekt legen, ansehen oder ausgeben. Ohne beide funktionieren die Updates auf den Handys nicht mehr.
- Die Dateinamen der gespeicherten Daten (`progress`, `progress_<id>`, `profiles`) und den Namen `MainActivity` (das ist der Startbildschirm) nicht ändern. Sonst gehen Fortschritt oder das App-Symbol verloren.
- Änderungen auf einem eigenen Branch machen, danach `./gradlew test` ausführen, die Test-App aufs Handy installieren, damit ich sie ausprobieren kann, und dann einen Pull Request auf GitHub öffnen. Erst wenn ich „übernehmen“ sage, in `main` mergen. Ein Update für alle Geräte veröffentlicht GitHub erst, wenn der Knopf „Run workflow“ auf `main` gedrückt wird. Das nur tun, wenn ich es ausdrücklich sage.
- Keine neuen Bibliotheken, keine Werbung, keine zusätzlichen Berechtigungen ohne meine Zustimmung.
- Lege nach der Einrichtung eine Datei `CLAUDE.md` im Projekt an, mit den wichtigsten Punkten von oben (Projekt, Befehle, Regeln). Frag mich vorher und lade sie über einen Pull Request hoch.

Wenn etwas nicht klappt, sag mir genau, was ich tun soll, zum Beispiel was ich auf dem Handy antippen muss.
