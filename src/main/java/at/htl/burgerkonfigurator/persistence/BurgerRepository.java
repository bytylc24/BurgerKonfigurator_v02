package at.htl.burgerkonfigurator.persistence;

import at.htl.burgerkonfigurator.model.Daten;

/**
 * Speichert und laedt alle Daten der Anwendung.
 * Der {@code BurgerService} kennt nur dieses Interface, nicht die Speicherart.
 */
public interface BurgerRepository {

    /**
     * Laedt alle gespeicherten Daten.
     *
     * @return die Daten (beim ersten Start die vordefinierten Burger)
     */
    Daten laden();

    /**
     * Speichert alle Daten.
     *
     * @param daten die Daten, die gespeichert werden
     * @throws at.htl.burgerkonfigurator.exception.PersistenceException wenn das Speichern scheitert
     */
    void speichern(Daten daten);
}
