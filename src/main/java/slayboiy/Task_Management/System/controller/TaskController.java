package slayboiy.Task_Management.System.controller;


import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import slayboiy.Task_Management.System.Task;
import slayboiy.Task_Management.System.TaskPriority;
import slayboiy.Task_Management.System.TaskSearchFilter;
import slayboiy.Task_Management.System.TaskStatus;
import slayboiy.Task_Management.System.service.TaskService;

import java.util.List;


@RestController
@RequestMapping("/tasks")
public class TaskController {
    public final TaskService taskService;

    private static final Logger log =  LoggerFactory.getLogger(TaskController.class);

    public TaskController (TaskService taskService){
        this.taskService = taskService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable("id") Long id
    ) {
        log.info("Called getTaskById: id ={}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getTaskById(id));
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTask(
            @RequestParam(required = false) Long creatorId,
            @RequestParam(required = false) Long assignedUserId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "0") Integer pageNumber

    ) {
        log.info("Called getAllTasks");
        var filter = new TaskSearchFilter(
                creatorId,
                assignedUserId,
                status,
                priority,
                pageSize,
                pageNumber
        );
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.SearchAllByFilter(filter));
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(
            @RequestBody @Valid Task taskToCreate
    ) {
        log.info("Called createTask");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(taskToCreate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable("id") Long id,
            @RequestBody @Valid Task taskToUpdate
    ) {
        log.info("Called updateTask id={}, taskToUpdate={}",
                id, taskToUpdate);

        var updated = taskService.updateTask(id, taskToUpdate);
        return ResponseEntity.status(HttpStatus.OK)
                .body(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("id") Long id
    ) {
        log.info("Called deleteTask id={}", id);
        taskService.deleteTask(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Task> startTask(
            @PathVariable("id") Long id
    ) {
        log.info("Called startTask id={}", id);
        var started = taskService.startTask(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(started);
    }

    @PostMapping("{id}/complete")
    public ResponseEntity<Task> doneTask(
            @PathVariable("id") Long id
    ){
        log.info("Called doneTask id={}", id);
        var done = taskService.doneTask(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(done);
    }





}
