package br.edu.ufape.minirust;

import br.edu.ufape.minirust.lexer.Lexer;
import br.edu.ufape.minirust.lexer.LexicalResult;
import br.edu.ufape.minirust.parser.ParseResult;
import br.edu.ufape.minirust.parser.Parser;
import lombok.RequiredArgsConstructor;
import java.util.Optional;

@RequiredArgsConstructor
public final class Compiler {
    private final Lexer lexer;
    private final Parser parser;

    public CompilationResult compile(String source, boolean trace) {
        LexicalResult lexical = lexer.analyze(source);

        if (!lexical.success()) {
            return new CompilationResult(lexical, Optional.empty());
        }

        ParseResult syntax = parser.parse(lexical.tokens(), trace);
        return new CompilationResult(lexical, Optional.of(syntax));
    }
}
