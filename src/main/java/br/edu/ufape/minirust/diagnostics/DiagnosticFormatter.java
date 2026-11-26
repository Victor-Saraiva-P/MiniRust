package br.edu.ufape.minirust.diagnostics;

public final class DiagnosticFormatter {
    private DiagnosticFormatter() {}

    public static String format(String file, String source, Diagnostic diagnostic) {
        String[] lines = source.split("\\r\\n|\\r|\\n", -1);
        int line = diagnostic.line();
        String text = line <= lines.length ? lines[line - 1] : "";
        int count = Math.min(text.codePointCount(0, text.length()), diagnostic.column() - 1);
        String prefix = text.substring(0, text.offsetByCodePoints(0, count));
        String pointer = prefix.replaceAll("[^\\t]", " ") + "^";
        String label = diagnostic.phase() == Diagnostic.Phase.LEXICAL ? "léxico" : "sintático";
        StringBuilder output = new StringBuilder();
        output.append(file).append(":").append(line).append(":").append(diagnostic.column())
                .append(": erro ").append(label).append(": ").append(diagnostic.message())
                .append("\n").append(line).append(" | ").append(text)
                .append("\n").append(" ".repeat(Integer.toString(line).length())).append(" | ").append(pointer);
        if (diagnostic.found() != null) output.append("\n  Encontrado: ").append(diagnostic.found());
        if (!diagnostic.expected().isEmpty()) output.append("\n  Esperado: ").append(String.join(", ", diagnostic.expected()));
        if (diagnostic.context() != null) output.append("\n  Contexto: ").append(diagnostic.context());
        return output.toString();
    }
}
