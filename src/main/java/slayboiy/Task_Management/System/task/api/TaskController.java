package slayboiy.Task_Management.System.task.api;


import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import slayboiy.Task_Management.System.task.*;
import slayboiy.Task_Management.System.task.Task;
import slayboiy.Task_Management.System.task.TaskPriority;
import slayboiy.Task_Management.System.task.service.TaskSearchFilter;
import slayboiy.Task_Management.System.task.service.TaskService;
import slayboiy.Task_Management.System.user.UserEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import slayboiy.Task_Management.System.task.api.dto.UpdateTaskRequest;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    public final TaskService taskService;

    private static final Logger log =  LoggerFactory.getLogger(TaskController.class);

    public TaskController (TaskService taskService){
        this.taskService = taskService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserEntity currentUser

    ) {
        log.info("Called getTaskById: id ={}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getTaskById(currentUser, id));
    }

    @GetMapping("/deadlines")
    public List<Task> getDeadlines(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called deadlines");
        return taskService.getDeadlines(currentUser.getId(), from, to);
    }

    @GetMapping()
    public ResponseEntity<Page<Task>> getAllTasks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(required = false) Long assignedUserId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "0") Integer pageNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called getAllTasks by user={}", currentUser.getEmail());

        var filter = new TaskSearchFilter(
                title,
                creatorId,
                assignedUserId,
                status,
                priority,
                pageSize,
                pageNumber,
                from,
                to,
                completed
        );
        Page<Task> tasks = taskService.SearchAllByFilter(filter, currentUser);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(tasks.getTotalElements()))
                .body(tasks);
    }

    @PostMapping
    public ResponseEntity<Task> createTask(
            @Valid @RequestBody Task taskToCreate,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called createTask");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(taskToCreate, currentUser));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateTaskRequest taskToUpdate,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called updateTask id={}, taskToUpdate={}",
                id, taskToUpdate);

        var updated = taskService.updateTask(id, taskToUpdate, currentUser);
        return ResponseEntity.status(HttpStatus.OK)
                .body(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called deleteTask id={}", id);
        taskService.deleteTask(id, currentUser);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called startTask id={}", id);
        var started = taskService.startTask(id, currentUser);
        return ResponseEntity.status(HttpStatus.OK)
                .body(started);
    }

    @PostMapping("/{id}/reopen")
    public ResponseEntity<Task> reopenTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called reopen task id={}", id);
        return ResponseEntity.ok(taskService.reopenTask(id, currentUser));
    }

    @PostMapping("{id}/complete")
    public ResponseEntity<Task> completeTask(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called doneTask id={}", id);
        var done = taskService.doneTask(id, currentUser);
        return ResponseEntity.status(HttpStatus.OK)
                .body(done);
    }





}
