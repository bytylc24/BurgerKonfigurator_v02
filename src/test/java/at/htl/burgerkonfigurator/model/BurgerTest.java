package at.htl.burgerkonfigurator.model;

import at.htl.burgerkonfigurator.exception.BurgerException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Prueft den Burger-Record: Validierung, Unveraenderlichkeit, Preis und kcal.
 */
class BurgerTest {

    /** Ein gueltiger Burger: Weizen, Rind, Cheddar, Ketchup, Salat, Bacon. */
    private Burger cheeseBacon() {
        return Burger.neu("Cheese Bacon", Brot.WEIZEN, Patty.RIND, Kaese.CHEDDAR, Sauce.KETCHUP,
                List.of(Gemuese.SALAT), List.of(Extra.BACON));
    }

    /** Ein Burger mit nur dem Namen veraendert. */
    private Burger mitName(String name) {
        return Burger.neu(name, Brot.WEIZEN, Patty.RIND, Kaese.KEIN, Sauce.KEINE, List.of(), List.of());
    }

    @Test
    void gueltigerBurgerHatAlleWerte() {
        Burger b = cheeseBacon();
        assertEquals("Cheese Bacon", b.name());
        assertEquals(List.of(Gemuese.SALAT), b.gemuese());
        assertNull(b.basisId());
    }

    @Test
    void preisUndKalorienWerdenZusammengezaehlt() {
        // 1.00 + 3.50 + 0.80 + 0.30 + 0.30 + 1.50 = 7.40
        Burger b = cheeseBacon();
        assertEquals(0, new BigDecimal("7.40").compareTo(b.preis()));
        // 150 + 250 + 110 + 20 + 5 + 120 = 655
        assertEquals(655, b.kalorien());
    }

    @Test
    void ohneBrotOderPattyIstUngueltig() {
        assertThrows(BurgerException.class, () -> Burger.neu("X", null, Patty.RIND, Kaese.KEIN,
                Sauce.KEINE, List.of(), List.of()));
        assertThrows(BurgerException.class, () -> Burger.neu("X", Brot.WEIZEN, null, Kaese.KEIN,
                Sauce.KEINE, List.of(), List.of()));
    }

    @Test
    void leererNameIstUngueltig() {
        assertThrows(BurgerException.class, () -> mitName("   "));
        assertThrows(BurgerException.class, () -> mitName(null));
    }

    @Test
    void zuLangerNameIstUngueltig() {
        assertThrows(BurgerException.class, () -> mitName("x".repeat(41)));
        assertEquals(40, mitName("x".repeat(40)).name().length());
    }

    @Test
    void doppeltesGemueseIstUngueltig() {
        assertThrows(BurgerException.class, () -> Burger.neu("X", Brot.WEIZEN, Patty.RIND, Kaese.KEIN,
                Sauce.KEINE, List.of(Gemuese.SALAT, Gemuese.SALAT), List.of()));
    }

    @Test
    void mehrAlsFuenfGemueseUndExtrasSindUngueltig() {
        List<Gemuese> sechsGemuese = new ArrayList<>(List.of(Gemuese.values()));
        sechsGemuese.add(Gemuese.SALAT);
        assertThrows(BurgerException.class, () -> Burger.neu("X", Brot.WEIZEN, Patty.RIND, Kaese.KEIN,
                Sauce.KEINE, sechsGemuese, List.of()));
        List<Extra> sechsExtras = new ArrayList<>(List.of(Extra.values()));
        sechsExtras.add(Extra.BACON);
        assertThrows(BurgerException.class, () -> Burger.neu("X", Brot.WEIZEN, Patty.RIND, Kaese.KEIN,
                Sauce.KEINE, List.of(), sechsExtras));
    }

    @Test
    void zurueckgegebeneListenSindUnveraenderlich() {
        Burger b = cheeseBacon();
        assertThrows(UnsupportedOperationException.class, () -> b.gemuese().add(Gemuese.TOMATE));
        assertThrows(UnsupportedOperationException.class, () -> b.extras().clear());
    }

    @Test
    void aenderungDerUrsprungslisteAendertBurgerNicht() {
        List<Gemuese> liste = new ArrayList<>(List.of(Gemuese.SALAT));
        Burger b = Burger.neu("Test", Brot.WEIZEN, Patty.RIND, Kaese.KEIN, Sauce.KEINE, liste, List.of());
        liste.add(Gemuese.TOMATE);
        assertEquals(List.of(Gemuese.SALAT), b.gemuese());
    }

    @Test
    void abgeleitetLaesstOriginalUnveraendert() {
        Burger a = cheeseBacon();
        Burger b = a.abgeleitet("Cheese Bacon Zwiebel", a.brot(), a.patty(), a.kaese(), a.sauce(),
                List.of(Gemuese.SALAT, Gemuese.ZWIEBEL), a.extras());

        assertEquals(List.of(Gemuese.SALAT), a.gemuese());
        assertEquals("Cheese Bacon", a.name());
        assertEquals(List.of(Gemuese.SALAT, Gemuese.ZWIEBEL), b.gemuese());
        assertNotEquals(a.id(), b.id());
        assertEquals(a.id(), b.basisId());
    }
}
