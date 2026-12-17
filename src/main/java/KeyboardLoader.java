package src.main.java;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.io.*;
import java.util.Arrays;

/**
 * Classe représentant une disposition de clavier complète.
 * Gère le chargement et l'accès aux différentes couches du clavier (normal, shift, altgr, etc.)
 * ainsi que l'attribution des mains et des doigts.
 */
public class KeyboardLoader {
    /** Tableau des touches en mode normal */
    private String[][] defaultKeys;
    /** Tableau des touches avec Shift */
    private String[][] shiftKeys;
    /** Tableau des touches avec AltGr */
    private String[][] altgrKeys;
    /** Tableau des touches mortes */
    private String[][] deadKeys;
    /** Tableau des touches mortes avec Shift */
    private String[][] deadKeysShift;
    /** Tableau d'attribution des mains */
    private Hand[][] hands;
    /** Tableau d'attribution des doigts */
    private Finger[][] fingers;
    /** Nombre de lignes du clavier */
    private static final int ROWS = 5;
    /** Nombre de colonnes du clavier */
    private static final int COLS = 14;

    /**
     * Constructeur privé utilisé par le Builder.
     * @param builder Le builder contenant la configuration du clavier
     */
    private KeyboardLoader(Builder builder) {
        this.defaultKeys = builder.defaultKeys;
        this.shiftKeys = builder.shiftKeys;
        this.altgrKeys = builder.altgrKeys;
        this.deadKeys = builder.deadKeys;
        this.deadKeysShift = builder.deadKeysShift;
        this.hands = builder.hands;
        this.fingers = builder.fingers;
    }

    /**
     * Builder pour la création d'instances de KeyboardLoader.
     */
    public static class Builder {
        private String[][] defaultKeys;
        private String[][] shiftKeys;
        private String[][] altgrKeys;
        private String[][] deadKeys;
        private String[][] deadKeysShift;
        private Hand[][] hands;
        private Finger[][] fingers;

        /**
         * Constructeur du Builder.
         * Initialise tous les tableaux avec les dimensions appropriées.
         */
        public Builder() {
            defaultKeys = new String[ROWS][COLS];
            shiftKeys = new String[ROWS][COLS];
            altgrKeys = new String[ROWS][COLS];
            deadKeys = new String[ROWS][COLS];
            deadKeysShift = new String[ROWS][COLS];
            hands = new Hand[ROWS][COLS];
            fingers = new Finger[ROWS][COLS];
            initArrays();
        }

        /**
         * Initialise les tableaux avec des valeurs par défaut.
         */
        private void initArrays() {
            for (String[][] array : Arrays.asList(defaultKeys, shiftKeys, altgrKeys, deadKeys, deadKeysShift)) {
                for (int i = 0; i < ROWS; i++) {
                    Arrays.fill(array[i], "");
                }
            }
            for (Hand[] array : hands) {
                Arrays.fill(array, null);
            }
            for (Finger[] array : fingers) {
                Arrays.fill(array, null);
            }
        }

        /**
         * Charge la configuration du clavier depuis un fichier JSON.
         * @param jsonFilePath Chemin du fichier JSON
         * @return Le builder pour chaînage
         * @throws FileNotFoundException Si le fichier n'est pas trouvé
         * @throws IOException En cas d'erreur de lecture
         */
        public Builder loadFromJson(String jsonFilePath) {
            try (Reader reader = new FileReader(jsonFilePath)) {
                Gson gson = new Gson();
                JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
                JsonArray keys = jsonObject.getAsJsonArray("keys");
                JsonArray deadkeys = jsonObject.getAsJsonArray("deadkeys");

                processKeys(keys);
                processDeadKeys(deadkeys);
            }
            catch (FileNotFoundException e) {
                System.err.println("File not found: " + jsonFilePath);
            } catch (IOException e) {
                System.err.println("Error reading file: " + jsonFilePath);
            }
            return this;
        }

