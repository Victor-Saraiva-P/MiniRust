package br.edu.ufape.minirust;

import br.edu.ufape.minirust.lexer.LexicalResult;
import br.edu.ufape.minirust.parser.ParseResult;
import java.util.Optional;

public record CompilationResult(LexicalResult lexical, Optional<ParseResult> syntax) {
    public boolean success() {
        return lexical.success() && syntax.map(ParseResult::success).orElse(false);
    }
}
