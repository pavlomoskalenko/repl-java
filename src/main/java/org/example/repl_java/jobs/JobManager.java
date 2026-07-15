package org.example.repl_java.jobs;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.Command;
import org.example.repl_java.commands.CommandExecution;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.commands.StartOptions;
import org.example.repl_java.parsing.ParsedInput;

import java.util.*;
import java.util.concurrent.*;

public class JobManager {

    private final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
    private final TreeMap<Integer, Job> jobs = new TreeMap<>();

    public Job submit(ParsedInput input, Command command, TerminalSession session) {
        CommandExecution execution = command.start(input.arguments(), session, StartOptions.background(input.redirects()));
        CompletableFuture<CommandResult> futureResult = CompletableFuture.supplyAsync(execution::waitForResult, executorService);
        long pid = execution.pid().orElse(ProcessHandle.current().pid());
        int index = !jobs.isEmpty() ? jobs.lastKey() + 1 : 1;
        Job job = new Job(input, index, pid, futureResult);

        jobs.put(index, job);

        return job;
    }

    public Map<Integer, Job> getJobs() {
        return Collections.unmodifiableMap(jobs);
    }

    public List<Job> reapFinished() {
        List<Job> finished = new ArrayList<>();
        var iterator = jobs.entrySet().iterator();
        while (iterator.hasNext()) {
            Job job = iterator.next().getValue();
            if (job.result().isDone()) {
                finished.add(job);
                iterator.remove();
            }
        }

        return finished;
    }
}
