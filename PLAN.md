# PLAN.md - Burger-Konfigurator

Owners: **A** = Yll, **B** = partner (Fabian).

## Git-Anleitung (kurz)

Es gibt genau **zwei Branches**, die immer bleiben:
- `main`: hier arbeitet **Yll (A)**
- `fabian`: hier arbeitet **Fabian (B)**

Vor jedem Commit: `mvnw.cmd -q clean test` (Mac: `./mvnw -q clean test`) muss ohne Fehler laufen.

**Yll (auf `main`)**
```bash
git checkout main
git pull                      # vor dem Arbeiten: neuesten Stand holen
# arbeiten, testen
git add .
git commit -m "feat: T5 Burger und BurgerBuilder"
git push
```

**Fabian (auf `fabian`)**

Einmalig, um den Branch zu erstellen:
```bash
git checkout main
git pull
git checkout -b fabian
git push -u origin fabian
```
Bei jeder Aufgabe:
```bash
git checkout fabian
git pull origin main          # 1. Ylls neuen Stand von main holen
# arbeiten, testen
git add .
git commit -m "feat: T3 Exceptions"
git push                      # 2. auf den eigenen Branch hochladen
```
Wenn eine Aufgabe fertig ist:
1. Auf GitHub: **Pull requests → New pull request** → base `main` ← compare `fabian` → **Create pull request**
2. **Merge pull request** → **Confirm merge** (den Branch `fabian` **nicht** löschen, er wird weiter benutzt)
3. Yll macht danach `git pull` auf `main`, dann hat er Fabians Sachen.

**Regeln**
- Fabian pusht nie direkt auf `main`, Yll arbeitet nie auf `fabian`.
- Immer zuerst pullen, dann arbeiten. Wenn eine Aufgabe fertig ist, sofort pushen (Fabian: und einen Pull Request machen).
- Konflikt beim Pull: Die Datei in IntelliJ öffnen → **Resolve** → richtige Version wählen → `git add .`, `git commit`, `git push`.
- Mehr Hilfe (Einrichtung, IntelliJ, typische Fehler): `docs/git-anleitung.md`

A task may only start when its dependencies are ticked and on `main`.
Every task ends with an explanation file in `docs/erklaerungen/` (see CLAUDE.md section 9).

Split: A owns the model and the Immutable pattern, B owns persistence and the main GUI. The tasks are arranged so that A and B never edit the same files at the same time.

## Order and parallel work

| Step | Person A | Person B |
|---|---|---|
| 1 | T1 Setup | install tools, wait for T1, clone |
| 2 | T2 Zutaten | T3 Exceptions, then T4 GUI layout |
| 3 | T5 Burger + Builder | T4 continued |
| 4 | T6 Bestellung, Daten, vordefinierte Burger | (wait for T6) |
| 5 | T8 BurgerService | T7 Persistence |
| 6 | T10 Meine Burger + Historie | T9 Konfigurator |
| 7 | T12a Docs | T11 Error handling + UX, then T12b Docs |
| 8 | T13 Final check together | T13 Final check together |

---

## Tasks

### [x] T1 - Project setup (A)
- Maven project with Maven Wrapper, Java 21, JavaFX 21, Jackson + jsr310, JUnit 5
- `module-info.java`, packages from CLAUDE.md
- `App.java`: window "Burger-Konfigurator" (1000x700) with a TabPane and the tabs "Konfigurator", "Meine Burger", "Bestellhistorie"
- `.gitignore` (target/, .idea/, *.iml, out/, .vscode/, .DS_Store), `README.md` stub
- Done when: tests run and the window opens

### [x] T2 - Interface Zutat and ingredient enums (A) - depends on T1
- Interface `Zutat`: `bezeichnung()`, `preis()`, `kalorien()`
- Enums `Brot`, `Patty`, `Kaese` (with `KEIN`), `Sauce` (with `KEINE`), `Gemuese`, `Extra`, each 3 to 6 values with realistic price and kcal
- `toString()` returns the German name (so ComboBoxes show it nicely)
- Done when: test checks all values have price >= 0 and a name

### [x] T3 - Exceptions (B) - depends on T1
- `BurgerException extends RuntimeException`, `ValidationException` and `PersistenceException extend BurgerException`
- Done when: compiles, small test

### [x] T4 - GUI layout, no logic (B) - depends on T1
- `main.fxml` with TabPane, `konfigurator.fxml`, `meine-burger.fxml`, `historie.fxml` (via `fx:include`), empty controllers, `style.css`
- All controls from CLAUDE.md section 7, dummy values allowed
- Done when: app shows all three tabs with all controls

