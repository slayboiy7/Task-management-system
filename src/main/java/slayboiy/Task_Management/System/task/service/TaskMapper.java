package slayboiy.Task_Management.System.task.service;

import org.springframework.stereotype.Component;
import slayboiy.Task_Management.System.task.Task;
import slayboiy.Task_Management.System.task.persistence.TaskEntity;

@Component
public class TaskMapper {
    public Task toDomain(TaskEntity task) {
        return new Task(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getCreatorId(),
                task.getAssignedUserId(),
                task.getStatus(),
                task.getCreateDateTime(),
                task.getDeadlineDate(),
                task.getPriority(),
                task.getDoneDateTime(),
                task.getStartDateTime()
        );
    }

    public TaskEntity toEntity(Task task) {
        return new TaskEntity(
                task.id(),
                task.title(),
                task.description(),
                task.creatorId(),
                task.assignedUserId(),
                task.status(),
                task.createDateTime(),
                task.deadlineDate(),
                task.priority(),
                task.doneDateTime(),
                task.startDateTime()
        );
    }
}
