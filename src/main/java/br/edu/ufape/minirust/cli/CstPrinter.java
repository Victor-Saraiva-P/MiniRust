package br.edu.ufape.minirust.cli;

import br.edu.ufape.minirust.parser.CstNode;
import java.io.PrintStream;
import java.util.ArrayDeque;

final class CstPrinter {
    private record Entry(CstNode node, String prefix, boolean last, boolean root) {}

    static void print(CstNode root, PrintStream out) {
        var stack = new ArrayDeque<Entry>();
        stack.push(new Entry(root, "", true, true));
        while (!stack.isEmpty()) {
            Entry entry = stack.pop();
            CstNode node = entry.node();
            String branch = entry.root() ? "" : entry.last() ? "└── " : "├── ";
            String token = node.getToken() == null ? "" : " [" + node.getToken().lexeme()
                    + " @ " + node.getToken().line() + ":" + node.getToken().column() + "]";
            out.println(entry.prefix() + branch + node.getSymbol() + token
                    + (node.isRecovered() ? " (recuperado)" : ""));
            var children = node.getChildren();
            String next = entry.prefix() + (entry.root() ? "" : entry.last() ? "    " : "│   ");
            for (int i = children.size() - 1; i >= 0; i--)
                stack.push(new Entry(children.get(i), next, i == children.size() - 1, false));
        }
    }
}
