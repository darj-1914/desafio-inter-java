package com.desafiointer.taskmanager.infrastructure.event;

import com.desafiointer.taskmanager.application.event.TaskChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class TaskAuditEventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskAuditEventHandler.class);

    @Async
    @EventListener
    public void onTaskChanged(TaskChangedEvent event) {
        LOGGER.info(
                "task_event_processed taskId={} type={} status={} title=\"{}\" occurredAt={}",
                event.getTaskId(),
                event.getType(),
                event.getStatus(),
                event.getTitle(),
                event.getOccurredAt()
        );
    }
}
