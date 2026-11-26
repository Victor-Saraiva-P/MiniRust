package br.edu.ufape.minirust.grammar;

import java.util.*;

public record Grammar(String start, List<Production> productions, Set<String> nonTerminals) {
    public static final String EPSILON = "ε";
    public static final String EOF = "$";

    public Grammar(String start, List<Production> productions) {
        this(start, productions, collectNonTerminals(productions));
    }

    public Grammar {
        productions = List.copyOf(productions);
        nonTerminals = Collections.unmodifiableSet(new LinkedHashSet<>(nonTerminals));
        if (!nonTerminals.contains(start)) throw new IllegalArgumentException("Símbolo inicial inexistente: " + start);
        for (Production production : productions) {
            for (String symbol : production.right()) {
                if (symbol.matches("<[A-Za-z_][A-Za-z0-9_]*>") && !nonTerminals.contains(symbol)) {
                    throw new IllegalArgumentException("Não terminal não definido: " + symbol);
                }
            }
        }
    }

    private static Set<String> collectNonTerminals(List<Production> productions) {
        Set<String> result = new LinkedHashSet<>();
        productions.forEach(p -> result.add(p.left()));
        return result;
    }

    public boolean isNonTerminal(String symbol) { return nonTerminals.contains(symbol); }

    public Set<String> terminals() {
        Set<String> result = new LinkedHashSet<>();
        productions.forEach(p -> p.right().stream().filter(s -> !isNonTerminal(s)).forEach(result::add));
        result.add(EOF);
        return Collections.unmodifiableSet(result);
    }
}
