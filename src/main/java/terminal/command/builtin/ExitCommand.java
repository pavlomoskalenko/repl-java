package terminal.command.builtin;

import terminal.Terminal;
import terminal.command.Command;

public class ExitCommand implements Command {
    @Override
    public void execute(Terminal terminal, String[] arguments) {
        terminal.terminate();
    }
}