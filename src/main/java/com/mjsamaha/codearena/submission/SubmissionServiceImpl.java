package com.mjsamaha.codearena.submission;

import com.mjsamaha.codearena.docker.DockerExecutionService;
import com.mjsamaha.codearena.docker.ExecutionResult;
import com.mjsamaha.codearena.problem.IProblemRepository;
import com.mjsamaha.codearena.problem.IProblemService;
import com.mjsamaha.codearena.problem.Problem;
import com.mjsamaha.codearena.testcase.ITestCaseRepository;
import com.mjsamaha.codearena.testcase.TestCase;
import com.mjsamaha.codearena.user.IUserRepository;
import com.mjsamaha.codearena.user.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmissionServiceImpl implements ISubmissionService{

    private final ISubmissionRepository submissionRepository;
    private final IUserRepository userRepository;
    private final IProblemRepository problemRepository;
    private final DockerExecutionService dockerExecutionService;
    private final ITestCaseRepository testCaseRepository;

    public SubmissionServiceImpl(
            ISubmissionRepository submissionRepository,
            IUserRepository userRepository,
            IProblemRepository problemRepository,
            DockerExecutionService dockerExecutionService,
            ITestCaseRepository testCaseRepository) {
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.problemRepository = problemRepository;
        this.dockerExecutionService = dockerExecutionService;
        this.testCaseRepository = testCaseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found with id: " + userId);
        }
        return submissionRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByProblemId(Long problemId) {
        if (!problemRepository.existsById(problemId)) {
            throw new EntityNotFoundException("Problem not found with id: " + problemId);
        }
        return submissionRepository.findByProblemId(problemId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByUserIdAndProblemId(Long userId, Long problemId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found with id: " + userId);
        }
        if (!problemRepository.existsById(problemId)) {
            throw new EntityNotFoundException("Problem not found with id: " + problemId);
        }
        return submissionRepository.findByUserIdAndProblemId(userId, problemId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByStatus(Submission.SubmissionStatus status) {
        return submissionRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getRecentSubmissionsByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found with id: " + userId);
        }
        return submissionRepository.findByUserIdOrderBySubmittedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Submission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + id));
    }

    @Override
    @Transactional
    public Submission createSubmission(Long userId, Long problemId, Submission submission) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new EntityNotFoundException("Problem not found with id: " + problemId));

        submission.setUser(user);
        submission.setProblem(problem);
        submission.setStatus(Submission.SubmissionStatus.PENDING);
        submission.setRuntime(null);
        Submission saved = submissionRepository.save(submission);

        List<TestCase> testCases = testCaseRepository.findByProblemId(problemId);
        ExecutionResult result = dockerExecutionService.execute(saved, testCases);

        saved.setStatus(result.getStatus());
        saved.setRuntime(result.getRuntime());
        saved.setOutput(result.getOutput());  // add this
        return submissionRepository.save(saved);
    }

    @Override
    @Transactional
    public Submission updateSubmissionResult(Long id, Submission.SubmissionStatus status, Integer runtime) {
        Submission existing = submissionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + id));
        if (existing.getStatus() != Submission.SubmissionStatus.PENDING) {
            throw new IllegalStateException("Cannot update result of a submission that is not PENDING");
        }
        existing.setStatus(status);
        existing.setRuntime(runtime);
        return submissionRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteSubmission(Long id) {
        if (!submissionRepository.existsById(id)) {
            throw new EntityNotFoundException("Submission not found with id: " + id);
        }
        submissionRepository.deleteById(id);
    }


}
