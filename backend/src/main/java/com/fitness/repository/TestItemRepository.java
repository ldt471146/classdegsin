package com.fitness.repository;

import com.fitness.entity.TestItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TestItemRepository extends JpaRepository<TestItem, Long> {
    List<TestItem> findAllByEnabledTrueOrderBySortOrderAscIdAsc();
    List<TestItem> findAllByOrderBySortOrderAscIdAsc();
    Optional<TestItem> findByName(String name);
}
