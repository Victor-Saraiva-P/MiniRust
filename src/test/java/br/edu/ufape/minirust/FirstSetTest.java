package br.edu.ufape.minirust;

import br.edu.ufape.minirust.grammar.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class FirstSetTest {
    @Test void officialExpressions() {
        assertEquals(Set.of("IDENT", "NUM", "true", "false", "("), TestSupport.FIRST.of("<expressao>"));
        assertEquals(Set.of("+", "-", "ε"), TestSupport.FIRST.of("<soma_resto>"));
        assertEquals(Set.of("fn"), TestSupport.FIRST.of("<programa>"));
    }

    @Test void nullablePrefixAndPropagation() {
        var grammar = new Grammar("<s>", List.of(
            new Production("<s>", List.of("<a>", "<b>")),
            new Production("<a>", List.of("IDENT")), new Production("<a>", List.of()),
            new Production("<b>", List.of("NUM")), new Production("<b>", List.of())));
        var first = new FirstSet(grammar);
        assertEquals(Set.of("IDENT", "NUM", "ε"), first.of("<s>"));
        assertEquals(Set.of("ε"), first.ofSequence(List.of()));
    }
}
