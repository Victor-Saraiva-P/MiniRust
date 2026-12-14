package br.edu.ufape.minirust.cli;

import br.edu.ufape.minirust.CompilationResult;
import br.edu.ufape.minirust.Compiler;
import br.edu.ufape.minirust.grammar.FirstSet;
import br.edu.ufape.minirust.grammar.FollowSet;
import br.edu.ufape.minirust.grammar.Grammar;
import br.edu.ufape.minirust.grammar.GrammarLoader;
import br.edu.ufape.minirust.grammar.ParsingTable;
import br.edu.ufape.minirust.lexer.Lexer;
import br.edu.ufape.minirust.parser.Parser;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Main {
    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        CliOptions options;
        try {
            options = CliOptions.parse(args);
        } catch (IllegalArgumentException exception) {
            err.println(exception.getMessage());
            return 2;
        }

        if (options.has("--help")) {
            CliOutput.printHelp(out);
            return 0;
        }
        if (options.file() == null) {
            CliOutput.printHelp(err);
            return 2;
        }

        try {
            String source = Files.readString(Path.of(options.file()));

            Grammar grammar = new GrammarLoader().loadDefault();
            FirstSet first = new FirstSet(grammar);
            FollowSet follow = new FollowSet(grammar, first);
            ParsingTable table = new ParsingTable(grammar, first, follow);
            Compiler compiler = new Compiler(new Lexer(), new Parser(grammar, first, follow, table));

            CompilationResult result = compiler.compile(source, options.has("--trace"));

            CliOutput output = new CliOutput(out, err);
            output.printGrammar(options, first, follow, table);
            output.printResult(options, source, result);

            return result.success() ? 0 : 1;
        } catch (IOException | IllegalArgumentException exception) {
            err.println("Falha de execução: " + exception.getMessage());
            return 2;
        }
    }
}
