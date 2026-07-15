package org.example.repl_java.commands;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.repl_java.TerminalSession;

public class CommandsLookup {
    private final List<CommandsResolver> resolvers;

    public CommandsLookup() {
        resolvers = List.of(new BuiltInCommandsResolver(), new ExecutableCommandsResolver());
    }

    public Optional<Command> resolveCommand(String name) {
        return resolvers.stream()
            .map(resolver -> resolver.resolve(name))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .findFirst();
    }

    public Set<Command> findAllCommands() {
        return resolvers.stream()
            .map(CommandsResolver::findAll)
            .flatMap(Collection::stream)
            .collect(Collectors.toSet());
    }
}