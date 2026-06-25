package com.desafiointer.taskmanager.infrastructure.event;

import com.desafiointer.taskmanager.application.event.TaskChangedEvent;
import com.desafiointer.taskmanager.application.event.TaskEventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SpringTaskEventPublisher implements TaskEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringTaskEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(TaskChangedEvent event) {
        applicationEventPublisher.publishEvent(event);
    }
}
