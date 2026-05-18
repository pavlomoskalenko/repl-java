package org.example.repl_java;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ExecutionException;

import io.codecrafters.terminal.command.Command;
import io.codecrafters.terminal.command.CommandResult;
import io.codecrafters.terminal.command.builtin.*;
import io.codecrafters.terminal.parser.InputParser;
import io.codecrafters.terminal.parser.ParsedInput;
import io.codecrafters.terminal.parser.Redirect;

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

            ParsedInput parsedInput = new InputParser().parse(input);
            if (parsedInput == null) {
                continue;
            }

            String command = parsedInput.command();
            List<String> arguments = parsedInput.arguments();

            Map<Redirect.Stream, Redirect> redirects = new EnumMap<>(Redirect.Stream.class);
            for (Redirect r : parsedInput.redirects()) {
                redirects.put(r.stream(), r);
            }

            try {
                Command commandToExecute = commands.get(command);
                if (commandToExecute != null) {
                    CommandResult result = commandToExecute.execute(this, arguments);
                    printResult(redirects, result);
                    continue;
                }

                Path candidate = Executables.findExecutable(command);
                if (candidate != null) {
                    CommandResult result = Executables.execute(command, arguments);
                    printResult(redirects, result);
                    continue;
                }
            } catch (IOException | InterruptedException | ExecutionException ex){
                System.out.println("Something went wrong while trying to execute " + command
                        + ": " + ex.getLocalizedMessage());
            }

            System.out.printf("%s: command not found%n", command);
        }
    } 

    private void printResult(Map<Redirect.Stream, Redirect> redirects, CommandResult result) throws IOException {
        writeStream(redirects, Redirect.Stream.STDOUT, result.successResult());
        writeStream(redirects, Redirect.Stream.STDERR, result.errorResult());
    }

    private void writeStream(Map<Redirect.Stream, Redirect> redirects, Redirect.Stream stream, String content) throws IOException {
        Redirect redirect = redirects.get(stream);
        if (redirect != null) {
            content = !content.isBlank() ? content + System.lineSeparator() : content;
            Files.writeString(workingDir.resolve(redirect.target()), content,
                    redirect.mode() == Redirect.Mode.APPEND ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.CREATE);
        } else if (!content.isBlank()) {
            PrintStream out = (stream == Redirect.Stream.STDOUT) ? System.out : System.err;
            out.println(content);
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