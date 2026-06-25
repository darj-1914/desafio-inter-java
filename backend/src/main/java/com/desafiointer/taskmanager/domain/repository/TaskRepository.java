package com.desafiointer.taskmanager.domain.repository;

import com.desafiointer.taskmanager.domain.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository {

    Task save(Task task);

    List<Task> findAll();

    Optional<Task> findById(UUID id);

    void deleteById(UUID id);
}
