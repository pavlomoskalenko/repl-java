package org.example.repl_java.completions;

import java.io.PrintWriter;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import org.jline.reader.Buffer;
import org.jline.reader.LineReader;
import org.jline.reader.Widget;

import org.example.repl_java.TerminalSession;

public class CompletionWidget implements Widget {

    private final LineReader reader;
    private final PrintWriter writer;
    private final TerminalSession session;
    private final CompletionOptionsLookup completionOptionsLookup;

    private String lastBuffer;

    public CompletionWidget(LineReader reader, PrintWriter writer, TerminalSession session) {
        this.reader = reader;
        this.writer = writer;
        this.session = session;
        this.completionOptionsLookup = new CompletionOptionsLookup();
    }

    @Override
    public boolean apply() {
        Buffer buffer = reader.getBuffer();
        CompletionContext context = new CompletionContext(buffer);

        Set<String> options = completionOptionsLookup.executeCompletionOptionsResolvers(context, session);
        SortedSet<String> candidates = findCandidates(options, context.word());
        if (candidates.isEmpty()) {
            return false;
        }

        String completion;
        if (candidates.size() == 1) {
            completion = candidates.getFirst();
            if (context.end() == context.buffer().length() && completion.charAt(completion.length() - 1) != '/')
                completion += " ";

            buffer.cursor(context.start());
            buffer.delete(context.end() - context.start());
            buffer.write(completion);

            return true;
        }

        completion = complete(candidates, context.word());
        if (completion != null) {
            buffer.cursor(context.start());
            buffer.delete(context.end() - context.start());
            buffer.write(completion);

            return true;
        }

        if (lastBuffer == null || !lastBuffer.equals(buffer.toString())) {
            lastBuffer = buffer.toString();
            return false;
        } else {
            writer.println();
            writer.println(String.join("  ", candidates));
            writer.write("$ " + buffer);

            lastBuffer = null;
            return true;
        }
    }

    private SortedSet<String> findCandidates(Set<String> options, String prefix) {
        SortedSet<String> candidates = new TreeSet<>();
        for (String option : options) {
            if (option.startsWith(prefix)) {
                candidates.add(option);
            }
        }

        return candidates;
    }

    private String complete(SortedSet<String> candidates, String s) {
        StringBuilder common = new StringBuilder(candidates.getFirst());
        for (String candidate : candidates) {
            commonPrefix(common, candidate);
            if (common.length() <= s.length()) {
                break;
            }
        }
        if (common.length() > s.length()) {
            return common.toString();
        }

        return null;
    }

    private void commonPrefix(StringBuilder common, String s1) {
        for (int i = 0; i < common.length() && i < s1.length(); i++) {
            char c1 = common.charAt(i);
            char c2 = s1.charAt(i);

            if (c1 != c2) {
                common.setLength(i);
                return;
            }
        }
    }
}
