package com.desafiointer.taskmanager.api.response;

import com.desafiointer.taskmanager.domain.model.TaskStatus;

import java.time.Instant;
import java.util.UUID;

public class TaskResponse {

    private final UUID id;
    private final String title;
    private final String description;
    private final TaskStatus status;
    private final Instant createdAt;

    public TaskResponse(UUID id, String title, String description, TaskStatus status, Instant createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
