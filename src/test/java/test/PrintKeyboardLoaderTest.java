package src.test.java.test;

import org.junit.Test;
import static org.junit.Assert.*;
import src.main.java.PrintKeyboardLoader;
import src.main.java.KeyboardLoader;

public class PrintKeyboardLoaderTest {

    @Test
    public void testLoadFromJson() {
        KeyboardLoader keyboard = new KeyboardLoader.Builder()
                .loadFromJson("src/main/java/keyboard_layout.json")
                .build();
        assertNotNull(keyboard);
    }

    @Test
    public void testPrintLayout() {
        KeyboardLoader keyboard = new KeyboardLoader.Builder()
                .loadFromJson("src/main/java/keyboard_layout.json")
                .build();
        PrintKeyboardLoader.printLayout(keyboard);
    }

    @Test
    public void testMainWithCorrectArgs() {
        String[] args = {"src/main/java/keyboard_layout.json"};
        PrintKeyboardLoader.main(args);
    }

    @Test
    public void testMainWithIncorrectArgs() {
        String[] args = {};
        PrintKeyboardLoader.main(args);
    }
}