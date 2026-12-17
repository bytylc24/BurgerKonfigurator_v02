package at.htl.burgerkonfigurator.model;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Alle Daten der Anwendung, so wie sie gespeichert werden. Unveraenderlich:
 * Zum "Aendern" erstellt man ein neues Daten-Objekt.
 *
 * @param burger       alle gespeicherten Burger
 * @param favoriten    ids der Favoriten (Favorit steht nicht im Burger, sonst muesste man ihn aendern)
 * @param bestellungen alle bisherigen Bestellungen
 */
public record Daten(List<Burger> burger, Set<UUID> favoriten, List<Bestellung> bestellungen) {

    /**
     * Kompakter Konstruktor: kopiert alle Sammlungen.
     */
    public Daten {
        burger = List.copyOf(burger);
        favoriten = Set.copyOf(favoriten);
        bestellungen = List.copyOf(bestellungen);
    }
}
