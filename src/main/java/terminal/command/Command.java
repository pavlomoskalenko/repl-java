package terminal.command;

import terminal.Terminal;

public interface Command {
    void execute(Terminal terminal, String[] arguments);
}