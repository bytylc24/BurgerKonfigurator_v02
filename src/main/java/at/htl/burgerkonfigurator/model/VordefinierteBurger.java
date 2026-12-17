package at.htl.burgerkonfigurator.model;

import java.util.List;

/**
 * Fertige Burger, mit denen die Anwendung beim ersten Start gefuellt wird.
 */
public final class VordefinierteBurger {

    private VordefinierteBurger() {
    }

    /**
     * Liefert die vier vordefinierten Burger (jedes Mal neue Objekte mit neuen ids).
     *
     * @return unveraenderliche Liste mit 4 Burgern
     */
    public static List<Burger> alle() {
        return List.of(
                Burger.neu("Cheeseburger", Brot.WEIZEN, Patty.RIND, Kaese.CHEDDAR, Sauce.KETCHUP,
                        List.of(Gemuese.SALAT, Gemuese.TOMATE), List.of()),
                Burger.neu("Bacon Burger", Brot.BRIOCHE, Patty.RIND, Kaese.CHEDDAR, Sauce.BBQ,
                        List.of(Gemuese.ZWIEBEL), List.of(Extra.BACON, Extra.ROESTZWIEBELN)),
                Burger.neu("Veggie Burger", Brot.VOLLKORN, Patty.VEGGIE, Kaese.GOUDA, Sauce.BURGERSAUCE,
                        List.of(Gemuese.SALAT, Gemuese.TOMATE, Gemuese.GURKE), List.of(Extra.AVOCADO)),
                Burger.neu("Chicken Burger", Brot.WEIZEN, Patty.HUHN, Kaese.EMMENTALER, Sauce.MAYONNAISE,
                        List.of(Gemuese.SALAT, Gemuese.GURKE), List.of()));
    }
}
