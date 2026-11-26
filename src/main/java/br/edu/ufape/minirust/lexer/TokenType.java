package br.edu.ufape.minirust.lexer;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TokenType {
    FN("fn"), LET("let"), I32("i32"), BOOL("bool"), IF("if"), ELSE("else"),
    WHILE("while"), RETURN("return"), BREAK("break"), CONTINUE("continue"),
    TRUE("true"), FALSE("false"), PRINTLN("println!"),
    IDENT("IDENT"), NUM("NUM"), FORMATO("FORMATO"),
    LPAREN("("), RPAREN(")"), LBRACE("{"), RBRACE("}"), COMMA(","), COLON(":"),
    SEMICOLON(";"), ARROW("->"), ASSIGN("="), EQ("=="), NE("!="),
    GT(">"), GE(">="), LT("<"), LE("<="), PLUS("+"), MINUS("-"), STAR("*"), SLASH("/"),
    EOF("$");

    private final String grammarSymbol;

    public boolean isLiteral() {
        return this != IDENT && this != NUM && this != FORMATO && this != EOF;
    }
}
