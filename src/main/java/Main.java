package src.main.java;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        if (args.length != 2)
        {
            System.out.println("Wrong arguments: mvn exec:java -Dexec.mainClass=\"src.main.java.test.Main\" -Dexec.args=\"*.txt *.json\"");
            return;
        }
        KeyboardLoader keyboard = new KeyboardLoader.Builder()
                .loadFromJson(args[1])
                .build();

        Analyzer analyzer = new Analyzer.Builder()
                .setKeyboardLoader(keyboard)
                .build();
        CorpusLoader corpusLoader = new CorpusLoader.Builder().setAnalyzer(analyzer).build();
        KeyboardEvaluator evaluator = new KeyboardEvaluator.Builder()
                .setKeyboardLoader(keyboard)
                .setAnalyzer(analyzer)
                .build();

        try {
            corpusLoader.loadAndAnalyze(args[0]);
        } catch (IOException e) {
            e.printStackTrace();
        }
        //System.out.println(analyzer.getNGrams());
        evaluator.evaluate();

        // Créer et configurer l'optimiseur
        KeyboardOptimizer optimizer = new KeyboardOptimizer.Builder()
                .setAnalyzer(analyzer)
                .setReferenceKeyboard(keyboard)
                .build();

        // Lancer l'optimisation
        KeyboardLoader optimizedKeyboard = optimizer.optimize();

        // Afficher le résultat
        System.out.println("\nDisposition optimisée :");

        // Évaluer le score final
        MovementEvaluator evaluator2 = new MovementEvaluator.Builder()
                .setKeyboardLoader(optimizedKeyboard)
                .build();
        System.out.println("\nScore final : " + evaluator2.calculateTotalScore());
        //PrintKeyboardLoader.printLayout(optimizedKeyboard);
        PrintKeyboardLoader.printLayout(keyboard);
    }
}