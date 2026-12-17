package src.main.java;

import java.util.Map;
import java.util.HashMap;

/**
 * Évaluateur des mouvements sur un clavier.
 * Cette classe analyse et évalue différents types de mouvements (bigrammes, trigrammes)
 * pour déterminer l'ergonomie d'une disposition de clavier.
 */
public class MovementEvaluator {
    /** Le clavier à évaluer */
    private final KeyboardLoader keyboard;
    /** Scores pour chaque type de mouvement */
    private final Map<MovementType, Integer> movementScores;
    /** Poids associés à chaque type de mouvement */
    private final Map<MovementType, Double> weights;

    /**
     * Constructeur privé utilisé par le Builder.
     * @param builder Le builder contenant la configuration
     */
    private MovementEvaluator(Builder builder) {
        this.keyboard = builder.keyboard;
        this.movementScores = new HashMap<>();
        this.weights = initializeWeights();
    }

    /**
     * Builder pour la création d'instances de MovementEvaluator.
     */
    public static class Builder {
        private KeyboardLoader keyboard;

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
         * Construit une instance de MovementEvaluator.
         * @return Une nouvelle instance configurée
         */
        public MovementEvaluator build() {
            return new MovementEvaluator(this);
        }
    }

    /**
     * Initialise les poids pour chaque type de mouvement.
     * Les poids négatifs représentent des mouvements indésirables,
     * les poids positifs des mouvements souhaitables.
     *
     * @return Map des poids pour chaque type de mouvement
     */
    private Map<MovementType, Double> initializeWeights() {
        Map<MovementType, Double> w = new HashMap<>();

        // Mouvements négatifs
        w.put(MovementType.SAME_FINGER_BIGRAM, -2.0);      // Même doigt consécutif
        w.put(MovementType.LATERAL_STRETCH_BIGRAM, -1.5);  // Étirement latéral
        w.put(MovementType.SCISSORS, -1.0);                // Mouvement en ciseaux
        w.put(MovementType.BAD_REDIRECTION, -1.8);         // Mauvaise redirection
        w.put(MovementType.SAME_FINGER_SKIPGRAM, -1.0);    // Même doigt avec saut

        // Mouvements positifs
        w.put(MovementType.HAND_ALTERNATION, 1.0);         // Alternance des mains
        w.put(MovementType.INTERN_ROLL, 0.8);              // Roulement interne
        w.put(MovementType.EXTERN_ROLL, 0.6);              // Roulement externe
        w.put(MovementType.HAND_BALANCE, 1.0);             // Équilibre des mains

        // Poids par doigt
        w.put(MovementType.THUMB, 0.2);                    // Pouce
        w.put(MovementType.INDEX, 0.2);                    // Index
        w.put(MovementType.MIDDLE, 0.1);                   // Majeur
        w.put(MovementType.RING, -0.1);                    // Annulaire
        w.put(MovementType.PINKY, -0.3);                   // Auriculaire

        return w;
    }

    /**
     * Évalue l'utilisation d'un caractère unique.
     * @param row Ligne de la touche
     * @param col Colonne de la touche
     * @param frequency Fréquence d'utilisation
     */
    public void evaluateSingleCharacter(int row, int col, int frequency) {
        Finger finger = keyboard.getFinger(row, col);
        MovementType movementType = getMovementTypeForFinger(finger);
        incrementScore(movementType, frequency);
    }

    /**
     * Obtient le type de mouvement correspondant à un doigt.
     * @param finger Le doigt à évaluer
     * @return Le type de mouvement correspondant
     * @throws IllegalArgumentException si le doigt est inconnu
     */
    private MovementType getMovementTypeForFinger(Finger finger) {
        switch (finger) {
            case THUMB: return MovementType.THUMB;
            case INDEX: return MovementType.INDEX;
            case MIDDLE: return MovementType.MIDDLE;
            case RING: return MovementType.RING;
            case PINKY: return MovementType.PINKY;
            default: throw new IllegalArgumentException("Unknown finger: " + finger);
        }
    }

    /**
     * Évalue un mouvement entre deux touches (bigramme).
     * @param row1 Ligne de la première touche
     * @param col1 Colonne de la première touche
     * @param row2 Ligne de la deuxième touche
     * @param col2 Colonne de la deuxième touche
     * @param frequency Fréquence du bigramme
     */
    public void evaluateMovement(int row1, int col1, int row2, int col2, int frequency) {
        checkSameFinger(row1, col1, row2, col2, frequency);
        checkLateralStretch(row1, col1, row2, col2, frequency);
        checkScissors(row1, col1, row2, col2, frequency);
        checkHandAlternation(row1, col1, row2, col2, frequency);
        checkRoll(row1, col1, row2, col2, frequency);
    }

    /**
     * Évalue un mouvement entre trois touches (trigramme).
     * @param row1 Ligne de la première touche
     * @param col1 Colonne de la première touche
     * @param row2 Ligne de la deuxième touche
     * @param col2 Colonne de la deuxième touche
     * @param row3 Ligne de la troisième touche
     * @param col3 Colonne de la troisième touche
     * @param frequency Fréquence du trigramme
     */
    public void evaluateTrigramMovement(int row1, int col1, int row2, int col2, 
                                      int row3, int col3, int frequency) {
        checkRedirection(row1, col1, row2, col2, row3, col3, frequency);
        checkSameFingerSkipgram(row1, col1, row2, col2, row3, col3, frequency);
    }

