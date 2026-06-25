package com.desafiointer.taskmanager.application.event;

import com.desafiointer.taskmanager.domain.model.TaskStatus;

import java.time.Instant;
import java.util.UUID;

public class TaskChangedEvent {

    private final UUID taskId;
    private final String title;
    private final TaskEventType type;
    private final TaskStatus status;
    private final Instant occurredAt;

    public TaskChangedEvent(UUID taskId, String title, TaskEventType type, TaskStatus status, Instant occurredAt) {
        this.taskId = taskId;
        this.title = title;
        this.type = type;
        this.status = status;
        this.occurredAt = occurredAt;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public TaskEventType getType() {
        return type;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
