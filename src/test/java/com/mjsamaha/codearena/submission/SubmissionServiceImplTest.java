package com.mjsamaha.codearena.submission;

import com.mjsamaha.codearena.docker.DockerExecutionService;
import com.mjsamaha.codearena.docker.ExecutionResult;
import com.mjsamaha.codearena.problem.IProblemRepository;
import com.mjsamaha.codearena.problem.Problem;
import com.mjsamaha.codearena.testcase.ITestCaseRepository;
import com.mjsamaha.codearena.testcase.TestCase;
import com.mjsamaha.codearena.user.IUserRepository;
import com.mjsamaha.codearena.user.User;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceImplTest {

    @Mock
    private ISubmissionRepository submissionRepository;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IProblemRepository problemRepository;

    @Mock
    private DockerExecutionService dockerExecutionService;

    @Mock
    private ITestCaseRepository testCaseRepository;

    @InjectMocks
    private SubmissionServiceImpl submissionService;

    private User user;
    private Problem problem;
    private Submission submission;
    private TestCase testCase;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("mjsamaha");

        problem = new Problem();
        problem.setId(1L);
        problem.setTitle("Add Two Numbers");

        submission = new Submission();
        submission.setId(1L);
        submission.setUser(user);
        submission.setProblem(problem);
        submission.setCode("a, b = map(int, input().split())\nprint(a + b)");
        submission.setLanguage("python");
        submission.setStatus(Submission.SubmissionStatus.PENDING);

        testCase = new TestCase();
        testCase.setId(1L);
        testCase.setProblem(problem);
        testCase.setInput("3 5");
        testCase.setExpectedOutput("8");
    }

    @Test
    void getAllSubmissions_returnsAllSubmissions() {
        when(submissionRepository.findAll()).thenReturn(List.of(submission));

        List<Submission> result = submissionService.getAllSubmissions();

        assertThat(result).hasSize(1);
        verify(submissionRepository).findAll();
    }

    @Test
    void getSubmissionById_existingId_returnsSubmission() {
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        Submission result = submissionService.getSubmissionById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getLanguage()).isEqualTo("python");
    }

    @Test
    void getSubmissionById_nonExistingId_throwsEntityNotFoundException() {
        when(submissionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submissionService.getSubmissionById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getSubmissionsByUserId_existingUser_returnsSubmissions() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(submissionRepository.findByUserId(1L)).thenReturn(List.of(submission));

        List<Submission> result = submissionService.getSubmissionsByUserId(1L);

        assertThat(result).hasSize(1);
    }

    @Test
    void getSubmissionsByUserId_nonExistingUser_throwsEntityNotFoundException() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> submissionService.getSubmissionsByUserId(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createSubmission_validUserAndProblem_executesAndSaves() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));
        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);
        when(testCaseRepository.findByProblemId(1L)).thenReturn(List.of(testCase));
        when(dockerExecutionService.execute(any(Submission.class), anyList()))
                .thenReturn(new ExecutionResult(Submission.SubmissionStatus.ACCEPTED, 120, "8"));

        Submission result = submissionService.createSubmission(1L, 1L, submission);

        assertThat(result.getStatus()).isEqualTo(Submission.SubmissionStatus.ACCEPTED);
        verify(submissionRepository, times(2)).save(any(Submission.class));
        verify(dockerExecutionService).execute(any(Submission.class), anyList());
    }

    @Test
    void createSubmission_nonExistingUser_throwsEntityNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submissionService.createSubmission(99L, 1L, submission))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(submissionRepository, never()).save(any());
    }

    @Test
    void createSubmission_wrongAnswer_returnsWrongAnswerStatus() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));
        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);
        when(testCaseRepository.findByProblemId(1L)).thenReturn(List.of(testCase));
        when(dockerExecutionService.execute(any(Submission.class), anyList()))
                .thenReturn(new ExecutionResult(Submission.SubmissionStatus.WRONG_ANSWER, 80, "Expected: 8 | Got: 9"));

        Submission result = submissionService.createSubmission(1L, 1L, submission);

        assertThat(result.getStatus()).isEqualTo(Submission.SubmissionStatus.WRONG_ANSWER);
    }

    @Test
    void updateSubmissionResult_pendingSubmission_updatesSuccessfully() {
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        Submission result = submissionService.updateSubmissionResult(
                1L, Submission.SubmissionStatus.ACCEPTED, 120);

        assertThat(result.getStatus()).isEqualTo(Submission.SubmissionStatus.ACCEPTED);
        assertThat(result.getRuntime()).isEqualTo(120);
    }

    @Test
    void updateSubmissionResult_nonPendingSubmission_throwsIllegalStateException() {
        submission.setStatus(Submission.SubmissionStatus.ACCEPTED);
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        assertThatThrownBy(() -> submissionService.updateSubmissionResult(
                1L, Submission.SubmissionStatus.WRONG_ANSWER, 100))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    void deleteSubmission_existingId_deletesSuccessfully() {
        when(submissionRepository.existsById(1L)).thenReturn(true);

        submissionService.deleteSubmission(1L);

        verify(submissionRepository).deleteById(1L);
    }

    @Test
    void deleteSubmission_nonExistingId_throwsEntityNotFoundException() {
        when(submissionRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> submissionService.deleteSubmission(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(submissionRepository, never()).deleteById(any());
    }
}