    /**
     * Vérifie si deux touches utilisent le même doigt.
     */
    private void checkSameFinger(int row1, int col1, int row2, int col2, int frequency) {
        Finger finger1 = keyboard.getFinger(row1, col1);
        Finger finger2 = keyboard.getFinger(row2, col2);
        Hand hand1 = keyboard.getHand(row1, col1);
        Hand hand2 = keyboard.getHand(row2, col2);

        if (finger1 == finger2 && hand1 == hand2) {
            incrementScore(MovementType.SAME_FINGER_BIGRAM, frequency);
        }
    }

    /**
     * Vérifie si le mouvement nécessite un étirement latéral.
     */
    private void checkLateralStretch(int row1, int col1, int row2, int col2, int frequency) {
        Hand hand1 = keyboard.getHand(row1, col1);
        Hand hand2 = keyboard.getHand(row2, col2);

        if (hand1 == hand2 && isLateralStretch(col1, col2)) {
            incrementScore(MovementType.LATERAL_STRETCH_BIGRAM, frequency);
        }
    }

    /**
     * Détermine si la distance entre deux colonnes constitue un étirement latéral.
     */
    private boolean isLateralStretch(int col1, int col2) {
        return Math.abs(col1 - col2) > 1;
    }

    /**
     * Vérifie si le mouvement forme un mouvement en ciseaux.
     */
    private void checkScissors(int row1, int col1, int row2, int col2, int frequency) {
        Hand hand1 = keyboard.getHand(row1, col1);
        Hand hand2 = keyboard.getHand(row2, col2);

        if (hand1 == hand2 && Math.abs(row1 - row2) > 1) {
            incrementScore(MovementType.SCISSORS, frequency);
        }
    }

    /**
     * Vérifie si le mouvement alterne entre les mains.
     */
    private void checkHandAlternation(int row1, int col1, int row2, int col2, int frequency) {
        Hand hand1 = keyboard.getHand(row1, col1);
        Hand hand2 = keyboard.getHand(row2, col2);

        if (hand1 != hand2) {
            incrementScore(MovementType.HAND_ALTERNATION, frequency);
        }
    }

    /**
     * Vérifie si le mouvement constitue un roulement des doigts.
     */
    private void checkRoll(int row1, int col1, int row2, int col2, int frequency) {
        Hand hand1 = keyboard.getHand(row1, col1);
        Hand hand2 = keyboard.getHand(row2, col2);
        Finger finger1 = keyboard.getFinger(row1, col1);
        Finger finger2 = keyboard.getFinger(row2, col2);

        if (hand1 == hand2 && finger1 != finger2) {
            if (isInwardRoll(finger1, finger2)) {
                incrementScore(MovementType.EXTERN_ROLL, frequency);
            } else {
                incrementScore(MovementType.INTERN_ROLL, frequency);
            }
        }
    }

    /**
     * Détermine si le mouvement est un roulement vers l'intérieur.
     */
    private boolean isInwardRoll(Finger finger1, Finger finger2) {
        return finger1.ordinal() > finger2.ordinal();
    }

    /**
     * Vérifie si un trigramme contient une mauvaise redirection.
     */
    private void checkRedirection(int row1, int col1, int row2, int col2, 
                                int row3, int col3, int frequency) {
        Hand hand1 = keyboard.getHand(row1, col1);
        Hand hand2 = keyboard.getHand(row2, col2);
        Hand hand3 = keyboard.getHand(row3, col3);

        if (hand1 == hand2 && hand2 == hand3) {
            Finger finger1 = keyboard.getFinger(row1, col1);
            Finger finger2 = keyboard.getFinger(row2, col2);
            Finger finger3 = keyboard.getFinger(row3, col3);

            if (finger2 != Finger.INDEX &&
                    ((finger1.ordinal() < finger2.ordinal() && finger2.ordinal() > finger3.ordinal()) ||
                     (finger1.ordinal() > finger2.ordinal() && finger2.ordinal() < finger3.ordinal()))) {
                incrementScore(MovementType.BAD_REDIRECTION, frequency);
            }
        }
    }

    /**
     * Vérifie si un trigramme utilise le même doigt avec une touche intermédiaire.
     */
    private void checkSameFingerSkipgram(int row1, int col1, int row2, int col2, 
                                        int row3, int col3, int frequency) {
        Finger finger1 = keyboard.getFinger(row1, col1);
        Finger finger3 = keyboard.getFinger(row3, col3);
        Hand hand1 = keyboard.getHand(row1, col1);
        Hand hand2 = keyboard.getHand(row2, col2);
        Hand hand3 = keyboard.getHand(row3, col3);

        if (finger1 == finger3 && hand1 == hand3 && hand1 != hand2) {
            incrementScore(MovementType.SAME_FINGER_SKIPGRAM, frequency);
        }
    }

    /**
     * Incrémente le score pour un type de mouvement donné.
     * @param type Le type de mouvement
     * @param frequency La fréquence à ajouter
     */
    private void incrementScore(MovementType type, int frequency) {
        movementScores.merge(type, frequency, Integer::sum);
    }

    /**
     * Calcule le score total basé sur tous les mouvements évalués.
     * @return Le score total de la disposition
     */
    public double calculateTotalScore() {
        double totalScore = 0;
        for (Map.Entry<MovementType, Integer> entry : movementScores.entrySet()) {
            totalScore += entry.getValue() * weights.get(entry.getKey());
        }
        return totalScore;
    }

    /**
     * Obtient une copie des scores actuels.
     * @return Map des scores pour chaque type de mouvement
     */
    public Map<MovementType, Integer> getMovementScores() {
        return new HashMap<>(movementScores);
    }

    /**
     * Réinitialise tous les scores à zéro.
     */
    public void resetScores() {
        movementScores.clear();
    }
}