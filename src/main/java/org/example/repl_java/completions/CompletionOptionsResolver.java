package org.example.repl_java.completions;

import java.util.Set;

import org.example.repl_java.TerminalSession;

public interface CompletionOptionsResolver {
    Set<String> resolve(CompletionContext context, TerminalSession session);
}