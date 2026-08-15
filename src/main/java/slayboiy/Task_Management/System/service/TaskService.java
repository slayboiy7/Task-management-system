package slayboiy.Task_Management.System.service;


import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import slayboiy.Task_Management.System.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    private final Map<Long, Task> taskMap;
    private final AtomicLong idCounter;

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
        taskMap = new HashMap<>();
        idCounter = new AtomicLong();

    }

    public Task toDomainTask(TaskEntity task) {
        return new Task(
                task.getId(),
                task.getCreatorId(),
                task.getAssignedUserId(),
                task.getStatus(),
                task.getCreateDateTime(),
                task.getDeadlineDate(),
                task.getPriority(),
                task.getDoneDateTime()
        );
    }


    public Task getTaskById(Long id) {
        TaskEntity entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));

        return toDomainTask(entity);
    }

    public List<Task> findAllTask() {
        List <TaskEntity> allEntities = repository.findAll();

        return allEntities.stream()
                .map(this::toDomainTask
                ).toList();
    }

    public Task createTask(Task taskToCreate) {
        if (taskToCreate.id() != null){
            throw new IllegalArgumentException("Id should be empty");
        }
        if (taskToCreate.status() != null){
            throw new IllegalArgumentException("Status should be empty");
        }
        var entityToSave = new TaskEntity(
                null,
                taskToCreate.creatorId(),
                taskToCreate.assignedUserId(),
                TaskStatus.CREATED,
                taskToCreate.createDateTime(),
                taskToCreate.deadlineDate(),
                taskToCreate.priority(),
                taskToCreate.doneDateTime()
        );
        var savedEntity = repository.save(entityToSave);

        return toDomainTask(savedEntity);
    }

    public Task updateTask(Long id, Task taskToUpdate) {
        var entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (entity.getStatus() == TaskStatus.DONE && taskToUpdate.status() != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot change task status from " + entity.getStatus() + "to " + taskToUpdate);
        }
        var updateTask = new TaskEntity(
                null,
                taskToUpdate.creatorId(),
                taskToUpdate.assignedUserId(),
                taskToUpdate.status(),
                taskToUpdate.createDateTime(),
                taskToUpdate.deadlineDate(),
                taskToUpdate.priority(),
                taskToUpdate.doneDateTime()
        );

        var savedToEntity = repository.save(updateTask);
        return toDomainTask(savedToEntity);
    }


    public void deleteTask(Long id) {
        if(!repository.existsById(id)){
            throw new EntityNotFoundException("Not found task by id = " + id);
        }
        repository.deleteById(id);
    }

    public Task startTask(Long id) {
        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (taskEntity.getAssignedUserId() == null) {
            throw new IllegalArgumentException("Cannot start task: assignedUserId must not be null");
        }
        if (!validUser(taskEntity.getAssignedUserId())){
            throw new IllegalArgumentException(String.format(
                    "Task limit exceeded: user (ID: %d) cannot have more than 5 active tasks concurrently.",
                    taskEntity.getAssignedUserId()));
        }
        taskEntity.setStatus(TaskStatus.IN_PROGRESS);
        repository.save(taskEntity);
        return toDomainTask(taskEntity);
    }

    private boolean validUser(Long Id) {
        var allTask = repository.findAll();
        long counter = 0;

        for (TaskEntity existingTask: allTask) {
            if (existingTask.getStatus() == TaskStatus.IN_PROGRESS && Objects.equals(existingTask.getAssignedUserId(), Id)){
                counter++;
                if (counter > 4){
                    return false;
                }
            }
        }
        return true;
    }

    public Task doneTask(Long id) {
        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (taskEntity.getAssignedUserId() == null){
            throw new IllegalArgumentException("Cannot done task: assignedUserId must not be null");
        }
        if (taskEntity.getDeadlineDate() == null){
            throw new IllegalArgumentException("Cannot done task:  getDeadlineDate must not be null");
        }
        taskEntity.setStatus(TaskStatus.DONE);
        taskEntity.setDoneDateTime(LocalDateTime.now());
        repository.save(taskEntity);

        return toDomainTask(taskEntity);
    }
}
