package com.mjsamaha.codearena.docker;

import com.mjsamaha.codearena.submission.Submission;

public class ExecutionResult {

    private Submission.SubmissionStatus status;
    private Integer runtime;
    private String output;

    public ExecutionResult(Submission.SubmissionStatus status, Integer runtime, String output) {
        this.status = status;
        this.runtime = runtime;
        this.output = output;
    }

    public Submission.SubmissionStatus getStatus() { return status; }
    public Integer getRuntime() { return runtime; }
    public String getOutput() { return output; }
}