package slayboiy.Task_Management.System.task.service;


import jakarta.persistence.EntityNotFoundException;
import slayboiy.Task_Management.System.task.*;
import slayboiy.Task_Management.System.task.Task;
import slayboiy.Task_Management.System.task.persistence.TaskEntity;
import slayboiy.Task_Management.System.task.persistence.TaskRepository;
import slayboiy.Task_Management.System.user.Role;
import slayboiy.Task_Management.System.user.UserEntity;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import slayboiy.Task_Management.System.task.api.dto.UpdateTaskRequest;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;


@Service
public class TaskService {
    private final TaskMapper mapper;
    private final TaskRepository repository;

    public TaskService(
            TaskRepository repository,
            TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Task getTaskById(UserEntity user, Long id) {
        TaskEntity entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        if (user.getRole() == Role.EMPLOYEE && !Objects.equals(user.getId(), entity.getAssignedUserId())){
            throw new AccessDeniedException("EMPLOYEE can only view tasks assigned to them.");
        }
        return mapper.toDomain(entity);
    }

    public List<Task> getDeadlines(
            Long userId,
            LocalDate from,
            LocalDate to
    ) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "The start date must not be after the end date."
            );
        }
        LocalDateTime rangeStart = from.atStartOfDay();
        LocalDateTime rangeEnd = to.plusDays(1).atStartOfDay();

        return repository.findUserDeadlines(
                        userId,
                        rangeStart,
                        rangeEnd
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    public Page<Task> SearchAllByFilter(TaskSearchFilter filter, UserEntity currentUser) {
        LocalDate from = filter.from();
        LocalDate to = filter.to();
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must not be after the end date.");
        }
        LocalDateTime rangeStart = from == null ? null : from.atStartOfDay();
        LocalDateTime rangeEnd = to == null ? null : to.plusDays(1).atStartOfDay();

        int pageSize = filter.pageSize();
        int pageNumber = filter.pageNumber();
        TaskSearchFilter effectiveFilter = filter;


        if (currentUser.getRole() == Role.EMPLOYEE) {
            effectiveFilter = new TaskSearchFilter(
                    filter.title(),
                    filter.creatorId(),
                    currentUser.getId(),
                    filter.status(),
                    filter.priority(),
                    filter.pageSize(),
                    filter.pageNumber(),
                    from,
                    to,
                    filter.completed()
            );
        }

        String sortField = "createDateTime";
        if (effectiveFilter.status() == TaskStatus.IN_PROGRESS) {
            sortField = "startDateTime";
        } else if (effectiveFilter.status() == TaskStatus.DONE) {
            sortField = "doneDateTime";
        }

        var sortOrder = new Sort.Order(Sort.Direction.DESC, sortField, Sort.NullHandling.NULLS_LAST);
        var pageable = PageRequest.of(
                pageNumber, 
                pageSize, 
                Sort.by(sortOrder)
        );

        Page<TaskEntity> allEntities = repository.searchAllByFilter(
                effectiveFilter.title(),
                effectiveFilter.assignedUserId(),
                effectiveFilter.creatorId(),
                effectiveFilter.status(),
                effectiveFilter.priority(),
                rangeStart,
                rangeEnd,
                effectiveFilter.completed(),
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

    public Task updateTask(Long id, UpdateTaskRequest taskToUpdate, UserEntity currentUser) {
        var entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        validateManageAccess(entity, currentUser);
        if (entity.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Cannot change task status from " + entity.getStatus() + "to " + taskToUpdate);
        }
        entity.setTitle(taskToUpdate.title());
        entity.setDescription(taskToUpdate.description());

        if (currentUser.getRole() == Role.EMPLOYEE) {
            if (!Objects.equals(taskToUpdate.assignedUserId(), entity.getAssignedUserId())) {
                throw new AccessDeniedException("Only MANAGER or ADMIN can reassign tasks.");
            }
        } else {
            entity.setAssignedUserId(taskToUpdate.assignedUserId());
        }
        entity.setDeadlineDate(taskToUpdate.deadlineDate());
        entity.setPriority(taskToUpdate.priority());

        var savedToEntity = repository.save(entity);
        return mapper.toDomain(savedToEntity);
    }


    public void deleteTask(Long id, UserEntity currentUser) {
        var entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));
        validateManageAccess(entity, currentUser);
        repository.deleteById(id);
    }

    private void validateManageAccess(TaskEntity task, UserEntity currentUser) {
        if (currentUser.getRole() == Role.EMPLOYEE
                && (!Objects.equals(task.getCreatorId(), currentUser.getId())
                || !Objects.equals(task.getAssignedUserId(), currentUser.getId()))) {
            throw new AccessDeniedException("EMPLOYEE can only manage tasks they created and are currently assigned to.");
        }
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
        return activeUserTasksId.size() < 5;

    }

    public Task reopenTask(Long id, UserEntity currentUser) {
        var task = repository.findById(id).orElseThrow(() -> new EntityNotFoundException(
                "Not found task by id = " + id));
        Long assignee = task.getAssignedUserId();
        if (currentUser.getRole() == Role.EMPLOYEE && !Objects.equals(assignee, currentUser.getId())) {
            throw new AccessDeniedException("EMPLOYEE can only reopen their assigned tasks.");
        }
        if (task.getStatus() != TaskStatus.DONE) {
            throw new IllegalStateException("Only a completed task can be reopened.");
        }
        if (assignee == null || !validUser(assignee)) {
            throw new IllegalArgumentException("Reopening requires an assignee with fewer than 5 active tasks.");
        }
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setDoneDateTime(null);
        return mapper.toDomain(repository.save(task));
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
