package org.example.repl_java.io;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.jobs.Job;
import org.example.repl_java.parsing.Redirect;

public class TerminalWriter {
    
    private final PrintWriter writer;

    public TerminalWriter(PrintWriter writer) {
        this.writer = writer;
    }

    public void printResult(CommandResult result, List<Redirect> redirects, TerminalSession session) {
        Map<Redirect.Stream, Redirect> redirectsMap = createRedirectsMap(redirects);
        try {
            writeStream(Redirect.Stream.STDOUT, result.successResult(), redirectsMap, session);
            writeStream(Redirect.Stream.STDERR, result.errorResult(), redirectsMap, session);
        } catch (IOException e) {
            writer.println(e.getMessage());
            writer.flush();
        }
    }

    public void printExceptionMessage(String message, List<Redirect> redirects, TerminalSession session) {
        Map<Redirect.Stream, Redirect> redirectsMap = createRedirectsMap(redirects);
        try {
            writeStream(Redirect.Stream.STDERR, message, redirectsMap, session);
        } catch (IOException e) {
            writer.println(e.getMessage());
            writer.flush();
        }
    }

    public void printBGJobInfo(Job job) {
        writer.printf("[%d] %d%n", job.index(), job.pid());
        writer.flush();
    }

    public void printDoneJob(Job job) {
        writer.printf("[%d]+  %-24.24s %s%n", job.index(), "Done", job.input().raw());
        writer.flush();
    }

    private void writeStream(Redirect.Stream stream, String content, Map<Redirect.Stream, Redirect> redirects, TerminalSession session) throws IOException {
        Redirect redirect = redirects.get(stream);
        if (redirect != null) {
            content = !content.isBlank() ? content + System.lineSeparator() : content;
            Files.writeString(session.getWorkingDir().resolve(redirect.target()), content,
                    redirect.mode() == Redirect.Mode.APPEND ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.CREATE);
        } else if (!content.isBlank()) {
            writer.println(content);
            writer.flush();
        }
    }

    private Map<Redirect.Stream, Redirect> createRedirectsMap(List<Redirect> redirects) {
        Map<Redirect.Stream, Redirect> redirectsMap = new EnumMap<>(Redirect.Stream.class);
        for (Redirect r : redirects) {
            redirectsMap.put(r.stream(), r);
        }

        return redirectsMap;
    }
}