// TaskFilterRequest.java
package com.taskmanager.dto;

import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskFilterRequest {
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDateFrom;
    private LocalDate dueDateTo;
    private Long assignedToId;
    private String searchTerm;
}