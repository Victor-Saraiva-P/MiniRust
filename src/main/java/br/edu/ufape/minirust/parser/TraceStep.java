package br.edu.ufape.minirust.parser;

import java.util.List;

public record TraceStep(int step, List<String> stack, String lookahead, String action) {
    public TraceStep { stack = List.copyOf(stack); }
}
