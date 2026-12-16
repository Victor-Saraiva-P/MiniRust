package br.edu.ufape.minirust;

import br.edu.ufape.minirust.cli.Main;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class CompilerIntegrationTest {
    @ParameterizedTest
    @ValueSource(strings = {"let x: i32 = true;", "x = 1;", "break;", "continue;", "if 10 {}",
            "while 10 {}", "return true;", "f(123, false);"})
    void doesNotAnticipateSemantics(String command) {
        assertTrue(TestSupport.COMPILER.compile(TestSupport.program(command), false).success());
    }

    @Test void skipsParserOnLexicalErrors() {
        var result = TestSupport.COMPILER.compile("fn f() { @ }", true);
        assertFalse(result.success());
        assertTrue(result.syntax().isEmpty());
    }

    @Test void examplesAndCli() throws IOException {
        try (var files = Files.list(Path.of("examples/valid"))) {
            for (var file : files.toList())
                assertTrue(TestSupport.COMPILER.compile(Files.readString(file), false).success(), file.toString());
        }
        try (var files = Files.list(Path.of("examples/invalid"))) {
            for (var file : files.toList())
                assertFalse(TestSupport.COMPILER.compile(Files.readString(file), false).success(), file.toString());
        }
        var output = new ByteArrayOutputStream();
        var error = new ByteArrayOutputStream();
        assertEquals(0, Main.run(new String[]{"examples/valid/complete.mr", "--tokens", "--symbols", "--first", "--follow",
                "--table", "--trace", "--derivation-tree"}, new PrintStream(output), new PrintStream(error)));
        for (String expected : new String[]{"Tokens:", "Tabela de símbolos", "FIRST(", "FOLLOW(", "M[", "Aceitar", "Árvore de derivação:"})
            assertTrue(output.toString().contains(expected), expected);
        assertEquals(1, Main.run(new String[]{"examples/invalid/syntax-error.mr"}, new PrintStream(output), new PrintStream(error)));
        assertTrue(error.toString().contains("erro sintático"));
        assertEquals(2, Main.run(new String[]{"--unknown"}, new PrintStream(output), new PrintStream(error)));
    }
}
