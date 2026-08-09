package slayboiy.Task_Management.System.service;


import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import slayboiy.Task_Management.System.Task;
import slayboiy.Task_Management.System.TaskPriority;
import slayboiy.Task_Management.System.TaskStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    private final Map<Long, Task> taskMap;
    private final AtomicLong idCounter;

    public TaskService() {
        taskMap = new HashMap<>();
        idCounter = new AtomicLong();
    }


    public Task getTaskById(Long id) {
        if (!taskMap.containsKey(id)){
            throw new EntityNotFoundException("Not found task by id = " + id);
        }
        return taskMap.get(id);
    }

    public List<Task> findAllTask() {
        return taskMap.values().stream().toList();
    }

    public Task createTask(Task taskToCreate) {
        if (taskToCreate.id() != null){
            throw new IllegalArgumentException("Id should be empty");
        }
        if (taskToCreate.status() != null){
            throw new IllegalArgumentException("Status should be empty");
        }
        var newTask = new Task(
                idCounter.incrementAndGet(),
                taskToCreate.creatorId(),
                taskToCreate.assignedUserId(),
                TaskStatus.CREATED,
                taskToCreate.createDateTime(),
                taskToCreate.deadlineDate(),
                taskToCreate.priority()
        );
        taskMap.put(newTask.id(), newTask);
        return newTask;
    }

    public Task updateTask(Long id, Task taskToUpdate) {
        if(!taskMap.containsKey(id)){
            throw new EntityNotFoundException("Not found task by id = " + id);
        }
        var task = taskMap.get(id);
        if (task.status() == TaskStatus.DONE && taskToUpdate.status() != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot change task status from " + task.status() + "to " + taskToUpdate);
        }
        var updateTask = new Task(
                task.id(),
                taskToUpdate.creatorId(),
                taskToUpdate.assignedUserId(),
                taskToUpdate.status(),
                taskToUpdate.createDateTime(),
                taskToUpdate.deadlineDate(),
                taskToUpdate.priority()
        );
        taskMap.put(task.id(), updateTask);
        return updateTask;
    }


    public void deleteTask(Long id) {
        if(!taskMap.containsKey(id)){
            throw new EntityNotFoundException("Not found task by id = " + id);
        }
        taskMap.remove(id);
    }
}
