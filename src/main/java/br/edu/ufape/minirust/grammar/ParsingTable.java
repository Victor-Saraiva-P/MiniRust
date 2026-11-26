package br.edu.ufape.minirust.grammar;

import java.util.*;

public final class ParsingTable {
    private final Map<String, Map<String, Production>> rows = new LinkedHashMap<>();

    public ParsingTable(Grammar grammar, FirstSet first, FollowSet follow) {
        grammar.nonTerminals().forEach(s -> rows.put(s, new LinkedHashMap<>()));
        for (Production production : grammar.productions()) {
            Set<String> lookaheads = new LinkedHashSet<>(first.ofSequence(production.right()));
            if (lookaheads.remove(Grammar.EPSILON)) lookaheads.addAll(follow.of(production.left()));
            for (String terminal : lookaheads) {
                Production previous = rows.get(production.left()).putIfAbsent(terminal, production);
                if (previous != null && !previous.equals(production)) {
                    throw new IllegalArgumentException("Conflito LL(1) em M[" + production.left() + ", " + terminal
                            + "]: " + previous + " versus " + production);
                }
            }
        }
    }

    public Production lookup(String nonTerminal, String lookahead) {
        return rows.get(nonTerminal).get(lookahead);
    }

    public Set<String> expected(String nonTerminal) {
        return Collections.unmodifiableSet(rows.get(nonTerminal).keySet());
    }

    public Map<String, Map<String, Production>> all() {
        Map<String, Map<String, Production>> result = new LinkedHashMap<>();
        rows.forEach((symbol, row) -> result.put(symbol, Collections.unmodifiableMap(row)));
        return Collections.unmodifiableMap(result);
    }
}
