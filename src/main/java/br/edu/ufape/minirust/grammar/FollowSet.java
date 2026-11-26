package br.edu.ufape.minirust.grammar;

import java.util.*;

public final class FollowSet {
    private final Map<String, Set<String>> sets = new LinkedHashMap<>();

    public FollowSet(Grammar grammar, FirstSet first) {
        grammar.nonTerminals().forEach(symbol -> sets.put(symbol, new LinkedHashSet<>()));
        sets.get(grammar.start()).add(Grammar.EOF);
        // A -> α B β: FIRST(β) sem ε entra em FOLLOW(B).
        // Se β é anulável, FOLLOW(A) também entra em FOLLOW(B).
        boolean changed;
        do {
            changed = false;
            for (Production production : grammar.productions()) {
                List<String> right = production.right();
                for (int i = 0; i < right.size(); i++) {
                    String symbol = right.get(i);
                    if (!grammar.isNonTerminal(symbol)) continue;
                    Set<String> suffix = first.ofSequence(right.subList(i + 1, right.size()));
                    for (String value : suffix) {
                        if (!value.equals(Grammar.EPSILON)) changed |= sets.get(symbol).add(value);
                    }
                    if (suffix.contains(Grammar.EPSILON)) changed |= sets.get(symbol).addAll(sets.get(production.left()));
                }
            }
        } while (changed);
    }

    public Set<String> of(String symbol) {
        return Collections.unmodifiableSet(sets.get(symbol));
    }

    public Map<String, Set<String>> all() {
        Map<String, Set<String>> result = new LinkedHashMap<>();
        sets.forEach((symbol, values) -> result.put(symbol, Collections.unmodifiableSet(values)));
        return Collections.unmodifiableMap(result);
    }
}
