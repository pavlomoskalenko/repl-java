package org.example.repl_java.commands;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.example.repl_java.commands.builtin.*;

public class BuiltInCommandsResolver implements CommandsResolver {
    private final Map<String, Command> commands = new HashMap<>();

    public BuiltInCommandsResolver() {
        commands.put("echo", new EchoCommand("echo"));
        commands.put("type", new TypeCommand("type"));
        commands.put("pwd", new PwdCommand("pwd"));
        commands.put("exit", new ExitCommand("exit"));
        commands.put("cd", new CdCommand("cd"));
        commands.put("complete", new CompleteCommand("complete"));
        commands.put("jobs", new JobsCommand("jobs"));
    }

    @Override
    public Set<Command> findAll() {
        return Set.copyOf(commands.values());
    }

    @Override
    public Optional<Command> resolve(String name) {
        return Optional.ofNullable(commands.get(name));
    }
}