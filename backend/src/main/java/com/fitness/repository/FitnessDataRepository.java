package com.fitness.repository;

import com.fitness.entity.FitnessData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface FitnessDataRepository extends JpaRepository<FitnessData, Long> {
    List<FitnessData> findByStudentIdOrderByTestDateDesc(String studentId);
    List<FitnessData> findByStudentIdInOrderByTestDateDesc(List<String> studentIds);
    List<FitnessData> findByStudentIdContaining(String studentId);
    List<FitnessData> findByStudentIdContainingOrNameContaining(String studentId, String name);

    @Query("SELECT f FROM FitnessData f WHERE " +
           "(:studentId IS NULL OR f.studentId LIKE %:studentId%) AND " +
           "(:classId IS NULL OR f.classId = :classId) AND " +
           "(:testItem IS NULL OR f.testItem = :testItem) AND " +
           "(:startDate IS NULL OR f.testDate >= :startDate) AND " +
           "(:endDate IS NULL OR f.testDate <= :endDate)")
    List<FitnessData> findByMultipleConditions(
        @Param("studentId") String studentId,
        @Param("classId") String classId,
        @Param("testItem") String testItem,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    List<FitnessData> findByTestDateBetween(LocalDateTime start, LocalDateTime end);
}
