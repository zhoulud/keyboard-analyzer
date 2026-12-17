package src.main.java;

import com.google.gson.*;
import java.util.*;

/**
 * Classe responsable de l'optimisation de la disposition d'un clavier.
 * Utilise une approche aléatoire pour générer et évaluer différentes dispositions
 * jusqu'à atteindre un score cible ou un nombre maximum d'itérations.
 */
public class KeyboardOptimizer {
    /** Nombre de lignes du clavier */
    private static final int ROWS = 5;
    /** Nombre de colonnes du clavier */
    private static final int COLS = 14;
    
    /** Analyseur utilisé pour évaluer les dispositions */
    private final Analyzer analyzer;
    /** Clavier de référence servant de base à l'optimisation */
    private final KeyboardLoader referenceKeyboard;
    /** Nombre maximum d'itérations pour l'optimisation */
    private final int maxIterations;
    /** Score cible à atteindre */
    private final double targetScore;
    /** Ensemble des caractères disponibles pour la disposition */
    private final Set<String> allCharacters;

    /**
     * Constructeur privé utilisé par le Builder.
     * @param builder Le builder contenant les paramètres de configuration
     */
    public KeyboardOptimizer(Builder builder) {
        this.analyzer = builder.analyzer;
        this.referenceKeyboard = builder.referenceKeyboard;
        this.maxIterations = builder.maxIterations;
        this.targetScore = builder.targetScore;
        this.allCharacters = extractAllCharacters(builder.referenceKeyboard);
    }

    /**
     * Builder pour la création d'instances de KeyboardOptimizer.
     */
    public static class Builder {
        private Analyzer analyzer;
        private KeyboardLoader referenceKeyboard;
        private int maxIterations = 1000;
        private double targetScore = Double.MAX_VALUE;

        /**
         * Configure l'analyseur à utiliser.
         * @param analyzer L'analyseur contenant les données du corpus
         * @return Le builder pour chaînage
         */
        public Builder setAnalyzer(Analyzer analyzer) {
            this.analyzer = analyzer;
            return this;
        }

        /**
         * Configure le clavier de référence.
         * @param keyboard Le clavier de référence
         * @return Le builder pour chaînage
         */
        public Builder setReferenceKeyboard(KeyboardLoader keyboard) {
            this.referenceKeyboard = keyboard;
            return this;
        }

        /**
         * Configure le nombre maximum d'itérations.
         * @param iterations Le nombre maximum d'itérations
         * @return Le builder pour chaînage
         */
        public Builder setMaxIterations(int iterations) {
            this.maxIterations = iterations;
            return this;
        }

        /**
         * Configure le score cible à atteindre.
         * @param score Le score cible
         * @return Le builder pour chaînage
         */
        public Builder setTargetScore(double score) {
            this.targetScore = score;
            return this;
        }

        /**
         * Construit une instance de KeyboardOptimizer.
         * @return Une nouvelle instance configurée
         */
        public KeyboardOptimizer build() {
            return new KeyboardOptimizer(this);
        }
    }

