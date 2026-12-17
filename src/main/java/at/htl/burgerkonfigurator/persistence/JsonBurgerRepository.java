package at.htl.burgerkonfigurator.persistence;

import at.htl.burgerkonfigurator.exception.BurgerException;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.model.VordefinierteBurger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Speichert alle Daten als JSON-Datei. Jackson schreibt und liest die Records direkt.
 * Standarddatei: {@code <user.home>/.burger-konfigurator/daten.json}.
 */
public class JsonBurgerRepository {

    private final Path datei;
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    /**
     * Erstellt ein Repository mit der Standarddatei im Benutzerordner.
     */
    public JsonBurgerRepository() {
        this(Path.of(System.getProperty("user.home"), ".burger-konfigurator", "daten.json"));
    }

    /**
     * Erstellt ein Repository mit einer eigenen Datei (zum Beispiel fuer Tests).
     *
     * @param datei Pfad der JSON-Datei
     */
    public JsonBurgerRepository(Path datei) {
        this.datei = datei;
    }

    /**
     * Laedt die Daten. Fehlt die Datei oder ist sie kaputt,
     * kommen die vordefinierten Burger.
     *
     * @return die geladenen Daten
     */
    public Daten laden() {
        try {
            return mapper.readValue(datei.toFile(), Daten.class);
        } catch (IOException e) {
            return new Daten(VordefinierteBurger.alle(), Set.of(), List.of());
        }
    }

    /**
     * Speichert die Daten in die Datei.
     *
     * @param daten die Daten, die gespeichert werden
     * @throws BurgerException wenn das Speichern scheitert
     */
    public void speichern(Daten daten) {
        try {
            Files.createDirectories(datei.toAbsolutePath().getParent());
            mapper.writeValue(datei.toFile(), daten);
        } catch (IOException e) {
            throw new BurgerException("Die Daten konnten nicht gespeichert werden.", e);
        }
    }
}
