package at.htl.burgerkonfigurator.service;

import at.htl.burgerkonfigurator.exception.PersistenceException;
import at.htl.burgerkonfigurator.exception.ValidationException;
import at.htl.burgerkonfigurator.model.Bestellung;
import at.htl.burgerkonfigurator.model.Brot;
import at.htl.burgerkonfigurator.model.Burger;
import at.htl.burgerkonfigurator.model.BurgerBuilder;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.model.Extra;
import at.htl.burgerkonfigurator.model.Patty;
import at.htl.burgerkonfigurator.model.VordefinierteBurger;
import at.htl.burgerkonfigurator.persistence.BurgerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueft den BurgerService mit einem Repository, das nur im Speicher arbeitet.
 */
class BurgerServiceTest {

    /** Merkt sich die zuletzt gespeicherten Daten. Kann auch absichtlich scheitern. */
    private static class SpeicherRepository implements BurgerRepository {
        Daten gespeichert = new Daten(VordefinierteBurger.alle(), null, null);
        boolean scheitern = false;

        @Override
        public Daten laden() {
            return gespeichert;
        }

        @Override
        public void speichern(Daten daten) {
            if (scheitern) {
                throw new PersistenceException("Speichern nicht moeglich.");
            }
            gespeichert = daten;
        }
    }

    private SpeicherRepository repository;
    private BurgerService service;

    @BeforeEach
    void setUp() {
        repository = new SpeicherRepository();
        service = new BurgerService(repository);
    }

    private BurgerBuilder neuerBuilder(String name) {
        return new BurgerBuilder().name(name).brot(Brot.WEIZEN).patty(Patty.RIND);
    }

    @Test
    void ladetDatenAusDemRepository() {
        assertEquals(4, service.alleBurger().size());
    }

    @Test
    void erstelleFuegtBurgerHinzuUndSpeichert() {
        Burger neu = service.erstelle(neuerBuilder("Mein Burger"));
        assertEquals(5, service.alleBurger().size());
        assertTrue(service.alleBurger().contains(neu));
        assertEquals(5, repository.gespeichert.burger().size());
    }

    @Test
    void erstelleMitUngueltigenDatenWirftValidationException() {
        assertThrows(ValidationException.class, () -> service.erstelle(neuerBuilder("  ")));
        assertEquals(4, service.alleBurger().size());
    }

    @Test
    void leiteAbErstelltNeuenBurgerUndLaesstOriginalGleich() {
        Burger original = service.alleBurger().get(0);
        BurgerBuilder geaendert = BurgerBuilder.von(original).name("Mehr Bacon").extras(List.of(Extra.BACON));
        Burger neu = service.leiteAb(original, geaendert);
        assertEquals(original.id(), neu.basisId());
        assertNotEquals(original.id(), neu.id());
        assertEquals(5, service.alleBurger().size());
        assertTrue(service.alleBurger().contains(original));
        assertTrue(original.extras().isEmpty());
    }

    @Test
    void leiteAbSetztBasisIdAuchBeiNeuemBuilder() {
        Burger original = service.alleBurger().get(0);
        Burger neu = service.leiteAb(original, neuerBuilder("Anders"));
        assertEquals(original.id(), neu.basisId());
    }

    @Test
    void loescheEntferntBurgerUndFavorit() {
        Burger burger = service.alleBurger().get(0);
        service.toggleFavorit(burger.id());
        service.loesche(burger.id());
        assertEquals(3, service.alleBurger().size());
        assertFalse(service.istFavorit(burger.id()));
        assertFalse(repository.gespeichert.favoriten().contains(burger.id()));
    }

    @Test
    void loescheUnbekannteIdWirftValidationException() {
        UUID unbekannt = UUID.randomUUID();
        assertThrows(ValidationException.class, () -> service.loesche(unbekannt));
    }

    @Test
    void toggleFavoritSchaltetAnUndAus() {
        UUID id = service.alleBurger().get(0).id();
        assertFalse(service.istFavorit(id));
        service.toggleFavorit(id);
        assertTrue(service.istFavorit(id));
        assertTrue(repository.gespeichert.favoriten().contains(id));
        service.toggleFavorit(id);
        assertFalse(service.istFavorit(id));
    }

    @Test
    void bestelleSpeichertBestellung() {
        List<Burger> burger = service.alleBurger().subList(0, 2);
        Bestellung bestellung = service.bestelle(burger);
        assertEquals(1, service.bestellungen().size());
        assertEquals(bestellung, service.bestellungen().get(0));
        assertEquals(1, repository.gespeichert.bestellungen().size());
    }

    @Test
    void bestelleMitLeeremWarenkorbWirftValidationException() {
        assertThrows(ValidationException.class, () -> service.bestelle(List.of()));
        assertTrue(service.bestellungen().isEmpty());
    }

    @Test
    void bestellungenNeuesteZuerst() {
        Burger burger = service.alleBurger().get(0);
        Bestellung alt = new Bestellung(null, LocalDateTime.of(2026, 1, 1, 10, 0), List.of(burger));
        Bestellung neu = new Bestellung(null, LocalDateTime.of(2026, 6, 1, 10, 0), List.of(burger));
        repository.gespeichert = new Daten(List.of(burger), null, List.of(alt, neu));
        BurgerService frisch = new BurgerService(repository);
        assertEquals(neu, frisch.bestellungen().get(0));
        assertEquals(alt, frisch.bestellungen().get(1));
    }

    @Test
    void scheitertDasSpeichernBleibtDerAlteStand() {
        repository.scheitern = true;
        assertThrows(PersistenceException.class, () -> service.erstelle(neuerBuilder("Neu")));
        assertEquals(4, service.alleBurger().size());
    }

    @Test
    void geloeschterBurgerBleibtInAlterBestellung() {
        Burger burger = service.alleBurger().get(0);
        service.bestelle(List.of(burger));
        service.loesche(burger.id());
        assertEquals(burger, service.bestellungen().get(0).burger().get(0));
    }
}
