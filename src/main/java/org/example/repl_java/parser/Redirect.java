package io.codecrafters.terminal.parser;

import java.nio.file.Path;

public record Redirect(Stream stream, Path target, Mode mode) {
    public enum Stream { STDOUT, STDERR, STDIN }
    public enum Mode { OVERWRITE, APPEND, READ }
}
