package com.taskmaster.service;

import com.taskmaster.entity.Role;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.User;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedAccessException;
import com.taskmaster.repository.TeamMemberRepository;
import com.taskmaster.repository.UserRepository;
import org.springframework.stereotype.Component;

/** Centralizes task authorization rules so command methods stay focused on state changes. */
@Component
public class TaskAccessPolicy {

    private final UserRepository userRepository;
    private final TeamMemberRepository teamMemberRepository;

    public TaskAccessPolicy(UserRepository userRepository, TeamMemberRepository teamMemberRepository) {
        this.userRepository = userRepository;
        this.teamMemberRepository = teamMemberRepository;
    }

    public void requireCreatorOrAdmin(Task task, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (!task.getCreator().getId().equals(userId) && user.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedAccessException(
                    "Access denied: only the task creator or an admin can perform this action");
        }
    }

    public void requireViewAccess(Task task, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        boolean directlyInvolved = task.getCreator().getId().equals(userId)
                || (task.getAssignee() != null && task.getAssignee().getId().equals(userId));
        boolean teamMember = task.getTeam() != null
                && teamMemberRepository.existsByTeamIdAndUserId(task.getTeam().getId(), userId);
        if (!directlyInvolved && !teamMember && user.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedAccessException("You do not have access to this task");
        }
    }

    public void requireStatusUpdateAccess(Task task, Long userId) {
        boolean creator = task.getCreator().getId().equals(userId);
        boolean assignee = task.getAssignee() != null && task.getAssignee().getId().equals(userId);
        boolean teamMember = task.getTeam() != null
                && teamMemberRepository.existsByTeamIdAndUserId(task.getTeam().getId(), userId);
        if (!creator && !assignee && !teamMember) {
            throw new UnauthorizedAccessException(
                    "You do not have permission to update the status of this task");
        }
    }

    public void requireTeamMembership(Long teamId, Long userId) {
        if (!teamMemberRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new UnauthorizedAccessException("You are not a member of this team");
        }
    }
}
