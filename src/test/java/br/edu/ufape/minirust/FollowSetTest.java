package br.edu.ufape.minirust;

import br.edu.ufape.minirust.grammar.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class FollowSetTest {
    @Test void officialGrammar() {
        assertEquals(Set.of("$"), TestSupport.FOLLOW.of("<programa>"));
        assertEquals(Set.of(")"), TestSupport.FOLLOW.of("<parametros_opt>"));
        assertEquals(Set.of(";", "{", ",", ")"), TestSupport.FOLLOW.of("<expressao>"));
        assertTrue(TestSupport.FOLLOW.all().values().stream().noneMatch(set -> set.contains("ε")));
    }

    @Test void nullableSuffixPropagation() {
        var grammar = new Grammar("<s>", List.of(
            new Production("<s>", List.of("<a>", "<b>")), new Production("<a>", List.of("IDENT")),
            new Production("<b>", List.of("NUM")), new Production("<b>", List.of())));
        var follow = new FollowSet(grammar, new FirstSet(grammar));
        assertEquals(Set.of("NUM", "$"), follow.of("<a>"));
        assertEquals(Set.of("$"), follow.of("<b>"));
    }
}
