package br.edu.ufape.minirust.lexer;

import br.edu.ufape.minirust.diagnostics.Diagnostic;
import br.edu.ufape.minirust.symbols.Symbol;
import java.util.List;

public record LexicalResult(List<Token> tokens, List<Symbol> symbols, List<Diagnostic> diagnostics) {
    public LexicalResult {
        tokens = List.copyOf(tokens);
        symbols = List.copyOf(symbols);
        diagnostics = List.copyOf(diagnostics);
    }
    public boolean success() { return diagnostics.isEmpty(); }
}
