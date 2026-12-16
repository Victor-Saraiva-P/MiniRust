package br.edu.ufape.minirust.parser;

import br.edu.ufape.minirust.diagnostics.Diagnostic;
import br.edu.ufape.minirust.grammar.*;
import br.edu.ufape.minirust.lexer.*;
import lombok.RequiredArgsConstructor;
import java.util.*;

@RequiredArgsConstructor
public final class Parser {
    private final Grammar grammar;
    private final FirstSet first;
    private final FollowSet follow;
    private final ParsingTable table;
    private record Frame(String symbol, DerivationTreeNode node) {}

    public ParseResult parse(List<Token> tokens, boolean tracing) {
        if (tokens.isEmpty() || tokens.getLast().type() != TokenType.EOF ||
                tokens.subList(0, tokens.size() - 1).stream().anyMatch(t -> t.type() == TokenType.EOF)) {
            throw new IllegalArgumentException("A entrada deve terminar com exatamente um EOF.");
        }
        DerivationTreeNode root = new DerivationTreeNode(grammar.start());
        Stack<Frame> stack = new Stack<>();
        stack.push(new Frame(Grammar.EOF, null));
        stack.push(new Frame(grammar.start(), root));
        List<Diagnostic> errors = new ArrayList<>();
        List<TraceStep> trace = new ArrayList<>();
        int cursor = 0;
        int lastErrorCursor = -1;
        boolean lastErrorNullable = false;
        while (!stack.isEmpty()) {
            Frame top = stack.peek();
            Token token = tokens.get(cursor);
            String lookahead = token.type().getGrammarSymbol();
            String symbol = top.symbol();
            if (!grammar.isNonTerminal(symbol) && symbol.equals(lookahead)) {
                String action = symbol.equals(Grammar.EOF)
                        ? (errors.isEmpty() ? "Aceitar" : "Fim da análise com erros")
                        : "Consumir " + symbol;
                log(trace, tracing, stack, token, action);
                stack.pop();
                if (top.node() != null) top.node().match(token);
                cursor++;
                continue;
            }
            boolean nonTerminal = grammar.isNonTerminal(symbol);
            Production production = nonTerminal ? table.lookup(symbol, lookahead) : null;
            if (production != null) {
                log(trace, tracing, stack, token, production.toString());
                stack.pop();
                if (production.right().isEmpty()) top.node().add(new DerivationTreeNode(Grammar.EPSILON));
                List<Frame> children = new ArrayList<>();
                for (String childSymbol : production.right()) {
                    DerivationTreeNode child = new DerivationTreeNode(childSymbol);
                    top.node().add(child);
                    children.add(new Frame(childSymbol, child));
                }
                // O primeiro símbolo da produção deve ficar no topo da pilha.
                for (int i = children.size() - 1; i >= 0; i--) stack.push(children.get(i));
                continue;
            }
            Set<String> expected = nonTerminal ? table.expected(symbol) : Set.of(symbol);
            Diagnostic diagnostic = new Diagnostic(Diagnostic.Phase.SYNTAX, token.line(), token.column(),
                    "Token inesperado.", display(token), List.copyOf(expected), symbol);
            boolean nullable = nonTerminal && first.of(symbol).contains(Grammar.EPSILON);
            // Evita cascatas na mesma posição, privilegiando um símbolo obrigatório
            // quando a recuperação atravessou apenas produções opcionais.
            if (cursor != lastErrorCursor) {
                errors.add(diagnostic);
                lastErrorCursor = cursor;
                lastErrorNullable = nullable;
            } else if (lastErrorNullable && !nullable) {
                errors.set(errors.size() - 1, diagnostic);
                lastErrorNullable = false;
            }
            // Modo pânico: sincroniza com FOLLOW ou com o restante da pilha.
            // Cada passo consome um token ou remove um símbolo: há progresso até EOF.
            List<Frame> framesBelowTop = fromTopToBottom(stack).stream().skip(1).toList();
            Set<String> synchronization = new LinkedHashSet<>(
                    first.ofSequence(framesBelowTop.stream().map(Frame::symbol).toList()));
            synchronization.remove(Grammar.EPSILON);
            if (nonTerminal) synchronization.addAll(follow.of(symbol));
            // Também preserva um token que pode iniciar uma construção mais adiante na pilha,
            // por exemplo, o próximo comando após um ponto e vírgula ausente.
            framesBelowTop.stream().map(Frame::symbol).forEach(s -> {
                if (grammar.isNonTerminal(s)) synchronization.addAll(table.expected(s));
                else synchronization.add(s);
            });
            synchronization.add(Grammar.EOF);
            if (top.node() != null) top.node().markRecovered();
            while (!expected.contains(lookahead) && !synchronization.contains(lookahead)) {
                log(trace, tracing, stack, tokens.get(cursor), "Recuperação: descartar token");
                token = tokens.get(++cursor);
                lookahead = token.type().getGrammarSymbol();
            }
            if (!expected.contains(lookahead)) {
                log(trace, tracing, stack, token, "Recuperação: desempilhar " + symbol);
                stack.pop();
            }
        }
        return new ParseResult(root, errors, trace);
    }

    private void log(List<TraceStep> trace, boolean enabled, Stack<Frame> stack, Token token, String action) {
        if (enabled) trace.add(new TraceStep(trace.size() + 1,
                fromTopToBottom(stack).stream().map(Frame::symbol).toList(), display(token), action));
    }

    private List<Frame> fromTopToBottom(Stack<Frame> stack) {
        List<Frame> frames = new ArrayList<>();

        // Stack itera da base ao topo; invertemos para obter o topo primeiro.
        for (int i = stack.size() - 1; i >= 0; i--) {
            frames.add(stack.get(i));
        }

        return frames;
    }

    private String display(Token token) {
        return token.type() == TokenType.EOF ? Grammar.EOF : token.lexeme();
    }
}
