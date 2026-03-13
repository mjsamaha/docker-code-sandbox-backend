package com.mjsamaha.codearena.testcase;

import java.util.List;

public interface ITestCaseService {
    List<TestCase> getTestCasesByProblemId(Long problemId);

    TestCase getTestCaseById(Long id);

    TestCase createTestCase(Long problemId, TestCase testCase);

    TestCase updateTestCase(Long id, TestCase testCase);

    void deleteTestCase(Long id);
}
