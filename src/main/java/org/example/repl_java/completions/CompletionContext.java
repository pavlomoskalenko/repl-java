package org.example.repl_java.completions;

import org.jline.reader.Buffer;

public record CompletionContext(String buffer, int cursor, int start, int end, String word) {
    public CompletionContext(Buffer buffer) {
        String text = buffer.toString();
        int cursor = buffer.cursor();

        int start = text.lastIndexOf(' ', cursor - 1) + 1;
        int end = text.indexOf(' ', cursor);
        if (end == -1) {
            end = buffer.length();
        }

        String word = text.substring(start, end);

        this(text, cursor, start, end, word);
    }
}