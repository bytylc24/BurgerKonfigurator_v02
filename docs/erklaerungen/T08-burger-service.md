# T8 - BurgerService

## 1. Was wurde gemacht

Wir haben die Geschaeftslogik gebaut: den `BurgerService`. Er ist die einzige Klasse, mit der die Controller sprechen. Er erstellt Burger, leitet neue Burger von alten ab, loescht, verwaltet Favoriten und Bestellungen und speichert nach jeder Aenderung ueber das `BurgerRepository`. Dabei haben wir das Interface `BurgerRepository` ins richtige Paket `persistence` verschoben.

## 2. Neue und geaenderte Dateien

| Datei | Wofuer |
|---|---|
| `service/BurgerService.java` | Die Logik: erstellen, ableiten, loeschen, Favoriten, Bestellen |
| `persistence/BurgerRepository.java` | Interface (vorher im Paket `repository`, jetzt `persistence`, mit Javadoc) |
| `persistence/JsonBurgerRepository.java` | Nur verschoben ins Paket `persistence` (Inhalt kommt in T7) |
| `model/BurgerBuilder.java` | Neue Methode `abgeleitetVon(Burger)` |
| `test/.../service/BurgerServiceTest.java` | 13 Tests mit einem Repository nur im Speicher |
| `PLAN.md` | T8 abgehakt, Aufgaben T7 bis T13 genauer beschrieben |
| `docs/erklaerungen/T08-burger-service.md` | Diese Erklaerung |

## 3. Code erklaert

### Der Service kennt nur das Interface

```java
public BurgerService(BurgerRepository repository) {
    this.repository = repository;
    this.daten = repository.laden();
}
```
Der Service bekommt ein `BurgerRepository` im Konstruktor (Aufbau in `App`). Er weiss nicht, ob die Daten in einer JSON-Datei oder nur im Speicher liegen. Darum kann der Test ein eigenes Repository ohne Datei verwenden. Beim Start laedt er die Daten einmal.

### Jede Aenderung erstellt ein neues `Daten`-Objekt

```java
public Burger erstelle(BurgerBuilder builder) {
    Burger neu = builder.build();
    List<Burger> burger = new ArrayList<>(daten.burger());
    burger.add(neu);
    speichere(new Daten(burger, daten.favoriten(), daten.bestellungen()));
    return neu;
}
```
`daten.burger()` ist unveraenderlich, darum kopieren wir sie in eine `ArrayList`, fuegen den neuen Burger hinzu und bauen daraus ein neues `Daten`. Der `ValidationException` aus `build()` geht direkt an die GUI weiter.

### Erst speichern, dann uebernehmen

```java
private void speichere(Daten neu) {
    repository.speichern(neu);
    daten = neu;
}
```
Wirft `speichern` eine `PersistenceException`, wird die zweite Zeile nie erreicht. Der Service zeigt dann weiter den alten, richtigen Stand und luegt nicht ueber Daten, die gar nicht gespeichert sind.

### Ableiten

```java
public Burger leiteAb(Burger original, BurgerBuilder geaendert) {
    return erstelle(geaendert.abgeleitetVon(original));
}
```
`abgeleitetVon` setzt im Builder die `basisId` auf die `id` des Originals. Danach ist es ein normales `erstelle`. Der Original-Burger wird nicht angefasst, es kommt nur ein neuer dazu.

### Loeschen und Favorit

```java
List<Burger> burger = daten.burger().stream()
        .filter(b -> !b.id().equals(id))
        .toList();
```
`filter` behaelt alle Burger, deren `id` NICHT die gesuchte ist. `b -> !b.id().equals(id)` ist ein Lambda. Beim Loeschen wird auch der Favorit entfernt. Alte Bestellungen enthalten den Burger weiter, weil `Bestellung` eine eigene Kopie der Burger-Liste hat.

```java
if (!favoriten.remove(id)) {
    favoriten.add(id);
}
```
`Set.remove` liefert `true`, wenn die id im Set war. War sie nicht drin (`false`), fuegen wir sie hinzu. So schaltet derselbe Aufruf Favorit an und aus.

### Bestellungen, neueste zuerst

```java
return daten.bestellungen().stream()
        .sorted(Comparator.comparing(Bestellung::zeitpunkt).reversed())
        .toList();
```
`Bestellung::zeitpunkt` ist eine Methodenreferenz (kurz fuer `b -> b.zeitpunkt()`). `Comparator.comparing` vergleicht Bestellungen nach dem Zeitpunkt, `reversed()` dreht die Reihenfolge um, damit die neueste vorne steht.

### Der Test-Speicher

```java
private static class SpeicherRepository implements BurgerRepository { ... }
```
Eine kleine Klasse im Test, die die Daten nur in einem Feld merkt. Mit `scheitern = true` wirft sie eine `PersistenceException`, damit wir den Fehlerfall testen koennen.

## 4. Bezug zum Immutable Pattern

- Der Service aendert nie ein bestehendes Objekt. Er baut immer ein neues `Daten` und tauscht den Verweis aus.
- `leiteAb` ist die Stelle, an der aus "Burger aendern" ein "neuen Burger erstellen" wird. Der Test `leiteAbErstelltNeuenBurgerUndLaesstOriginalGleich` beweist, dass das Original gleich bleibt und `basisId` stimmt.
- Favoriten stehen nicht im Burger, sondern im `Set<UUID>` in `Daten`.

## 5. So testest du es

- `mvnw.cmd -q clean test` (Mac: `./mvnw -q clean test`): 53 Tests muessen gruen sein, davon 13 neue in `BurgerServiceTest`.
- Die GUI zeigt noch nichts davon. Den Service verwenden erst die Controller in T9 und T10.

## 6. Moegliche Lehrerfragen

- **Warum kennt der Service nur das Interface `BurgerRepository`?** So haengt die Logik nicht an der Speicherart. Man kann JSON gegen etwas anderes tauschen und im Test ein Repository ohne Datei nehmen.
- **Warum greifen die Controller nicht direkt aufs Repository zu?** Dann waere die Logik (Pruefen, Favoriten, Bestellen) in der GUI verteilt. Der Service ist die einzige Stelle, die alles regelt.
- **Was passiert, wenn das Speichern scheitert?** Der Service uebernimmt den neuen Stand erst nach erfolgreichem Speichern. Die Fehlermeldung kommt als `PersistenceException` bei der GUI an, der alte Stand bleibt.
- **Warum bleibt eine Bestellung richtig, wenn man den Burger loescht?** Die `Bestellung` hat eine eigene unveraenderliche Kopie der Burger.
- **Wie wird ein Burger "geaendert"?** Gar nicht. `leiteAb` erstellt einen neuen Burger mit neuer `id` und `basisId` gleich der `id` des Originals.
