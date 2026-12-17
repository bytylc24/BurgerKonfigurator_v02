# T3 – Exception

## Was wurde gemacht
Es gibt nur **eine** eigene Exception: `BurgerException`. Sie wird geworfen, wenn Eingaben ungültig sind oder das Speichern nicht klappt. Die Meldung ist auf Deutsch und wird dem Benutzer direkt angezeigt.

## Neue und geänderte Dateien
- `exception/BurgerException.java`: die einzige Exception, `extends RuntimeException`.

## Code erklärt
```java
public class BurgerException extends RuntimeException {
    public BurgerException(String message) { super(message); }
    public BurgerException(String message, Throwable cause) { super(message, cause); }
}
```
- `RuntimeException`: man muss sie nicht mit `throws` angeben.
- Der zweite Konstruktor packt eine andere Exception ein (zum Beispiel eine `IOException` beim Speichern). So geht die Ursache nicht verloren.

## So testest du es
Es gibt keinen eigenen Test. Die Exception wird in `BurgerTest`, `BestellungDatenTest` und `BurgerServiceTest` mit `assertThrows(BurgerException.class, ...)` geprüft.

## Mögliche Lehrerfragen
- **Warum nur eine Exception?** Die GUI zeigt in jedem Fall nur die Meldung an. Zwei Klassen würden nichts ändern.
- **Warum RuntimeException?** Sonst müsste jede Methode `throws` schreiben, auch der Konstruktor vom Record.
