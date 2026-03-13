package com.mjsamaha.codearena.submission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ISubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByUserId(Long userId);

    List<Submission> findByProblemId(Long problemId);

    List<Submission> findByUserIdAndProblemId(Long userId, Long problemId);

    List<Submission> findByStatus(Submission.SubmissionStatus status);

    List<Submission> findByUserIdOrderBySubmittedAtDesc(Long userId);
}
