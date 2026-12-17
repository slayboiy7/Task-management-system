package slayboiy.Task_Management.System.task.api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import slayboiy.Task_Management.System.task.TaskPriority;

import java.time.LocalDateTime;

public record UpdateTaskRequest(
        @NotNull String title,
        String description,
        Long assignedUserId,
        @NotNull @Future LocalDateTime deadlineDate,
        @NotNull TaskPriority priority
) {
}
