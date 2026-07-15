package org.example.repl_java.commands.builtin;

import java.util.List;
import java.util.Optional;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.Command;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.commands.ExecutableCommand;

public class TypeCommand extends BuiltInCommand {

    public TypeCommand(String name) {
        super(name);
    }

    @Override
    public CommandResult execute(List<String> arguments, TerminalSession session) {
        if (arguments.isEmpty()) {
            return new CommandResult(
                    CommandResult.ERROR_STATUS,
                    null,
                    "No arguments provided"
            );
        }

        String commandName = arguments.getFirst();
        Optional<Command> command = session.getCommandsLookup().resolveCommand(commandName);
        if (command.isEmpty()) {
            return new CommandResult(
                    CommandResult.ERROR_STATUS,
                    null,
                    String.format("%s: not found", commandName)
            );
        }

        if (command.get() instanceof ExecutableCommand e) {
            return new CommandResult(
                    CommandResult.SUCCESS_STATUS,
                    String.format("%s is %s", commandName, e.path().toAbsolutePath()),
                    null
            );
        } else {
            return new CommandResult(
                    CommandResult.SUCCESS_STATUS,
                    String.format("%s is a shell builtin", commandName),
                    null
            );
        }
    }
}