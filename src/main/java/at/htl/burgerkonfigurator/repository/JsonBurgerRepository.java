package at.htl.burgerkonfigurator.repository;

import at.htl.burgerkonfigurator.exception.PersistenceException;
import at.htl.burgerkonfigurator.model.Daten;
import at.htl.burgerkonfigurator.model.VordefinierteBurger;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.Set;
import java.util.List;

/**
 * Speichert die Anwendungsdaten als JSON-Datei.
 */
public class JsonBurgerRepository implements BurgerRepository {

    private final Path datei;
    private final ObjectMapper objectMapper;
    private PersistenceException ladeFehler;

    /**
     * Verwendet die Datei {@code ~/.burger-konfigurator/daten.json}.
     */
    public JsonBurgerRepository() {
        this(Path.of(System.getProperty("user.home"), ".burger-konfigurator", "daten.json"));
    }

    /**
     * Erstellt ein Repository fuer die angegebene Datei. Dieser Konstruktor ist
     * auch fuer Tests mit einem temporaeren Ordner gedacht.
     *
     * @param datei Pfad zur JSON-Datei
     */
    public JsonBurgerRepository(Path datei) {
        this.datei = datei.toAbsolutePath().normalize();
        if (this.datei.getFileName() == null) {
            throw new IllegalArgumentException("Der Pfad muss auf eine Datei zeigen.");
        }
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    /**
     * Laedt die Daten. Fehlt die Datei oder ist sie beschaedigt, werden die
     * vordefinierten Burger geliefert.
     *
     * @return geladene Daten oder die Startdaten
     */
    @Override
    public Daten laden() {
        ladeFehler = null;
        try {
            String json = Files.readString(datei);
            Daten daten = objectMapper.readValue(json, Daten.class);
            if (daten == null) {
                return behandleBeschaedigteDatei(new IllegalStateException("Die JSON-Datei ist leer."));
            }
            return daten;
        } catch (NoSuchFileException e) {
            return startDaten();
        } catch (JsonProcessingException e) {
            return behandleBeschaedigteDatei(e);
        } catch (IOException e) {
            throw new PersistenceException("Die Burger-Daten konnten nicht gelesen werden.", e);
        }
    }

    /**
     * Speichert die Daten zuerst in einer temporaeren Datei und ersetzt danach
     * die JSON-Datei.
     *
     * @param daten zu speichernde Anwendungsdaten
     */
    @Override
    public void speichern(Daten daten) {
        Path temporaereDatei = null;
        try {
            Files.createDirectories(datei.getParent());
            temporaereDatei = Files.createTempFile(datei.getParent(), "daten-", ".tmp");
            objectMapper.writeValue(temporaereDatei.toFile(), daten);
            Files.move(temporaereDatei, datei, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenceException("Die Burger-Daten konnten nicht gespeichert werden.", e);
        } finally {
            if (temporaereDatei != null) {
                try {
                    Files.deleteIfExists(temporaereDatei);
                } catch (IOException ignored) {
                    // Eine nicht entfernte temporaere Datei stoert die gespeicherten Daten nicht.
                }
            }
        }
    }

    /**
     * Liefert einen Fehler, wenn beim letzten Laden eine beschaedigte Datei
     * gefunden wurde. Die GUI kann damit beim Start eine Meldung anzeigen.
     *
     * @return Fehler beim letzten Laden oder ein leeres Optional
     */
    public Optional<PersistenceException> fehlerBeimLaden() {
        return Optional.ofNullable(ladeFehler);
    }

    private Daten behandleBeschaedigteDatei(Exception ursache) {
        Path sicherung = datei.resolveSibling(datei.getFileName() + ".defekt");
        try {
            Files.move(datei, sicherung, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenceException("Die beschaedigte Datei konnte nicht gesichert werden.", e);
        }
        ladeFehler = new PersistenceException(
                "Die gespeicherten Daten waren beschaedigt. Die Datei wurde als "
                        + sicherung.getFileName() + " gesichert; die vordefinierten Burger wurden geladen.",
                ursache);
        return startDaten();
    }

    private Daten startDaten() {
        return new Daten(VordefinierteBurger.alle(), Set.of(), List.of());
    }
}