    /**
     * Extrait l'ensemble des caractères disponibles du clavier de référence.
     * @param keyboard Le clavier de référence
     * @return L'ensemble des caractères disponibles
     */
    private Set<String> extractAllCharacters(KeyboardLoader keyboard) {
        Set<String> chars = new HashSet<>();
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                String defaultChar = keyboard.getDefault(i, j);
                if (!defaultChar.isEmpty()) {
                    chars.add(defaultChar);
                }
            }
        }
        return chars;
    }

    /**
     * Lance le processus d'optimisation.
     * Génère et évalue des dispositions aléatoires jusqu'à atteindre
     * le score cible ou le nombre maximum d'itérations.
     *
     * @return La meilleure disposition trouvée
     */
    public KeyboardLoader optimize() {
        KeyboardLoader currentKeyboard = referenceKeyboard;
        KeyboardLoader bestKeyboard = cloneKeyboard(currentKeyboard);
        double currentScore = evaluateKeyboard(currentKeyboard);
        double bestScore = currentScore;
        
        System.out.println("Score initial: " + bestScore);

        for (int i = 0; i < maxIterations; i++) {
            KeyboardLoader newKeyboard = generateRandomKeyboard();
            double newScore = evaluateKeyboard(newKeyboard);

            if (newScore > bestScore) {
                bestScore = newScore;
                bestKeyboard = cloneKeyboard(newKeyboard);
                System.out.printf("Itération %d: Nouveau meilleur score: %.2f%n", i, bestScore);

                if (bestScore >= targetScore) {
                    System.out.println("Score cible atteint!");
                    break;
                }
            }

            if (i % 100 == 0) {
                System.out.printf("Itération %d: Meilleur score trouvé: %.2f%n", i, bestScore);
            }
        }

        System.out.println("Meilleur score final: " + bestScore);
        return bestKeyboard;
    }

    /**
     * Clone une disposition de clavier.
     * @param keyboard Le clavier à cloner
     * @return Une nouvelle instance du clavier avec la même disposition
     */
    private KeyboardLoader cloneKeyboard(KeyboardLoader keyboard) {
        JsonObject keyboardJson = new JsonObject();
        JsonArray keysArray = new JsonArray();

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                String defaultChar = keyboard.getDefault(i, j);
                if (!defaultChar.isEmpty()) {
                    JsonObject keyObj = new JsonObject();
                    keyObj.addProperty("row", i);
                    keyObj.addProperty("col", j);

                    JsonObject mappings = new JsonObject();
                    mappings.addProperty("default", defaultChar);

                    Hand hand = keyboard.getHand(i, j);
                    Finger finger = keyboard.getFinger(i, j);
                    
                    if (hand != null) {
                        keyObj.addProperty("hand", hand.toString());
                    }
                    if (finger != null) {
                        keyObj.addProperty("finger", finger.toString());
                    }

                    keyObj.add("mappings", mappings);
                    keysArray.add(keyObj);
                }
            }
        }

        keyboardJson.add("keys", keysArray);
        return new KeyboardLoader.Builder()
            .loadFromString(keyboardJson.toString())
            .build();
    }

    /**
     * Génère une nouvelle disposition de clavier aléatoire.
     * Conserve la structure physique (mains et doigts) mais réarrange les caractères.
     * @return Une nouvelle disposition de clavier aléatoire
     */
    private KeyboardLoader generateRandomKeyboard() {
        JsonObject keyboardJson = new JsonObject();
        JsonArray keysArray = new JsonArray();
        Set<String> usedChars = new HashSet<>();
        List<String> availableChars = new ArrayList<>(allCharacters);
        Collections.shuffle(availableChars);

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                String originalChar = referenceKeyboard.getDefault(i, j);
                if (!originalChar.isEmpty()) {
                    String newChar = "";
                    for (String ch : availableChars) {
                        if (!usedChars.contains(ch)) {
                            newChar = ch;
                            usedChars.add(ch);
                            break;
                        }
                    }

                    if (!newChar.isEmpty()) {
                        JsonObject keyObj = new JsonObject();
                        keyObj.addProperty("row", i);
                        keyObj.addProperty("col", j);

                        JsonObject mappings = new JsonObject();
                        mappings.addProperty("default", newChar);

                        Hand hand = referenceKeyboard.getHand(i, j);
                        Finger finger = referenceKeyboard.getFinger(i, j);
                        if (hand != null) {
                            keyObj.addProperty("hand", hand.toString());
                        }
                        if (finger != null) {
                            keyObj.addProperty("finger", finger.toString());
                        }

                        keyObj.add("mappings", mappings);
                        keysArray.add(keyObj);
                    }
                }
            }
        }

        keyboardJson.add("keys", keysArray);
        return new KeyboardLoader.Builder()
            .loadFromString(keyboardJson.toString())
            .build();
    }

    /**
     * Évalue une disposition de clavier.
     * @param keyboard La disposition à évaluer
     * @return Le score de la disposition
     */
    private double evaluateKeyboard(KeyboardLoader keyboard) {
        Analyzer newAnalyzer = new Analyzer.Builder()
            .setKeyboardLoader(keyboard)
            .build();
        
        for (Map.Entry<String, Integer> entry : analyzer.getNGrams().entrySet()) {
            newAnalyzer.analyze(entry.getKey());
        }

        MovementEvaluator movementEvaluator = new MovementEvaluator.Builder()
            .setKeyboardLoader(keyboard)
            .build();

        for (Map.Entry<String, Integer> entry : newAnalyzer.getNGrams().entrySet()) {
            String ngram = entry.getKey();
            int frequency = entry.getValue();
            
            if (ngram.length() == 2) {
                evaluateBigram(movementEvaluator, ngram, frequency, keyboard);
            } else if (ngram.length() == 3) {
                evaluateTrigram(movementEvaluator, ngram, frequency, keyboard);
            }
        }
        
        return movementEvaluator.calculateTotalScore();
    }

    /**
     * Évalue un bigramme spécifique.
     * @param evaluator L'évaluateur de mouvements
     * @param bigram Le bigramme à évaluer
     * @param frequency La fréquence du bigramme
     * @param keyboard La disposition du clavier
     */
    private void evaluateBigram(MovementEvaluator evaluator, String bigram, int frequency, KeyboardLoader keyboard) {
        int[] pos1 = findCharacterPosition(bigram.charAt(0), keyboard);
        int[] pos2 = findCharacterPosition(bigram.charAt(1), keyboard);
        
        if (pos1 != null && pos2 != null) {
            evaluator.evaluateMovement(pos1[0], pos1[1], pos2[0], pos2[1], frequency);
        }
    }

    /**
     * Évalue un trigramme spécifique.
     * @param evaluator L'évaluateur de mouvements
     * @param trigram Le trigramme à évaluer
     * @param frequency La fréquence du trigramme
     * @param keyboard La disposition du clavier
     */
    private void evaluateTrigram(MovementEvaluator evaluator, String trigram, int frequency, KeyboardLoader keyboard) {
        int[] pos1 = findCharacterPosition(trigram.charAt(0), keyboard);
        int[] pos2 = findCharacterPosition(trigram.charAt(1), keyboard);
        int[] pos3 = findCharacterPosition(trigram.charAt(2), keyboard);
        
        if (pos1 != null && pos2 != null && pos3 != null) {
            evaluator.evaluateTrigramMovement(pos1[0], pos1[1], pos2[0], pos2[1], pos3[0], pos3[1], frequency);
        }
    }

    /**
     * Trouve la position d'un caractère sur le clavier.
     * @param c Le caractère à chercher
     * @param keyboard La disposition du clavier
     * @return Un tableau contenant [ligne, colonne], ou null si non trouvé
     */
    private int[] findCharacterPosition(char c, KeyboardLoader keyboard) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                String key = keyboard.getDefault(i, j);
                if (!key.isEmpty() && key.charAt(0) == c) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }
}