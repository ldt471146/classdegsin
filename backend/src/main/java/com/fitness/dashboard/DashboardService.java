package com.fitness.dashboard;

import com.fitness.repository.FitnessDataRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DashboardService {
    private final FitnessDataRepository dataRepository;

    public DashboardService(FitnessDataRepository dataRepository) {
        this.dataRepository = dataRepository;
    }

    public Map<String, Object> getDashboardData() {
        Map<String, Object> result = new HashMap<>();
        long total = dataRepository.count();
        double avgScore = dataRepository.findAll().stream()
            .mapToDouble(d -> d.getScore() != null ? d.getScore() : 0)
            .average().orElse(0);

        result.put("totalRecords", total);
        result.put("avgScore", Math.round(avgScore * 10) / 10.0);
        result.put("totalStudents", dataRepository.findAll().stream()
            .map(d -> d.getStudentId()).distinct().count());

        return result;
    }
}
