package com.taskmanager.repository;

import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByProject(Project project, Pageable pageable);

    Page<Task> findByProjectAndStatus(Project project, TaskStatus status, Pageable pageable);

    Page<Task> findByProjectAndPriority(Project project, TaskPriority priority, Pageable pageable);

    Page<Task> findByAssignedTo(User user, Pageable pageable);

    List<Task> findByProjectAndStatus(Project project, TaskStatus status);

    // UPDATED QUERY - Fixed for PostgreSQL
    @Query("SELECT t FROM Task t WHERE t.project = :project " +
            "AND (:status IS NULL OR t.status = :status) " +
            "AND (:priority IS NULL OR t.priority = :priority) " +
            "AND (:assignedTo IS NULL OR t.assignedTo = :assignedTo) " +
            "AND (:dueDateFrom IS NULL OR t.dueDate >= :dueDateFrom) " +
            "AND (:dueDateTo IS NULL OR t.dueDate <= :dueDateTo) " +
            "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
            "LOWER(t.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Task> findByFilters(
            @Param("project") Project project,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("assignedTo") User assignedTo,
            @Param("dueDateFrom") LocalDate dueDateFrom,
            @Param("dueDateTo") LocalDate dueDateTo,
            @Param("searchTerm") String searchTerm,
            Pageable pageable
    );

    @Query("SELECT COUNT(t) FROM Task t WHERE t.project = :project AND t.status = :status")
    long countByProjectAndStatus(@Param("project") Project project, @Param("status") TaskStatus status);

    List<Task> findByDueDateBeforeAndStatusNot(LocalDate date, TaskStatus status);
}