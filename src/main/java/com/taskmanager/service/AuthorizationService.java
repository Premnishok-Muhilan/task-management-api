package com.taskmanager.service;

import com.taskmanager.entity.Project;
import com.taskmanager.entity.ProjectMember;
import com.taskmanager.entity.User;
import com.taskmanager.enums.ProjectRole;
import com.taskmanager.exception.UnauthorizedException;
import com.taskmanager.repository.ProjectMemberRepository;
import com.taskmanager.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthorizationService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;

    /**
     * Check if user has any access to the project (OWNER, MEMBER, or VIEWER)
     */
    public boolean hasProjectAccess(Long projectId, User user) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new UnauthorizedException("Project not found"));

        // Owner always has access
        if (project.getOwner().getId().equals(user.getId())) {
            return true;
        }

        // Check if user is a member
        return projectMemberRepository.existsByProjectIdAndUserId(projectId, user.getId());
    }

    /**
     * Get user's role in a project
     * Returns null if user has no access (instead of throwing exception)
     */
    public ProjectRole getUserProjectRole(Long projectId, User user) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isEmpty()) {
            return null;
        }

        Project project = projectOpt.get();

        // Owner has highest privileges
        if (project.getOwner().getId().equals(user.getId())) {
            return ProjectRole.OWNER;
        }

        // Check member role
        Optional<ProjectMember> member = projectMemberRepository
                .findByProjectIdAndUserId(projectId, user.getId());

        return member.map(ProjectMember::getRole).orElse(null);
    }

    /**
     * Get user's role in a project (throws exception if no access)
     */
    public ProjectRole getUserProjectRoleOrThrow(Long projectId, User user) {
        ProjectRole role = getUserProjectRole(projectId, user);
        if (role == null) {
            throw new UnauthorizedException("You don't have access to this project");
        }
        return role;
    }

    /**
     * Check if user can modify project settings (only OWNER)
     */
    public void requireProjectOwner(Long projectId, User user) {
        ProjectRole role = getUserProjectRoleOrThrow(projectId, user);
        if (role != ProjectRole.OWNER) {
            throw new UnauthorizedException("Only project owner can perform this action");
        }
    }

    /**
     * Check if user can create/update tasks (OWNER or MEMBER)
     */
    public void requireTaskWriteAccess(Long projectId, User user) {
        ProjectRole role = getUserProjectRoleOrThrow(projectId, user);
        if (role == ProjectRole.VIEWER) {
            throw new UnauthorizedException("Viewers cannot create or modify tasks");
        }
    }

    /**
     * Check if user can read project/tasks (OWNER, MEMBER, or VIEWER)
     */
    public void requireReadAccess(Long projectId, User user) {
        if (!hasProjectAccess(projectId, user)) {
            throw new UnauthorizedException("You don't have access to this project");
        }
    }

    /**
     * Check if user can manage project members (only OWNER)
     */
    public void requireMemberManagementAccess(Long projectId, User user) {
        requireProjectOwner(projectId, user);
    }
}