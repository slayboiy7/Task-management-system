package slayboiy.Task_Management.System.task.service;

import slayboiy.Task_Management.System.task.TaskStatus;

import slayboiy.Task_Management.System.task.TaskPriority;

import java.time.LocalDate;

public record TaskSearchFilter(
        String title,
        Long creatorId,
        Long assignedUserId,
        TaskStatus status,
        TaskPriority priority,
        Integer pageSize,
        Integer pageNumber,
        LocalDate from,
        LocalDate to,
        Boolean completed
) {

}
