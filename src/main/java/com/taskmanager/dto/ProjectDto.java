package com.taskmanager.dto;

import com.taskmanager.enums.ProjectRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDto {
    private Long id;
    private String name;
    private String description;
    private UserDto owner;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer taskCount;
    private Integer memberCount;
    private ProjectRole userRole; // Current user's role in this project (OWNER/MEMBER/VIEWER)
}