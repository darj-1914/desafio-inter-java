package com.desafiointer.taskmanager.application.dto;

import com.desafiointer.taskmanager.domain.model.TaskStatus;

public class UpdateTaskCommand {

    private final String title;
    private final String description;
    private final TaskStatus status;

    public UpdateTaskCommand(String title, String description, TaskStatus status) {
        this.title = title;
        this.description = description;
        this.status = status;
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
}
