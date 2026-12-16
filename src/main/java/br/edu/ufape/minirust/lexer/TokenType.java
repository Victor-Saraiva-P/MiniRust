package br.edu.ufape.minirust.lexer;

import lombok.Getter;
import java.util.regex.Pattern;

@Getter
public enum TokenType {
    FN("fn"), LET("let"), I32("i32"), BOOL("bool"), IF("if"), ELSE("else"),
    WHILE("while"), RETURN("return"), BREAK("break"), CONTINUE("continue"),
    TRUE("true"), FALSE("false"), PRINTLN("println!"),
    LPAREN("("), RPAREN(")"), LBRACE("{"), RBRACE("}"), COMMA(","), COLON(":"),
    SEMICOLON(";"), ARROW("->"), ASSIGN("="), EQ("=="), NE("!="),
    GT(">"), GE(">="), LT("<"), LE("<="), PLUS("+"), MINUS("-"), STAR("*"), SLASH("/"),
    NUM("NUM", Pattern.compile("[0-9]+")),
    FORMATO("FORMATO", Pattern.compile(Pattern.quote("\"{}\""))),
    EOF("$", null),
    MUT("mut"),
    // IDENT fica por último para que palavras-chave tenham prioridade em empates.
    IDENT("IDENT", Pattern.compile("[A-Za-z][A-Za-z0-9_]*"));

    private final String grammarSymbol;
    private final Pattern pattern;

    TokenType(String grammarSymbol) {
        this(grammarSymbol, Pattern.compile(Pattern.quote(grammarSymbol)));
    }

    TokenType(String grammarSymbol, Pattern pattern) {
        this.grammarSymbol = grammarSymbol;
        this.pattern = pattern;
    }

    public boolean isLiteral() {
        return this != IDENT && this != NUM && this != FORMATO && this != EOF;
    }
}
