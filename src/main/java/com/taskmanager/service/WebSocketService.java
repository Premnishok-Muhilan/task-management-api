// WebSocketService.java
package com.taskmanager.service;

import com.taskmanager.dto.TaskDto;
import com.taskmanager.dto.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendTaskUpdate(Long projectId, String type, TaskDto task) {
        try {
            WebSocketMessage message = WebSocketMessage.builder()
                    .type(type)
                    .projectId(projectId)
                    .task(task)
                    .message(getMessageText(type, task))
                    .build();

            // Send to specific project channel
            messagingTemplate.convertAndSend("/topic/project/" + projectId, message);

            log.info("Sent WebSocket message: {} for project: {}", type, projectId);
        } catch (Exception e) {
            log.error("Error sending WebSocket message", e);
        }
    }

    private String getMessageText(String type, TaskDto task) {
        return switch (type) {
            case "TASK_CREATED" -> "New task created: " + task.getTitle();
            case "TASK_UPDATED" -> "Task updated: " + task.getTitle();
            case "TASK_DELETED" -> "Task deleted: " + task.getTitle();
            default -> "Task change: " + task.getTitle();
        };
    }
}