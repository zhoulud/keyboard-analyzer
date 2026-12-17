Nous avons implémenter dans notre projet une fonction qui prend un ".json" en argument et qui convertit ce fichier json en un objet de type KeyboardLoader. Le fichier json doit être de la forme:
{ "keys":
    [
        {"id": "id", "row": ligne sur laquelle la touche se trouve, "col": colonne sur laquelle la touche se trouve, "hand": "LEFT/RIGHT", "finger": nom du doigt (en anglais et majuscule), "mappings": {"default": "touche", "shift":"touche shift", "altgr":"touche altgr}},
        Autres touches
     ],
    "deadkeys": [
   {"id": "id", "row": ligne sur laquelle la touche se trouve, "col": colonne sur laquelle la touche se trouve, "hand": "LEFT/RIGHT", "finger": nom du doigt (en anglais et majuscule), "mappings": {"default": "touche", "shift":"touche shift", "altgr":"touche altgr}},
   Autres touches
    ]
}
Nous avons également implémenter dans notre projet un analysateur de fréquence de suite qui lit un texte (un fichier .txt) et le transforme en une map de 1-Gramme, 2-Gramme et 3-Grammes en fonction d'un clavier.
Ensuite on va utiliser ce N-gramme pour calculer une note pour un texte par rapport à un clavier donné, et on calculera un clavier plus optimisé que celui-ci pour finir.

Notre programme prend 2 arguments et utilise maven pour compiler

Pour compiler le fichier on utilise :
    -mvn compile

Pour tester notre projet on utilise:
    -mvn exec:java -Dexec.mainClass="src.main.java.test.Main" -Dexec.args="*.txt *.json" (*.txt le fichier text qu'on veut analyser et *.json la configuration du clavier)
    -Ou bien mvn exec:java si on rajoute cela dans le fichier pom.xml dans le 2ème plugin
                <configuration>
                    <mainClass>src.main.java.test.Main</mainClass>
                    <arguments>
                        <argument>src/main/java/test/keyboard_layout.json</argument>
                    </arguments>
                </configuration>

Pour tester l'importation du clavier:
    -mvn test
