package at.htl.burgerkonfigurator.model;

import at.htl.burgerkonfigurator.exception.BurgerException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Eine Bestellung. Unveraenderlich: Die Burger sind eine Kopie vom Zeitpunkt der Bestellung.
 *
 * @param id        eindeutige Nummer der Bestellung
 * @param zeitpunkt wann bestellt wurde
 * @param burger    die bestellten Burger (mindestens einer)
 */
public record Bestellung(UUID id, LocalDateTime zeitpunkt, List<Burger> burger) {

    /**
     * Kompakter Konstruktor: prueft, dass es Burger gibt, und kopiert die Liste.
     */
    public Bestellung {
        if (burger.isEmpty()) {
            throw new BurgerException("Eine Bestellung braucht mindestens einen Burger.");
        }
        burger = List.copyOf(burger);
    }

    /**
     * Erstellt eine neue Bestellung mit neuer id und aktueller Zeit.
     *
     * @param burger die bestellten Burger
     * @return die neue Bestellung
     * @throws BurgerException wenn die Liste leer ist
     */
    public static Bestellung neu(List<Burger> burger) {
        return new Bestellung(UUID.randomUUID(), LocalDateTime.now(), burger);
    }

    /**
     * Berechnet den Gesamtpreis aller Burger der Bestellung.
     *
     * @return Gesamtpreis in Euro
     */
    public BigDecimal gesamtpreis() {
        return burger.stream()
                .map(Burger::preis)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
