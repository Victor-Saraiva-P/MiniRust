package br.edu.ufape.minirust.parser;

import br.edu.ufape.minirust.lexer.Token;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public final class DerivationTreeNode {
    private final String symbol;
    private final List<DerivationTreeNode> children = new ArrayList<>();
    private Token token;
    private boolean recovered;

    public List<DerivationTreeNode> getChildren() { return List.copyOf(children); }
    void add(DerivationTreeNode child) { children.add(child); }
    void match(Token token) { this.token = token; }
    void markRecovered() { recovered = true; }
}
