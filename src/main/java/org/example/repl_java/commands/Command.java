package org.example.repl_java.commands;

import java.util.List;

import org.example.repl_java.TerminalSession;

public interface Command {
    String name();
    CommandExecution start(List<String> arguments, TerminalSession session, StartOptions options);
}