package at.htl.burgerkonfigurator.model;

import at.htl.burgerkonfigurator.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueft Bestellung, Daten und VordefinierteBurger.
 */
class BestellungDatenTest {

    @Test
    void gesamtpreisIstSummeAllerBurger() {
        Burger a = VordefinierteBurger.cheeseburger();
        Burger b = VordefinierteBurger.veggieBurger();
        Bestellung bestellung = new Bestellung(null, null, List.of(a, b));
        assertEquals(a.preis().add(b.preis()), bestellung.gesamtpreis());
    }

    @Test
    void leereBestellungIstUngueltig() {
        assertThrows(ValidationException.class, () -> new Bestellung(null, null, List.of()));
        assertThrows(ValidationException.class, () -> new Bestellung(null, null, null));
    }

    @Test
    void bestellungHatStandardIdUndZeitpunkt() {
        Bestellung bestellung = new Bestellung(null, null, List.of(VordefinierteBurger.cheeseburger()));
        assertNotNull(bestellung.id());
        assertNotNull(bestellung.zeitpunkt());
    }

    @Test
    void bestellungListeIstUnveraenderlich() {
        Bestellung bestellung = new Bestellung(null, null, List.of(VordefinierteBurger.cheeseburger()));
        Burger extra = VordefinierteBurger.baconBurger();
        List<Burger> liste = bestellung.burger();
        assertThrows(UnsupportedOperationException.class, () -> liste.add(extra));
    }

    @Test
    void aenderungDerUrsprungslisteAendertBestellungNicht() {
        List<Burger> liste = new ArrayList<>(List.of(VordefinierteBurger.cheeseburger()));
        Bestellung bestellung = new Bestellung(null, null, liste);
        liste.add(VordefinierteBurger.baconBurger());
        assertEquals(1, bestellung.burger().size());
    }

    @Test
    void datenSammlungenSindUnveraenderlich() {
        Daten daten = new Daten(VordefinierteBurger.alle(), Set.of(), List.of());
        Burger burger = VordefinierteBurger.cheeseburger();
        Set<UUID> favoriten = daten.favoriten();
        List<Bestellung> bestellungen = daten.bestellungen();
        List<Burger> burgerListe = daten.burger();
        assertThrows(UnsupportedOperationException.class, () -> burgerListe.add(burger));
        assertThrows(UnsupportedOperationException.class, () -> favoriten.add(UUID.randomUUID()));
        assertThrows(UnsupportedOperationException.class, () -> bestellungen.clear());
    }

    @Test
    void aenderungDerUrsprungssammlungAendertDatenNicht() {
        Set<UUID> favoriten = new HashSet<>();
        Daten daten = new Daten(null, favoriten, null);
        favoriten.add(UUID.randomUUID());
        assertTrue(daten.favoriten().isEmpty());
    }

    @Test
    void nullWirdZuLeerenSammlungen() {
        Daten daten = new Daten(null, null, null);
        assertTrue(daten.burger().isEmpty());
        assertTrue(daten.favoriten().isEmpty());
        assertTrue(daten.bestellungen().isEmpty());
    }

    @Test
    void vordefinierteBurgerSindGueltigUndHabenVerschiedeneNamen() {
        List<Burger> alle = VordefinierteBurger.alle();
        assertEquals(4, alle.size());
        assertEquals(4, alle.stream().map(Burger::name).distinct().count());
        assertTrue(alle.stream().allMatch(b -> b.basisId() == null));
        assertTrue(alle.stream().allMatch(b -> b.preis().compareTo(BigDecimal.ZERO) > 0));
    }
}
