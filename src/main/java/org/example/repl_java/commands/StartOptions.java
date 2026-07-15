package org.example.repl_java.commands;

import org.example.repl_java.parsing.Redirect;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record StartOptions(Map<Redirect.Stream, Redirect> redirects) {

    public static final StartOptions FOREGROUND = new StartOptions(Collections.emptyMap());

    public static StartOptions background(List<Redirect> redirects) {
        Map<Redirect.Stream, Redirect> redirected =
                EnumSet.allOf(Redirect.Stream.class).stream()
                       .map(stream -> new Redirect(stream, null, null))
                       .collect(Collectors.toMap(Redirect::stream, (r) -> r));
        for (var redirect : redirects) {
            redirected.put(redirect.stream(), redirect);
        }

        return new StartOptions(redirected);
    }
}
