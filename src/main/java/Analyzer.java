package src.main.java;

import com.ibm.icu.text.Normalizer2;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;
import java.io.IOException;

/**
 * Cette classe est responsable de l'analyse d'un corpus de texte pour extraire
 * les statistiques d'utilisation des touches et des combinaisons de touches.
 * Elle gère la normalisation des caractères et la détection des touches spéciales.
 *
 */
public class Analyzer {
    /**
     * Interface fonctionnelle pour obtenir la valeur d'une touche selon sa position.
     */
    private interface KeyGetter {
        /**
         * Obtient la valeur d'une touche à une position donnée.
         *
         * @param row La ligne de la touche
         * @param col La colonne de la touche
         * @return La valeur de la touche à la position spécifiée
         */
        String getKey(int row, int col);
    }

    /** La map stockant les n-grammes et leurs fréquences */
    private final Map<String, Integer> nGramList;
    
    /** Le chargeur de clavier utilisé pour l'analyse */
    private final KeyboardLoader keyboardLoader;

    /**
     * Constructeur privé utilisé par le Builder.
     *
     * @param builder Le builder contenant les paramètres de configuration
     */
    private Analyzer(Builder builder) {
        this.nGramList = builder.nGramList;
        this.keyboardLoader = builder.keyboardLoader;
    }

    /**
     * Builder pour la création d'instances d'Analyzer.
     */
    public static class Builder {
        private Map<String, Integer> nGramList = new LinkedHashMap<>();
        private KeyboardLoader keyboardLoader;

        /**
         * Configure le chargeur de clavier à utiliser pour l'analyse.
         *
         * @param keyboardLoader Le chargeur de clavier
         * @return Le builder pour chaînage
         */
        public Builder setKeyboardLoader(KeyboardLoader keyboardLoader) {
            this.keyboardLoader = keyboardLoader;
            return this;
        }

        /**
         * Construit une nouvelle instance d'Analyzer.
         *
         * @return Une nouvelle instance d'Analyzer configurée
         */
        public Analyzer build() {
            return new Analyzer(this);
        }
    }

    /**
     * Vérifie si un caractère correspond à une touche normale du clavier.
     *
     * @param ch Le caractère à vérifier
     * @return true si le caractère est une touche normale, false sinon
     */
    private boolean isNormalKey(char ch) {
        return containsKey(ch, keyboardLoader::getDefault) ||
                containsKey(ch, keyboardLoader::getShift) ||
                containsKey(ch, keyboardLoader::getAltGr);
    }

    /**
     * Vérifie si un caractère est présent sur le clavier selon une fonction de récupération donnée.
     *
     * @param ch Le caractère à vérifier
     * @param keyGetter La fonction de récupération de touche à utiliser
     * @return true si le caractère est présent, false sinon
     */
    private boolean containsKey(char ch, KeyGetter keyGetter) {
        Normalizer2 normalizer = Normalizer2.getNFDInstance();
        String normalizedCh = normalizer.normalize(String.valueOf(ch)).trim();

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 14; j++) {
                String key = keyGetter.getKey(i, j);
                if (key.isEmpty()) {
                    continue;
                }
                String normalizedKey = normalizer.normalize(key).trim();
                if (normalizedKey.equals(normalizedCh)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Vérifie si un caractère correspond à une touche morte du clavier.
     *
     * @param ch Le caractère à vérifier
     * @return true si le caractère est une touche morte, false sinon
     */
    private boolean isDeadKey(char ch) {
        return containsKey(ch, keyboardLoader::getDeadKey) ||
                containsKey(ch, keyboardLoader::getDeadKeyShift);
    }

    /**
     * Ajoute les n-grammes d'une taille donnée à partir du corpus.
     * Cette méthode gère la normalisation des caractères et les cas spéciaux
     * comme les touches mortes et les modificateurs.
     *
     * @param corpus Le texte source à analyser
     * @param n La taille des n-grammes à extraire
     */
    public void addNGrams(String corpus, int n) {
        Normalizer2 normalizer = Normalizer2.getNFDInstance();
        for (int i = 0; i <= corpus.length() - n; i++) {
            String nGram = corpus.substring(i, i + n);
            StringBuilder decomposedNGram = new StringBuilder();
            int pos = 0;
            int j;
            for (j = 0; j + pos < nGram.length(); j++) {
                char ch = nGram.charAt(j);
                String decomposed = normalizer.normalize(String.valueOf(ch));
                decomposed = decomposed.replace("\u0308", "\u00A8").replace("\u0302", "\u005E");
                if (decomposed.length() > 1 && isDeadKey(decomposed.charAt(1))) {
                    decomposedNGram.append(decomposed.charAt(1));
                    decomposedNGram.append(decomposed.charAt(0));
                    if (containsKey(decomposed.charAt(1), keyboardLoader::getDeadKeyShift)) {
                        pos++;
                    }
                    pos++;
                }
                else if (containsKey(ch, keyboardLoader::getShift)) {
                    decomposedNGram.append(decomposed);
                    pos++;
                }
                else if (containsKey(ch, keyboardLoader::getAltGr)) {
                    decomposedNGram.append(decomposed);
                    pos++;
                }
                else if (containsKey(ch, keyboardLoader::getDefault)) {
                    decomposedNGram.append(decomposed);
                }
            }
            if (decomposedNGram.length() == n) {
                if (pos >= 2 && decomposedNGram.length() == 3) {
                    continue;
                }
                String finalNGram = decomposedNGram.toString();
                nGramList.put(finalNGram, nGramList.getOrDefault(finalNGram, 0) + 1);
            }
        }
    }

    /**
     * Analyse un corpus de texte complet en extrayant les unigrammes,
     * bigrammes et trigrammes.
     *
     * @param corpus Le texte à analyser
     */
    public void analyze(String corpus) {
        addNGrams(corpus, 1); // unigrammes
        addNGrams(corpus, 2); // bigrammes
        addNGrams(corpus, 3); // trigrammes
    }

    /**
     * Retourne une vue non modifiable de la map des n-grammes.
     *
     * @return Map contenant les n-grammes et leurs fréquences
     */
    public Map<String, Integer> getNGrams() {
        return Collections.unmodifiableMap(nGramList);
    }
}