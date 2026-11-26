package br.edu.ufape.minirust.symbols;

import br.edu.ufape.minirust.lexer.Token;
import br.edu.ufape.minirust.lexer.TokenType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro preliminar dos identificadores encontrados pelo lexer.
 * A tabela existe nesta VA porque a coleta começa na análise léxica;
 * tipos, declarações e escopos serão tratados somente na análise semântica.
 */
public final class SymbolTable {
    private final Map<String, List<Occurrence>> entries = new LinkedHashMap<>();

    public void register(Token token) {
        if (token.type() != TokenType.IDENT) return;
        entries.computeIfAbsent(token.lexeme(), ignored -> new ArrayList<>())
                .add(new Occurrence(token.line(), token.column()));
    }

    public List<Symbol> entries() {
        List<Symbol> result = new ArrayList<>();
        entries.forEach((name, occurrences) -> result.add(new Symbol(result.size() + 1, name, occurrences)));
        return List.copyOf(result);
    }
}
