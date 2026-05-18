package io.codecrafters.terminal.command.builtin;

import org.example.repl_java.Terminal;
import io.codecrafters.terminal.command.Command;
import io.codecrafters.terminal.command.CommandResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CdCommand implements Command {
    @Override
    public CommandResult execute(Terminal terminal, List<String> arguments) {
        String HOME = System.getenv("HOME");
        String path = arguments.isEmpty() ? HOME : arguments.getFirst();
        if (path.equals("~")) {
            path = HOME;
        } else if (path.startsWith("~/")) {
            path = HOME + path.substring(1);
        }

        Path newWorkingDir = terminal.getWorkingDir().resolve(path).normalize();
        if (!Files.isDirectory(newWorkingDir)) {
            return new CommandResult(
                CommandResult.ERROR_STATUS,
                null,
                String.format("cd: %s: No such file or directory", path)
            );
        }

        terminal.setWorkingDir(newWorkingDir);
        return new CommandResult(CommandResult.SUCCESS_STATUS, null, null);
    }
}