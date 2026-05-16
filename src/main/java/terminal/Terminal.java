package terminal;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import terminal.command.Command;
import terminal.command.builtin.CdCommand;
import terminal.command.builtin.EchoCommand;
import terminal.command.builtin.ExitCommand;
import terminal.command.builtin.PwdCommand;
import terminal.command.builtin.TypeCommand;

public class Terminal {
    private final Map<String, Command> commands = new HashMap<>();
    private boolean isLooping = true;
    private Path workingDir = Paths.get("").toAbsolutePath();

    public Terminal() {
        commands.put("echo", new EchoCommand());
        commands.put("type", new TypeCommand());
        commands.put("pwd", new PwdCommand());
        commands.put("exit", new ExitCommand());
        commands.put("cd", new CdCommand());
    }

    public void run() {
        while (isLooping) {
            System.out.print("$ ");
            Scanner scanner = new Scanner(System.in);
            String input = scanner.nextLine();

            String[] parts = input.trim().split("\\s+");
            String command = parts[0];
            String[] arguments = parts.length > 1 ? Arrays.copyOfRange(parts, 1, parts.length)
                    : new String[0];

            Command commandToExecute = commands.get(command);
            if (commandToExecute != null) {
                commandToExecute.execute(this, arguments);
                continue;
            }

            Path candidate = Executables.findExecutable(command);
            if (candidate != null) {
                try {
                    Executables.execute(command, arguments);
                } catch (IOException | InterruptedException ex) {
                    System.err.println("Something went wrong while trying to execute " + command
                        + ": " + ex.getLocalizedMessage());
    
                }

                continue;
            }

            System.out.printf("%s: command not found%n", command);
        }
    } 

    public void terminate() {
        isLooping = false;
    }

    public Set<String> getBuiltInCommandsNames() {
        return Collections.unmodifiableSet(commands.keySet());
    }

    public Path getWorkingDir() {
        return workingDir;
    }

    public void setWorkingDir(Path path) {
        workingDir = path;
    }
}