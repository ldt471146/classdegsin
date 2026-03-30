package com.fitness.service;

import com.fitness.entity.CollectTemplate;
import com.fitness.repository.CollectTemplateRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CollectTemplateService {
    private final CollectTemplateRepository repository;

    public CollectTemplateService(CollectTemplateRepository repository) {
        this.repository = repository;
    }

    public List<CollectTemplate> listByOwner(String username) {
        return repository.findByOwnerUsernameOrderByIdDesc(username);
    }

    public CollectTemplate create(String username, CollectTemplate template) {
        template.setId(null);
        template.setOwnerUsername(username);
        return repository.save(template);
    }

    public CollectTemplate update(String username, Long id, CollectTemplate template) {
        CollectTemplate existing = repository.findById(id).orElseThrow();
        if (!username.equals(existing.getOwnerUsername())) {
            throw new IllegalArgumentException("无权修改该模板");
        }
        existing.setTemplateName(template.getTemplateName());
        existing.setClassId(template.getClassId());
        existing.setTestItem(template.getTestItem());
        existing.setNote(template.getNote());
        return repository.save(existing);
    }

    public void delete(String username, Long id) {
        CollectTemplate existing = repository.findById(id).orElseThrow();
        if (!username.equals(existing.getOwnerUsername())) {
            throw new IllegalArgumentException("无权删除该模板");
        }
        repository.delete(existing);
    }
}
