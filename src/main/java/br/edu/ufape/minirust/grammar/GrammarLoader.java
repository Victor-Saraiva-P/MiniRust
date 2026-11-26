package br.edu.ufape.minirust.grammar;

import br.edu.ufape.minirust.lexer.TokenType;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

public final class GrammarLoader {
    private static final Pattern HEADER = Pattern.compile("(<[A-Za-z_][A-Za-z0-9_]*>)\\s*::=\\s*(.*)");
    private static final Pattern SYMBOL = Pattern.compile("\"([^\"]+)\"|<[A-Za-z_][A-Za-z0-9_]*>|[A-Z][A-Z0-9_]*|ε|\\|");
    private static final Set<String> LITERALS = new HashSet<>();
    private static final Set<String> CATEGORIES = new HashSet<>();
    static {
        for (TokenType token : TokenType.values()) {
            if (token.isLiteral()) LITERALS.add(token.getGrammarSymbol());
            else if (token != TokenType.EOF) CATEGORIES.add(token.getGrammarSymbol());
        }
    }

    public Grammar loadDefault() throws IOException {
        try (InputStream input = GrammarLoader.class.getResourceAsStream("/GRAMMAR.md")) {
            if (input == null) throw new IOException("GRAMMAR.md não encontrado no classpath.");
            return load(new String(input.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    public Grammar load(String markdown) {
        boolean inBnf = false, found = false;
        List<Production> productions = new ArrayList<>();
        String left = null;
        for (String raw : markdown.split("\\R")) {
            String line = raw.strip();
            if (line.equals("```bnf")) { inBnf = true; found = true; left = null; continue; }
            if (line.equals("```") && inBnf) { inBnf = false; continue; }
            if (!inBnf || line.isBlank()) continue;
            var header = HEADER.matcher(line);
            if (header.matches()) {
                left = header.group(1);
                parseAlternatives(left, header.group(2), productions);
            } else if (line.startsWith("|") && left != null) {
                parseAlternatives(left, line.substring(1), productions);
            } else throw new IllegalArgumentException("Produção BNF inválida: " + line);
        }
        if (!found || inBnf || productions.isEmpty()) throw new IllegalArgumentException("Bloco BNF ausente, vazio ou não terminado.");
        return new Grammar(productions.getFirst().left(), productions);
    }

    private void parseAlternatives(String left, String text, List<Production> output) {
        var matcher = SYMBOL.matcher(text);
        List<String> right = new ArrayList<>();
        int offset = 0;
        while (matcher.find()) {
            if (!text.substring(offset, matcher.start()).isBlank()) throw invalid(text);
            offset = matcher.end();
            String symbol = matcher.group();
            if (symbol.equals("|")) {
                add(left, right, output);
                right = new ArrayList<>();
            } else if (matcher.group(1) != null) {
                String literal = matcher.group(1);
                if (!LITERALS.contains(literal)) throw invalid("Terminal desconhecido: " + literal);
                right.add(literal);
            } else {
                if (!symbol.startsWith("<") && !symbol.equals(Grammar.EPSILON) && !CATEGORIES.contains(symbol))
                    throw invalid("Categoria desconhecida: " + symbol);
                right.add(symbol);
            }
        }
        if (!text.substring(offset).isBlank()) throw invalid(text);
        add(left, right, output);
    }

    private void add(String left, List<String> right, List<Production> output) {
        if (right.isEmpty() || (right.contains(Grammar.EPSILON) && right.size() != 1))
            throw invalid("Alternativa vazia ou ε combinado com outros símbolos: " + left);
        output.add(new Production(left, right.equals(List.of(Grammar.EPSILON)) ? List.of() : right));
    }

    private IllegalArgumentException invalid(String text) {
        return new IllegalArgumentException("BNF inválida: " + text);
    }
}
