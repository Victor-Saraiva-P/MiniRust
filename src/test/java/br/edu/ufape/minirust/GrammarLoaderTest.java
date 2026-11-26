package br.edu.ufape.minirust;

import br.edu.ufape.minirust.grammar.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GrammarLoaderTest {
    @Test void loadsOfficialGrammar() {
        var grammar = TestSupport.GRAMMAR;
        assertEquals("<programa>", grammar.start());
        assertEquals(27, grammar.nonTerminals().size());
        assertEquals(8, grammar.productions().stream().filter(p -> p.left().equals("<comando>")).count());
        assertTrue(grammar.terminals().containsAll(List.of("IDENT", "NUM", "FORMATO", "<", "<=", "$")));
    }

    @Test void supportsMultilineAlternativesAndIgnoresProse() {
        var grammar = new GrammarLoader().load("# Teste\nfora\n```bnf\n<s> ::= \"fn\"\n | ε\n```\ntexto");
        assertEquals(List.of(new Production("<s>", List.of("fn")), new Production("<s>", List.of())), grammar.productions());
    }

    @ParameterizedTest
    @ValueSource(strings = {"<s> ::= <missing>", "<s> ::= ε IDENT", "<s> ::= UNKNOWN",
            "<s> ::= \"unknown\"", "<s> ::= | IDENT", "<s> ::= IDENT ?", "<s> ::= "})
    void rejectsMalformedGrammar(String production) {
        assertThrows(IllegalArgumentException.class, () -> new GrammarLoader().load("```bnf\n" + production + "\n```"));
    }
}
