package src.main.java;

/**
 * Énumération représentant les différents types de mouvements et doigts
 * utilisés dans l'évaluation d'une disposition de clavier.
 * Cette énumération inclut à la fois les mouvements entre touches
 * et les doigts utilisés pour la frappe.
 *
 */
public enum MovementType {
    /**
     * Bigramme utilisant le même doigt (Same Finger Bigram).
     * Mouvement considéré comme négatif car il ralentit la frappe.
     */
    SAME_FINGER_BIGRAM,

    /**
     * Bigramme nécessitant un étirement latéral (Lateral Stretch Bigram).
     * Mouvement considéré comme négatif car il cause de la fatigue.
     */
    LATERAL_STRETCH_BIGRAM,

    /**
     * Mouvement en ciseaux entre deux touches.
     * Considéré comme négatif car il est difficile à exécuter.
     */
    SCISSORS,

    /**
     * Alternance entre les mains lors de la frappe.
     * Mouvement positif car il permet une frappe fluide.
     */
    HAND_ALTERNATION,

    /**
     * Roulement des doigts vers l'intérieur de la main.
     * Mouvement positif permettant une séquence naturelle.
     */
    INTERN_ROLL,

    /**
     * Roulement des doigts vers l'extérieur de la main.
     * Mouvement positif mais légèrement moins naturel que le roulement interne.
     */
    EXTERN_ROLL,

    /**
     * Redirection inappropriée dans une séquence.
     * Mouvement négatif car il brise le flux naturel de frappe.
     */
    BAD_REDIRECTION,

    /**
     * Utilisation du même doigt avec une touche intermédiaire (Same finger skipgram).
     * Considéré comme négatif car il peut causer des erreurs.
     */
    SAME_FINGER_SKIPGRAM,

    /**
     * Équilibre dans l'utilisation des deux mains.
     * Facteur positif pour une disposition ergonomique.
     */
    HAND_BALANCE,

    /**
     * Utilisation du pouce.
     * Doigt fort avec bonne mobilité, principalement pour la barre d'espace.
     */
    THUMB,

    /**
     * Utilisation de l'index.
     * Doigt principal avec excellente précision et contrôle.
     */
    INDEX,

    /**
     * Utilisation du majeur.
     * Doigt fort avec bon contrôle.
     */
    MIDDLE,

    /**
     * Utilisation de l'annulaire.
     * Doigt plus faible avec contrôle limité.
     */
    RING,

    /**
     * Utilisation de l'auriculaire.
     * Doigt le plus faible, à utiliser avec modération.
     */
    PINKY
}