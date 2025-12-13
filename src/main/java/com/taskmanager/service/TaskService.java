package com.taskmanager.service;

import com.taskmanager.dto.*;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final WebSocketService webSocketService;
    private final AuthorizationService authorizationService; // NEW

    @Transactional
    public TaskDto createTask(TaskCreateRequest request) {
        User currentUser = userService.getCurrentUser();

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check if user can create tasks (OWNER or MEMBER) - UPDATED
        authorizationService.requireTaskWriteAccess(request.getProjectId(), currentUser);

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setProject(project);

        if (request.getAssignedToId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            task.setAssignedTo(assignedUser);
        }

        task = taskRepository.save(task);

        TaskDto taskDto = mapToDto(task);
        webSocketService.sendTaskUpdate(project.getId(), "TASK_CREATED", taskDto);

        return taskDto;
    }

    @Cacheable(value = "tasks", key = "#id")
    public TaskDto getTaskById(Long id) {
        User currentUser = userService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        // Check read access - UPDATED
        authorizationService.requireReadAccess(task.getProject().getId(), currentUser);

        return mapToDto(task);
    }

    public PageResponse<TaskDto> getProjectTasks(Long projectId, Pageable pageable) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check read access - UPDATED
        authorizationService.requireReadAccess(projectId, currentUser);

        Page<Task> taskPage = taskRepository.findByProject(project, pageable);

        return PageResponse.<TaskDto>builder()
                .content(taskPage.getContent().stream().map(this::mapToDto).collect(Collectors.toList()))
                .pageNumber(taskPage.getNumber())
                .pageSize(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast())
                .build();
    }

    public PageResponse<TaskDto> getFilteredTasks(Long projectId, TaskFilterRequest filter, Pageable pageable) {
        User currentUser = userService.getCurrentUser();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check read access - UPDATED
        authorizationService.requireReadAccess(projectId, currentUser);

        User assignedTo = null;
        if (filter.getAssignedToId() != null) {
            assignedTo = userRepository.findById(filter.getAssignedToId()).orElse(null);
        }

        Page<Task> taskPage = taskRepository.findByFilters(
                project,
                filter.getStatus(),
                filter.getPriority(),
                assignedTo,
                filter.getDueDateFrom(),
                filter.getDueDateTo(),
                filter.getSearchTerm(),
                pageable
        );

        return PageResponse.<TaskDto>builder()
                .content(taskPage.getContent().stream().map(this::mapToDto).collect(Collectors.toList()))
                .pageNumber(taskPage.getNumber())
                .pageSize(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast())
                .build();
    }

    public PageResponse<TaskDto> getMyTasks(Pageable pageable) {
        User currentUser = userService.getCurrentUser();
        Page<Task> taskPage = taskRepository.findByAssignedTo(currentUser, pageable);

        return PageResponse.<TaskDto>builder()
                .content(taskPage.getContent().stream().map(this::mapToDto).collect(Collectors.toList()))
                .pageNumber(taskPage.getNumber())
                .pageSize(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast())
                .build();
    }

    @Transactional
    @CacheEvict(value = "tasks", key = "#id")
    public TaskDto updateTask(Long id, TaskUpdateRequest request) {
        User currentUser = userService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        // Check if user can update tasks (OWNER or MEMBER) - UPDATED
        authorizationService.requireTaskWriteAccess(task.getProject().getId(), currentUser);

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
            if (request.getStatus() == TaskStatus.COMPLETED) {
                task.setCompletedAt(LocalDateTime.now());
            } else {
                task.setCompletedAt(null);
            }
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getAssignedToId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            task.setAssignedTo(assignedUser);
        }

        task = taskRepository.save(task);

        TaskDto taskDto = mapToDto(task);
        webSocketService.sendTaskUpdate(task.getProject().getId(), "TASK_UPDATED", taskDto);

        return taskDto;
    }

    @Transactional
    @CacheEvict(value = "tasks", key = "#id")
    public void deleteTask(Long id) {
        User currentUser = userService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        // Check if user can delete tasks (OWNER or MEMBER) - UPDATED
        authorizationService.requireTaskWriteAccess(task.getProject().getId(), currentUser);

        Long projectId = task.getProject().getId();
        taskRepository.delete(task);

        TaskDto taskDto = mapToDto(task);
        webSocketService.sendTaskUpdate(projectId, "TASK_DELETED", taskDto);
    }

    private TaskDto mapToDto(Task task) {
        TaskDto.TaskDtoBuilder builder = TaskDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .completedAt(task.getCompletedAt())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt());

        if (task.getAssignedTo() != null) {
            builder.assignedTo(mapUserToDto(task.getAssignedTo()));
        }

        return builder.build();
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
}