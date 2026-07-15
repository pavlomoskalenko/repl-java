package org.example.repl_java.jobs;

import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.parsing.ParsedInput;

import java.util.concurrent.CompletableFuture;

public record Job(ParsedInput input, int index, long pid, CompletableFuture<CommandResult> result) {
}
