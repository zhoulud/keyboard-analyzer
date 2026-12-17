package src.main.java;

import java.util.Map;

/**
 * Évaluateur ergonomique de disposition de clavier.
 * Analyse et évalue les différents mouvements nécessaires pour taper un texte
 * donné sur une disposition spécifique en tenant compte des modificateurs
 * (Shift, AltGr) et des touches mortes.
 */
public class KeyboardEvaluator {

    /**
     * Classe interne représentant une position sur le clavier.
     * Stocke les coordonnées et le type de la touche (normale, shift, etc.).
     */
    private static class Position {
        /** Index de la ligne sur le clavier */
        final int row;
        /** Index de la colonne sur le clavier */
        final int col;
        /** Type de la touche (normale, shift, etc.) */
        final KeyboardType type;

        /**
         * Crée une nouvelle position.
         * @param row Index de la ligne
         * @param col Index de la colonne
         * @param type Type de la touche
         */
        Position(int row, int col, KeyboardType type) {
            this.row = row;
            this.col = col;
            this.type = type;
        }

        /**
         * Obtient le type de la touche.
         * @return Le type de touche
         */
        public KeyboardType getType() {
            return type;
        }
    }

    /** La disposition de clavier à évaluer */
    private final KeyboardLoader keyboard;
    /** L'évaluateur de mouvements */
    private final MovementEvaluator movementEvaluator;
    /** L'analyseur de texte */
    private final Analyzer analyzer;
    /** Position de la touche Shift */
    private final Position shiftPosition;
    /** Position de la touche AltGr */
    private final Position altGrPosition;

    /**
     * Constructeur privé utilisé par le Builder.
     * @param builder Le builder contenant la configuration
     */
    private KeyboardEvaluator(Builder builder) {
        this.keyboard = builder.keyboard;
        this.movementEvaluator = new MovementEvaluator.Builder()
            .setKeyboardLoader(keyboard)
            .build();
        this.analyzer = builder.analyzer;
        this.shiftPosition = findStringPosition("Shift");
        this.altGrPosition = findStringPosition("AltGr");
    }

    /**
     * Builder pour la création d'instances de KeyboardEvaluator.
     */
    public static class Builder {
        private KeyboardLoader keyboard;
        private Analyzer analyzer;

        /**
         * Configure le clavier à évaluer.
         * @param keyboard Le clavier à évaluer
         * @return Le builder pour chaînage
         */
        public Builder setKeyboardLoader(KeyboardLoader keyboard) {
            this.keyboard = keyboard;
            return this;
        }

        /**
         * Configure l'analyseur de texte.
         * @param analyzer L'analyseur à utiliser
         * @return Le builder pour chaînage
         */
        public Builder setAnalyzer(Analyzer analyzer) {
            this.analyzer = analyzer;
            return this;
        }

        /**
         * Construit une nouvelle instance de KeyboardEvaluator.
         * @return Une nouvelle instance configurée
         */
        public KeyboardEvaluator build() {
            return new KeyboardEvaluator(this);
        }
    }

    /**
     * Lance l'évaluation complète de la disposition.
     * Analyse tous les n-grammes et affiche les résultats.
     */
    public void evaluate() {
        evaluateNGrams();
        displayResults();
    }

    /**
     * Évalue tous les n-grammes sur la disposition.
     * Traite les caractères simples, les bigrammes et les trigrammes.
     */
    private void evaluateNGrams() {
        movementEvaluator.resetScores();
        Map<String, Integer> nGrams = analyzer.getNGrams();

        for (Map.Entry<String, Integer> entry : nGrams.entrySet()) {
            String nGram = entry.getKey();
            int frequency = entry.getValue();
            evaluateNGram(nGram, frequency);
        }
    }

    /**
     * Évalue un n-gramme spécifique.
     * @param nGram Le n-gramme à évaluer
     * @param frequency La fréquence d'apparition
     */
    private void evaluateNGram(String nGram, int frequency) {
        switch (nGram.length()) {
            case 1: evaluateSingleChar(nGram.charAt(0), frequency); break;
            case 2: evaluateBigram(nGram, frequency); break;
            case 3: evaluateTrigram(nGram, frequency); break;
        }
    }

    /**
     * Évalue un caractère unique.
     * @param c Le caractère à évaluer
     * @param frequency Sa fréquence d'apparition
     */
    private void evaluateSingleChar(char c, int frequency) {
        Position pos = findCharacterPosition(c);
        if (pos != null) {
            if (pos.getType() == KeyboardType.SHIFT) {
                movementEvaluator.evaluateMovement(shiftPosition.row, shiftPosition.col, 
                    pos.row, pos.col, frequency);
            } else if (pos.getType() == KeyboardType.ALTGR) {
                movementEvaluator.evaluateMovement(altGrPosition.row, altGrPosition.col, 
                    pos.row, pos.col, frequency);
            } else {
                movementEvaluator.evaluateSingleCharacter(pos.row, pos.col, frequency);
            }
        }
    }

    /**
     * Évalue un bigramme.
     * @param bigram Le bigramme à évaluer
     * @param frequency Sa fréquence d'apparition
     */
    private void evaluateBigram(String bigram, int frequency) {
        Position pos1 = findCharacterPosition(bigram.charAt(0));
        Position pos2 = findCharacterPosition(bigram.charAt(1));
        if (pos1 != null && pos2 != null) {
            evaluateBigramPositions(pos1, pos2, frequency);
        }
    }

