package br.edu.ufape.minirust;

import br.edu.ufape.minirust.lexer.Lexer;
import br.edu.ufape.minirust.parser.Parser;
import lombok.RequiredArgsConstructor;
import java.util.Optional;

@RequiredArgsConstructor
public final class Compiler {
    private final Lexer lexer;
    private final Parser parser;

    public CompilationResult compile(String source, boolean trace) {
        var lexical = lexer.analyze(source);
        var syntax = lexical.success() ? Optional.of(parser.parse(lexical.tokens(), trace))
                : Optional.<br.edu.ufape.minirust.parser.ParseResult>empty();
        return new CompilationResult(lexical, syntax);
    }
}
