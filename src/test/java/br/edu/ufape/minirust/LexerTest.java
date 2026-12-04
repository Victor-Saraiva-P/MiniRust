package br.edu.ufape.minirust;

import br.edu.ufape.minirust.lexer.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LexerTest {
    private final Lexer lexer = new Lexer();

    @Test void maximalMunchAndKeywords() {
        var result = lexer.analyze("if ifElse i32 i32x Let println! >= > <= < == = != -> - / *");
        assertTrue(result.success());
        assertEquals(List.of(TokenType.IF, TokenType.IDENT, TokenType.I32, TokenType.IDENT,
                TokenType.IDENT, TokenType.PRINTLN, TokenType.GE, TokenType.GT, TokenType.LE,
                TokenType.LT, TokenType.EQ, TokenType.ASSIGN, TokenType.NE, TokenType.ARROW,
                TokenType.MINUS, TokenType.SLASH, TokenType.STAR, TokenType.EOF),
                result.tokens().stream().map(Token::type).toList());
    }

    @Test void commentsAndPositions() {
        var result = lexer.analyze("// a\r\n/* x\ny */\tlet x: i32 = 1;\r");
        assertTrue(result.success());
        assertEquals(new Token(TokenType.LET, "let", 3, 6), result.tokens().getFirst());
        assertEquals(new Token(TokenType.EOF, "", 4, 1), result.tokens().getLast());
    }

    @Test void formatAndArbitraryNumber() {
        var result = lexer.analyze("\"{}\" 9999999999999999999999999999");
        assertTrue(result.success());
        assertEquals(TokenType.FORMATO, result.tokens().getFirst().type());
        assertEquals("9999999999999999999999999999", result.tokens().get(1).lexeme());
    }

    @ParameterizedTest
    @ValueSource(strings = {"_idade", "variável", "@", "!", "\"texto\"", "/* sem fim", "$"})
    void invalidLexemes(String source) {
        assertFalse(lexer.analyze(source).success());
    }

    @Test void longUnterminatedComment() {
        var result = lexer.analyze("/*" + "x".repeat(100_000));
        assertEquals(1, result.diagnostics().size());
        assertEquals(100_003, result.tokens().getLast().column());
    }

    @Test void eofPositionAfterUnterminatedMultilineComment() {
        var result = lexer.analyze("let\r\n/* a\r\nb\n\uD83D\uDE00");
        assertEquals(1, result.diagnostics().size());
        assertEquals(2, result.diagnostics().getFirst().line());
        assertEquals(1, result.diagnostics().getFirst().column());
        assertEquals(new Token(TokenType.EOF, "", 4, 2), result.tokens().getLast());
    }

    @Test void positionsAfterSupplementaryCharacter() {
        var result = lexer.analyze("/* \uD83D\uDE00 */x");
        assertTrue(result.success());
        assertEquals(new Token(TokenType.IDENT, "x", 1, 8), result.tokens().getFirst());
        assertEquals(new Token(TokenType.EOF, "", 1, 9), result.tokens().getLast());
    }

    @Test void lexicalRecovery() {
        var result = lexer.analyze("@ # let");
        assertEquals(2, result.diagnostics().size());
        assertEquals(TokenType.LET, result.tokens().getFirst().type());
    }

    @Test void nonNestedComments() {
        var result = lexer.analyze("/* a /* b */ let");
        assertTrue(result.success());
        assertEquals(TokenType.LET, result.tokens().getFirst().type());
    }
}
