package src.main.java;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Classe responsable du chargement et de l'analyse des fichiers de corpus.
 * Cette classe utilise un Analyzer pour traiter le contenu des fichiers
 * et en extraire les statistiques d'utilisation des touches.
 *
 */
public class CorpusLoader {
    /** L'analyseur utilisé pour traiter le contenu du corpus */
    private final Analyzer analyzer;

    /**
     * Constructeur privé utilisé par le Builder.
     *
     * @param builder Le builder contenant les paramètres de configuration
     */
    private CorpusLoader(Builder builder) {
        this.analyzer = builder.analyzer;
    }

    /**
     * Builder pour la création d'instances de CorpusLoader.
     * Permet une configuration fluide des paramètres.
     */
    public static class Builder {
        private Analyzer analyzer;

        /**
         * Configure l'analyseur à utiliser pour le traitement du corpus.
         *
         * @param analyzer L'analyseur à utiliser
         * @return Le builder pour chaînage
         */
        public Builder setAnalyzer(Analyzer analyzer) {
            this.analyzer = analyzer;
            return this;
        }

        /**
         * Construit une nouvelle instance de CorpusLoader.
         *
         * @return Une nouvelle instance de CorpusLoader configurée
         * @throws IllegalStateException si l'analyseur n'a pas été configuré
         */
        public CorpusLoader build() {
            if (analyzer == null) {
                throw new IllegalStateException("L'analyseur est obligatoire");
            }
            return new CorpusLoader(this);
        }
    }

    /**
     * Charge et analyse un fichier de corpus unique.
     * Le fichier est lu avec l'encodage UTF-8 et son contenu est transmis
     * à l'analyseur pour traitement.
     *
     * @param filename Le chemin du fichier à analyser
     * @throws IOException Si une erreur survient lors de la lecture du fichier
     */
    public void loadAndAnalyze(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new FileReader(filename, StandardCharsets.UTF_8))) {
            StringBuilder corpus = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                corpus.append(line).append('\n');
            }
            analyzer.analyze(corpus.toString());
        }
        catch (IOException e) {
            throw new IOException("Error reading file: " + filename, e);
        }
    }

    /**
     * Charge et analyse plusieurs fichiers de corpus.
     * Chaque fichier est traité séquentiellement.
     *
     * @param filenames Liste des chemins des fichiers à analyser
     * @throws IOException Si une erreur survient lors de la lecture d'un des fichiers
     */
    public void loadAndAnalyzeMultiple(List<String> filenames) throws IOException {
        for (String filename : filenames) {
            loadAndAnalyze(filename);
        }
    }
}