package at.htl.burgerkonfigurator.service;

import at.htl.burgerkonfigurator.exception.BurgerException;
import at.htl.burgerkonfigurator.model.Bestellung;
import at.htl.burgerkonfigurator.model.Brot;
import at.htl.burgerkonfigurator.model.Burger;
import at.htl.burgerkonfigurator.model.Kaese;
import at.htl.burgerkonfigurator.model.Patty;
import at.htl.burgerkonfigurator.model.Sauce;
import at.htl.burgerkonfigurator.persistence.JsonBurgerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueft den BurgerService mit einer echten JSON-Datei in einem Temp-Ordner.
 */
class BurgerServiceTest {

    @TempDir
    Path ordner;

    private Path datei;
    private BurgerService service;

    @BeforeEach
    void setUp() {
        datei = ordner.resolve("daten.json");
        service = new BurgerService(new JsonBurgerRepository(datei));
    }

    private Burger neuerBurger(String name) {
        return Burger.neu(name, Brot.WEIZEN, Patty.RIND, Kaese.KEIN, Sauce.KEINE, List.of(), List.of());
    }

    @Test
    void startetMitVordefiniertenBurgern() {
        assertEquals(4, service.alleBurger().size());
    }

    @Test
    void speichereBurgerFuegtHinzuUndBleibtNachNeustart() {
        Burger neu = neuerBurger("Mein Burger");
        service.speichereBurger(neu);

        assertEquals(5, service.alleBurger().size());
        // "Neustart": neuer Service liest dieselbe Datei
        BurgerService neuerStart = new BurgerService(new JsonBurgerRepository(datei));
        assertTrue(neuerStart.alleBurger().contains(neu));
    }

    @Test
    void abgeleiteterBurgerLaesstOriginalGleich() {
        Burger original = service.alleBurger().get(0);
        Burger neu = original.abgeleitet("Anders", original.brot(), original.patty(), original.kaese(),
                original.sauce(), List.of(), List.of());
        service.speichereBurger(neu);

        assertEquals(original.id(), neu.basisId());
        assertEquals(5, service.alleBurger().size());
        assertTrue(service.alleBurger().contains(original));
    }

    @Test
    void loescheEntferntBurgerUndFavorit() {
        Burger burger = service.alleBurger().get(0);
        service.toggleFavorit(burger.id());
        service.loesche(burger.id());

        assertEquals(3, service.alleBurger().size());
        assertFalse(service.istFavorit(burger.id()));
    }

    @Test
    void toggleFavoritSchaltetAnUndAus() {
        UUID id = service.alleBurger().get(0).id();
        service.toggleFavorit(id);
        assertTrue(service.istFavorit(id));
        service.toggleFavorit(id);
        assertFalse(service.istFavorit(id));
    }

    @Test
    void bestelleSpeichertBestellungNeuesteZuerst() throws InterruptedException {
        Bestellung erste = service.bestelle(List.of(service.alleBurger().get(0)));
        Thread.sleep(5);
        Bestellung zweite = service.bestelle(List.of(service.alleBurger().get(1)));

        assertEquals(zweite, service.bestellungen().get(0));
        assertEquals(erste, service.bestellungen().get(1));
    }

    @Test
    void bestelleMitLeeremWarenkorbWirftFehler() {
        assertThrows(BurgerException.class, () -> service.bestelle(List.of()));
        assertTrue(service.bestellungen().isEmpty());
    }

    @Test
    void geloeschterBurgerBleibtInAlterBestellung() {
        Burger burger = service.alleBurger().get(0);
        service.bestelle(List.of(burger));
        service.loesche(burger.id());

        assertEquals(burger, service.bestellungen().get(0).burger().get(0));
    }

    @Test
    void scheitertDasSpeichernBleibtDerAlteStand() throws IOException {
        // Der "Ordner" der Datei ist in Wahrheit eine Datei: Speichern muss scheitern
        Path blockade = ordner.resolve("blockade");
        Files.writeString(blockade, "x");
        BurgerService kaputt = new BurgerService(new JsonBurgerRepository(blockade.resolve("daten.json")));

        assertThrows(BurgerException.class, () -> kaputt.speichereBurger(neuerBurger("Neu")));
        assertEquals(4, kaputt.alleBurger().size());
    }
}
