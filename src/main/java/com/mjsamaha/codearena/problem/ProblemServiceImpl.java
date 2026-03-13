package com.mjsamaha.codearena.problem;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProblemServiceImpl implements IProblemService {

    private final IProblemRepository problemRepository;

    public ProblemServiceImpl(IProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Problem> getAllProblems() {
        return problemRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Problem> getProblemsByDifficulty(Problem.ProblemDifficulty problemDifficulty) {
        return problemRepository.findByProblemDifficulty(problemDifficulty);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Problem> getProblemsByLanguage(String language) {
        return problemRepository.findByLanguage(language);
    }

    @Override
    @Transactional(readOnly = true)
    public Problem getProblemById(Long id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Problem not found with id: " + id));
    }

    @Override
    @Transactional
    public Problem createProblem(Problem problem) {
        if (problemRepository.existsByTitle(problem.getTitle())) {
            throw new IllegalArgumentException("Problem with title '" + problem.getTitle() + "' already exists");
        }
        return problemRepository.save(problem);
    }

    @Override
    @Transactional
    public Problem updateProblem(Long id, Problem problem) {
        Problem existing = problemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Problem not found with id: " + id));
        existing.setTitle(problem.getTitle());
        existing.setDescription(problem.getDescription());
        existing.setProblemDifficulty(problem.getProblemDifficulty());
        existing.setLanguage(problem.getLanguage());
        return problemRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteProblem(Long id) {
        if (!problemRepository.existsById(id)) {
            throw new EntityNotFoundException("Problem not found with id: " + id);
        }
        problemRepository.deleteById(id);
    }
}
