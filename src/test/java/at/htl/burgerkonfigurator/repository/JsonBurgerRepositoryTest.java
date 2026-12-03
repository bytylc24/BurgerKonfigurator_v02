package at.htl.burgerkonfigurator.repository;

import at.htl.burgerkonfigurator.model.Bestellung;
import at.htl.burgerkonfigurator.model.Burger;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.model.VordefinierteBurger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueft das Speichern und Laden der JSON-Datei. */
class JsonBurgerRepositoryTest {

    @TempDir
    Path temporaererOrdner;

    @Test
    void speichernUndLadenErhaeltAlleDaten() {
        Path datei = temporaererOrdner.resolve("daten.json");
        Burger burger = VordefinierteBurger.cheeseburger();
        Bestellung bestellung = new Bestellung(null, LocalDateTime.of(2026, 12, 1, 12, 30), List.of(burger));
        Daten erwartet = new Daten(List.of(burger), Set.of(burger.id()), List.of(bestellung));
        JsonBurgerRepository repository = new JsonBurgerRepository(datei);

        repository.speichern(erwartet);

        assertEquals(erwartet, repository.laden());
    }

    @Test
    void fehlendeDateiLiefertVordefinierteBurger() {
        JsonBurgerRepository repository = new JsonBurgerRepository(temporaererOrdner.resolve("daten.json"));

        Daten daten = repository.laden();

        assertEquals(
                VordefinierteBurger.alle().stream().map(Burger::name).toList(),
                daten.burger().stream().map(Burger::name).toList());
        assertTrue(daten.favoriten().isEmpty());
        assertTrue(daten.bestellungen().isEmpty());
        assertTrue(repository.fehlerBeimLaden().isEmpty());
    }

    @Test
    void beschaedigteDateiWirdGesichertUndStartdatenWerdenGeladen() throws IOException {
        Path datei = temporaererOrdner.resolve("daten.json");
        Path sicherung = temporaererOrdner.resolve("daten.json.defekt");
        Files.writeString(datei, "{ kaputtes JSON");
        JsonBurgerRepository repository = new JsonBurgerRepository(datei);

        Daten daten = repository.laden();

        assertFalse(Files.exists(datei));
        assertEquals("{ kaputtes JSON", Files.readString(sicherung));
        assertEquals(4, daten.burger().size());
        assertTrue(repository.fehlerBeimLaden().isPresent());
    }
}
