package br.edu.ufape.minirust.lexer;

import br.edu.ufape.minirust.diagnostics.Diagnostic;
import br.edu.ufape.minirust.symbols.SymbolTable;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Lexer {
    private record Rule(TokenType type, Pattern pattern) {}
    private record Position(int line, int column) {}
    private static final Pattern WHITESPACE = Pattern.compile("[ \\t\\r\\n]+");
    private static final Pattern LINE_COMMENT = Pattern.compile("//[^\\r\\n]*");
    private static final Pattern BLOCK_COMMENT = Pattern.compile("/\\*[\\s\\S]*?\\*/");
    private static final Pattern INVALID_STRING = Pattern.compile("\"[^\"\\r\\n]*(?:\"|(?=\\r|\\n|\\z))");
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z][A-Za-z0-9_]*");
    private static final Pattern NUMBER = Pattern.compile("[0-9]+");
    private static final Pattern PRINT_FORMAT = Pattern.compile(Pattern.quote("\"{}\""));

    private static final List<Rule> RULES = rules();

    private static List<Rule> rules() {
        List<Rule> rules = new ArrayList<>();
        rules.add(new Rule(null, WHITESPACE));
        rules.add(new Rule(null, LINE_COMMENT));
        rules.add(new Rule(null, BLOCK_COMMENT));
        // Em empate, palavras-chave têm prioridade sobre IDENT.
        for (TokenType type : TokenType.values()) {
            if (type.isLiteral()) rules.add(new Rule(type, Pattern.compile(Pattern.quote(type.getGrammarSymbol()))));
        }
        // Padrões próprios, após as palavras-chave para preservar a prioridade em empates.
        rules.add(new Rule(TokenType.IDENT, IDENTIFIER));
        rules.add(new Rule(TokenType.NUM, NUMBER));
        rules.add(new Rule(TokenType.FORMATO, PRINT_FORMAT));
        return List.copyOf(rules);
    }

    public LexicalResult analyze(String source) {
        List<Token> tokens = new ArrayList<>();
        List<Diagnostic> diagnostics = new ArrayList<>();
        SymbolTable symbols = new SymbolTable();
        int offset = 0;
        Position position = new Position(1, 1);
        while (offset < source.length()) {
            Rule best = null;
            int length = 0;
            // Verifica primeiro para não reconhecer um comentário não terminado como operadores / e *.
            if (source.startsWith("/*", offset) &&
                    !BLOCK_COMMENT.matcher(source).region(offset, source.length()).lookingAt()) {
                diagnostics.add(error(position.line(), position.column(), "Comentário de bloco não terminado.", "/*"));
                break;
            }
            // Maximal munch: todos os padrões começam exatamente no cursor.
            for (Rule rule : RULES) {
                Pattern pattern = rule.pattern();
                Matcher matcher = pattern.matcher(source);

                matcher.region(offset, source.length());

                boolean matches = matcher.lookingAt();

                if (matches) {
                    int start = offset;
                    int end = matcher.end();

                    String matchedLexeme = source.substring(start, end);
                    int matchedLength = end - start;

                    if (matchedLength > length) {
                        best = rule;
                        length = matchedLength;
                    }
                }
            }
            if (best == null) {
                var invalidString = INVALID_STRING.matcher(source).region(offset, source.length());
                boolean string = source.charAt(offset) == '"' && invalidString.lookingAt();
                length = string ? invalidString.end() - offset : Character.charCount(source.codePointAt(offset));
                String invalid = source.substring(offset, offset + length);
                diagnostics.add(error(position.line(), position.column(),
                        string ? "Formato de impressão inválido; somente \"{}\" é permitido." : "Caractere inválido.",
                        invalid));
            } else if (best.type() != null) {
                Token token = new Token(best.type(), source.substring(offset, offset + length),
                        position.line(), position.column());
                tokens.add(token);
                symbols.register(token);
            }
            position = advancePosition(source, offset, offset + length, position);
            offset += length;
        }
        // Mesmo em caso de erro léxico, o EOF representa o fim real do texto.
        position = advancePosition(source, offset, source.length(), position);
        tokens.add(new Token(TokenType.EOF, "", position.line(), position.column()));
        return new LexicalResult(tokens, symbols.entries(), diagnostics);
    }

    private Position advancePosition(String source, int start, int end, Position position) {
        int line = position.line();
        int column = position.column();
        for (int i = start; i < end; i++) {
            char c = source.charAt(i);
            if (c == '\r') { line++; column = 1; }
            else if (c == '\n') {
                if (i == 0 || source.charAt(i - 1) != '\r') line++;
                column = 1;
            } else if (!Character.isLowSurrogate(c)) column++;
        }
        return new Position(line, column);
    }

    private Diagnostic error(int line, int column, String message, String found) {
        return new Diagnostic(Diagnostic.Phase.LEXICAL, line, column, message, found, List.of(), null);
    }
}
