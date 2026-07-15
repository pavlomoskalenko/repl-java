package org.example.repl_java.commands;

import java.util.OptionalLong;

public interface CommandExecution {
    OptionalLong pid();
    CommandResult waitForResult();
}
