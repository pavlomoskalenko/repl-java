package org.example.repl_java;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

import org.example.repl_java.commands.Command;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.commands.StartOptions;
import org.example.repl_java.jobs.Job;
import org.example.repl_java.commands.exceptions.ExecutableException;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.TerminalBuilder;

import org.example.repl_java.completions.CompletionWidget;
import org.example.repl_java.io.TerminalReader;
import org.example.repl_java.io.TerminalWriter;
import org.example.repl_java.parsing.InputParser;
import org.example.repl_java.parsing.ParsedInput;

public final class Terminal {
    private final TerminalSession session;
    private final TerminalReader reader;
    private final TerminalWriter writer;

    public Terminal() throws IOException {
        this.session = new TerminalSession();
        org.jline.terminal.Terminal terminal = TerminalBuilder.builder()
                                                              .system(true)
                                                              .build();

        /* Init reader */
        DefaultParser parser = new DefaultParser();
        parser.setEscapeChars(null);
        LineReader lineReader = LineReaderBuilder.builder()
                .terminal(terminal)
                .parser(parser)
                .build();

        /* Init writer */
        PrintWriter printWriter = terminal.writer();

        CompletionWidget completionWidget = new CompletionWidget(lineReader, printWriter, session);
        lineReader.getKeyMaps().get(LineReader.MAIN).bind(completionWidget, "\t");

        this.reader = new TerminalReader(lineReader, new InputParser());
        this.writer = new TerminalWriter(printWriter);
    }

    public void run() {
        while (session.isActive()) {
            List<Job> finished = session.getJobManager().reapFinished();
            finished.forEach(writer::printDoneJob);

            ParsedInput input;
            try {
                input = reader.readLine("$ ");
            } catch (UserInterruptException | EndOfFileException _) {
                break;
            }

            if (input == null) continue;

            Command command = session.getCommandsLookup().resolveCommand(input.command()).orElse(null);
            if (command == null) {
                writer.printExceptionMessage(String.format("%s: command not found", input.command()), input.redirects(), session);
                continue;
            }

            try {
                if (input.isBackgroundJob()) {
                    Job job = session.getJobManager().submit(input, command, session);
                    writer.printBGJobInfo(job);
                } else {
                    CommandResult result = command.start(input.arguments(), session, StartOptions.FOREGROUND).waitForResult();
                    writer.printResult(result, input.redirects(), session);
                }
            } catch (ExecutableException e) {
                writer.printExceptionMessage(e.getMessage(), input.redirects(), session);
            }
        }
    }
}
