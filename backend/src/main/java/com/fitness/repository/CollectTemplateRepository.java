package com.fitness.repository;

import com.fitness.entity.CollectTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollectTemplateRepository extends JpaRepository<CollectTemplate, Long> {
    List<CollectTemplate> findByOwnerUsernameOrderByIdDesc(String ownerUsername);
}
