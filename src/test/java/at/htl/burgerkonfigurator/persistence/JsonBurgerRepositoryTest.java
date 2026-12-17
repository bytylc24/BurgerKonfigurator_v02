package at.htl.burgerkonfigurator.persistence;

import at.htl.burgerkonfigurator.model.Bestellung;
import at.htl.burgerkonfigurator.model.Burger;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.model.VordefinierteBurger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueft das Speichern und Laden der JSON-Datei. */
class JsonBurgerRepositoryTest {

    @TempDir
    Path temporaererOrdner;

    @Test
    void speichernUndLadenErhaeltAlleDaten() {
        Burger original = VordefinierteBurger.alle().get(0);
        Burger abgeleitet = original.abgeleitet("Abgeleitet", original.brot(), original.patty(),
                original.kaese(), original.sauce(), original.gemuese(), original.extras());
        Bestellung bestellung = Bestellung.neu(List.of(abgeleitet));
        Daten erwartet = new Daten(List.of(original, abgeleitet), Set.of(original.id()), List.of(bestellung));
        JsonBurgerRepository repository = new JsonBurgerRepository(temporaererOrdner.resolve("daten.json"));

        repository.speichern(erwartet);
        Daten geladen = repository.laden();

        assertEquals(erwartet, geladen);
        assertEquals(original.id(), geladen.burger().get(1).basisId());
    }

    @Test
    void fehlendeDateiLiefertVordefinierteBurger() {
        JsonBurgerRepository repository = new JsonBurgerRepository(temporaererOrdner.resolve("daten.json"));

        Daten daten = repository.laden();

        assertEquals(4, daten.burger().size());
        assertTrue(daten.favoriten().isEmpty());
        assertTrue(daten.bestellungen().isEmpty());
    }

    @Test
    void kaputteDateiLiefertVordefinierteBurger() throws IOException {
        Path datei = temporaererOrdner.resolve("daten.json");
        Files.writeString(datei, "{ kaputtes JSON");

        Daten daten = new JsonBurgerRepository(datei).laden();

        assertEquals(4, daten.burger().size());
    }

    @Test
    void gueltigesJsonMitUngueltigemBurgerWirdAbgelehnt() throws IOException {
        Path datei = temporaererOrdner.resolve("daten.json");
        JsonBurgerRepository repository = new JsonBurgerRepository(datei);
        repository.speichern(new Daten(List.of(VordefinierteBurger.alle().get(0)), Set.of(), List.of()));
        // Name leer machen: gueltiges JSON, aber kein gueltiger Burger
        Files.writeString(datei, Files.readString(datei).replace("\"Cheeseburger\"", "\"\""));

        assertEquals(4, repository.laden().burger().size());
        assertTrue(repository.laden().burger().stream().allMatch(b -> !b.name().isEmpty()));
    }

    @Test
    void speichernLegtFehlendenOrdnerAn() {
        Path datei = temporaererOrdner.resolve("neu").resolve("daten.json");
        new JsonBurgerRepository(datei).speichern(new Daten(List.of(), Set.of(), List.of()));

        assertTrue(Files.exists(datei));
    }
}
