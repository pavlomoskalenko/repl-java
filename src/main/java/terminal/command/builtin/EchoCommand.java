package terminal.command.builtin;

import terminal.Terminal;
import terminal.command.Command;

public class EchoCommand implements Command {
    @Override
    public void execute(Terminal terminal, String[] arguments) {
        System.out.println(String.join(" ", arguments));
    }
}