package at.htl.burgerkonfigurator.service;

import at.htl.burgerkonfigurator.exception.ValidationException;
import at.htl.burgerkonfigurator.model.Bestellung;
import at.htl.burgerkonfigurator.model.Burger;
import at.htl.burgerkonfigurator.model.BurgerBuilder;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.persistence.BurgerRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Die Geschaeftslogik. Die Controller sprechen nur mit dieser Klasse.
 * Die Daten sind ein unveraenderliches {@link Daten}-Objekt: bei jeder Aenderung
 * wird ein neues erstellt, gespeichert und danach als aktueller Stand uebernommen.
 */
public class BurgerService {

    private final BurgerRepository repository;
    private Daten daten;

    /**
     * Erstellt den Service und laedt die gespeicherten Daten.
     *
     * @param repository Speicher fuer die Daten
     */
    public BurgerService(BurgerRepository repository) {
        this.repository = repository;
        this.daten = repository.laden();
    }

    /**
     * Liefert alle Burger.
     *
     * @return unveraenderliche Liste aller Burger
     */
    public List<Burger> alleBurger() {
        return daten.burger();
    }

    /**
     * Erstellt einen neuen Burger und speichert ihn.
     *
     * @param builder die gewaehlten Zutaten
     * @return der neue Burger
     * @throws ValidationException wenn die Eingaben ungueltig sind
     */
    public Burger erstelle(BurgerBuilder builder) {
        Burger neu = builder.build();
        List<Burger> burger = new ArrayList<>(daten.burger());
        burger.add(neu);
        speichere(new Daten(burger, daten.favoriten(), daten.bestellungen()));
        return neu;
    }

    /**
     * Erstellt einen neuen Burger, der von einem bestehenden abgeleitet ist.
     * Der Original-Burger bleibt unveraendert.
     *
     * @param original  der Burger, von dem abgeleitet wird
     * @param geaendert die geaenderten Zutaten
     * @return der neue, abgeleitete Burger
     * @throws ValidationException wenn die Eingaben ungueltig sind
     */
    public Burger leiteAb(Burger original, BurgerBuilder geaendert) {
        return erstelle(geaendert.abgeleitetVon(original));
    }

    /**
     * Loescht einen Burger. Ein geloeschter Burger ist danach auch kein Favorit mehr.
     * Alte Bestellungen bleiben unveraendert.
     *
     * @param id id des Burgers
     * @throws ValidationException wenn es den Burger nicht gibt
     */
    public void loesche(UUID id) {
        pruefeVorhanden(id);
        List<Burger> burger = daten.burger().stream()
                .filter(b -> !b.id().equals(id))
                .toList();
        Set<UUID> favoriten = new HashSet<>(daten.favoriten());
        favoriten.remove(id);
        speichere(new Daten(burger, favoriten, daten.bestellungen()));
    }

    /**
     * Schaltet Favorit an oder aus.
     *
     * @param id id des Burgers
     * @throws ValidationException wenn es den Burger nicht gibt
     */
    public void toggleFavorit(UUID id) {
        pruefeVorhanden(id);
        Set<UUID> favoriten = new HashSet<>(daten.favoriten());
        if (!favoriten.remove(id)) {
            favoriten.add(id);
        }
        speichere(new Daten(daten.burger(), favoriten, daten.bestellungen()));
    }

    /**
     * Sagt, ob ein Burger ein Favorit ist.
     *
     * @param id id des Burgers
     * @return true, wenn Favorit
     */
    public boolean istFavorit(UUID id) {
        return daten.favoriten().contains(id);
    }

    /**
     * Bestellt die Burger und speichert die Bestellung.
     *
     * @param burger die bestellten Burger (mindestens einer)
     * @return die neue Bestellung
     * @throws ValidationException wenn die Liste leer ist
     */
    public Bestellung bestelle(List<Burger> burger) {
        Bestellung bestellung = new Bestellung(null, null, burger);
        List<Bestellung> bestellungen = new ArrayList<>(daten.bestellungen());
        bestellungen.add(bestellung);
        speichere(new Daten(daten.burger(), daten.favoriten(), bestellungen));
        return bestellung;
    }

    /**
     * Liefert alle Bestellungen, die neueste zuerst.
     *
     * @return Liste der Bestellungen
     */
    public List<Bestellung> bestellungen() {
        return daten.bestellungen().stream()
                .sorted(Comparator.comparing(Bestellung::zeitpunkt).reversed())
                .toList();
    }

    /** Speichert zuerst. Nur wenn das klappt, gilt der neue Stand. */
    private void speichere(Daten neu) {
        repository.speichern(neu);
        daten = neu;
    }

    /** Wirft eine Exception, wenn es keinen Burger mit dieser id gibt. */
    private void pruefeVorhanden(UUID id) {
        boolean vorhanden = daten.burger().stream().anyMatch(b -> b.id().equals(id));
        if (!vorhanden) {
            throw new ValidationException("Dieser Burger existiert nicht mehr.");
        }
    }
}
