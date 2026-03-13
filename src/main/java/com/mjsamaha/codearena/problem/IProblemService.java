package com.mjsamaha.codearena.problem;

import java.util.List;

public interface IProblemService {
    List<Problem> getAllProblems();

    List<Problem> getProblemsByDifficulty(Problem.ProblemDifficulty problemDifficulty);

    List<Problem> getProblemsByLanguage(String language);

    Problem getProblemById(Long id);

    Problem createProblem(Problem problem);

    Problem updateProblem(Long id, Problem problem);

    void deleteProblem(Long id);
}
