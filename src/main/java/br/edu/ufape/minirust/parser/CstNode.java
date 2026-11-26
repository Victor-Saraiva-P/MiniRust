package br.edu.ufape.minirust.parser;

import br.edu.ufape.minirust.lexer.Token;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public final class CstNode {
    private final String symbol;
    private final List<CstNode> children = new ArrayList<>();
    private Token token;
    private boolean recovered;

    public List<CstNode> getChildren() { return List.copyOf(children); }
    void add(CstNode child) { children.add(child); }
    void match(Token token) { this.token = token; }
    void markRecovered() { recovered = true; }
}
