package com.desafiointer.taskmanager.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Task {

    private final UUID id;
    private String title;
    private String description;
    private TaskStatus status;
    private final Instant createdAt;

    private Task(UUID id, String title, String description, TaskStatus status, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.title = validateTitle(title);
        this.description = normalizeDescription(description);
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static Task create(String title, String description) {
        return new Task(UUID.randomUUID(), title, description, TaskStatus.PENDING, Instant.now());
    }

    public static Task restore(UUID id, String title, String description, TaskStatus status, Instant createdAt) {
        return new Task(id, title, description, status, createdAt);
    }

    public void update(String title, String description, TaskStatus status) {
        this.title = validateTitle(title);
        this.description = normalizeDescription(description);
        this.status = Objects.requireNonNull(status, "status must not be null");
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

    private static String validateTitle(String value) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        return normalized;
    }

    private static String normalizeDescription(String value) {
        return value == null ? null : value.trim();
    }
}
