package br.edu.ufape.minirust.grammar;

import java.util.List;

public record Production(String left, List<String> right) {
    public Production { right = List.copyOf(right); }
    @Override public String toString() {
        return left + " ::= " + (right.isEmpty() ? "ε" : String.join(" ", right));
    }
}
