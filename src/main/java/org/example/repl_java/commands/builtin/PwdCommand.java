package org.example.repl_java.commands.builtin;

import java.util.List;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.CommandResult;

public class PwdCommand extends BuiltInCommand {

    public PwdCommand(String name) {
        super(name);
    }

    @Override
    public CommandResult execute(List<String> arguments, TerminalSession session) {
        return new CommandResult(
                CommandResult.SUCCESS_STATUS,
                session.getWorkingDir().toString(),
                null
        );
    }
}