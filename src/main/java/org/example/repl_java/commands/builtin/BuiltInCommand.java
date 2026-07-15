package org.example.repl_java.commands.builtin;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.Command;
import org.example.repl_java.commands.CommandExecution;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.commands.StartOptions;

import java.util.List;
import java.util.OptionalLong;

public abstract class BuiltInCommand implements Command {

    private final String name;

    public BuiltInCommand(String name) {
        this.name = name;
    }

    @Override
    public CommandExecution start(List<String> arguments, TerminalSession session, StartOptions options) {
        return new CommandExecution() {
            @Override
            public OptionalLong pid() {
                return OptionalLong.empty();
            }

            @Override
            public CommandResult waitForResult() {
                return execute(arguments, session);
            }
        };
    }

    protected abstract CommandResult execute(List<String> arguments, TerminalSession session);

    @Override
    public String name() {
        return name;
    }

}