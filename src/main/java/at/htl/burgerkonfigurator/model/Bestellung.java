package at.htl.burgerkonfigurator.model;

import at.htl.burgerkonfigurator.exception.ValidationException;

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
     * Kompakter Konstruktor: setzt Standardwerte, prueft die Burger und kopiert die Liste.
     */
    public Bestellung {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (zeitpunkt == null) {
            zeitpunkt = LocalDateTime.now();
        }
        if (burger == null || burger.isEmpty()) {
            throw new ValidationException("Eine Bestellung braucht mindestens einen Burger.");
        }
        burger = List.copyOf(burger);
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
