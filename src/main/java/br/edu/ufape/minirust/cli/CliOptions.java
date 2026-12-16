package br.edu.ufape.minirust.cli;

import java.util.HashSet;
import java.util.Set;

record CliOptions(String file, Set<String> flags) {
    private static final Set<String> OPTIONS = Set.of("--tokens", "--symbols", "--first", "--follow",
            "--table", "--trace", "--derivation-tree", "--cst", "--help");

    CliOptions {
        flags = Set.copyOf(flags);
    }

    static CliOptions parse(String[] args) {
        Set<String> flags = new HashSet<>();
        String file = null;
        for (String arg : args) {
            if (OPTIONS.contains(arg)) {
                flags.add(arg.equals("--cst") ? "--derivation-tree" : arg);
            } else if (arg.startsWith("-") || file != null) {
                throw new IllegalArgumentException("Argumento inválido: " + arg);
            } else {
                file = arg;
            }
        }
        return new CliOptions(file, flags);
    }

    boolean has(String flag) {
        return flags.contains(flag);
    }
}
