package com.mjsamaha.codearena.config;

import com.mjsamaha.codearena.problem.IProblemRepository;
import com.mjsamaha.codearena.problem.Problem;
import com.mjsamaha.codearena.testcase.ITestCaseRepository;
import com.mjsamaha.codearena.testcase.TestCase;
import com.mjsamaha.codearena.user.IUserRepository;
import com.mjsamaha.codearena.user.User;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements ApplicationRunner {

    private final IProblemRepository problemRepository;
    private final ITestCaseRepository testCaseRepository;
    private final IUserRepository userRepository;

    public DataLoader(IProblemRepository problemRepository, ITestCaseRepository testCaseRepository, IUserRepository userRepository) {
        this.problemRepository = problemRepository;
        this.testCaseRepository = testCaseRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (userRepository.count() == 0) seedUser();

        if (problemRepository.count() > 0) return;
        seedAddTwoNumbers();
    }

    private void seedUser() {
        User user = new User();
        user.setUsername("matt");
        user.setEmail("matt@codearena.com");
        userRepository.save(user);
    }

    private void seedAddTwoNumbers() {
        Problem problem = new Problem();
        problem.setTitle("Add Two Numbers");
        problem.setDescription("""
        Given two integers a and b, return their sum.
        
        Input:
        Two space-separated integers on a single line.
        
        Output:
        A single integer representing the sum of a and b.
        
        Example:
        Input:  3 5
        Output: 8
        
        Note: Your solution must be in Java. Read input using Scanner.
        """);
        problem.setProblemDifficulty(Problem.ProblemDifficulty.EASY);
        problem.setLanguage("java");

        problem = problemRepository.save(problem);

        TestCase tc1 = new TestCase();
        tc1.setProblem(problem);
        tc1.setInput("3 5");
        tc1.setExpectedOutput("8");

        TestCase tc2 = new TestCase();
        tc2.setProblem(problem);
        tc2.setInput("0 0");
        tc2.setExpectedOutput("0");

        TestCase tc3 = new TestCase();
        tc3.setProblem(problem);
        tc3.setInput("-4 10");
        tc3.setExpectedOutput("6");

        TestCase tc4 = new TestCase();
        tc4.setProblem(problem);
        tc4.setInput("100 200");
        tc4.setExpectedOutput("300");

        testCaseRepository.save(tc1);
        testCaseRepository.save(tc2);
        testCaseRepository.save(tc3);
        testCaseRepository.save(tc4);
    }
}
