package br.edu.ufape.minirust;

import br.edu.ufape.minirust.lexer.Lexer;
import br.edu.ufape.minirust.symbols.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SymbolTableTest {
    @Test void preservesInsertionOrderAndOccurrences() {
        var result = new Lexer().analyze("fn f() {\n let x: i32 = 0;\n x = x + 1;\n}");
        assertEquals(List.of(new Symbol(1, "f", List.of(new Occurrence(1, 4))),
                new Symbol(2, "x", List.of(new Occurrence(2, 6), new Occurrence(3, 2), new Occurrence(3, 6)))),
                result.symbols());
    }

    @Test void eachAnalysisHasIndependentTable() {
        var lexer = new Lexer();
        lexer.analyze("x");
        assertEquals("y", lexer.analyze("y").symbols().getFirst().name());
        assertEquals(1, lexer.analyze("y").symbols().getFirst().id());
    }
}
