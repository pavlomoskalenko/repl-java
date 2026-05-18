package io.codecrafters.terminal.command.builtin;

import org.example.repl_java.Executables;
import org.example.repl_java.Terminal;
import io.codecrafters.terminal.command.Command;
import io.codecrafters.terminal.command.CommandResult;

import java.nio.file.Path;
import java.util.List;

public class TypeCommand implements Command {
    @Override
    public CommandResult execute(Terminal terminal, List<String> arguments) {
        if (arguments.isEmpty()) {
            return new CommandResult(
                    CommandResult.ERROR_STATUS,
                    null,
                    "No arguments provided"
            );
        }

        String command = arguments.getFirst();
        if (terminal.getBuiltInCommandsNames().contains(command)) {
            return new CommandResult(
                    CommandResult.SUCCESS_STATUS,
                    String.format("%s is a shell builtin", command),
                    null
            );
        }

        Path candidate = Executables.findExecutable(command);
        if (candidate != null) {
            return new CommandResult(
                    CommandResult.SUCCESS_STATUS,
                    String.format("%s is %s", command, candidate.toAbsolutePath()),
                    null
            );
        }

        return new CommandResult(
                CommandResult.SUCCESS_STATUS,
                String.format("%s: not found", command),
                null
        );
    }
}