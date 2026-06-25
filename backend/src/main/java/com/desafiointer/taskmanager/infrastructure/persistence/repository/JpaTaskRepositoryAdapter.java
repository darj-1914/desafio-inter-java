package com.desafiointer.taskmanager.infrastructure.persistence.repository;

import com.desafiointer.taskmanager.domain.model.Task;
import com.desafiointer.taskmanager.domain.repository.TaskRepository;
import com.desafiointer.taskmanager.infrastructure.persistence.entity.TaskEntity;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class JpaTaskRepositoryAdapter implements TaskRepository {

    private final SpringDataTaskRepository springDataTaskRepository;

    public JpaTaskRepositoryAdapter(SpringDataTaskRepository springDataTaskRepository) {
        this.springDataTaskRepository = springDataTaskRepository;
    }

    @Override
    public Task save(Task task) {
        TaskEntity entity = toEntity(task);
        TaskEntity savedEntity = springDataTaskRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public List<Task> findAll() {
        return springDataTaskRepository.findAll().stream()
                .map(this::toDomain)
                .sorted(Comparator.comparing(Task::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return springDataTaskRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        springDataTaskRepository.deleteById(id);
    }

    private TaskEntity toEntity(Task task) {
        TaskEntity entity = new TaskEntity();
        entity.setId(task.getId());
        entity.setTitle(task.getTitle());
        entity.setDescription(task.getDescription());
        entity.setStatus(task.getStatus());
        entity.setCreatedAt(task.getCreatedAt());
        return entity;
    }

    private Task toDomain(TaskEntity entity) {
        return Task.restore(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
