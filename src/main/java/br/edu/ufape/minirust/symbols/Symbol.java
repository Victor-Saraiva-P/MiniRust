package br.edu.ufape.minirust.symbols;

import java.util.List;

public record Symbol(int id, String name, List<Occurrence> occurrences) {
    public Symbol {
        occurrences = List.copyOf(occurrences);
    }
}
