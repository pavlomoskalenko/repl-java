package org.example.repl_java.commands.builtin;

import org.example.repl_java.TerminalSession;
import org.example.repl_java.commands.CommandResult;
import org.example.repl_java.jobs.Job;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JobsCommand extends BuiltInCommand {
    public JobsCommand(String name) {
        super(name);
    }

    @Override
    public CommandResult execute(List<String> arguments, TerminalSession session) {
        Map<Integer, Job> jobs = session.getJobManager().getJobs();
        String result = output(jobs);

        session.getJobManager().reapFinished();

        return new CommandResult.Builder(CommandResult.SUCCESS_STATUS)
                .success(result)
                .build();
    }

    private String output(Map<Integer, Job> jobs) {
        List<String> outs = new ArrayList<>();
        int i = 0;
        for (var jobEntry : jobs.entrySet()) {
            char c = ' ';
            if (i == jobs.size() - 1)
                c = '+';
            else if (i == jobs.size() - 2)
                c = '-';

            Job job = jobEntry.getValue();
            String phase = job.result().isDone() ? "Done" : "Running";
            outs.add("[%d]%c  %-24.24s %s".formatted(job.index(), c, phase, job.input().raw()));
            i++;
        }

        return String.join(System.lineSeparator(), outs);
    }
}
