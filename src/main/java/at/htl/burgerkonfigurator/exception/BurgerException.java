package at.htl.burgerkonfigurator.exception;

/**
 * Der einzige eigene Fehler der Anwendung. Die Meldung ist auf Deutsch und
 * wird dem Benutzer direkt angezeigt (zum Beispiel "Bitte einen Namen eingeben.").
 * Ist eine RuntimeException, darum muss man sie nicht mit "throws" angeben.
 */
public class BurgerException extends RuntimeException {

    /**
     * Erstellt einen Fehler mit einer Meldung.
     *
     * @param message Fehlermeldung auf Deutsch
     */
    public BurgerException(String message) {
        super(message);
    }

    /**
     * Erstellt einen Fehler mit Meldung und urspruenglicher Ursache (zum Beispiel einer IOException).
     *
     * @param message Fehlermeldung auf Deutsch
     * @param cause   der urspruengliche Fehler
     */
    public BurgerException(String message, Throwable cause) {
        super(message, cause);
    }
}
