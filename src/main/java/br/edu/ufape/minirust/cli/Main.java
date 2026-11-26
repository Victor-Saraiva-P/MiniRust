package br.edu.ufape.minirust.cli;

import br.edu.ufape.minirust.Compiler;
import br.edu.ufape.minirust.diagnostics.DiagnosticFormatter;
import br.edu.ufape.minirust.grammar.*;
import br.edu.ufape.minirust.lexer.Lexer;
import br.edu.ufape.minirust.parser.Parser;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Main {
    private static final Set<String> OPTIONS = Set.of("--tokens", "--symbols", "--first", "--follow",
            "--table", "--trace", "--cst", "--help");

    public static void main(String[] args) { System.exit(run(args, System.out, System.err)); }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        Set<String> flags = new HashSet<>();
        String file = null;
        for (String arg : args) {
            if (OPTIONS.contains(arg)) flags.add(arg);
            else if (arg.startsWith("-") || file != null) {
                err.println("Argumento inválido: " + arg);
                return 2;
            } else file = arg;
        }
        if (flags.contains("--help")) { help(out); return 0; }
        if (file == null) { help(err); return 2; }
        try {
            String source = Files.readString(Path.of(file));
            // Composition Root: configuração explícita, sem container de IoC.
            Grammar grammar = new GrammarLoader().loadDefault();
            FirstSet first = new FirstSet(grammar);
            FollowSet follow = new FollowSet(grammar, first);
            ParsingTable table = new ParsingTable(grammar, first, follow);
            Compiler compiler = new Compiler(new Lexer(), new Parser(grammar, first, follow, table));
            var result = compiler.compile(source, flags.contains("--trace"));
            if (flags.contains("--first")) printSets("FIRST", first.all(), out);
            if (flags.contains("--follow")) printSets("FOLLOW", follow.all(), out);
            if (flags.contains("--table")) {
                out.println("Tabela sintática LL(1) — células preenchidas:");
                table.all().forEach((nonTerminal, row) -> row.forEach((terminal, production) ->
                        out.println("M[" + nonTerminal + ", " + terminal + "] = " + production)));
            }
            if (flags.contains("--tokens")) {
                out.println("Tokens:");
                result.lexical().tokens().forEach(t -> out.printf("%-14s %-20s %d:%d%n",
                        t.type(), t.lexeme().isEmpty() ? "$" : t.lexeme(), t.line(), t.column()));
            }
            if (flags.contains("--symbols")) {
                out.println("Tabela de símbolos (identificadores):");
                result.lexical().symbols().forEach(s -> out.printf("%d  %s  %s%n", s.id(), s.name(),
                        String.join(", ", s.occurrences().stream().map(o -> o.line() + ":" + o.column()).toList())));
            }
            for (var error : result.lexical().diagnostics()) err.println(DiagnosticFormatter.format(file, source, error));
            if (result.syntax().isEmpty()) {
                err.println("Análise sintática não iniciada devido a erros léxicos.");
                return 1;
            }
            out.println("Análise léxica concluída com sucesso.");
            var syntax = result.syntax().orElseThrow();
            if (flags.contains("--trace")) {
                out.println("Rastreamento (topo da pilha à esquerda):");
                syntax.trace().forEach(t -> out.printf("%d | %s | %s | %s%n", t.step(), t.stack(), t.lookahead(), t.action()));
            }
            if (flags.contains("--cst")) {
                out.println(syntax.success() ? "CST:" : "CST parcial (contém recuperação de erros):");
                CstPrinter.print(syntax.root(), out);
            }
            for (var error : syntax.diagnostics()) err.println(DiagnosticFormatter.format(file, source, error));
            if (!syntax.success()) { err.println("Análise sintática concluída com erros."); return 1; }
            out.println("Análise sintática concluída com sucesso.");
            return 0;
        } catch (IOException | IllegalArgumentException exception) {
            err.println("Falha de execução: " + exception.getMessage());
            return 2;
        }
    }

    private static void printSets(String name, Map<String, Set<String>> sets, PrintStream out) {
        sets.forEach((symbol, values) -> out.println(name + "(" + symbol + ") = {" + String.join(", ", values) + "}"));
    }

    private static void help(PrintStream out) {
        out.println("Uso: java -jar target/minirust.jar <arquivo.mr> [opções]");
        out.println("--tokens   Exibe os tokens\n--symbols  Exibe a tabela de símbolos");
        out.println("--first    Exibe FIRST\n--follow   Exibe FOLLOW\n--table    Exibe a tabela LL(1)");
        out.println("--trace    Rastreia o parser\n--cst      Exibe a CST\n--help     Exibe esta ajuda");
    }
}