### [x] T5 - Burger record and BurgerBuilder (A) - depends on T2, T3
- `Burger` as in CLAUDE.md section 5 (copied lists, validation, `mit...` / `ohne...`, `preis()`, `kalorien()`)
- `BurgerBuilder` with `von(Burger)` and `build()`
- Done when: tests for valid burger, every validation rule, unmodifiable lists, original unchanged, new id + basisId, price and kcal

### [x] T6 - Bestellung, Daten, vordefinierte Burger (A) - depends on T5
- Records `Bestellung` (`id`, `zeitpunkt`, `burger`, `gesamtpreis()` method) and `Daten` (`burger`, `favoriten`, `bestellungen`)
- `VordefinierteBurger`: at least 4 (Cheeseburger, Bacon Burger, Veggie Burger, Chicken Burger) and a method `alle()`
- Done when: tests for immutability and total price

### [x] T7 - Persistence (B) - depends on T6
Package is `at.htl.burgerkonfigurator.persistence` (NOT `repository`; A already moved `BurgerRepository` and the empty `JsonBurgerRepository` there, so run `git pull` first).
- `BurgerRepository` interface is done (A): `Daten laden()`, `void speichern(Daten daten)`.
- `JsonBurgerRepository implements BurgerRepository` (CLAUDE.md section 6):
  - Constructor `JsonBurgerRepository(Path datei)` (used by tests with `@TempDir`) and a second constructor without parameter that uses `<user.home>/.burger-konfigurator/daten.json`. Create the folder if missing.
  - Jackson `ObjectMapper` with `JavaTimeModule` and `WRITE_DATES_AS_TIMESTAMPS` disabled (else `LocalDateTime` becomes a number array). `speichern` writes the `Daten` record.
  - `speichern`: write to `daten.json.tmp` first, then `Files.move(tmp, datei, REPLACE_EXISTING)`.
  - `laden` with missing file: return `new Daten(VordefinierteBurger.alle(), Set.of(), List.of())`.
  - `laden` with corrupt file: rename it to `daten.json.defekt`, return the predefined burgers (same as missing file). The user must still get an error message later (T11), so remember that it was corrupt, e.g. a method `Optional<String> fehlerBeimLaden()`.
  - Every `IOException` is wrapped in `PersistenceException` with a German message.
- Check that Jackson can read the records: `Burger` has a compact constructor, `Daten` a `Set<UUID>`. The module-info already opens `model` to Jackson, and `persistence` must be able to use Jackson too.
- Tests with `@TempDir` (`JsonBurgerRepositoryTest`): save + load gives equal `Daten` (including a derived burger with `basisId`, a favorite and an order), missing file gives 4 predefined burgers, corrupt file (write `{kaputt`) gives predefined burgers and `daten.json.defekt` exists, save leaves no `.tmp` file behind.
- Done when: tests green, explanation `docs/erklaerungen/T07-persistence.md`, tick here.

### [x] T8 - BurgerService (A) - depends on T6
- Done: `service/BurgerService.java` with `alleBurger()`, `erstelle(BurgerBuilder)`, `leiteAb(Burger, BurgerBuilder)`, `loesche(UUID)`, `toggleFavorit(UUID)`, `istFavorit(UUID)`, `bestelle(List<Burger>)`, `bestellungen()` (newest first)
- The constructor `BurgerService(BurgerRepository)` loads the data once. Every change saves first and only then replaces the internal state, so a failed save leaves the state unchanged.
- `loesche` also removes the favorite, old orders keep their burgers. Unknown id throws `ValidationException`.
- New method `BurgerBuilder.abgeleitetVon(Burger)` (used by `leiteAb`).
- Tests: `BurgerServiceTest` (13 tests, in-memory repository).

### [ ] T9 - App wiring and Konfigurator controller (B) - depends on T4, T7, T8
Wiring (do this first, A needs it for T10):
- `App.start`: `new BurgerService(new JsonBurgerRepository())`, load `main.fxml` with an `FXMLLoader` instance, get `MainController` via `loader.getController()` and call `mainController.init(service)`.
- `main.fxml`: give the `TabPane` `fx:id="tabPane"` and each `fx:include` an `fx:id` (`konfigurator`, `meineBurger`, `historie`). JavaFX then injects the included controllers into `MainController` as fields named `konfiguratorController`, `meineBurgerController`, `historieController`.
- `MainController.init(BurgerService)`: gives the service to the three controllers via `init(service)`. For "Als Vorlage bearbeiten" it passes a callback to `MeineBurgerController`: `meineBurgerController.init(service, burger -> { konfiguratorController.bearbeite(burger); tabPane.getSelectionModel().select(0); })`. (`Consumer<Burger>` is a lambda, no extra interface.)
- Controllers never touch the repository, only `BurgerService`.

