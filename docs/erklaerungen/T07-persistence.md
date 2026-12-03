# T7 – JSON-Speicherung

## Was wurde gemacht

`JsonBurgerRepository` speichert den unveraenderlichen Datensatz der Anwendung als JSON-Datei. Beim ersten Start werden die vier vordefinierten Burger geliefert. Ist die Datei beschaedigt, wird sie als `daten.json.defekt` gesichert und die Startdaten werden geladen; der gespeicherte Fehler kann fuer eine Meldung beim Programmstart abgefragt werden.

## Neue und geaenderte Dateien

- `src/main/java/at/htl/burgerkonfigurator/persistence/JsonBurgerRepository.java` – liest und schreibt die JSON-Datei.
- `src/test/java/at/htl/burgerkonfigurator/persistence/JsonBurgerRepositoryTest.java` – prueft Speichern, fehlende und beschaedigte Dateien.
- `PLAN.md` – markiert T7 als erledigt.

## Code erklaert

Der normale Konstruktor verwendet `~/.burger-konfigurator/daten.json`. Der zweite Konstruktor nimmt einen Dateipfad entgegen. Dadurch koennen die Tests ihre Datei in einem eigenen temporaeren Ordner ablegen.

`ObjectMapper` wandelt Java-Objekte in JSON um und wieder zurueck. Das `JavaTimeModule` ergaenzt Jackson um die Unterstuetzung fuer `LocalDateTime`, das in einer Bestellung vorkommt.

Beim Speichern wird zuerst mit `Files.createTempFile` eine temporaere Datei im gleichen Ordner angelegt. Jackson schreibt die Daten dorthin. Danach ersetzt `Files.move` die eigentliche JSON-Datei. Bei einem Schreibfehler wird eine `PersistenceException` mit dem urspruenglichen Fehler als Ursache geworfen. Die temporaere Datei wird anschliessend aufgeraeumt.

Beim Laden wird eine fehlende Datei als erster Programmstart behandelt. Bei ungueltigem JSON wird die Datei umbenannt und das Repository liefert die Startdaten. `fehlerBeimLaden()` gibt in diesem Fall ein `Optional` mit einer deutschen Fehlermeldung zurueck; ohne Fehler ist es leer.

Die Tests verwenden `@TempDir`, damit sie keine Datei im normalen Benutzerordner anlegen. Im Speichertest wird `Daten` als Record mit `assertEquals` verglichen. Die Tests fuer die fehlende Datei vergleichen mit Streams nur die Burgernamen: `map(Burger::name)` ruft fuer jeden Burger die Methode `name()` auf, und `toList()` sammelt die Ergebnisse in einer Liste. Im Test selbst kommt keine Lambda-Funktion vor.

## Bezug zum Immutable Pattern

Das Repository schreibt `Daten` direkt und braucht keine veraenderliche Kopie der Burger. `Daten`, `Burger` und `Bestellung` bleiben Records; ihre Konstruktoren kopieren die enthaltenen Listen und Mengen. Jackson rekonstruiert dieselben Records beim Laden.

## So testest du es

Im Projektordner ausfuehren:

```powershell
.\mvnw.cmd -q test
```

Die sieben Repository-Tests pruefen den Rundlauf aus Speichern und Laden, den ersten Start ohne Datei und die Sicherung einer beschaedigten JSON-Datei.

## Moegliche Lehrerfragen

1. **Warum schreibt das Programm zuerst eine temporaere Datei?** – So wird die bisherige Datei erst ersetzt, wenn die neuen Daten fertig geschrieben wurden.
2. **Was passiert beim ersten Programmstart?** – Wenn die Datei fehlt, werden vier vordefinierte Burger als Startdaten geliefert.
3. **Was passiert mit ungueltigem JSON?** – Die Datei wird in `daten.json.defekt` umbenannt und die Startdaten werden geladen.
4. **Warum gibt es einen Konstruktor mit Dateipfad?** – Die Tests koennen ihre Dateien damit im `@TempDir` ablegen, ohne das echte Benutzerverzeichnis zu verwenden.
5. **Wozu dient `JavaTimeModule`?** – Es ermoeglicht Jackson, `LocalDateTime` aus Bestellungen als JSON zu speichern und wieder zu laden.
