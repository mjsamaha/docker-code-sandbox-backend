package com.mjsamaha.codearena.submission;

import java.util.List;

public interface ISubmissionService {
    List<Submission> getAllSubmissions();

    List<Submission> getSubmissionsByUserId(Long userId);

    List<Submission> getSubmissionsByProblemId(Long problemId);

    List<Submission> getSubmissionsByUserIdAndProblemId(Long userId, Long problemId);

    List<Submission> getSubmissionsByStatus(Submission.SubmissionStatus status);

    List<Submission> getRecentSubmissionsByUserId(Long userId);

    Submission getSubmissionById(Long id);

    Submission createSubmission(Long userId, Long problemId, Submission submission);

    Submission updateSubmissionResult(Long id, Submission.SubmissionStatus status, Integer runtime);

    void deleteSubmission(Long id);
}
