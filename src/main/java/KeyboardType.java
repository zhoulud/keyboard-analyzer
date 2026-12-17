package src.main.java;

/**
 * Énumération des différents modes de fonctionnement d'une touche de clavier.
 * Représente les différents états possibles d'une touche selon les modificateurs
 * et les touches mortes actifs.
 *
 */
public enum KeyboardType {
    /** Mode normal - aucun modificateur actif */
    DEFAULT,
    
    /** Mode avec la touche Shift enfoncée - pour les majuscules et symboles supérieurs */
    SHIFT,
    
    /** Mode avec la touche AltGr enfoncée - pour les caractères spéciaux et symboles additionnels */
    ALTGR,
    
    /** Mode avec une touche morte - pour les accents et diacritiques */
    DEAD,
    
    /** Mode avec une touche morte et Shift - pour les accents et diacritiques en majuscule */
    DEAD_SHIFT
}