package io.codecrafters.terminal.parser;

import java.util.List;

public record ParsedInput(String command, List<String> arguments, List<Redirect> redirects) {
}