        /**
         * Charge la configuration du clavier depuis une chaîne JSON.
         * @param jsonString La chaîne JSON contenant la configuration
         * @return Le builder pour chaînage
         * @throws JsonSyntaxException Si la syntaxe JSON est invalide
         */
        public Builder loadFromString(String jsonString) {
            try {
                Gson gson = new Gson();
                JsonObject jsonObject = gson.fromJson(jsonString, JsonObject.class);
                JsonArray keys = jsonObject.getAsJsonArray("keys");
                JsonArray deadkeys = jsonObject.has("deadkeys") ? 
                    jsonObject.getAsJsonArray("deadkeys") : new JsonArray();

                processKeys(keys);
                processDeadKeys(deadkeys);
            } catch (JsonSyntaxException e) {
                System.err.println("Error parsing JSON string");
                e.printStackTrace();
            }
            return this;
        }

        /**
         * Traite le tableau des touches normales.
         * @param keys Tableau JSON des touches
         * @throws IllegalArgumentException Si les indices sont invalides
         */
        private void processKeys(JsonArray keys) {
            for (JsonElement element : keys) {
                JsonObject key = element.getAsJsonObject();
                int row = key.get("row").getAsInt();
                int col = key.get("col").getAsInt();
                validateIndices(row, col);

                JsonObject mappings = key.getAsJsonObject("mappings");
                if (mappings.has("default")) defaultKeys[row][col] = mappings.get("default").getAsString();
                if (mappings.has("shift")) shiftKeys[row][col] = mappings.get("shift").getAsString();
                if (mappings.has("altgr")) altgrKeys[row][col] = mappings.get("altgr").getAsString();
                if (key.has("hand")) hands[row][col] = Hand.valueOf(key.get("hand").getAsString().toUpperCase());
                if (key.has("finger")) fingers[row][col] = Finger.valueOf(key.get("finger").getAsString().toUpperCase());
            }
        }

        /**
         * Traite le tableau des touches mortes.
         * @param deadkeys Tableau JSON des touches mortes
         * @throws IllegalArgumentException Si les indices sont invalides
         */
        private void processDeadKeys(JsonArray deadkeys) {
            if (deadkeys == null) return;
            for (JsonElement keyel : deadkeys) {
                JsonObject key = keyel.getAsJsonObject();
                int row = key.get("row").getAsInt();
                int col = key.get("col").getAsInt();
                validateIndices(row, col);

                JsonObject mappings = key.getAsJsonObject("mappings");
                if (mappings.has("default")) deadKeys[row][col] = mappings.get("default").getAsString();
                if (mappings.has("shift")) deadKeysShift[row][col] = mappings.get("shift").getAsString();
            }
        }

        /**
         * Valide les indices de ligne et colonne.
         * @param row Indice de ligne
         * @param col Indice de colonne
         * @throws IllegalArgumentException Si les indices sont hors limites
         */
        private void validateIndices(int row, int col) {
            if (row >= ROWS || col >= COLS) {
                throw new IllegalArgumentException("Invalid row or column index");
            }
        }

        /**
         * Construit une instance de KeyboardLoader.
         * @return Une nouvelle instance de KeyboardLoader
         */
        public KeyboardLoader build() {
            return new KeyboardLoader(this);
        }
    }

    /**
     * Obtient le caractère en mode normal à la position spécifiée.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @return Le caractère à cette position
     */
    public String getDefault(int row, int col) {
        return defaultKeys[row][col];
    }

    /**
     * Obtient le caractère en mode Shift à la position spécifiée.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @return Le caractère Shift à cette position
     */
    public String getShift(int row, int col) {
        return shiftKeys[row][col];
    }

    /**
     * Obtient le caractère en mode AltGr à la position spécifiée.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @return Le caractère AltGr à cette position
     */
    public String getAltGr(int row, int col) {
        return altgrKeys[row][col];
    }

    /**
     * Obtient le caractère de touche morte à la position spécifiée.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @return Le caractère de touche morte à cette position
     */
    public String getDeadKey(int row, int col) {
        return deadKeys[row][col];
    }

    /**
     * Obtient le caractère de touche morte en mode Shift à la position spécifiée.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @return Le caractère de touche morte Shift à cette position
     */
    public String getDeadKeyShift(int row, int col) {
        return deadKeysShift[row][col];
    }

    /**
     * Obtient la main associée à la position spécifiée.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @return La main (LEFT ou RIGHT) associée à cette position
     */
    public Hand getHand(int row, int col) {
        return hands[row][col];
    }

    /**
     * Obtient le doigt associé à la position spécifiée.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @return Le doigt associé à cette position
     */
    public Finger getFinger(int row, int col) {
        return fingers[row][col];
    }
}