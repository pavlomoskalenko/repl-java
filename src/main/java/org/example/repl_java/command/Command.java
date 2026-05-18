package io.codecrafters.terminal.command;

import org.example.repl_java.Terminal;

import java.util.List;

public interface Command {
    CommandResult execute(Terminal terminal, List<String> arguments);
}