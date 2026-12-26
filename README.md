# My Counter

Spielstand-Tracker fuer das Brettspiel **Carcassonne**. Android-App (Kotlin + Jetpack Compose).

## Funktionen
- 2–4 Spieler (Standard: 2), frei editierbare Spielernamen
- Manuelle Punkteingabe pro Spieler; hinzuzzaehlen, **x2** oder **x3** (Stadt, Strasse, Feld, Kloster-Wertungen einfach selbst multiplizieren)
- Grosse Zwischenstandsanzeige, letzte 5 Eingaben pro Spieler
- Freie Korrektur: jeden Eintrag antippen, Wert aendern oder loeschen (Punkte werden automatisch nachgefuehrt)
- "Neu" fragt den Gewinner ab, traegt ihn in die Siegerliste ein und startet das naechste Spiel
- Siegerliste wird lokal gespeichert (SharedPreferences)
- Wappen als Hintergrund (stilisierte Vektor-Placehaltergrafik), Meeple als App-Icon

## Projektstruktur
- `app/src/main/java/de/o206z/mycounter/MainActivity.kt` – komplette UI (Compose)
- `app/src/main/res/drawable/bg_wappen.xml` – Hintergrund-Wappen (Vektor-Placehalter)
- `app/src/main/res/drawable/ic_launcher_foreground.xml` – Meeple-App-Icon
- `app/src/main/res/drawable/ic_meeple.xml` – Meeple in der Kopfzeile

## Wappen
Das echte Wappen liegt base64-kodiert als Text-Ressource unter
`app/src/main/res/raw/wappen_base64.txt` und wird in `MainActivity.kt` zur Laufzeit dekodiert
(Base64 -> BitmapFactory). Zum Austausch einfach eine neue PNG base64-kodieren
(z. B. `base64 -w0 wappen.png > wappen_base64.txt`) und die Datei ersetzen.
Die stilisierte Vektor-Platzhaltergrafik liegt weiterhin in `res/drawable/bg_wappen.xml`.

## Bauen
Projekt in Android Studio (Koala oder neuer) oeffnen; Gradle-Wrapper wird bei Bedarf automatisch erzeugt
oder mit `gradle wrapper` angelegt. Dann wie ueblich: Build > Build APK.
