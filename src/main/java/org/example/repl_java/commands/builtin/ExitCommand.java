package org.example.repl_java.commands.builtin;

import java.util.List;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.CommandResult;

public class ExitCommand extends BuiltInCommand {

    public ExitCommand(String name) {
        super(name);
    }

    @Override
    public CommandResult execute(List<String> arguments, TerminalSession session) {
        session.terminate();

        return new CommandResult(
                CommandResult.SUCCESS_STATUS,
                null,
                null
        );
    }
}