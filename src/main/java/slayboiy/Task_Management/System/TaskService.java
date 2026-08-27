package slayboiy.Task_Management.System;


import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import slayboiy.Task_Management.System.security.Role;
import slayboiy.Task_Management.System.security.UserEntity;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDateTime;
import java.time.LocalDate;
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

    public List<Task> getDeadlines(Long userId, LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must not be after the end date.");
        }

        return repository
                .findAllByAssignedUserIdAndDeadlineDateGreaterThanEqualAndDeadlineDateLessThanOrderByDeadlineDateAsc(
                        userId,
                        from.atStartOfDay(),
                        to.plusDays(1).atStartOfDay()
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    public Page<Task> SearchAllByFilter(TaskSearchFilter filter) {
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

        Page<TaskEntity> allEntities = repository.searchAllByFilter(
                filter.title(),
                filter.assignedUserId(),
                filter.creatorId(),
                filter.status(),
                filter.priority(),
                pageable
        );

        return allEntities.map(mapper::toDomain);
    }

    public Task createTask(Task taskToCreate, UserEntity currentUser) {
        if (taskToCreate.id() != null){
            throw new IllegalArgumentException("Id should be empty");
        }
        if (taskToCreate.status() != null){
            throw new IllegalArgumentException("Status should be empty");
        }
        var taskToSave = mapper.toEntity(taskToCreate);
        taskToSave.setStatus(TaskStatus.CREATED);
        taskToSave.setCreateDateTime(LocalDateTime.now());
        taskToSave.setCreatorId(currentUser.getId());
        if (currentUser.getRole() == Role.EMPLOYEE) {
            taskToSave.setAssignedUserId(currentUser.getId());
        }

        var savedTask = repository.save(taskToSave);
        return mapper.toDomain(savedTask);
    }

    public Task updateTask(Long id, Task taskToUpdate, UserEntity currentUser) {
        var entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (entity.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot change task status from " + entity.getStatus() + "to " + taskToUpdate);
        }
        if (currentUser.getRole() == Role.EMPLOYEE && !entity.getCreatorId().equals(currentUser.getId())) {
             throw new AccessDeniedException("EMPLOYEE can only access tasks assigned to them or created by them.");
        }
        if (!Objects.equals(taskToUpdate.creatorId(), entity.getCreatorId())) {
            throw new IllegalArgumentException("Task creator cannot be changed.");
        }
        entity.setTitle(taskToUpdate.title());
        entity.setDescription(taskToUpdate.description());

        if (currentUser.getRole() != Role.EMPLOYEE) {
            entity.setAssignedUserId(taskToUpdate.assignedUserId());
        }
        entity.setDeadlineDate(taskToUpdate.deadlineDate());
        entity.setPriority(taskToUpdate.priority());

        var savedToEntity = repository.save(entity);
        return mapper.toDomain(savedToEntity);
    }


    public void deleteTask(Long id, UserEntity currentUser) {
        var entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        if (currentUser.getRole() == Role.EMPLOYEE && !entity.getCreatorId().equals(currentUser.getId())) {
             throw new AccessDeniedException("EMPLOYEE can only manage their own tasks.");
        }
        repository.deleteById(id);
    }

    public Task startTask(Long id, UserEntity currentUser) {
        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (taskEntity.getAssignedUserId() == null) {
            throw new IllegalArgumentException("Cannot start task: assignedUserId must not be null");
        }
        
        if (currentUser.getRole() == Role.EMPLOYEE && !taskEntity.getAssignedUserId().equals(currentUser.getId())) {
             throw new AccessDeniedException("EMPLOYEE can only start their assigned tasks.");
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

    public Task doneTask(Long id, UserEntity currentUser) {
        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (taskEntity.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot complete a task that is not IN_PROGRESS");
        }
        if (taskEntity.getAssignedUserId() == null){
            throw new IllegalArgumentException("Cannot done task: assignedUserId must not be null");
        }
        
        if (currentUser.getRole() == Role.EMPLOYEE && !taskEntity.getAssignedUserId().equals(currentUser.getId())) {
             throw new AccessDeniedException("EMPLOYEE can only complete their assigned tasks.");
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
