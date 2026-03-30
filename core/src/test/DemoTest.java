package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DemoTest {

    @Test
    void simpleMathTest() {
        // A legegyszerűbb teszt: 1 valóban 1-e?
        assertEquals(1, 2, "A matematika még mindig működik!");
    }
}
