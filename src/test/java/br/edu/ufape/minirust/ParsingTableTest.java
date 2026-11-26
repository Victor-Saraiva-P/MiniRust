package br.edu.ufape.minirust;

import br.edu.ufape.minirust.grammar.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ParsingTableTest {
    @Test void officialGrammarIsLL1() {
        assertEquals(List.of("i32"), TestSupport.TABLE.lookup("<tipo>", "i32").right());
        assertTrue(TestSupport.TABLE.lookup("<parametros_opt>", ")").right().isEmpty());
        assertNull(TestSupport.TABLE.lookup("<tipo>", "fn"));
        assertTrue(TestSupport.TABLE.all().values().stream().noneMatch(row -> row.containsKey("ε")));
    }

    @Test void rejectsFirstFirstConflict() {
        var grammar = new Grammar("<s>", List.of(new Production("<s>", List.of("IDENT")),
                new Production("<s>", List.of("IDENT", "NUM"))));
        assertConflict(grammar);
    }

    @Test void rejectsFirstFollowConflict() {
        var grammar = new Grammar("<s>", List.of(new Production("<s>", List.of("<a>", "IDENT")),
                new Production("<a>", List.of("IDENT")), new Production("<a>", List.of())));
        assertConflict(grammar);
    }

    private void assertConflict(Grammar grammar) {
        var first = new FirstSet(grammar);
        var error = assertThrows(IllegalArgumentException.class, () ->
                new ParsingTable(grammar, first, new FollowSet(grammar, first)));
        assertTrue(error.getMessage().contains("Conflito LL(1)"));
    }
}
