package com.taskmaster.service;

import com.taskmaster.entity.Team;
import com.taskmaster.entity.User;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.repository.TeamRepository;
import com.taskmaster.repository.UserRepository;
import org.springframework.stereotype.Component;

/** Resolves IDs supplied by task commands into domain entities. */
@Component
public class TaskReferenceResolver {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    public TaskReferenceResolver(UserRepository userRepository, TeamRepository teamRepository) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
    }

    public User user(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    public User assignee(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User (assignee)", "id", id));
    }

    public Team team(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", id));
    }
}
