# T8 – BurgerService

## Was wurde gemacht
`BurgerService` ist die Geschäftslogik und die einzige Klasse, mit der die Controller reden. Er hält den aktuellen Stand als unveränderliches `Daten`-Objekt.

## Neue und geänderte Dateien
- `service/BurgerService.java`
- `BurgerServiceTest.java`: 9 Tests mit echter Datei im Temp-Ordner.

## Methoden
- `alleBurger()`, `speichereBurger(Burger)`, `loesche(UUID)`, `toggleFavorit(UUID)`, `istFavorit(UUID)`, `bestelle(List<Burger>)`, `bestellungen()` (neueste zuerst).

## Code erklärt
- Der Konstruktor lädt die Daten einmal.
- **Jede Änderung** baut ein neues `Daten`-Objekt und ruft `speichere(neu)`:
  ```java
  repository.speichern(neu);   // zuerst speichern
  daten = neu;                 // erst danach gilt der neue Stand
  ```
  Scheitert das Speichern, bleibt der alte Stand.
- `loesche` filtert mit `stream().filter(b -> !b.id().equals(id)).toList()` (Lambda: behalte alle, deren id anders ist) und entfernt auch den Favoriten.
- `bestellungen()` sortiert mit `Comparator.comparing(Bestellung::zeitpunkt).reversed()` (Methodenreferenz): neueste zuerst.
- Für "Als Vorlage bearbeiten" ruft der Controller `original.abgeleitet(...)` auf und gibt das Ergebnis an `speichereBurger`.

## Bezug zum Immutable Pattern
Der Service ändert nie ein `Daten`-Objekt, er ersetzt es durch ein neues.

## So testest du es
`mvnw.cmd -q clean test`

## Mögliche Lehrerfragen
- **Warum zuerst speichern, dann übernehmen?** Es gibt nie einen Stand, der nur im Speicher existiert.
- **Warum greifen Controller nicht aufs Repository zu?** Schichtentrennung: GUI, Logik, Speicher.
