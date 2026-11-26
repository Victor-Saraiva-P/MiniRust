package br.edu.ufape.minirust.diagnostics;

import java.util.List;

public record Diagnostic(Phase phase, int line, int column, String message,
                         String found, List<String> expected, String context) {
    public enum Phase { LEXICAL, SYNTAX }

    public Diagnostic {
        expected = List.copyOf(expected);
    }
}
