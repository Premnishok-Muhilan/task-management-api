// WebSocketMessage.java
package com.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {
    private String type; // TASK_CREATED, TASK_UPDATED, TASK_DELETED
    private Long projectId;
    private TaskDto task;
    private String message;
}