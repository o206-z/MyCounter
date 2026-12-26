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

## Eigenes Wappen einbinden
Die echte Wappen-Grafik (`grafik.png`) als `app/src/main/res/drawable-nodpi/wappen.png` ablegen
und in `MainActivity.kt` die Zeile
`painterResource(R.drawable.bg_wappen)`
durch
`painterResource(R.drawable.wappen)`
ersetzen.

## Bauen
Projekt in Android Studio (Koala oder neuer) oeffnen; Gradle-Wrapper wird bei Bedarf automatisch erzeugt
oder mit `gradle wrapper` angelegt. Dann wie ueblich: Build > Build APK.
