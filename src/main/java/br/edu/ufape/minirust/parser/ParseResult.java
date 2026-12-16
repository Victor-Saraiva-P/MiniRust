package br.edu.ufape.minirust.parser;

import br.edu.ufape.minirust.diagnostics.Diagnostic;
import java.util.List;

public record ParseResult(DerivationTreeNode root, List<Diagnostic> diagnostics, List<TraceStep> trace) {
    public ParseResult {
        diagnostics = List.copyOf(diagnostics);
        trace = List.copyOf(trace);
    }

    public boolean success() { return diagnostics.isEmpty(); }
}
