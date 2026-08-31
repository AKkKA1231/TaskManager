package com.taskmaster.repository;

import com.taskmaster.entity.Task;
import com.taskmaster.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    List<Task> findByAssigneeId(Long assigneeId);
    Page<Task> findByAssigneeId(Long assigneeId, Pageable pageable);
    List<Task> findByCreatorId(Long creatorId);
    List<Task> findByTeamId(Long teamId);
    List<Task> findByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);
}
