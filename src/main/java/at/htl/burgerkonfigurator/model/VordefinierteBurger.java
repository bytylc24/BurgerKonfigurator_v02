package at.htl.burgerkonfigurator.model;

import java.util.List;

/**
 * Fertige Burger, mit denen die Anwendung beim ersten Start gefuellt wird.
 */
public final class VordefinierteBurger {

    private VordefinierteBurger() {
    }

    /**
     * Erstellt den Cheeseburger.
     *
     * @return neuer Burger
     */
    public static Burger cheeseburger() {
        return new BurgerBuilder()
                .name("Cheeseburger")
                .brot(Brot.WEIZEN)
                .patty(Patty.RIND)
                .kaese(Kaese.CHEDDAR)
                .sauce(Sauce.KETCHUP)
                .gemuese(List.of(Gemuese.SALAT, Gemuese.TOMATE))
                .build();
    }

    /**
     * Erstellt den Bacon Burger.
     *
     * @return neuer Burger
     */
    public static Burger baconBurger() {
        return new BurgerBuilder()
                .name("Bacon Burger")
                .brot(Brot.BRIOCHE)
                .patty(Patty.RIND)
                .kaese(Kaese.CHEDDAR)
                .sauce(Sauce.BBQ)
                .gemuese(List.of(Gemuese.ZWIEBEL))
                .extras(List.of(Extra.BACON, Extra.ROESTZWIEBELN))
                .build();
    }

    /**
     * Erstellt den Veggie Burger.
     *
     * @return neuer Burger
     */
    public static Burger veggieBurger() {
        return new BurgerBuilder()
                .name("Veggie Burger")
                .brot(Brot.VOLLKORN)
                .patty(Patty.VEGGIE)
                .kaese(Kaese.GOUDA)
                .sauce(Sauce.BURGERSAUCE)
                .gemuese(List.of(Gemuese.SALAT, Gemuese.TOMATE, Gemuese.GURKE))
                .extras(List.of(Extra.AVOCADO))
                .build();
    }

    /**
     * Erstellt den Chicken Burger.
     *
     * @return neuer Burger
     */
    public static Burger chickenBurger() {
        return new BurgerBuilder()
                .name("Chicken Burger")
                .brot(Brot.WEIZEN)
                .patty(Patty.HUHN)
                .kaese(Kaese.EMMENTALER)
                .sauce(Sauce.MAYONNAISE)
                .gemuese(List.of(Gemuese.SALAT, Gemuese.GURKE))
                .build();
    }

    /**
     * Liefert alle vordefinierten Burger.
     *
     * @return unveraenderliche Liste mit 4 neuen Burgern
     */
    public static List<Burger> alle() {
        return List.of(cheeseburger(), baconBurger(), veggieBurger(), chickenBurger());
    }
}
