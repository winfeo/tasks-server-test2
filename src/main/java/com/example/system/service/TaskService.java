package com.example.system.service;


import com.example.system.Task;
import com.example.system.TaskPriority;
import com.example.system.TaskStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service //бинес-логика
public class TaskService {

    private final Map<Long, Task> taskMap;

    private final AtomicLong idCounter;


    public TaskService() {
        this.taskMap = new HashMap<>();
        this.idCounter = new AtomicLong();
    }


    public Task getTaskById (
            Long id
    ) {
        if(!taskMap.containsKey(id)){
            throw new NoSuchElementException("Not found task with id: " + id);
        }
        return taskMap.get(id);
    }


    public List<Task> getAllTasks() {
        return taskMap.values().stream().toList();
    }


    public Task taskToCreate(
            Task taskToCreate
    ) {
        if(taskToCreate.id() != null) {
            throw new IllegalArgumentException("Id should be empty");
        }
        if(taskToCreate.status() != null) {
            throw new IllegalArgumentException("Task status should be empty");
        }
        if(taskToCreate.createDateTime().isAfter(taskToCreate.deadlineDate())){
            throw new IllegalArgumentException("Start date should be later than end date");
        }

        var newTask = new Task(
                idCounter.incrementAndGet(),
                taskToCreate.creatorId(),
                taskToCreate.assignedUserId(),
                TaskStatus.CREATED,
                taskToCreate.createDateTime(),
                taskToCreate.deadlineDate(),
                TaskPriority.LOW
        );

        taskMap.put(newTask.id(), newTask);
        return newTask;
    }


    public Task taskToUpdate(
            Long id,
            Task taskToUpdate
    ) {
        if(!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Can't find task: id = " + id);
        }
        var task = taskMap.get(id);
        if(task.status().equals(TaskStatus.DONE)) {
            throw new IllegalStateException("Can't modify DONE status task: id = " + id);
        }

        var updatedTask =  new Task(
                task.id(),
                taskToUpdate.creatorId(),
                taskToUpdate.assignedUserId(),
                taskToUpdate.status(),
                taskToUpdate.createDateTime(),
                taskToUpdate.deadlineDate(),
                taskToUpdate.priority()
        );

        taskMap.put(updatedTask.id(), updatedTask);
        return updatedTask;
    }

    public void deleteTask(
            Long id
    ) {
        if(!taskMap.containsKey(id)) {
            throw new NoSuchElementException("Can't find task: id = " + id);
        }

        taskMap.remove(id);
    }
}
