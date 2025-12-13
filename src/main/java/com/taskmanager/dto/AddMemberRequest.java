// AddMemberRequest.java - FIXED VERSION (NO DEFAULT VALUE)
package com.taskmanager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.taskmanager.enums.ProjectRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for adding a member to a project
 *
 * Example JSON:
 * {
 *   "userId": 2,
 *   "role": "MEMBER"
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddMemberRequest {

    /**
     * ID of the user to add as a project member
     */
    @NotNull(message = "User ID is required")
    @JsonProperty("userId")
    private Long userId;

    /**
     * Role to assign to the user in the project
     * Valid values: OWNER, MEMBER, VIEWER
     */
    @NotNull(message = "Project role is required")
    @JsonProperty("role")
    private ProjectRole role;  // ← REMOVED DEFAULT VALUE - this was causing the 400 error
}