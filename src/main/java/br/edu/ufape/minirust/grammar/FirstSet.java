package br.edu.ufape.minirust.grammar;

import java.util.*;

public final class FirstSet {
    private final Map<String, Set<String>> sets = new LinkedHashMap<>();

    public FirstSet(Grammar grammar) {
        grammar.nonTerminals().forEach(symbol -> sets.put(symbol, new LinkedHashSet<>()));
        // Ponto fixo: propaga terminais e ε até que nenhuma produção acrescente elementos.
        boolean changed;
        do {
            changed = false;
            for (Production production : grammar.productions()) {
                changed |= sets.get(production.left()).addAll(ofSequence(production.right()));
            }
        } while (changed);
    }

    public Set<String> of(String symbol) {
        return sets.containsKey(symbol) ? Collections.unmodifiableSet(sets.get(symbol)) : Set.of(symbol);
    }

    public Set<String> ofSequence(List<String> sequence) {
        Set<String> result = new LinkedHashSet<>();
        for (String symbol : sequence) {
            Set<String> first = of(symbol);
            first.stream().filter(s -> !s.equals(Grammar.EPSILON)).forEach(result::add);
            if (!first.contains(Grammar.EPSILON)) return Collections.unmodifiableSet(result);
        }
        result.add(Grammar.EPSILON);
        return Collections.unmodifiableSet(result);
    }

    public Map<String, Set<String>> all() {
        Map<String, Set<String>> result = new LinkedHashMap<>();
        sets.forEach((symbol, values) -> result.put(symbol, Collections.unmodifiableSet(values)));
        return Collections.unmodifiableMap(result);
    }
}
