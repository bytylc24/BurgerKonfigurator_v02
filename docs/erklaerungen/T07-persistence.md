# T7 – Speichern in einer JSON-Datei

## Was wurde gemacht
`JsonBurgerRepository` speichert das `Daten`-Objekt als JSON-Datei und lädt es wieder. So bleiben die Daten nach einem Neustart erhalten.

## Neue und geänderte Dateien
- `persistence/JsonBurgerRepository.java`: `laden()` und `speichern(Daten)`.
- `JsonBurgerRepositoryTest.java`: Tests mit einem Temp-Ordner (`@TempDir`).

## Code erklärt
- Datei: `<user.home>/.burger-konfigurator/daten.json`. Für Tests gibt es einen zweiten Konstruktor mit eigenem Pfad.
- **Jackson** (`ObjectMapper`) liest und schreibt Records direkt, ohne Hilfsklassen. `JavaTimeModule` brauchen wir für `LocalDateTime`, `WRITE_DATES_AS_TIMESTAMPS` aus sorgt für ein lesbares Datum.
- `laden()`: Wenn das Lesen scheitert (Datei fehlt oder ist kaputt), kommen die vier vordefinierten Burger. Auch ein ungültiger Burger in der Datei (zum Beispiel leerer Name) landet hier, weil der Record-Konstruktor prüft.
- `speichern()`: legt den Ordner an und schreibt die Datei. Bei einem Fehler: `BurgerException` mit deutscher Meldung.
- `module-info.java` öffnet `model` für Jackson, sonst darf Jackson die Records nicht lesen.

## So testest du es
`mvnw.cmd -q clean test`. In der App: Burger erstellen, App schließen, neu starten, der Burger ist noch da.

## Mögliche Lehrerfragen
- **Wozu die Trennung in ein Repository?** Nur diese Klasse kennt die Datei. Der Rest der App nicht.
- **Was, wenn die Datei kaputt ist?** Die App startet mit den Standard-Burgern.
