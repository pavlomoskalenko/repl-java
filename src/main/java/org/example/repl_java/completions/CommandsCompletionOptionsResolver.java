package org.example.repl_java.completions;

import java.util.Set;
import java.util.stream.Collectors;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.Command;

public class CommandsCompletionOptionsResolver implements CompletionOptionsResolver {

    @Override
    public Set<String> resolve(CompletionContext context, TerminalSession session) {
        Set<Command> commands = session.getCommandsLookup().findAllCommands();
        return commands.stream()
                .map(Command::name)
                .collect(Collectors.toSet());
    }

}