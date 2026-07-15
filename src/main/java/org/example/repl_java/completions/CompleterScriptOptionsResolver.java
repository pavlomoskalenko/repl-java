package org.example.repl_java.completions;

import java.util.*;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.Command;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.commands.StartOptions;
import org.example.repl_java.parsing.InputParser;
import org.example.repl_java.parsing.ParsedInput;

public class CompleterScriptOptionsResolver implements CompletionOptionsResolver {

    private final InputParser parser;

    public CompleterScriptOptionsResolver(InputParser parser) {
        this.parser = parser;
    }

    @Override
    public Set<String> resolve(CompletionContext context, TerminalSession session) {
        ParsedInput input = parser.parse(context.buffer());
        CompleterScriptsRegistry registry = CompleterScriptsRegistry.getInstance();

        String script = registry.get(input.command());
        if (script == null) {
            return Collections.emptySet();
        }

        /* bad code */
        List<String> arguments = new ArrayList<>();
        arguments.add(0, input.command());
        arguments.add(1, !input.arguments().isEmpty() ? input.arguments().getLast() : "");
        arguments.add(2, input.arguments().size() == 1
                ? input.command() : input.arguments().size() > 1
                                    ? input.arguments().get(input.arguments().size() - 2) : "");

        session.addEnvVariable("COMP_LINE", context.buffer());
        session.addEnvVariable("COMP_POINT", String.valueOf(context.cursor()));

        Optional<Command> command = session.getCommandsLookup().resolveCommand(script);
        if (command.isEmpty()) {
            return Collections.emptySet();
        }

        CommandResult result = command.get().start(arguments, session, StartOptions.FOREGROUND).waitForResult();
        String out = result.successResult();
        return Set.of(out.split("\n"));
    }

}