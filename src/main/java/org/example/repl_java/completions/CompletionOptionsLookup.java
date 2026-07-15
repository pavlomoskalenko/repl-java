package org.example.repl_java.completions;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.parsing.InputParser;

import java.util.List;
import java.util.Set;

public class CompletionOptionsLookup {
    private List<CompletionOptionsResolver> resolveCompletionOptionsResolvers(CompletionContext context) {
        if (context.start() == 0) {
            return List.of(new CommandsCompletionOptionsResolver());
        }

        /* probably need to change */
        return List.of(new CompleterScriptOptionsResolver(new InputParser()), new FileSystemCompletionOptionsResolver());
    }

    public Set<String> executeCompletionOptionsResolvers(CompletionContext context, TerminalSession session) {
        List<CompletionOptionsResolver> resolvers = resolveCompletionOptionsResolvers(context);

        return resolvers.stream()
                        .map(resolver ->
                                resolver.resolve(context, session))
                        .filter(opts -> !opts.isEmpty())
                        .findFirst()
                        .orElse(Set.of());
    }
}