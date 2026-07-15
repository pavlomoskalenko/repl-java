package org.example.repl_java.completions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.example.repl_java.TerminalSession;

public class FileSystemCompletionOptionsResolver implements CompletionOptionsResolver {

    @Override
    public Set<String> resolve(CompletionContext context, TerminalSession session) {
        int dirEnd = context.word().lastIndexOf("/");
        if (dirEnd == -1) dirEnd = 0;
        String dir = context.word().substring(0, dirEnd);

        Path dirPath = session.getWorkingDir().resolve(dir);
        if (!Files.isDirectory(dirPath)) return Collections.emptySet();

        try (Stream<Path> candidateFiles = Files.list(dirPath)) {
            return candidateFiles
                    .map(path -> Files.isDirectory(path) ? path.getFileName() + "/" : path.getFileName().toString())
                    .map(filename -> dir.isBlank() ? filename : dir + "/" + filename)
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            return Collections.emptySet();
        }
    }

}