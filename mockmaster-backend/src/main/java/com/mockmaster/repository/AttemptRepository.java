package com.mockmaster.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mockmaster.model.Attempt;

@Repository
public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findByQuizId(Long quizId);
    List<Attempt> findByStudentName(String studentName);
    List<Attempt> findByQuizIdAndStudentName(Long quizId, String studentName);
}

