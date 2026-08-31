package com.taskmaster.service;

import com.taskmaster.dto.TaskSearchCriteria;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.TeamMember;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * TaskSpecification builds a dynamic JPA Criteria query from a TaskSearchCriteria object.
 *
 * Supports filtering by:
 *  - keyword (title OR description LIKE %query%)
 *  - status (exact match)
 *  - priority (exact match)
 *  - assigneeId (exact match)
 *  - creatorId (exact match)
 *  - teamId (exact match)
 *  - dueDate range (dueBefore / dueAfter)
 *
 * All criteria are ANDed together; only non-null fields are applied.
 */
public class TaskSpecification implements Specification<Task> {

    private final TaskSearchCriteria criteria;

    public TaskSpecification(TaskSearchCriteria criteria) {
        this.criteria = criteria;
    }

    @Override
    public Predicate toPredicate(Root<Task> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        List<Predicate> predicates = new ArrayList<>();

        if (criteria.getViewerId() != null && !criteria.isViewerAdmin()) {
            Subquery<Long> teamMemberships = query.subquery(Long.class);
            Root<TeamMember> membership = teamMemberships.from(TeamMember.class);
            teamMemberships.select(membership.get("team").get("id"))
                    .where(cb.equal(membership.get("user").get("id"), criteria.getViewerId()));
            predicates.add(cb.or(
                    cb.equal(root.get("creator").get("id"), criteria.getViewerId()),
                    cb.equal(root.get("assignee").get("id"), criteria.getViewerId()),
                    root.get("team").get("id").in(teamMemberships)
            ));
        }

        // Keyword search — title OR description contains the query string (case-insensitive)
        if (criteria.getQuery() != null && !criteria.getQuery().isBlank()) {
            String likePattern = "%" + criteria.getQuery().toLowerCase() + "%";
            Predicate titleMatch = cb.like(cb.lower(root.get("title")), likePattern);
            Predicate descMatch = cb.like(cb.lower(root.get("description")), likePattern);
            predicates.add(cb.or(titleMatch, descMatch));
        }

        // Status filter — exact enum match
        if (criteria.getStatus() != null) {
            predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
        }

        // Priority filter — exact enum match
        if (criteria.getPriority() != null) {
            predicates.add(cb.equal(root.get("priority"), criteria.getPriority()));
        }

        // Assignee filter — tasks assigned to a specific user
        if (criteria.getAssigneeId() != null) {
            predicates.add(cb.equal(root.get("assignee").get("id"), criteria.getAssigneeId()));
        }

        // Creator filter — tasks created by a specific user
        if (criteria.getCreatorId() != null) {
            predicates.add(cb.equal(root.get("creator").get("id"), criteria.getCreatorId()));
        }

        // Team filter — tasks belonging to a specific team
        if (criteria.getTeamId() != null) {
            predicates.add(cb.equal(root.get("team").get("id"), criteria.getTeamId()));
        }

        // Due date range — tasks due AFTER the given date
        if (criteria.getDueAfter() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("dueDate"), criteria.getDueAfter()));
        }

        // Due date range — tasks due BEFORE the given date
        if (criteria.getDueBefore() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("dueDate"), criteria.getDueBefore()));
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}
