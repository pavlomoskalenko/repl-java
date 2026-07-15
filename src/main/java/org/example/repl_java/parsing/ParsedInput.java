package org.example.repl_java.parsing;

import java.util.List;

public record ParsedInput(String raw, String command, List<String> arguments, List<Redirect> redirects, boolean isBackgroundJob) {
}