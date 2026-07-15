package org.example.repl_java.commands;

import java.util.Optional;
import java.util.Set;

public interface CommandsResolver {
    Set<Command> findAll();
    Optional<Command> resolve(String name);
}