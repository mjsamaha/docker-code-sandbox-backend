package com.mjsamaha.codearena.docker;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Volume;
import com.mjsamaha.codearena.submission.Submission;
import com.mjsamaha.codearena.testcase.TestCase;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class DockerExecutionService {

    private static final int TIME_LIMIT_SECONDS = 5;
    private static final long MEMORY_LIMIT_BYTES = 128 * 1024 * 1024L; // 128MB

    private final DockerClient dockerClient;

    public DockerExecutionService(DockerClient dockerClient) {
        this.dockerClient = dockerClient;
    }

    public ExecutionResult execute(Submission submission, List<TestCase> testCases) {
        String language = submission.getLanguage().toLowerCase();
        String code = submission.getCode();

        Path tempDir = null;

        try {
            tempDir = Files.createTempDirectory("codearena_");
            Path codeFile = writeCodeToFile(tempDir, language, code);

            long totalRuntime = 0;

            for (TestCase testCase : testCases) {
                ExecutionResult result = runAgainstTestCase(
                        language, tempDir, codeFile, testCase
                );
                if (result.getStatus() != Submission.SubmissionStatus.ACCEPTED) {
                    return result;
                }
                totalRuntime += result.getRuntime();
            }

            return new ExecutionResult(
                    Submission.SubmissionStatus.ACCEPTED,
                    (int) totalRuntime,
                    "All test cases passed"
            );

        } catch (Exception e) {
            return new ExecutionResult(
                    Submission.SubmissionStatus.RUNTIME_ERROR,
                    null,
                    e.getMessage()
            );
        } finally {
            cleanupTempDir(tempDir);
        }
    }

    private ExecutionResult runAgainstTestCase(
            String language,
            Path tempDir,
            Path codeFile,
            TestCase testCase) throws Exception {

        String image = resolveImage(language);
        String runCommand = resolveRunCommand(language, codeFile.getFileName().toString());
        String containerId = null;

        try {
            Path inputFile = tempDir.resolve("input.txt");
            Files.writeString(inputFile, testCase.getInput());

            // For Windows, Docker Desktop handles path conversion automatically
            String hostPath = tempDir.toAbsolutePath().toString();

            CreateContainerResponse container = dockerClient.createContainerCmd(image)
                    .withHostConfig(HostConfig.newHostConfig()
                            .withBinds(new Bind(hostPath, new Volume("/code")))
                            .withMemory(MEMORY_LIMIT_BYTES)
                            .withNetworkMode("none"))
                    .withCmd("sh", "-c", runCommand)
                    .withWorkingDir("/code")
                    .exec();

            containerId = container.getId();
            long startTime = System.currentTimeMillis();

            // Start container FIRST
            dockerClient.startContainerCmd(containerId).exec();

            // Then set up log capture
            StringBuilder output = new StringBuilder();
            boolean completed = dockerClient.logContainerCmd(containerId)
                    .withStdOut(true)
                    .withStdErr(true)
                    .withFollowStream(true)
                    .exec(new ResultCallback.Adapter<Frame>() {
                        @Override
                        public void onNext(Frame frame) {
                            output.append(new String(frame.getPayload())); // Don't trim here
                        }
                    })
                    .awaitCompletion(TIME_LIMIT_SECONDS, TimeUnit.SECONDS);

            long runtime = System.currentTimeMillis() - startTime;

            if (!completed) {
                return new ExecutionResult(
                        Submission.SubmissionStatus.TIME_LIMIT_EXCEEDED,
                        TIME_LIMIT_SECONDS * 1000,
                        "Time limit exceeded"
                );
            }

            Integer exitCode = dockerClient.inspectContainerCmd(containerId)
                    .exec()
                    .getState()
                    .getExitCodeLong()
                    .intValue();

            String actualOutput = output.toString().trim(); // Trim AFTER collecting all output

            if (exitCode != 0) {
                return new ExecutionResult(
                        Submission.SubmissionStatus.RUNTIME_ERROR,
                        (int) runtime,
                        "Exit code " + exitCode + ": " + actualOutput
                );
            }

            String expectedOutput = testCase.getExpectedOutput().trim();

            if (!actualOutput.equals(expectedOutput)) {
                return new ExecutionResult(
                        Submission.SubmissionStatus.WRONG_ANSWER,
                        (int) runtime,
                        "Expected: " + expectedOutput + " | Got: " + actualOutput
                );
            }

            return new ExecutionResult(
                    Submission.SubmissionStatus.ACCEPTED,
                    (int) runtime,
                    actualOutput
            );

        } finally {
            if (containerId != null) {
                try { dockerClient.stopContainerCmd(containerId).exec(); } catch (Exception ignored) {}
                dockerClient.removeContainerCmd(containerId).withForce(true).exec();
            }
        }
    }

    private Path writeCodeToFile(Path dir, String language, String code) throws IOException {
        String filename = switch (language) {
            case "python" -> "solution.py";
            case "java" -> "Solution.java";
            case "cpp" -> "solution.cpp";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
        Path file = dir.resolve(filename);
        Files.writeString(file, code);
        return file;
    }

    private String resolveImage(String language) {
        return switch (language) {
            case "python" -> "python:3.11-slim";
            case "java" -> "eclipse-temurin:17-jdk-alpine";
            case "cpp" -> "gcc:13";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private String resolveRunCommand(String language, String filename) {
        return switch (language) {
            case "python" -> "python3 /code/" + filename;
            case "java" -> "javac /code/" + filename + " -d /code 2>&1 && java -cp /code Solution < /code/input.txt 2>&1";
            case "cpp" -> "g++ /code/" + filename + " -o /code/solution && /code/solution";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private String escapeInput(String input) {
        return input.replace("'", "'\\''");
    }

    private void cleanupTempDir(Path tempDir) {
        if (tempDir == null) return;
        try {
            Files.walk(tempDir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try { Files.delete(path); }
                        catch (IOException ignored) {}
                    });
        } catch (IOException ignored) {}
    }
}