package br.edu.ufape.minirust;

import br.edu.ufape.minirust.lexer.Token;
import br.edu.ufape.minirust.parser.DerivationTreeNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ParserTest {
    @ParameterizedTest
    @ValueSource(strings = {"let x: i32 = 1;", "let x: bool = false;", "x = 3;",
            "f();", "f(1, true);", "if x == 1 {} else {}", "if true {}",
            "while x < 3 { break; continue; }", "return x;", "println!(\"{}\", x);",
            "println!(\"{}\", 42);", "println!(\"{}\", true);", "println!(\"{}\", false);",
            "let n: i32 = 2 + 3 * 4 - 6 / 2;", "let n: i32 = (2 + 3) * f(4);",
            "let b: bool = a == b;", "let b: bool = a != b;", "let b: bool = a > b;",
            "let b: bool = a >= b;", "let b: bool = a < b;", "let b: bool = a <= b;"})
    void acceptsEveryCommandAndOperator(String command) {
        assertTrue(TestSupport.COMPILER.compile(TestSupport.program(command), false).success(), command);
    }

    @ParameterizedTest
    @ValueSource(strings = {"fn f() {}", "fn f(a: i32) {}", "fn f() -> bool { return true; }",
            "fn f(a: i32, b: bool) -> i32 { return a; } fn g() { f(1, true); }"})
    void acceptsFunctionsAndProcedures(String source) {
        assertTrue(TestSupport.COMPILER.compile(source, false).success());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "fn f() {", "fn f() {} 123", "fn f(,) {}", "fn f(a: i32,) {}",
            "fn f() { let x: i32; }", "fn f() { let x = 1; }",
            "fn f() { let x: i32 = -1; }", "fn f() { let mut x: i32 = 1; }",
            "fn f() { if a < b < c {} }", "fn f() { if a {} else if b {} }",
            "fn f() { println!(\"{}\", 1+2); }", "fn f() { println!(\"{}\", x, y); }",
            "fn f() -> i32 { 10 }", "fn f() { return; }", "fn f() { f(1,); }",
            "fn f() { let 2idade: i32 = 0; }", "fn if() {}"})
    void rejectsInvalidSyntax(String source) {
        var result = TestSupport.COMPILER.compile(source, false);
        assertTrue(result.lexical().success(), source);
        assertFalse(result.syntax().orElseThrow().success(), source);
    }

    @Test void derivationTreePreservesAllTokensAndEpsilon() {
        var result = TestSupport.COMPILER.compile("fn f() {}", true);
        var root = result.syntax().orElseThrow().root();
        List<Token> leaves = new ArrayList<>();
        collect(root, leaves);
        assertEquals(result.lexical().tokens().subList(0, result.lexical().tokens().size() - 1), leaves);
        assertTrue(contains(root, "ε"));
        assertEquals("<programa>", root.getSymbol());
        assertEquals("Aceitar", result.syntax().orElseThrow().trace().getLast().action());
    }

    private void collect(DerivationTreeNode node, List<Token> tokens) {
        if (node.getToken() != null) tokens.add(node.getToken());
        node.getChildren().forEach(child -> collect(child, tokens));
    }

    private boolean contains(DerivationTreeNode node, String symbol) {
        return node.getSymbol().equals(symbol) || node.getChildren().stream().anyMatch(c -> contains(c, symbol));
    }
}
