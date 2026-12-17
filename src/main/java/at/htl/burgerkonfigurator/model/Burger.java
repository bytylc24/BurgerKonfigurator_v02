package at.htl.burgerkonfigurator.model;

import at.htl.burgerkonfigurator.exception.BurgerException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Ein fertiger Burger. Unveraenderlich (Immutable Pattern): Nach dem Erstellen
 * kann man ihn nie mehr aendern. Jede "Aenderung" liefert einen NEUEN Burger.
 *
 * @param id         eindeutige Nummer des Burgers
 * @param basisId    id des Burgers, von dem dieser abgeleitet wurde (null bei Originalen)
 * @param name       Name des Burgers (1 bis 40 Zeichen)
 * @param brot       Brot
 * @param patty      Patty
 * @param kaese      Kaese (auch {@link Kaese#KEIN} ist eine Auswahl)
 * @param sauce      Sauce (auch {@link Sauce#KEINE} ist eine Auswahl)
 * @param gemuese    hoechstens 5 Gemuese, keine doppelten
 * @param extras     hoechstens 5 Extras, keine doppelten
 * @param erstelltAm Zeitpunkt der Erstellung
 */
public record Burger(UUID id, UUID basisId, String name, Brot brot, Patty patty, Kaese kaese,
                     Sauce sauce, List<Gemuese> gemuese, List<Extra> extras, LocalDateTime erstelltAm) {

    /** Maximale Laenge des Namens. */
    public static final int MAX_NAME_LAENGE = 40;
    /** Maximale Anzahl an Gemuese und an Extras. */
    public static final int MAX_ANZAHL = 5;

    /**
     * Kompakter Konstruktor: prueft die Daten und kopiert die Listen.
     * Ein ungueltiger Burger kann dadurch nie entstehen.
     */
    public Burger {
        if (name == null || name.isBlank()) {
            throw new BurgerException("Bitte einen Namen eingeben.");
        }
        name = name.strip();
        if (name.length() > MAX_NAME_LAENGE) {
            throw new BurgerException("Der Name darf höchstens " + MAX_NAME_LAENGE + " Zeichen haben.");
        }
        if (brot == null || patty == null || kaese == null || sauce == null) {
            throw new BurgerException("Bitte Brot, Patty, Käse und Sauce auswählen.");
        }
        // Kopie: wer die alte Liste spaeter aendert, aendert den Burger nicht mit
        gemuese = List.copyOf(gemuese);
        extras = List.copyOf(extras);
        pruefeListe(gemuese, "Gemüse");
        pruefeListe(extras, "Extras");
    }

    /** Prueft, dass die Liste nicht zu lang ist und nichts doppelt enthaelt. */
    private static void pruefeListe(List<?> liste, String art) {
        if (liste.size() > MAX_ANZAHL) {
            throw new BurgerException("Höchstens " + MAX_ANZAHL + " " + art + " erlaubt.");
        }
        if (liste.stream().distinct().count() != liste.size()) {
            throw new BurgerException(art + " darf nicht doppelt vorkommen.");
        }
    }

    /**
     * Erstellt einen ganz neuen Burger (neue id, kein Original).
     *
     * @param name    Name
     * @param brot    Brot
     * @param patty   Patty
     * @param kaese   Kaese
     * @param sauce   Sauce
     * @param gemuese Gemuese
     * @param extras  Extras
     * @return der neue Burger
     * @throws BurgerException wenn die Eingaben ungueltig sind
     */
    public static Burger neu(String name, Brot brot, Patty patty, Kaese kaese, Sauce sauce,
                             List<Gemuese> gemuese, List<Extra> extras) {
        return new Burger(UUID.randomUUID(), null, name, brot, patty, kaese, sauce,
                gemuese, extras, LocalDateTime.now());
    }

    /**
     * Erstellt einen NEUEN Burger, der von diesem abgeleitet ist. Dieser Burger bleibt gleich.
     * Der neue hat eine neue id und als basisId die id von diesem Burger.
     *
     * @param name    neuer Name
     * @param brot    neues Brot
     * @param patty   neues Patty
     * @param kaese   neuer Kaese
     * @param sauce   neue Sauce
     * @param gemuese neues Gemuese
     * @param extras  neue Extras
     * @return der neue, abgeleitete Burger
     * @throws BurgerException wenn die Eingaben ungueltig sind
     */
    public Burger abgeleitet(String name, Brot brot, Patty patty, Kaese kaese, Sauce sauce,
                             List<Gemuese> gemuese, List<Extra> extras) {
        return new Burger(UUID.randomUUID(), id, name, brot, patty, kaese, sauce,
                gemuese, extras, LocalDateTime.now());
    }

    /**
     * Liefert alle Zutaten des Burgers in einer Liste.
     *
     * @return unveraenderliche Liste aller Zutaten
     */
    public List<Zutat> zutaten() {
        List<Zutat> alle = new ArrayList<>(List.of(brot, patty, kaese, sauce));
        alle.addAll(gemuese);
        alle.addAll(extras);
        return List.copyOf(alle);
    }

    /**
     * Berechnet den Preis aller Zutaten.
     *
     * @return Gesamtpreis in Euro
     */
    public BigDecimal preis() {
        return zutaten().stream()
                .map(Zutat::preis)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Berechnet die Kalorien aller Zutaten.
     *
     * @return Gesamtkalorien in kcal
     */
    public int kalorien() {
        return zutaten().stream()
                .mapToInt(Zutat::kalorien)
                .sum();
    }
}
