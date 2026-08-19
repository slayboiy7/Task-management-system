package slayboiy.Task_Management.System.service;


import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import slayboiy.Task_Management.System.*;
import slayboiy.Task_Management.System.controller.TaskController;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class TaskService {
    private final TaskMapper mapper;
    private static final Logger log =  LoggerFactory.getLogger(TaskController.class);
    private final TaskRepository repository;

    public TaskService(
            TaskRepository repository,
            TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Task getTaskById(Long id) {
        TaskEntity entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));

        return mapper.toDomain(entity);
    }

    public org.springframework.data.domain.Page<Task> SearchAllByFilter(TaskSearchFilter filter) {
        int pageSize = filter.pageSize();
        int pageNumber = filter.pageNumber();

        String sortField = "createDateTime";
        if (filter.status() == TaskStatus.IN_PROGRESS) {
            sortField = "startDateTime";
        } else if (filter.status() == TaskStatus.DONE) {
            sortField = "doneDateTime";
        }

        var sortOrder = new Sort.Order(Sort.Direction.DESC, sortField, Sort.NullHandling.NULLS_LAST);
        var pageable = PageRequest.of(
                pageNumber, 
                pageSize, 
                Sort.by(sortOrder)
        );

        org.springframework.data.domain.Page<TaskEntity> allEntities = repository.searchAllByFilter(
                filter.title(),
                filter.assignedUserId(),
                filter.creatorId(),
                filter.status(),
                filter.priority(),
                pageable
        );

        return allEntities.map(mapper::toDomain);
    }

    public Task createTask(Task taskToCreate) {
        if (taskToCreate.id() != null){
            throw new IllegalArgumentException("Id should be empty");
        }
        if (taskToCreate.status() != null){
            throw new IllegalArgumentException("Status should be empty");
        }
        var taskToSave = mapper.toEntity(taskToCreate);
        taskToSave.setStatus(TaskStatus.CREATED);
        taskToSave.setCreateDateTime(LocalDateTime.now());

        var savedTask= repository.save(taskToSave);
        return mapper.toDomain(savedTask);
    }

    public Task updateTask(Long id, Task taskToUpdate) {
        var entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (entity.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot change task status from " + entity.getStatus() + "to " + taskToUpdate);
        }
        entity.setTitle(taskToUpdate.title());
        entity.setDescription(taskToUpdate.description());
        entity.setCreatorId(taskToUpdate.creatorId());
        entity.setAssignedUserId(taskToUpdate.assignedUserId());
        entity.setDeadlineDate(taskToUpdate.deadlineDate());
        entity.setPriority(taskToUpdate.priority());

        var savedToEntity = repository.save(entity);
        return mapper.toDomain(savedToEntity);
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
        taskEntity.setStartDateTime(LocalDateTime.now());
        repository.save(taskEntity);
        return mapper.toDomain(taskEntity);
    }

    private boolean validUser(Long Id) {
        List<Long> activeUserTasksId = repository.getActiveUserTasks(Id, TaskStatus.IN_PROGRESS);
        if (activeUserTasksId.size() < 5){
            return true;
        }
        log.info("Task limit exceeded (> 4): ids={}", activeUserTasksId);
        return false;
    }

    public Task doneTask(Long id) {
        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (taskEntity.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot complete a task that is not IN_PROGRESS");
        }
        if (taskEntity.getAssignedUserId() == null){
            throw new IllegalArgumentException("Cannot done task: assignedUserId must not be null");
        }
        if (taskEntity.getDeadlineDate() == null){
            throw new IllegalArgumentException("Cannot done task:  getDeadlineDate must not be null");
        }
        taskEntity.setStatus(TaskStatus.DONE);
        taskEntity.setDoneDateTime(LocalDateTime.now());
        repository.save(taskEntity);

        return mapper.toDomain(taskEntity);
    }
}
