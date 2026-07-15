package org.example.repl_java;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.example.repl_java.commands.CommandsLookup;
import org.example.repl_java.jobs.JobManager;

public class TerminalSession {
    private final CommandsLookup commandsLookup;
    private final JobManager jobManager;
    private final Map<String, String> envVariables = new HashMap<>();
    private Path workingDir = Paths.get("").toAbsolutePath();
    private boolean isActive = true;

    public TerminalSession() {
        this.commandsLookup = new CommandsLookup();
        this.jobManager = new JobManager();
    }

    public Path getWorkingDir() {
        return workingDir;
    }

    public void setWorkingDir(Path workingDir) {
        this.workingDir = workingDir;
    }

    public boolean isActive() {
        return isActive;
    }

    public void terminate() {
        this.isActive = false;
    }

    public CommandsLookup getCommandsLookup() {
        return commandsLookup;
    }

    public JobManager getJobManager() {
        return jobManager;
    }

    public void addEnvVariable(String name, String value) {
        envVariables.put(name, value);
    }

    public Map<String, String> getEnvVariables() {
        return Collections.unmodifiableMap(envVariables);
    }
}