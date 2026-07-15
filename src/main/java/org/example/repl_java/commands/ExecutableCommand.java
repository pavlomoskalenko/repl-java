package org.example.repl_java.commands;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.exceptions.ExecutableException;
import org.example.repl_java.parsing.Redirect;

public record ExecutableCommand(String name, Path path) implements Command {

    @Override
    public CommandExecution start(List<String> arguments, TerminalSession session, StartOptions options) {
        List<String> processCommand = new ArrayList<>();
        processCommand.add(name);
        processCommand.addAll(arguments);

        ProcessBuilder pb = new ProcessBuilder(processCommand);
        pb.directory(session.getWorkingDir().toFile());
        pb.environment().putAll(session.getEnvVariables());

        for (var redirect : options.redirects().entrySet()) {
            redirectStream(pb, redirect.getValue());
        }

        try {
            Process process = pb.start();
            return new ProcessExecution(process);
        } catch (IOException e) {
            throw new ExecutableException("Failed to start the process");
        }

    }

    private void redirectStream(ProcessBuilder pb, Redirect redirect) {
        switch (redirect.stream()) {
            case STDIN -> pb.redirectInput(redirectFromTarget(redirect.target(),
                    ProcessBuilder.Redirect.from(new File("/dev/null"))));
            case STDOUT -> pb.redirectOutput(redirectFromTarget(redirect.target(),
                    ProcessBuilder.Redirect.INHERIT));
            case STDERR -> pb.redirectError(redirectFromTarget(redirect.target(),
                    ProcessBuilder.Redirect.INHERIT));
        }
    }

    private ProcessBuilder.Redirect redirectFromTarget(Path target, ProcessBuilder.Redirect defaultRedirect) {
       return target != null
               ? ProcessBuilder.Redirect.from(target.toFile())
               : defaultRedirect;
    }

    private record ProcessExecution(Process process) implements CommandExecution {

        @Override
        public OptionalLong pid() {
            return OptionalLong.of(process.pid());
        }

        @Override
        public CommandResult waitForResult() {
            try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
                Future<String> stdOutFuture = executor.submit(() -> readStream(process.getInputStream()));
                Future<String> stdErrFuture = executor.submit(() -> readStream(process.getErrorStream()));

                int exitCode = process.waitFor();
                String stdout = stdOutFuture.get();
                String stderr = stdErrFuture.get();

                return new CommandResult(
                        exitCode,
                        stdout,
                        stderr
                );
            } catch (ExecutionException e) {
                throw new ExecutableException("Failed to retrieve the result of a process execution.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ExecutableException("Process execution was interrupted.");
            }
        }

        private String readStream(InputStream inputStream) throws IOException {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream))) {
                return reader.lines()
                        .collect(Collectors.joining(System.lineSeparator()));
            }
        }
    }
}