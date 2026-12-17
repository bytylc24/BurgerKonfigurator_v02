# Burger-Konfigurator – Erklärung des ganzen Projekts

Stand: T1 bis T8 fertig (stark vereinfacht). T9 bis T13 (GUI-Logik, Doku, Endkontrolle) sind offen.

## 1. Worum geht es?
JavaFX-Anwendung, in der man eigene Burger zusammenstellt (Brot, Patty, Käse, Sauce, Gemüse, Extras), Preis und Kalorien sieht, Favoriten markiert und bestellt. Alles bleibt nach einem Neustart erhalten.

**Pflicht-Muster: Immutable.** Ein fertiger Burger ändert sich nie. Jede "Änderung" erzeugt einen neuen Burger, der alte bleibt gleich.

## 2. Technik
Java 21, JavaFX 21 (FXML + CSS), Maven (`mvnw`), Jackson (JSON), JUnit 5.
Start: `mvnw.cmd javafx:run`. Tests: `mvnw.cmd -q clean test`.

## 3. Drei Schichten
```
GUI (controller + fxml)  -->  service (BurgerService)  -->  persistence (JsonBurgerRepository)
                                      |
                                    model
```
Die Controller sprechen nur mit `BurgerService`. `model` kennt weder JavaFX noch Service noch Speicher.

## 4. Klassen (nur das Nötige)
**model**
- `Zutat` (Interface): `bezeichnung()`, `preis()`, `kalorien()`. Das einzige Interface.
- `Brot`, `Patty`, `Kaese`, `Sauce`, `Gemuese`, `Extra`: Enums mit Name, Preis, Kalorien.
- `Burger` (Record): `Burger.neu(...)` erzeugt einen neuen, `burger.abgeleitet(...)` einen abgeleiteten Burger.
- `Bestellung` (Record): Burger, Zeitpunkt, `gesamtpreis()`.
- `Daten` (Record): Burger, Favoriten (`Set<UUID>`), Bestellungen. Das wird gespeichert.
- `VordefinierteBurger`: `alle()` liefert vier Start-Burger.

**service**: `BurgerService` mit `alleBurger`, `speichereBurger`, `loesche`, `toggleFavorit`, `istFavorit`, `bestelle`, `bestellungen`.

**persistence**: `JsonBurgerRepository` mit `laden()` und `speichern(Daten)`. Datei: `<user.home>/.burger-konfigurator/daten.json`. Fehlt die Datei oder ist sie kaputt, kommen die vier Standard-Burger.

**exception**: nur `BurgerException` (deutsche Meldung, wird in der GUI angezeigt).

**controller / view**: `main.fxml` mit drei Tabs (Konfigurator, Meine Burger, Bestellhistorie). Die Controller sind noch leer (T9, T10).

## 5. Immutable Pattern
1. `Burger` ist ein Record: final, Felder `private final`, keine Setter.
2. Der Konstruktor kopiert die Listen (`List.copyOf`) und prüft alles (Name 1 bis 40 Zeichen, Brot/Patty/Käse/Sauce gesetzt, höchstens 5 Gemüse und 5 Extras, keine doppelten). Ein ungültiger Burger kann nicht entstehen.
3. `abgeleitet(...)` liefert einen neuen Burger mit neuer `id` und `basisId` = `id` des Originals. Das Original bleibt gleich.
4. Favoriten stehen nicht im Burger, sondern in `Daten`.
5. `Bestellung` und `Daten` sind Records mit kopierten Sammlungen. Der Service baut bei jeder Änderung ein neues `Daten`-Objekt.

## 6. Beispiel "Burger erstellen"
1. Controller liest die Eingaben und ruft `Burger.neu(...)` auf. Ungültig: `BurgerException`, die Meldung erscheint rot.
2. `service.speichereBurger(burger)` baut ein neues `Daten`-Objekt, speichert es in die Datei und übernimmt es erst danach.

"Als Vorlage bearbeiten": `original.abgeleitet(...)`, dann `speichereBurger`. In der Tabelle steht "abgeleitet von".

## 7. Tests (41)
`ZutatTest`, `BurgerTest`, `BestellungDatenTest`, `JsonBurgerRepositoryTest`, `BurgerServiceTest`, `AppTest`. Controller werden von Hand geprüft.

## 8. Wie geht es weiter
T9 Konfigurator-Controller und App-Verdrahtung, T10 Meine Burger und Historie, T11 Fehlerdialoge und Feinschliff, T12 Doku, T13 Endkontrolle.

## 9. Mögliche Lehrerfragen
- **Warum Record?** Automatisch unveränderlich und kurz.
- **Wozu `List.copyOf`?** Die Liste kann von außen nicht mehr geändert werden.
- **Wo stehen Favoriten?** In `Daten`, nicht im Burger.
- **Warum zuerst speichern, dann Stand übernehmen?** Scheitert das Speichern, passt der Speicher weiter zur Datei.
- **Warum nur ein Interface (`Zutat`)?** Alle Zutaten haben Preis und Kalorien, so kann man sie gemeinsam addieren. Alles andere braucht keins.
