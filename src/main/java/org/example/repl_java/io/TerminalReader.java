package org.example.repl_java.io;

import org.jline.reader.LineReader;

import org.example.repl_java.parsing.InputParser;
import org.example.repl_java.parsing.ParsedInput;

public class TerminalReader {
    private final LineReader reader;
    private final InputParser inputParser;

    public TerminalReader(LineReader reader, InputParser inputParser) {
        this.inputParser = inputParser;
        this.reader = reader;
    }

    public ParsedInput readLine(String prompt) {
        String input = reader.readLine(prompt);

        return inputParser.parse(input);
    }
}