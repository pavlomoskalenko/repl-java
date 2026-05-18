package io.codecrafters.terminal.command.builtin;

import org.example.repl_java.Terminal;
import io.codecrafters.terminal.command.Command;
import io.codecrafters.terminal.command.CommandResult;

import java.util.List;

public class PwdCommand implements Command {
    @Override
    public CommandResult execute(Terminal terminal, List<String> arguments) {
        return new CommandResult(
                CommandResult.SUCCESS_STATUS,
                terminal.getWorkingDir().toString(),
                null
        );
    }
}