package br.edu.ufape.minirust.cli;

import br.edu.ufape.minirust.CompilationResult;
import br.edu.ufape.minirust.diagnostics.Diagnostic;
import br.edu.ufape.minirust.diagnostics.DiagnosticFormatter;
import br.edu.ufape.minirust.grammar.FirstSet;
import br.edu.ufape.minirust.grammar.FollowSet;
import br.edu.ufape.minirust.grammar.ParsingTable;
import br.edu.ufape.minirust.lexer.LexicalResult;
import br.edu.ufape.minirust.parser.ParseResult;

import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class CliOutput {
    private final PrintStream out;
    private final PrintStream err;

    CliOutput(PrintStream out, PrintStream err) {
        this.out = out;
        this.err = err;
    }

    void printGrammar(CliOptions options, FirstSet first, FollowSet follow, ParsingTable table) {
        if (options.has("--first")) printSets("FIRST", first.all());
        if (options.has("--follow")) printSets("FOLLOW", follow.all());
        if (options.has("--table")) {
            out.println("Tabela sintática LL(1) — células preenchidas:");
            table.all().forEach((nonTerminal, row) -> row.forEach((terminal, production) ->
                    out.println("M[" + nonTerminal + ", " + terminal + "] = " + production)));
        }
    }

    void printResult(CliOptions options, String source, CompilationResult result) {
        LexicalResult lexical = result.lexical();
        if (options.has("--tokens")) printTokens(lexical);
        if (options.has("--symbols")) printSymbols(lexical);
        printDiagnostics(options.file(), source, lexical.diagnostics());

        if (result.syntax().isEmpty()) {
            err.println("Análise sintática não iniciada devido a erros léxicos.");
            return;
        }

        out.println("Análise léxica concluída com sucesso.");
        printSyntax(options, source, result.syntax().orElseThrow());
    }

    private void printTokens(LexicalResult lexical) {
        out.println("Tokens:");
        lexical.tokens().forEach(t -> out.printf("%-14s %-20s %d:%d%n",
                t.type(), t.lexeme().isEmpty() ? "$" : t.lexeme(), t.line(), t.column()));
    }

    private void printSymbols(LexicalResult lexical) {
        out.println("Tabela de símbolos (identificadores):");
        lexical.symbols().forEach(s -> out.printf("%d  %s  %s%n", s.id(), s.name(),
                String.join(", ", s.occurrences().stream().map(o -> o.line() + ":" + o.column()).toList())));
    }

    private void printSyntax(CliOptions options, String source, ParseResult syntax) {
        if (options.has("--trace")) {
            out.println("Rastreamento (topo da pilha à esquerda):");
            syntax.trace().forEach(t -> out.printf("%d | %s | %s | %s%n",
                    t.step(), t.stack(), t.lookahead(), t.action()));
        }
        if (options.has("--derivation-tree")) {
            out.println(syntax.success() ? "Árvore de derivação:" : "Árvore de derivação parcial (contém recuperação de erros):");
            DerivationTreePrinter.print(syntax.root(), out);
        }
        printDiagnostics(options.file(), source, syntax.diagnostics());

        if (syntax.success()) {
            out.println("Análise sintática concluída com sucesso.");
        } else {
            err.println("Análise sintática concluída com erros.");
        }
    }

    private void printDiagnostics(String file, String source, List<Diagnostic> diagnostics) {
        for (Diagnostic diagnostic : diagnostics) {
            err.println(DiagnosticFormatter.format(file, source, diagnostic));
        }
    }

    private void printSets(String name, Map<String, Set<String>> sets) {
        sets.forEach((symbol, values) -> out.println(name + "(" + symbol + ") = {" + String.join(", ", values) + "}"));
    }

    static void printHelp(PrintStream out) {
        out.println("Uso: java -jar target/minirust.jar <arquivo.mr> [opções]");
        out.println("--tokens   Exibe os tokens\n--symbols  Exibe a tabela de símbolos");
        out.println("--first    Exibe FIRST\n--follow   Exibe FOLLOW\n--table    Exibe a tabela LL(1)");
        out.println("--trace    Rastreia o parser\n--derivation-tree  Exibe a árvore de derivação (--cst é um alias)\n--help     Exibe esta ajuda");
    }
}
