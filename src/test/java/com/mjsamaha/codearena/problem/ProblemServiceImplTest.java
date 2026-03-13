package com.mjsamaha.codearena.problem;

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
public class ProblemServiceImplTest {
    @Mock
    private IProblemRepository problemRepository;

    @InjectMocks
    private ProblemServiceImpl problemService;

    private Problem problem;

    @BeforeEach
    void setUp() {
        problem = new Problem();
        problem.setId(1L);
        problem.setTitle("Add Two Numbers");
        problem.setDescription("Given two integers return their sum.");
        problem.setProblemDifficulty(Problem.ProblemDifficulty.EASY);
        problem.setLanguage("python");
    }

    @Test
    void getAllProblems_returnsAllProblems() {
        when(problemRepository.findAll()).thenReturn(List.of(problem));

        List<Problem> result = problemService.getAllProblems();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Add Two Numbers");
        verify(problemRepository).findAll();
    }

    @Test
    void getProblemById_existingId_returnsProblem() {
        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));

        Problem result = problemService.getProblemById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Add Two Numbers");
    }

    @Test
    void getProblemById_nonExistingId_throwsEntityNotFoundException() {
        when(problemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> problemService.getProblemById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getProblemsByDifficulty_returnsFilteredProblems() {
        when(problemRepository.findByProblemDifficulty(Problem.ProblemDifficulty.EASY))  // was: findByDifficulty
                .thenReturn(List.of(problem));

        List<Problem> result = problemService.getProblemsByDifficulty(Problem.ProblemDifficulty.EASY);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getProblemDifficulty()).isEqualTo(Problem.ProblemDifficulty.EASY);
    }

    @Test
    void getProblemsByLanguage_returnsFilteredProblems() {
        when(problemRepository.findByLanguage("python")).thenReturn(List.of(problem));

        List<Problem> result = problemService.getProblemsByLanguage("python");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLanguage()).isEqualTo("python");
    }

    @Test
    void createProblem_newTitle_savesProblem() {
        when(problemRepository.existsByTitle("Add Two Numbers")).thenReturn(false);
        when(problemRepository.save(problem)).thenReturn(problem);

        Problem result = problemService.createProblem(problem);

        assertThat(result.getTitle()).isEqualTo("Add Two Numbers");
        verify(problemRepository).save(problem);
    }

    @Test
    void createProblem_duplicateTitle_throwsIllegalArgumentException() {
        when(problemRepository.existsByTitle("Add Two Numbers")).thenReturn(true);

        assertThatThrownBy(() -> problemService.createProblem(problem))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Add Two Numbers");

        verify(problemRepository, never()).save(any());
    }

    @Test
    void updateProblem_existingId_updatesFields() {
        Problem updated = new Problem();
        updated.setTitle("Updated Title");
        updated.setDescription("Updated description.");
        updated.setProblemDifficulty(Problem.ProblemDifficulty.MEDIUM);
        updated.setLanguage("java");

        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));
        when(problemRepository.save(any(Problem.class))).thenReturn(problem);

        Problem result = problemService.updateProblem(1L, updated);

        assertThat(result.getTitle()).isEqualTo("Updated Title");
        assertThat(result.getLanguage()).isEqualTo("java");
        verify(problemRepository).save(problem);
    }

    @Test
    void updateProblem_nonExistingId_throwsEntityNotFoundException() {
        when(problemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> problemService.updateProblem(99L, problem))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteProblem_existingId_deletesSuccessfully() {
        when(problemRepository.existsById(1L)).thenReturn(true);

        problemService.deleteProblem(1L);

        verify(problemRepository).deleteById(1L);
    }

    @Test
    void deleteProblem_nonExistingId_throwsEntityNotFoundException() {
        when(problemRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> problemService.deleteProblem(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verify(problemRepository, never()).deleteById(any());
    }
}
