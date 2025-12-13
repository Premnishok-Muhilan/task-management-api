// ProjectMemberDto.java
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
public class ProjectMemberDto {
    private UserDto user;
    private ProjectRole role;
    private LocalDateTime joinedAt;
}
