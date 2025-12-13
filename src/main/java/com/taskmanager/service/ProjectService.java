package com.taskmanager.service;

import com.taskmanager.dto.*;
import com.taskmanager.enums.ProjectRole;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.ProjectMember;
import com.taskmanager.entity.ProjectMemberId;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectMemberRepository;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final AuthorizationService authorizationService; // NEW

    @Transactional
    public ProjectDto createProject(ProjectCreateRequest request) {
        User currentUser = userService.getCurrentUser();

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setOwner(currentUser);
        project.setIsActive(true);

        project = projectRepository.save(project);
        return mapToDto(project);
    }

    @Cacheable(value = "projects", key = "#id")
    public ProjectDto getProjectById(Long id) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        // Use authorization service - UPDATED
        authorizationService.requireReadAccess(id, currentUser);

        return mapToDto(project);
    }

    public PageResponse<ProjectDto> getAllAccessibleProjects(Pageable pageable) {
        User currentUser = userService.getCurrentUser();
        Page<Project> projectPage = projectRepository.findAllAccessibleProjects(currentUser, pageable);

        return PageResponse.<ProjectDto>builder()
                .content(projectPage.getContent().stream().map(this::mapToDto).collect(Collectors.toList()))
                .pageNumber(projectPage.getNumber())
                .pageSize(projectPage.getSize())
                .totalElements(projectPage.getTotalElements())
                .totalPages(projectPage.getTotalPages())
                .last(projectPage.isLast())
                .build();
    }

    @Transactional
    @CacheEvict(value = "projects", key = "#id")
    public ProjectDto updateProject(Long id, ProjectUpdateRequest request) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        // Only OWNER can update project - UPDATED
        authorizationService.requireProjectOwner(id, currentUser);

        if (request.getName() != null) {
            project.setName(request.getName());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getIsActive() != null) {
            project.setIsActive(request.getIsActive());
        }

        project = projectRepository.save(project);
        return mapToDto(project);
    }

    @Transactional
    @CacheEvict(value = "projects", key = "#id")
    public void deleteProject(Long id) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        // Only OWNER can delete project - UPDATED
        authorizationService.requireProjectOwner(id, currentUser);

        projectRepository.delete(project);
    }

    @Transactional
    public ProjectMemberDto addMember(Long projectId, AddMemberRequest request) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Only OWNER can add members - UPDATED
        authorizationService.requireMemberManagementAccess(projectId, currentUser);

        User userToAdd = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, request.getUserId())) {
            throw new IllegalArgumentException("User is already a member");
        }

        ProjectMember member = new ProjectMember();
        member.setId(new ProjectMemberId(projectId, request.getUserId()));
        member.setProject(project);
        member.setUser(userToAdd);
        member.setRole(request.getRole());

        member = projectMemberRepository.save(member);
        return mapToMemberDto(member);
    }

    public List<ProjectMemberDto> getProjectMembers(Long projectId) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Any member can view members list - UPDATED
        authorizationService.requireReadAccess(projectId, currentUser);

        return projectMemberRepository.findByProject(project).stream()
                .map(this::mapToMemberDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void removeMember(Long projectId, Long userId) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Only OWNER can remove members - UPDATED
        authorizationService.requireMemberManagementAccess(projectId, currentUser);

        User userToRemove = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        projectMemberRepository.deleteByProjectAndUser(project, userToRemove);
    }

    private ProjectDto mapToDto(Project project) {
        User currentUser = userService.getCurrentUser();
        ProjectRole userRole = authorizationService.getUserProjectRole(project.getId(), currentUser);

        return ProjectDto.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .owner(mapUserToDto(project.getOwner()))
                .isActive(project.getIsActive())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .taskCount(project.getTasks().size())
                .memberCount((int) projectMemberRepository.countByProject(project))
                .userRole(userRole) // Can be null now, which is fine
                .build();
    }

    private UserDto mapUserToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }

    private ProjectMemberDto mapToMemberDto(ProjectMember member) {
        return ProjectMemberDto.builder()
                .user(mapUserToDto(member.getUser()))
                .role(member.getRole())
                .joinedAt(member.getCreatedAt())
                .build();
    }
}