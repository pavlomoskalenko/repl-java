package org.example.repl_java.commands;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import static java.util.stream.Collectors.toSet;
import java.util.stream.Stream;

import org.example.repl_java.commands.exceptions.ExecutableException;

public class ExecutableCommandsResolver implements CommandsResolver {

    @Override
    public Set<Command> findAll() {
        String PATH = System.getenv("PATH");
        if (PATH == null) {
            return Collections.emptySet();
        }

        Set<Command> executables = new HashSet<>();
        String[] paths = PATH.split(File.pathSeparator);
        for (String path : paths) {
            if (path.isEmpty()) continue;

            Path dirPath = Paths.get(path);
            if (!Files.isDirectory(dirPath)) continue;
            try (Stream<Path> candidates = Files.list(dirPath)) {
                Set<Command> list = candidates
                        .filter(Files::isRegularFile)
                        .filter(Files::isExecutable)
                        .map(candidate ->
                                new ExecutableCommand(candidate.getFileName().toString(), candidate))
                        .collect(toSet());

                executables.addAll(list);
            } catch (IOException e) {
                throw new ExecutableException("Exception while resolving executables");
            }
        }

        return executables;
    }

    @Override
    public Optional<Command> resolve(String name) {
        String PATH = System.getenv("PATH");
        if (PATH == null) {
            return Optional.empty();
        }

        String[] paths = PATH.split(File.pathSeparator);
        for (String path : paths) {
            if (path.isEmpty()) continue;
            Path dirPath = Paths.get(path);
            Path candidate = dirPath.resolve(name);
            if (Files.isRegularFile(candidate) && Files.isExecutable(candidate)) {
                return Optional.of(new ExecutableCommand(name, candidate));
            }
        }

        return Optional.empty();
    }

}