package com.desafiointer.taskmanager.api.controller;

import com.desafiointer.taskmanager.api.request.CreateTaskRequest;
import com.desafiointer.taskmanager.api.request.UpdateTaskRequest;
import com.desafiointer.taskmanager.api.response.TaskResponse;
import com.desafiointer.taskmanager.application.dto.CreateTaskCommand;
import com.desafiointer.taskmanager.application.dto.UpdateTaskCommand;
import com.desafiointer.taskmanager.application.service.TaskApplicationService;
import com.desafiointer.taskmanager.domain.model.Task;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskApplicationService taskApplicationService;

    public TaskController(TaskApplicationService taskApplicationService) {
        this.taskApplicationService = taskApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody CreateTaskRequest request) {
        Task task = taskApplicationService.create(new CreateTaskCommand(
                request.getTitle(),
                request.getDescription()
        ));
        return toResponse(task);
    }

    @GetMapping
    public List<TaskResponse> list() {
        return taskApplicationService.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @PutMapping("/{taskId}")
    public TaskResponse update(@PathVariable UUID taskId, @Valid @RequestBody UpdateTaskRequest request) {
        Task task = taskApplicationService.update(taskId, new UpdateTaskCommand(
                request.getTitle(),
                request.getDescription(),
                request.getStatus()
        ));
        return toResponse(task);
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID taskId) {
        taskApplicationService.delete(taskId);
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt()
        );
    }
}
