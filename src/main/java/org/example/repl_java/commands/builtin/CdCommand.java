package org.example.repl_java.commands.builtin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.CommandResult;

public class CdCommand extends BuiltInCommand {

    public CdCommand(String name) {
        super(name);
    }

    @Override
    public CommandResult execute(List<String> arguments, TerminalSession session) {
        String HOME = System.getenv("HOME");
        String path = arguments.isEmpty() ? HOME : arguments.getFirst();
        if (path.equals("~")) {
            path = HOME;
        } else if (path.startsWith("~/")) {
            path = HOME + path.substring(1);
        }

        Path newWorkingDir = session.getWorkingDir().resolve(path).normalize();
        if (!Files.isDirectory(newWorkingDir)) {
            return new CommandResult(
                CommandResult.ERROR_STATUS,
                null,
                String.format("cd: %s: No such file or directory", path)
            );
        }

        session.setWorkingDir(newWorkingDir);
        return new CommandResult(CommandResult.SUCCESS_STATUS, null, null);
    }
}