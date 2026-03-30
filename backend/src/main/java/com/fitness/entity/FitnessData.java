package com.fitness.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "fitness_data")
public class FitnessData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String studentId;
    private String name;
    private String classId;
    private String testItem;
    private Double score;
    private Double height;
    private Double weight;
    private LocalDateTime testDate;
    private String dataSource;
}
