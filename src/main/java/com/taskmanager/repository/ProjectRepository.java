// ProjectRepository.java
package com.taskmanager.repository;

import com.taskmanager.entity.Project;
import com.taskmanager.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Page<Project> findByOwner(User owner, Pageable pageable);

    @Query("SELECT p FROM Project p WHERE p.owner = :user OR p.id IN " +
            "(SELECT pm.project.id FROM ProjectMember pm WHERE pm.user = :user)")
    Page<Project> findAllAccessibleProjects(@Param("user") User user, Pageable pageable);

    @Query("SELECT p FROM Project p WHERE p.owner = :user OR p.id IN " +
            "(SELECT pm.project.id FROM ProjectMember pm WHERE pm.user = :user)")
    List<Project> findAllAccessibleProjects(@Param("user") User user);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Project p " +
            "WHERE p.id = :projectId AND (p.owner = :user OR p.id IN " +
            "(SELECT pm.project.id FROM ProjectMember pm WHERE pm.user = :user))")
    boolean hasAccess(@Param("projectId") Long projectId, @Param("user") User user);

    Optional<Project> findByIdAndOwner(Long id, User owner);
}
