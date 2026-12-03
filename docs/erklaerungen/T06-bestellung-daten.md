# T6 - Bestellung, Daten und vordefinierte Burger

## 1. Was wurde gemacht

Wir haben zwei weitere Records gebaut: `Bestellung` (eine Bestellung mit Burgern und Gesamtpreis) und `Daten` (alles, was gespeichert wird: Burger, Favoriten, Bestellungen). Dazu gibt es `VordefinierteBurger` mit vier fertigen Burgern, mit denen die App beim ersten Start gefuellt wird. Alle Records kopieren ihre Sammlungen und sind darum unveraenderlich.

## 2. Neue und geaenderte Dateien

| Datei | Wofuer |
|---|---|
| `model/Bestellung.java` | Record: `id`, `zeitpunkt`, `burger`, Methode `gesamtpreis()` |
| `model/Daten.java` | Record: `burger`, `favoriten`, `bestellungen` (das wird gespeichert) |
| `model/VordefinierteBurger.java` | Fertige Burger, Methode `alle()` |
| `test/.../model/BestellungDatenTest.java` | 9 Tests: Gesamtpreis, Unveraenderlichkeit, vordefinierte Burger |
| `PLAN.md` | T6 abgehakt |
| `docs/erklaerungen/T06-bestellung-daten.md` | Diese Erklaerung |

## 3. Code erklaert

### Bestellung

```java
public record Bestellung(UUID id, LocalDateTime zeitpunkt, List<Burger> burger) {
    public Bestellung {
        if (id == null) { id = UUID.randomUUID(); }
        if (zeitpunkt == null) { zeitpunkt = LocalDateTime.now(); }
        if (burger == null || burger.isEmpty()) {
            throw new ValidationException("Eine Bestellung braucht mindestens einen Burger.");
        }
        burger = List.copyOf(burger);
    }
```
Der kompakte Konstruktor setzt Standardwerte (neue id, aktuelle Zeit), verbietet leere Bestellungen und kopiert die Liste mit `List.copyOf` (unveraenderliche Kopie). Die Bestellung enthaelt die Burger selbst, nicht nur ihre ids. Da Burger unveraenderlich sind, bleibt die Bestellung auch dann richtig, wenn der Burger spaeter geloescht wird.

```java
public BigDecimal gesamtpreis() {
    return burger.stream()
            .map(Burger::preis)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
}
```
- `stream()`: geht alle Burger der Reihe nach durch.
- `map(Burger::preis)`: **Methodenreferenz**, kurz fuer `b -> b.preis()`. Aus jedem Burger wird sein Preis.
- `reduce(BigDecimal.ZERO, BigDecimal::add)`: faengt bei 0 an und addiert alle Preise. `BigDecimal::add` ist wieder eine Methodenreferenz, kurz fuer `(a, b) -> a.add(b)`.

### Daten

```java
public record Daten(List<Burger> burger, Set<UUID> favoriten, List<Bestellung> bestellungen) {
    public Daten {
        burger = burger == null ? List.of() : List.copyOf(burger);
        favoriten = favoriten == null ? Set.of() : Set.copyOf(favoriten);
        bestellungen = bestellungen == null ? List.of() : List.copyOf(bestellungen);
    }
}
```
- Dieser Record ist das, was spaeter als JSON-Datei gespeichert wird (Jackson kann Records direkt lesen und schreiben).
- `null ? ... : ...` ist der **Bedingungsoperator**: Ist der Wert `null`, nehmen wir eine leere Sammlung, sonst die Kopie.
- Favoriten stehen als `Set<UUID>` hier und nicht im Burger. Ein Favorit-Haken im Burger waere eine Aenderung am Burger, und der ist unveraenderlich. Ein `Set` hat keine doppelten Eintraege, das passt fuer "ist Favorit ja/nein".

### VordefinierteBurger

```java
public static List<Burger> alle() {
    return List.of(cheeseburger(), baconBurger(), veggieBurger(), chickenBurger());
}
```
Die Klasse hat nur `static` Methoden und einen privaten Konstruktor, man erzeugt sie nie mit `new`. Jede Methode baut einen Burger mit dem `BurgerBuilder`. `alle()` liefert eine unveraenderliche Liste mit vier **neuen** Burgern (jeder Aufruf erzeugt neue ids). Das ist ok, weil sie nur beim ersten Start ohne Datei in `Daten` gelegt und dann gespeichert werden.

## 4. Bezug zum Immutable Pattern

- Alle drei Records: final Klasse, final Felder, keine Setter.
- `List.copyOf` und `Set.copyOf` im Konstruktor: Aenderungen an der Ursprungsliste wirken sich nicht aus, und `add(...)` auf die zurueckgegebene Liste wirft `UnsupportedOperationException`.
- "Aendern" von `Daten` heisst: neues `Daten`-Objekt mit den neuen Listen erstellen (macht spaeter der `BurgerService`).
- Favoriten ausserhalb des Burgers: Der Burger bleibt dadurch wirklich unveraendert.

## 5. So testest du es

- `mvnw.cmd -q clean test` (Mac: `./mvnw -q clean test`) muss ohne Fehler laufen, 40 Tests insgesamt.
- Neue Tests in `BestellungDatenTest`: `gesamtpreisIstSummeAllerBurger`, `datenSammlungenSindUnveraenderlich`, `aenderungDerUrsprungssammlungAendertDatenNicht`, `vordefinierteBurgerSindGueltigUndHabenVerschiedeneNamen`.
- Die GUI hat sich nicht geaendert, es gibt nichts anzuklicken.

## 6. Moegliche Lehrerfragen

- **Warum speichert `Bestellung` die Burger und nicht nur ihre ids?** Burger sind unveraenderlich, die Bestellung bleibt also immer korrekt, auch wenn der Burger aus "Meine Burger" geloescht wird.
- **Warum stehen die Favoriten in `Daten` und nicht im Burger?** Ein Favorit-Feld im Burger muesste man aendern koennen. Das widerspricht dem Immutable Pattern.
- **Warum `Set` fuer Favoriten?** Ein Burger ist entweder Favorit oder nicht, doppelte Eintraege gibt es nicht.
- **Warum `List.copyOf` auch in `Daten` und `Bestellung`?** Sonst koennte man die uebergebene Liste von aussen aendern und damit das Objekt.
- **Warum hat `VordefinierteBurger` nur `static` Methoden?** Es hat keinen eigenen Zustand, es ist nur eine Sammlung von Fabrikmethoden. Ein Objekt braucht man dafuer nicht.
