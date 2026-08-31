package com.taskmaster.controller;

import com.taskmaster.dto.TaskSearchCriteria;
import com.taskmaster.entity.TaskPriority;
import com.taskmaster.entity.TaskStatus;
import com.taskmaster.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Converts HTTP query strings into the typed criteria used by the task query layer. */
@Component
public class TaskSearchCriteriaFactory {

    public TaskSearchCriteria create(String query, String status, String priority,
                                     Long assigneeId, Long teamId,
                                     String dueBefore, String dueAfter) {
        TaskSearchCriteria criteria = new TaskSearchCriteria();
        criteria.setQuery(query);
        criteria.setAssigneeId(assigneeId);
        criteria.setTeamId(teamId);
        criteria.setStatus(parseEnum(TaskStatus.class, status, "status"));
        criteria.setPriority(parseEnum(TaskPriority.class, priority, "priority"));
        criteria.setDueBefore(parseDateTime(dueBefore, "dueBefore"));
        criteria.setDueAfter(parseDateTime(dueAfter, "dueAfter"));
        return criteria;
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String value, String field) {
        if (value == null) return null;
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Invalid " + field + " value: " + value);
        }
    }

    private LocalDateTime parseDateTime(String value, String field) {
        if (value == null) return null;
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new BadRequestException("Invalid " + field + " date-time: " + value);
        }
    }
}
