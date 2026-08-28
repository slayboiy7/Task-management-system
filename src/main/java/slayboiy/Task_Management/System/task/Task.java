package slayboiy.Task_Management.System.task;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;

import java.time.LocalDateTime;

public record Task(
    Long id,
    @NotNull
    String title,

    String description,

    Long creatorId,

    Long assignedUserId,

    TaskStatus status,

    LocalDateTime createDateTime,

    @NotNull
    @Future
    LocalDateTime deadlineDate,

    @NotNull
    TaskPriority priority,

    LocalDateTime doneDateTime,

    LocalDateTime startDateTime
)
{

}
