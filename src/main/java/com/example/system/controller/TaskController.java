package com.example.system.controller;


import com.example.system.Task;
import com.example.system.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController //обработка http запросов
@RequestMapping("/tasks")
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    private final TaskService taskService;


    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }


    @GetMapping //получить список всех задач
    public ResponseEntity<List<Task>> getAllTasks() {
        log.info("Called 'getAllTasks' method");
        return ResponseEntity
                .status(HttpStatus.OK)
                .header("all tasks", "all")
                .body(taskService.getAllTasks());

    }


    @GetMapping("/{id}") //получить таску по айдишнику
    public ResponseEntity<Task> getTaskById(
            @PathVariable("id") Long id
    ) {
        log.info("Called 'getTaskById' method: id = {}", id);
        try {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(taskService.getTaskById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }


    @PostMapping
    public ResponseEntity<Task> createTask(
            @RequestBody Task taskToCreate
    ) {
        log.info("Called 'createTask' method");
        try {
            var createdTask = taskService.taskToCreate(taskToCreate);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(createdTask);
        } catch (NoSuchElementException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable("id") Long id,
            @RequestBody Task taskToUpdate
    ) {
        log.info("Called 'updateTask' method: id = {}", id);
        try {
            var updatedTask = taskService.taskToUpdate(id, taskToUpdate);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(updatedTask);
        } catch (NoSuchElementException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask (
            @PathVariable("id") Long id
    ) {
        log.info("Called 'deleteTask' method: id = {}", id);
        try {
            taskService.deleteTask(id);
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .build();
        } catch (NoSuchElementException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }


    }

}
