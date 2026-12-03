package at.htl.burgerkonfigurator.persistence;

import at.htl.burgerkonfigurator.exception.PersistenceException;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.model.VordefinierteBurger;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Speichert alle Daten als JSON-Datei. Jackson schreibt und liest die Records direkt.
 * Standarddatei: {@code <user.home>/.burger-konfigurator/daten.json}.
 */
public class JsonBurgerRepository implements BurgerRepository {

    private final Path datei;
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);
    private String ladeFehler;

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
     * Laedt die Daten. Fehlt die Datei, kommen die vordefinierten Burger.
     * Ist die Datei kaputt, wird sie zu {@code daten.json.defekt} umbenannt
     * und es kommen ebenfalls die vordefinierten Burger.
     *
     * @return die geladenen Daten
     * @throws PersistenceException wenn die Datei nicht gelesen werden kann
     */
    @Override
    public Daten laden() {
        ladeFehler = null;
        if (!Files.exists(datei)) {
            return startdaten();
        }
        try {
            Daten geladen = mapper.readValue(datei.toFile(), Daten.class);
            if (geladen == null) {
                return sichereDefekteDatei();
            }
            return geladen;
        } catch (JsonProcessingException e) {
            // kein gueltiges JSON oder ungueltige Burger (zum Beispiel leerer Name)
            return sichereDefekteDatei();
        } catch (IOException e) {
            throw new PersistenceException("Die Datei konnte nicht gelesen werden: " + datei, e);
        }
    }

    /**
     * Speichert die Daten. Zuerst in eine temporaere Datei, dann wird sie umbenannt,
     * damit die Datei nie halb geschrieben ist.
     *
     * @param daten die Daten, die gespeichert werden
     * @throws PersistenceException wenn das Speichern scheitert
     */
    @Override
    public void speichern(Daten daten) {
        Path temp = datei.resolveSibling(datei.getFileName() + ".tmp");
        try {
            Files.createDirectories(datei.toAbsolutePath().getParent());
            mapper.writeValue(temp.toFile(), daten);
            Files.move(temp, datei, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenceException("Die Daten konnten nicht gespeichert werden: " + datei, e);
        }
    }

    /**
     * Liefert die Fehlermeldung vom letzten {@link #laden()}, falls die Datei kaputt war.
     *
     * @return die Meldung, oder leer wenn alles in Ordnung war
     */
    public Optional<String> fehlerBeimLaden() {
        return Optional.ofNullable(ladeFehler);
    }

    /** Die Daten beim ersten Start: nur die vordefinierten Burger. */
    private Daten startdaten() {
        return new Daten(VordefinierteBurger.alle(), Set.of(), List.of());
    }

    /** Benennt die kaputte Datei um und liefert die Startdaten. */
    private Daten sichereDefekteDatei() {
        Path sicherung = datei.resolveSibling(datei.getFileName() + ".defekt");
        try {
            Files.move(datei, sicherung, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenceException("Die beschädigte Datei konnte nicht gesichert werden: " + datei, e);
        }
        ladeFehler = "Die Datei war beschädigt und wurde als " + sicherung.getFileName()
                + " gesichert. Die Standard-Burger wurden geladen.";
        return startdaten();
    }
}
