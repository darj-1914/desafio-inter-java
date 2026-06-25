package com.desafiointer.taskmanager.application.service;

import com.desafiointer.taskmanager.application.dto.CreateTaskCommand;
import com.desafiointer.taskmanager.application.dto.UpdateTaskCommand;
import com.desafiointer.taskmanager.application.event.TaskChangedEvent;
import com.desafiointer.taskmanager.application.event.TaskEventPublisher;
import com.desafiointer.taskmanager.application.event.TaskEventType;
import com.desafiointer.taskmanager.domain.exception.TaskNotFoundException;
import com.desafiointer.taskmanager.domain.model.Task;
import com.desafiointer.taskmanager.domain.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TaskApplicationService {

    private final TaskRepository taskRepository;
    private final TaskEventPublisher taskEventPublisher;

    public TaskApplicationService(TaskRepository taskRepository, TaskEventPublisher taskEventPublisher) {
        this.taskRepository = taskRepository;
        this.taskEventPublisher = taskEventPublisher;
    }

    @Transactional
    public Task create(CreateTaskCommand command) {
        Task task = Task.create(command.getTitle(), command.getDescription());
        Task savedTask = taskRepository.save(task);
        publishEvent(savedTask, TaskEventType.CREATED);
        return savedTask;
    }

    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    @Transactional
    public Task update(UUID taskId, UpdateTaskCommand command) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        task.update(command.getTitle(), command.getDescription(), command.getStatus());
        Task savedTask = taskRepository.save(task);
        publishEvent(savedTask, TaskEventType.UPDATED);
        return savedTask;
    }

    @Transactional
    public void delete(UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        taskRepository.deleteById(task.getId());
        publishEvent(task, TaskEventType.DELETED);
    }

    private void publishEvent(Task task, TaskEventType eventType) {
        taskEventPublisher.publish(new TaskChangedEvent(
                task.getId(),
                task.getTitle(),
                eventType,
                task.getStatus(),
                Instant.now()
        ));
    }
}
