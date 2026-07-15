package org.example.repl_java.commands.builtin;

import java.util.Iterator;
import java.util.List;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.completions.CompleterScriptsRegistry;

public class CompleteCommand extends BuiltInCommand {

    public CompleteCommand(String name) {
        super(name);
    }

    @Override
    public CommandResult execute(List<String> arguments, TerminalSession session) {
        if (arguments.isEmpty()) {
            return new CommandResult(CommandResult.ERROR_STATUS, null, null);
        }

        List<String> options = arguments.subList(0, arguments.size() - 1);
        if (options.isEmpty()) {
            return new CommandResult(CommandResult.ERROR_STATUS, null, null);
        }

        /* bad code */
        CompleterScriptsRegistry registry = CompleterScriptsRegistry.getInstance();
        String command = arguments.getLast();
        Iterator<String> iterator = options.iterator();
        while (iterator.hasNext()) {
            String option = iterator.next();
            switch(option) {
                case "-p" -> {
                    String script = registry.get(command);
                    String message;
                    if (script == null) {
                        message = String.format("complete: %s: no completion specification", arguments.getLast());
                    } else {
                        message = String.format("complete -C '%s' %s", script, command);
                    }

                    return new CommandResult(CommandResult.SUCCESS_STATUS, message, null);
                }
                case "-C" -> {
                    if (!iterator.hasNext()) {
                        return new CommandResult(CommandResult.ERROR_STATUS, null,
                                "Option -C requires an argument");
                    }

                    String script = iterator.next();
                    if (script.charAt(0) == '-') {
                        return new CommandResult(CommandResult.ERROR_STATUS, null, null);
                    }

                    registry.register(command, script);
                    return new CommandResult(CommandResult.SUCCESS_STATUS, null, null);
                }
                case "-r" -> {
                    registry.remove(command);
                    return new CommandResult(CommandResult.SUCCESS_STATUS, null, null);
                }
            }
        }

        return new CommandResult(CommandResult.ERROR_STATUS, null, null);
    }
}