Konfigurator (`KonfiguratorController`, ids from `konfigurator.fxml`):
- `init(BurgerService)`: fill `brotBox`, `pattyBox`, `kaeseBox`, `sauceBox` with `X.values()` and select a default. Fill `gemueseBox` and `extrasBox` with one `CheckBox` per enum value (text = `bezeichnung()`).
- Live price and kcal: on every change of a box or checkbox build a `BurgerBuilder` and show `preis` and `kcal` in `preisLabel` / `kcalLabel` (format `12,50 EUR`, money as `BigDecimal`). Without a name the builder would fail, so for the preview use the name "Vorschau" or compute from the zutaten directly.
- `erstellenButton`: `service.erstelle(builder)`, catch `ValidationException` and show its message in red in `fehlerLabel`, on success clear the form and show a short confirmation.
- `bearbeite(Burger vorlage)`: fills the form from `BurgerBuilder.von(vorlage)`, remembers the original; the next save calls `service.leiteAb(original, builder)` instead of `erstelle`. Button text becomes "Als neuen Burger speichern" while editing. After saving, leave edit mode.
- Done when: manual test: create a burger, empty name shows red message, 6 vegetables shows message, edit as template creates a second burger and the original stays unchanged. Explanation `docs/erklaerungen/T09-...md`, tick here.

### [ ] T10 - Meine Burger and Bestellhistorie controllers (A) - depends on T8, T9 (T9 contains the wiring and `MeineBurgerController.init(service, callback)`)
`MeineBurgerController` (ids from `meine-burger.fxml`):
- `init(BurgerService, Consumer<Burger> vorlageCallback)`. Columns via `setCellValueFactory`: name, zutaten (all `bezeichnung()` joined with ", "), preis (`12,50 EUR`), kcal, favorit ("Ja"/"-" from `service.istFavorit`), abgeleitet von (name of the burger whose id is `basisId`, "-" for originals, "(gelöscht)" if the original no longer exists).
- `nurFavoritenCheck` filters the list (`stream().filter(...)`). The table refreshes after every action.
- `vorlageButton` calls the callback with the selected burger. `favoritButton` calls `toggleFavorit`. `loeschenButton` asks first with an `Alert` (CONFIRMATION), then `loesche`. `bestellenButton` calls `bestelle(List.of(selected))` (multiple selection is allowed: `SelectionMode.MULTIPLE`) and shows the total price.
- `ValidationException` / `PersistenceException` are shown in an `Alert`, never as a stack trace.
`HistorieController` (ids from `historie.fxml`): columns datum (`dd.MM.yyyy HH:mm`), burger (names joined with ", "), gesamtpreis; data from `service.bestellungen()`. It must refresh when the tab is opened (e.g. `Tab.setOnSelectionChanged` or a `neuLaden()` method that `MainController` calls) and after an order.
- Done when: manual test: favorite on/off, filter, delete with confirmation, order shows up in history (newest first), close and restart the app: burgers, favorites and orders are still there. Explanation `docs/erklaerungen/T10-...md`, tick here.

### [ ] T11 - Error handling and UX (B) - depends on T9, T10
- One helper method for error dialogs (e.g. `controller/Dialoge.java` with `zeigeFehler(String)`), used by all controllers instead of their own `Alert` code.
- Corrupt file at startup: `App` asks the repository (`fehlerBeimLaden()` from T7) and shows a dialog "Die Datei war beschädigt und wurde zu daten.json.defekt umbenannt. Die Standard-Burger wurden geladen."
- "Meine Burger": the buttons Vorlage, Favorit, Loeschen, Bestellen are disabled while no row is selected (`disableProperty().bind(...)`).
- Enter in `nameFeld` triggers "Burger erstellen".
- Done when: no exception or stack trace reaches the console in normal use, and also not for: empty name, 41 characters, deleting while nothing is selected. Explanation `docs/erklaerungen/T11-...md`, tick here.

### [ ] T12a - Documentation part A (A) - depends on T10
- `docs/dokumentation.md` (German): short app description, Immutable pattern description, why it fits, important classes (can reuse the explanation files), the three layers (GUI / service / persistence), screenshots of the three tabs if possible

### [ ] T12b - Documentation part B (B) - depends on T11
- UML class diagram `docs/klassendiagramm.puml` (PlantUML) with all classes of `model`, `service`, `persistence`, `exception`, `controller`, description of data storage (file path, JSON structure, temp file + move, corrupt file), `README.md` with start instructions (`mvnw.cmd javafx:run`, `mvnw.cmd clean test`, needed Java 21)

### [ ] T13 - Final check (A + B)
- Check against the assignment: OOP, persistence after restart, GUI/logic/data separation, pattern, validation, error handling, documentation
- Checklist: every Muss and Kann requirement from CLAUDE.md section 1 works in the running app; no `System.out`; all public classes and methods have German Javadoc; no unused files (`graphify-out/` is not committed)
- All tests green, app starts from a fresh clone (`git clone` into a new folder, `mvnw.cmd javafx:run`)
