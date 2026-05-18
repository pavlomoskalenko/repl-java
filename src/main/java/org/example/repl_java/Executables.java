package org.example.repl_java;

import io.codecrafters.terminal.command.CommandResult;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Executables {

    public static Path findExecutable(String command) {
        String PATH = System.getenv("PATH");
        if (PATH != null) {
            String[] paths = PATH.split(File.pathSeparator);
            for (String path : paths) {
                if (path.isEmpty()) continue;

                Path dirPath = Paths.get(path);
                Path candidate = dirPath.resolve(command);
                if (Files.isRegularFile(candidate) && Files.isExecutable(candidate)) {
                    return candidate;
                }
            }
        }

        return null;
    }

    public static CommandResult execute(String command, List<String> arguments)
            throws IOException, ExecutionException, InterruptedException  {
        List<String> processCommand = new ArrayList<>();
        processCommand.add(command);
        processCommand.addAll(arguments);

        ProcessBuilder pb = new ProcessBuilder(processCommand);
        Process process = pb.start();

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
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
        }
    }

    private static String readStream(InputStream inputStream) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream))) {
            return reader.lines()
                    .collect(Collectors.joining(System.lineSeparator()));
        }
    }
}