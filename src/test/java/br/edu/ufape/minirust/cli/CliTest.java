package br.edu.ufape.minirust.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CliTest {
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errors = new ByteArrayOutputStream();

    private int run(String... args) {
        return Main.run(args, new PrintStream(output, true, StandardCharsets.UTF_8),
                new PrintStream(errors, true, StandardCharsets.UTF_8));
    }

    private String stdout() {
        return output.toString(StandardCharsets.UTF_8);
    }

    private String stderr() {
        return errors.toString(StandardCharsets.UTF_8);
    }

    @Test void helpDoesNotRequireSourceFile() {
        assertEquals(0, run("--help"));
        assertTrue(stdout().contains("Uso:"));
        assertEquals("", stderr());
    }

    @Test void missingSourceFilePrintsUsageToErrorStream() {
        assertEquals(2, run("--tokens"));
        assertTrue(stderr().contains("Uso:"));
        assertEquals("", stdout());
    }

    @Test void rejectsMultipleSourceFiles() {
        assertEquals(2, run("first.mr", "second.mr"));
        assertEquals("Argumento inválido: second.mr" + System.lineSeparator(), stderr());
    }

    @Test void lexicalFailureStillPrintsRequestedTokensButNotSyntax() {
        assertEquals(1, run("examples/invalid/lexical-error.mr", "--tokens", "--trace", "--derivation-tree"));
        assertTrue(stdout().contains("Tokens:"));
        assertTrue(stderr().contains("erro léxico"));
        assertTrue(stderr().contains("Análise sintática não iniciada devido a erros léxicos."));
        assertFalse(stdout().contains("Rastreamento"));
        assertFalse(stdout().contains("Árvore de derivação:"));
    }

    @Test void legacyCstOptionStillPrintsDerivationTree() {
        assertEquals(0, run("examples/valid/expressions.mr", "--cst"));
        assertTrue(stdout().contains("Árvore de derivação:"));
        assertEquals("", stderr());
    }

    @Test void syntaxFailurePrintsPartialTreeAndDiagnostics() {
        assertEquals(1, run("examples/invalid/syntax-error.mr", "--derivation-tree"));
        assertTrue(stdout().contains("Análise léxica concluída com sucesso."));
        assertTrue(stdout().contains("Árvore de derivação parcial (contém recuperação de erros):"));
        assertTrue(stderr().contains("erro sintático"));
        assertTrue(stderr().contains("Análise sintática concluída com erros."));
    }
}
