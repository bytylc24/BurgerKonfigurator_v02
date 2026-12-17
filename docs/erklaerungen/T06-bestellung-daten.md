# T6 – Bestellung, Daten, vordefinierte Burger

## Was wurde gemacht
Zwei weitere Records (`Bestellung`, `Daten`) und die vier Start-Burger.

## Neue und geänderte Dateien
- `model/Bestellung.java`: `id`, `zeitpunkt`, `burger`. `Bestellung.neu(burger)` setzt id und Zeit. `gesamtpreis()` addiert die Preise.
- `model/Daten.java`: alles, was gespeichert wird: `burger`, `favoriten` (`Set<UUID>`), `bestellungen`.
- `model/VordefinierteBurger.java`: `alle()` liefert Cheeseburger, Bacon Burger, Veggie Burger, Chicken Burger.
- `BestellungDatenTest.java`: Tests dazu.

## Code erklärt
- Beide Records kopieren ihre Listen im Konstruktor mit `List.copyOf` / `Set.copyOf`, damit sie unveränderlich sind.
- `Bestellung` wirft eine `BurgerException`, wenn die Burger-Liste leer ist.
- **Favoriten stehen nicht im Burger**, sondern als `Set<UUID>` in `Daten`. Einen Burger zum Favoriten zu machen wäre sonst eine Änderung am Burger.
- Ein Favorit ändert nur `Daten`, und `Daten` wird dabei auch nicht verändert, sondern neu erstellt.

## Bezug zum Immutable Pattern
Alle Datenobjekte sind Records mit kopierten Sammlungen. Eine Bestellung behält ihre Burger auch dann, wenn ein Burger später gelöscht wird.

## So testest du es
`mvnw.cmd -q clean test`

## Mögliche Lehrerfragen
- **Warum Favoriten als Set?** Eine id ist höchstens einmal enthalten, und `contains` ist schnell.
- **Warum speichert die Bestellung ganze Burger und nicht nur ids?** Sie bleibt auch nach dem Löschen des Burgers vollständig.
