package com.mjsamaha.codearena.problem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IProblemRepository extends JpaRepository<Problem, Long> {

    List<Problem> findByProblemDifficulty(Problem.ProblemDifficulty problemDifficulty);

    List<Problem> findByLanguage(String language);

    List<Problem> findByProblemDifficultyAndLanguage(Problem.ProblemDifficulty problemDifficulty, String language);

    boolean existsByTitle(String title);
}