package com.desafiointer.taskmanager.application.event;

public interface TaskEventPublisher {

    void publish(TaskChangedEvent event);
}