    /**
     * Évalue un trigramme.
     * @param trigram Le trigramme à évaluer
     * @param frequency Sa fréquence d'apparition
     */
    private void evaluateTrigram(String trigram, int frequency) {
        Position pos1 = findCharacterPosition(trigram.charAt(0));
        Position pos2 = findCharacterPosition(trigram.charAt(1));
        Position pos3 = findCharacterPosition(trigram.charAt(2));

        if (pos1 != null && pos2 != null && pos3 != null) {
            movementEvaluator.evaluateTrigramMovement(pos1.row, pos1.col,
                pos2.row, pos2.col, pos3.row, pos3.col, frequency);
        }
    }

    /**
     * Trouve la position d'une chaîne sur le clavier.
     * @param s La chaîne à rechercher
     * @return La position trouvée, ou null si non trouvée
     */
    private Position findStringPosition(String s) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 14; j++) {
                if (keyboard.getDefault(i, j).contains(s)) {
                    return new Position(i, j, KeyboardType.DEFAULT);
                }
            }
        }
        return null;
    }

    /**
     * Trouve la position d'un caractère sur le clavier.
     * @param c Le caractère à rechercher
     * @return La position trouvée, ou null si non trouvée
     */
    private Position findCharacterPosition(char c) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 14; j++) {
                if (keyboard.getDefault(i, j).indexOf(c) != -1) {
                    return new Position(i, j, KeyboardType.DEFAULT);
                }
                if (keyboard.getShift(i, j).indexOf(c) != -1) {
                    return new Position(i, j, KeyboardType.SHIFT);
                }
                if (keyboard.getAltGr(i, j).indexOf(c) != -1) {
                    return new Position(i, j, KeyboardType.ALTGR);
                }
                if (keyboard.getDeadKey(i, j).indexOf(c) != -1) {
                    return new Position(i, j, KeyboardType.DEAD);
                }
                if (keyboard.getDeadKeyShift(i, j).indexOf(c) != -1) {
                    return new Position(i, j, KeyboardType.DEAD_SHIFT);
                }
            }
        }
        return null;
    }

    /**
     * Affiche les résultats détaillés de l'évaluation.
     * Montre les statistiques pour chaque type de mouvement
     * et le score global de la disposition.
     */
    public void displayResults() {
        System.out.println("Évaluation de la disposition de clavier:");
        System.out.println("---------------------------------------");

        Map<MovementType, Integer> scores = movementEvaluator.getMovementScores();
        
        // Affichage des mouvements négatifs
        System.out.println("Bad movements: ");
        System.out.printf("SAME_FINGER_BIGRAM: %d occurrences%n", 
            scores.getOrDefault(MovementType.SAME_FINGER_BIGRAM, 0));
        System.out.printf("LATERAL_STRETCH_BIGRAM: %d occurrences%n", 
            scores.getOrDefault(MovementType.LATERAL_STRETCH_BIGRAM, 0));
        System.out.printf("SCISSORS: %d occurrences%n", 
            scores.getOrDefault(MovementType.SCISSORS, 0));
        System.out.printf("BAD_REDIRECTION: %d occurrences%n", 
            scores.getOrDefault(MovementType.BAD_REDIRECTION, 0));
        System.out.printf("SAME_FINGER_SKIPGRAM: %d occurrences%n", 
            scores.getOrDefault(MovementType.SAME_FINGER_SKIPGRAM, 0));
        
        // Affichage des mouvements positifs
        System.out.println("---------------------------------------");
        System.out.println("Good movements:");
        System.out.printf("HAND_ALTERNATION: %d occurrences%n", 
            scores.getOrDefault(MovementType.HAND_ALTERNATION, 0));
        System.out.printf("INTERN_ROLL: %d occurrences%n", 
            scores.getOrDefault(MovementType.INTERN_ROLL, 0));
        System.out.printf("EXTERN_ROLL: %d occurrences%n", 
            scores.getOrDefault(MovementType.EXTERN_ROLL, 0));
        System.out.printf("HAND_BALANCE: %d occurrences%n", 
            scores.getOrDefault(MovementType.HAND_BALANCE, 0));
        
        // Affichage du score final
        System.out.println("---------------------------------------");
        double totalScore = movementEvaluator.calculateTotalScore();
        System.out.printf("Score total: %.2f%n", totalScore);
        if (totalScore > 0) {
            System.out.println("Optimal keyboard layout.");
        } else {
            System.out.println("Suboptimal keyboard layout.");
        }
    }

    /**
     * Évalue les mouvements entre deux positions pour un bigramme.
     * @param pos1 Position du premier caractère
     * @param pos2 Position du second caractère
     * @param frequency Fréquence d'apparition du bigramme
     */
    private void evaluateBigramPositions(Position pos1, Position pos2, int frequency) {
        if (pos1.getType() == KeyboardType.SHIFT) {
            movementEvaluator.evaluateTrigramMovement(shiftPosition.row, shiftPosition.col,
                pos1.row, pos1.col, pos2.row, pos2.col, frequency);
        } else if (pos1.getType() == KeyboardType.ALTGR) {
            movementEvaluator.evaluateTrigramMovement(altGrPosition.row, altGrPosition.col,
                pos1.row, pos1.col, pos2.row, pos2.col, frequency);
        } else if (pos2.getType() == KeyboardType.SHIFT) {
            movementEvaluator.evaluateTrigramMovement(pos1.row, pos1.col,
                shiftPosition.row, shiftPosition.col, pos2.row, pos2.col, frequency);
        } else if (pos2.getType() == KeyboardType.ALTGR) {
            movementEvaluator.evaluateTrigramMovement(pos1.row, pos1.col,
                altGrPosition.row, altGrPosition.col, pos2.row, pos2.col, frequency);
        }
        movementEvaluator.evaluateMovement(pos1.row, pos1.col, pos2.row, pos2.col, frequency);
    }
}