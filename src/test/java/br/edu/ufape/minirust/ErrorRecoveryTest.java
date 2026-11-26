package br.edu.ufape.minirust;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class ErrorRecoveryTest {
    @Test void findsMultipleErrorsAndContinues() {
        var result = TestSupport.COMPILER.compile("fn f() {\n let x: i32 = ;\n let y: bool = true\n println!(\"{}\", y);\n}", true);
        var syntax = result.syntax().orElseThrow();
        assertFalse(syntax.success());
        assertEquals(2, syntax.diagnostics().size());
        assertEquals(java.util.List.of(";"), syntax.diagnostics().getLast().expected());
        assertEquals(2, syntax.diagnostics().getFirst().line());
        assertTrue(syntax.diagnostics().getFirst().expected().contains("NUM"));
        assertTrue(syntax.trace().stream().anyMatch(t -> t.action().equals("Consumir println!")));
        assertNotEquals("Aceitar", syntax.trace().getLast().action());
    }

    @Test void terminatesOnPrematureEofAndTrailingTokens() {
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            assertFalse(TestSupport.COMPILER.compile("fn f(", false).success());
            assertFalse(TestSupport.COMPILER.compile("fn f() {} true true", false).success());
            assertFalse(TestSupport.COMPILER.compile("fn f() { ; ; ; }", false).success());
        });
    }
}
