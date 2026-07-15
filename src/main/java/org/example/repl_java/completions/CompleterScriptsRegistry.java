package org.example.repl_java.completions;

import java.util.HashMap;
import java.util.Map;

public final class CompleterScriptsRegistry {
    private static final CompleterScriptsRegistry INSTANCE = new CompleterScriptsRegistry();

    private final Map<String, String> mapCommandToScript = new HashMap<>();

    private CompleterScriptsRegistry() {}

    public static CompleterScriptsRegistry getInstance() {
        return INSTANCE;
    }

    public void register(String command, String script) {
        mapCommandToScript.put(command, script);
    }

    public String get(String command) {
        return mapCommandToScript.get(command);
    }

    public void remove(String command) {
        mapCommandToScript.remove(command);
    }
}