package at.htl.burgerkonfigurator.repository;

import at.htl.burgerkonfigurator.model.Daten;

public interface BurgerRepository {

    Daten laden();

    void speichern(Daten daten);
}
