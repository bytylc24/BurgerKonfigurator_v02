# T5 – Burger (Record)

## Was wurde gemacht
`Burger` ist ein Java-`record` und damit unveränderlich (Immutable Pattern). Man erzeugt einen Burger mit `Burger.neu(...)`. Eine "Änderung" ist `burger.abgeleitet(...)`: Das liefert einen **neuen** Burger, der Original bleibt gleich.

## Neue und geänderte Dateien
- `model/Burger.java`: der Record mit Prüfung, `neu`, `abgeleitet`, `zutaten`, `preis`, `kalorien`.
- `BurgerTest.java`: Tests dazu.

## Code erklärt
**Record:** Ein Record ist automatisch final, alle Felder sind `private final`, es gibt keine Setter.

**Kompakter Konstruktor** (läuft bei jedem `new Burger(...)`):
```java
gemuese = List.copyOf(gemuese);   // unveränderliche Kopie
```
Ohne Kopie könnte jemand die Liste von außen ändern und damit den Burger. Außerdem wird geprüft: Name 1 bis 40 Zeichen, Brot/Patty/Käse/Sauce nicht null, höchstens 5 Gemüse und 5 Extras, keine doppelten. Bei einem Fehler: `BurgerException`. Ein ungültiger Burger kann nicht entstehen.

**`neu(...)`** ist eine statische Methode: neue `id`, `basisId = null`, `erstelltAm = jetzt`.

**`abgeleitet(...)`**: neue `id`, `basisId = id` vom Original. Beispiel:
```java
Burger b = a.abgeleitet("Mit Zwiebel", a.brot(), a.patty(), a.kaese(), a.sauce(),
        List.of(Gemuese.SALAT, Gemuese.ZWIEBEL), a.extras());
```
`a` bleibt unverändert.

**`preis()`** mit Stream: `.map(Zutat::preis)` macht aus jeder Zutat den Preis (Methodenreferenz), `.reduce(BigDecimal.ZERO, BigDecimal::add)` addiert alle, Start bei 0. **`kalorien()`** macht dasselbe mit `mapToInt(...).sum()`.

## Bezug zum Immutable Pattern
Record + `List.copyOf` + "Änderung = neues Objekt".

## So testest du es
`mvnw.cmd -q clean test`

## Mögliche Lehrerfragen
- **Warum ein Record?** Er ist automatisch unveränderlich und kurz.
- **Wozu `List.copyOf`?** Schutz vor Änderung der Liste von außen.
- **Was passiert bei `abgeleitet`?** Neuer Burger mit neuer id, `basisId` zeigt aufs Original, das Original bleibt gleich.
- **Warum `BigDecimal` für Geld?** `double` rechnet bei Dezimalzahlen ungenau.
