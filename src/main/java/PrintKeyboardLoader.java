package src.main.java;

/**
 * Classe utilitaire pour afficher une disposition de clavier sous différentes formes.
 * Permet de visualiser les différentes couches (normale, shift, altgr, etc.)
 * ainsi que l'attribution des mains et des doigts.
 *
 */
public class PrintKeyboardLoader {

    /**
     * Affiche la disposition complète du clavier sous toutes ses formes.
     * Inclut les dispositions :
     * - normale (default)
     * - majuscule (shift)
     * - alternative (altgr)
     * - touches mortes (dead keys)
     * - touches mortes majuscules (dead keys shift)
     * - attribution des mains
     * - attribution des doigts
     *
     * @param keyboard Le clavier à afficher
     */
    public static void printLayout(KeyboardLoader keyboard) {
        System.out.println("Default Layout:");
        printArray(keyboard, "default");
        System.out.println("\nShift Layout:");
        printArray(keyboard, "shift");
        System.out.println("\nAltGr Layout:");
        printArray(keyboard, "altgr");
        System.out.println("\nDead Keys Layout:");
        printArray(keyboard, "dead");
        System.out.println("\nDead Keys Shift Layout:");
        printArray(keyboard, "deadShift");
        System.out.println("\nHands Layout:");
        printEnumArray(keyboard, "hand");
        System.out.println("\nFingers Layout:");
        printEnumArray(keyboard, "finger");
    }

    /**
     * Affiche une disposition spécifique du clavier.
     * Cette méthode gère l'affichage des dispositions basées sur des caractères
     * (normal, shift, altgr, touches mortes).
     *
     * @param keyboard Le clavier à afficher
     * @param type Le type de disposition à afficher ("default", "shift", "altgr", "dead", "deadShift")
     */
    private static void printArray(KeyboardLoader keyboard, String type) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 14; j++) {
                String value = "";
                switch (type) {
                    case "default":
                        value = keyboard.getDefault(i, j);
                        break;
                    case "shift":
                        value = keyboard.getShift(i, j);
                        break;
                    case "altgr":
                        value = keyboard.getAltGr(i, j);
                        break;
                    case "dead":
                        value = keyboard.getDeadKey(i, j);
                        break;
                    case "deadShift":
                        value = keyboard.getDeadKeyShift(i, j);
                        break;
                }
                System.out.print(String.format("%-6s", value));
            }
            System.out.println();
        }
    }

    /**
     * Affiche une disposition basée sur des énumérations.
     * Cette méthode gère l'affichage des attributions de mains et de doigts.
     *
     * @param keyboard Le clavier à afficher
     * @param type Le type d'énumération à afficher ("hand" ou "finger")
     */
    private static void printEnumArray(KeyboardLoader keyboard, String type) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 14; j++) {
                Enum<?> value = null;
                switch (type) {
                    case "hand":
                        value = keyboard.getHand(i, j);
                        break;
                    case "finger":
                        value = keyboard.getFinger(i, j);
                        break;
                }
                System.out.print(String.format("%-10s", value));
            }
            System.out.println();
        }
    }

    /**
     * Point d'entrée principal pour l'affichage d'une disposition de clavier.
     * Attend un fichier JSON en argument contenant la définition du clavier.
     *
     * @param args Les arguments de la ligne de commande. 
     *             args[0] doit contenir le chemin vers le fichier JSON de définition du clavier
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Wrong argument: mvn exec:java -Dexec.mainClass=\"test.printKeyboardLoader\" " +
                             "-Dexec.args=\"src/main/java/test/keyboard_layout.json\"\n");
            return;
        }
        KeyboardLoader keyboard = new KeyboardLoader.Builder()
                .loadFromJson(args[0])
                .build();
        printLayout(keyboard);
    }
}