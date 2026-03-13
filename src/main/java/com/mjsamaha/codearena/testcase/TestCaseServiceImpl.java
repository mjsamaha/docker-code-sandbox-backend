package com.mjsamaha.codearena.testcase;

import com.mjsamaha.codearena.problem.IProblemRepository;
import com.mjsamaha.codearena.problem.Problem;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TestCaseServiceImpl implements ITestCaseService {

    private final ITestCaseRepository testCaseRepository;
    private final IProblemRepository problemRepository;


    public TestCaseServiceImpl(ITestCaseRepository testCaseRepository, IProblemRepository problemRepository) {
        this.testCaseRepository = testCaseRepository;
        this.problemRepository = problemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestCase> getTestCasesByProblemId(Long problemId) {
        if (!problemRepository.existsById(problemId)) {
            throw new EntityNotFoundException("Problem not found with id: " + problemId);
        }
        return testCaseRepository.findByProblemId(problemId);
    }

    @Override
    @Transactional(readOnly = true)
    public TestCase getTestCaseById(Long id) {
        return testCaseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TestCase not found with id: " + id));
    }

    @Override
    @Transactional
    public TestCase createTestCase(Long problemId, TestCase testCase) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new EntityNotFoundException("Problem not found with id: " + problemId));
        testCase.setProblem(problem);
        return testCaseRepository.save(testCase);
    }

    @Override
    @Transactional
    public TestCase updateTestCase(Long id, TestCase testCase) {
        TestCase existing = testCaseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TestCase not found with id: " + id));
        existing.setInput(testCase.getInput());
        existing.setExpectedOutput(testCase.getExpectedOutput());
        return testCaseRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteTestCase(Long id) {
        if (!testCaseRepository.existsById(id)) {
            throw new EntityNotFoundException("TestCase not found with id: " + id);
        }
        testCaseRepository.deleteById(id);
    }
}
