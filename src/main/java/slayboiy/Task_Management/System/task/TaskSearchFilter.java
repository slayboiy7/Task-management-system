package slayboiy.Task_Management.System.task;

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
