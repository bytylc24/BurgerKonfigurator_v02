package at.htl.burgerkonfigurator.model;

import at.htl.burgerkonfigurator.exception.BurgerException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueft Bestellung, Daten und VordefinierteBurger.
 */
class BestellungDatenTest {

    @Test
    void gesamtpreisIstSummeAllerBurger() {
        List<Burger> alle = VordefinierteBurger.alle();
        Bestellung bestellung = Bestellung.neu(List.of(alle.get(0), alle.get(2)));
        assertEquals(alle.get(0).preis().add(alle.get(2).preis()), bestellung.gesamtpreis());
    }

    @Test
    void leereBestellungIstUngueltig() {
        assertThrows(BurgerException.class, () -> Bestellung.neu(List.of()));
    }

    @Test
    void bestellungListeIstUnveraenderlich() {
        List<Burger> alle = VordefinierteBurger.alle();
        Bestellung bestellung = Bestellung.neu(List.of(alle.get(0)));
        List<Burger> liste = bestellung.burger();
        Burger anderer = alle.get(1);
        assertThrows(UnsupportedOperationException.class, () -> liste.add(anderer));
    }

    @Test
    void aenderungDerUrsprungslisteAendertBestellungNicht() {
        List<Burger> alle = VordefinierteBurger.alle();
        List<Burger> liste = new ArrayList<>(List.of(alle.get(0)));
        Bestellung bestellung = Bestellung.neu(liste);
        liste.add(alle.get(1));
        assertEquals(1, bestellung.burger().size());
    }

    @Test
    void datenSammlungenSindUnveraenderlich() {
        Daten daten = new Daten(VordefinierteBurger.alle(), Set.of(), List.of());
        Burger burger = VordefinierteBurger.alle().get(0);
        List<Burger> burgerListe = daten.burger();
        Set<UUID> favoriten = daten.favoriten();
        assertThrows(UnsupportedOperationException.class, () -> burgerListe.add(burger));
        assertThrows(UnsupportedOperationException.class, () -> favoriten.add(UUID.randomUUID()));
    }

    @Test
    void aenderungDerUrsprungssammlungAendertDatenNicht() {
        Set<UUID> favoriten = new HashSet<>();
        Daten daten = new Daten(List.of(), favoriten, List.of());
        favoriten.add(UUID.randomUUID());
        assertTrue(daten.favoriten().isEmpty());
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
