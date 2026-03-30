package com.fitness.service;

import com.fitness.entity.TestItem;
import com.fitness.repository.TestItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestItemService {
    private final TestItemRepository repository;

    public TestItemService(TestItemRepository repository) {
        this.repository = repository;
    }

    public List<TestItem> listEnabled() {
        return repository.findAllByEnabledTrueOrderBySortOrderAscIdAsc();
    }

    public List<TestItem> listAll() {
        return repository.findAllByOrderBySortOrderAscIdAsc();
    }

    public TestItem create(TestItem item) {
        if (item.getEnabled() == null) {
            item.setEnabled(true);
        }
        if (item.getSortOrder() == null) {
            item.setSortOrder(99);
        }
        return repository.save(item);
    }

    public TestItem update(Long id, TestItem item) {
        TestItem existing = repository.findById(id).orElseThrow();
        existing.setName(item.getName());
        existing.setCategory(item.getCategory());
        existing.setUnit(item.getUnit());
        existing.setDescription(item.getDescription());
        existing.setSortOrder(item.getSortOrder() == null ? existing.getSortOrder() : item.getSortOrder());
        existing.setEnabled(item.getEnabled() == null ? existing.getEnabled() : item.getEnabled());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
