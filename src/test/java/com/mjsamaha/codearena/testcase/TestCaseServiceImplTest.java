package com.mjsamaha.codearena.testcase;

import com.mjsamaha.codearena.problem.IProblemRepository;
import com.mjsamaha.codearena.problem.Problem;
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
class TestCaseServiceImplTest {

    @Mock
    private ITestCaseRepository testCaseRepository;

    @Mock
    private IProblemRepository problemRepository;

    @InjectMocks
    private TestCaseServiceImpl testCaseService;

    private Problem problem;
    private TestCase testCase;

    @BeforeEach
    void setUp() {
        problem = new Problem();
        problem.setId(1L);
        problem.setTitle("Add Two Numbers");

        testCase = new TestCase();
        testCase.setId(1L);
        testCase.setProblem(problem);
        testCase.setInput("3 5");
        testCase.setExpectedOutput("8");
    }

    @Test
    void getTestCasesByProblemId_existingProblem_returnsTestCases() {
        when(problemRepository.existsById(1L)).thenReturn(true);
        when(testCaseRepository.findByProblemId(1L)).thenReturn(List.of(testCase));

        List<TestCase> result = testCaseService.getTestCasesByProblemId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getInput()).isEqualTo("3 5");
    }

    @Test
    void getTestCasesByProblemId_nonExistingProblem_throwsEntityNotFoundException() {
        when(problemRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> testCaseService.getTestCasesByProblemId(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getTestCaseById_existingId_returnsTestCase() {
        when(testCaseRepository.findById(1L)).thenReturn(Optional.of(testCase));

        TestCase result = testCaseService.getTestCaseById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getInput()).isEqualTo("3 5");
    }

    @Test
    void getTestCaseById_nonExistingId_throwsEntityNotFoundException() {
        when(testCaseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.getTestCaseById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createTestCase_existingProblem_savesTestCase() {
        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));
        when(testCaseRepository.save(testCase)).thenReturn(testCase);

        TestCase result = testCaseService.createTestCase(1L, testCase);

        assertThat(result.getInput()).isEqualTo("3 5");
        assertThat(result.getProblem()).isEqualTo(problem);
        verify(testCaseRepository).save(testCase);
    }

    @Test
    void createTestCase_nonExistingProblem_throwsEntityNotFoundException() {
        when(problemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.createTestCase(99L, testCase))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(testCaseRepository, never()).save(any());
    }

    @Test
    void updateTestCase_existingId_updatesFields() {
        TestCase updated = new TestCase();
        updated.setInput("0 0");
        updated.setExpectedOutput("0");

        when(testCaseRepository.findById(1L)).thenReturn(Optional.of(testCase));
        when(testCaseRepository.save(any(TestCase.class))).thenReturn(testCase);

        TestCase result = testCaseService.updateTestCase(1L, updated);

        assertThat(result.getInput()).isEqualTo("0 0");
        assertThat(result.getExpectedOutput()).isEqualTo("0");
        verify(testCaseRepository).save(testCase);
    }

    @Test
    void updateTestCase_nonExistingId_throwsEntityNotFoundException() {
        when(testCaseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> testCaseService.updateTestCase(99L, testCase))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteTestCase_existingId_deletesSuccessfully() {
        when(testCaseRepository.existsById(1L)).thenReturn(true);

        testCaseService.deleteTestCase(1L);

        verify(testCaseRepository).deleteById(1L);
    }

    @Test
    void deleteTestCase_nonExistingId_throwsEntityNotFoundException() {
        when(testCaseRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> testCaseService.deleteTestCase(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(testCaseRepository, never()).deleteById(any());
    }
}