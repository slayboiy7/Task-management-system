package slayboiy.Task_Management.System;

public record TaskSearchFilter(
        String title,
        Long creatorId,
        Long assignedUserId,
        TaskStatus status,
        TaskPriority priority,
        Integer pageSize,
        Integer pageNumber
) {

}
