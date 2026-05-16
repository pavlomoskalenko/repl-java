package terminal.command.builtin;

import java.nio.file.Path;

import terminal.Executables;
import terminal.Terminal;
import terminal.command.Command;

public class TypeCommand implements Command {
    @Override
    public void execute(Terminal terminal, String[] arguments) {
        if (arguments.length == 0) {
            System.out.println("No arguments provided");
            return;
        }

        String command = arguments[0];
        if (terminal.getBuiltInCommandsNames().contains(command)) {
            System.out.printf("%s is a shell builtin%n", command);
            return; 
        }

        Path candidate = Executables.findExecutable(command);
        if (candidate != null) {
            System.out.printf("%s is %s%n", command, candidate.toAbsolutePath());
            return;
        }

        System.out.printf("%s: not found%n", command);
    }
}