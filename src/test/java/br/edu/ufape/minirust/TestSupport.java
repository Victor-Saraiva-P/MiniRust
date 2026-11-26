package br.edu.ufape.minirust;

import br.edu.ufape.minirust.grammar.*;
import br.edu.ufape.minirust.lexer.Lexer;
import br.edu.ufape.minirust.parser.Parser;
import java.io.IOException;

final class TestSupport {
    static final Grammar GRAMMAR = load();
    static final FirstSet FIRST = new FirstSet(GRAMMAR);
    static final FollowSet FOLLOW = new FollowSet(GRAMMAR, FIRST);
    static final ParsingTable TABLE = new ParsingTable(GRAMMAR, FIRST, FOLLOW);
    static final Compiler COMPILER = new Compiler(new Lexer(), new Parser(GRAMMAR, FIRST, FOLLOW, TABLE));

    private static Grammar load() {
        try { return new GrammarLoader().loadDefault(); }
        catch (IOException e) { throw new IllegalStateException(e); }
    }

    static String program(String commands) { return "fn main() { " + commands + " }"; }
}
