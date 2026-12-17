package at.htl.burgerkonfigurator.service;

import at.htl.burgerkonfigurator.model.Bestellung;
import at.htl.burgerkonfigurator.model.Burger;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.persistence.JsonBurgerRepository;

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

    private final JsonBurgerRepository repository;
    private Daten daten;

    /**
     * Erstellt den Service und laedt die gespeicherten Daten.
     *
     * @param repository Speicher fuer die Daten
     */
    public BurgerService(JsonBurgerRepository repository) {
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
     * Speichert einen neuen Burger (ganz neu oder mit {@code abgeleitet} erzeugt).
     *
     * @param burger der neue Burger
     */
    public void speichereBurger(Burger burger) {
        List<Burger> liste = new ArrayList<>(daten.burger());
        liste.add(burger);
        speichere(new Daten(liste, daten.favoriten(), daten.bestellungen()));
    }

    /**
     * Loescht einen Burger. Ein geloeschter Burger ist danach auch kein Favorit mehr.
     * Alte Bestellungen bleiben unveraendert.
     *
     * @param id id des Burgers
     */
    public void loesche(UUID id) {
        List<Burger> liste = daten.burger().stream()
                .filter(b -> !b.id().equals(id))
                .toList();
        Set<UUID> favoriten = new HashSet<>(daten.favoriten());
        favoriten.remove(id);
        speichere(new Daten(liste, favoriten, daten.bestellungen()));
    }

    /**
     * Schaltet Favorit an oder aus.
     *
     * @param id id des Burgers
     */
    public void toggleFavorit(UUID id) {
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
     */
    public Bestellung bestelle(List<Burger> burger) {
        Bestellung bestellung = Bestellung.neu(burger);
        List<Bestellung> liste = new ArrayList<>(daten.bestellungen());
        liste.add(bestellung);
        speichere(new Daten(daten.burger(), daten.favoriten(), liste));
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
}
