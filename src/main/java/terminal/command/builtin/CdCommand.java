package terminal.command.builtin;

import java.nio.file.Files;
import java.nio.file.Path;

import terminal.Terminal;
import terminal.command.Command;

public class CdCommand implements Command {
    @Override
    public void execute(Terminal terminal, String[] arguments) {
        String HOME = System.getenv("HOME");
        String path = arguments.length == 0 ? HOME : arguments[0];
        if (path.equals("~")) {
            path = HOME;
        } else if (path.startsWith("~/")) {
            path = HOME + path.substring(1);
        }

        Path newWorkingDir = terminal.getWorkingDir().resolve(path).normalize();
        if (!Files.isDirectory(newWorkingDir)) {
            System.out.printf("cd: %s: No such file or directory%n", path);
            return;
        }

        terminal.setWorkingDir(newWorkingDir);
    }
}