package terminal;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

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

    public static void execute(String command, String[] arguments)
            throws IOException, InterruptedException {
        String[] processArgs = new String[arguments.length + 1];
        processArgs[0] = command;
        System.arraycopy(arguments, 0, processArgs, 1, arguments.length);

        ProcessBuilder pb = new ProcessBuilder(processArgs);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }

        if (!process.waitFor(Duration.ofSeconds(20))) {
            process.destroyForcibly();
            throw new IOException("Process " + command + " timed out after 20 seconds");
        }
    }
}