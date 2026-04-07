package com.todo.controller;

import com.todo.model.Todo;
import com.todo.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * TodoController — defines all REST API endpoints.
 *
 * Base URL: http://localhost:8080/api/todos
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │  METHOD  │  URL                          │  WHAT IT DOES            │
 * ├──────────┼───────────────────────────────┼──────────────────────────┤
 * │  GET     │  /api/todos                   │  Get all todos           │
 * │  GET     │  /api/todos/{id}              │  Get one todo by ID      │
 * │  GET     │  /api/todos/search?q=keyword  │  Search todos by title   │
 * │  GET     │  /api/todos/status?completed  │  Filter by status        │
 * │  GET     │  /api/todos/priority/{level}  │  Filter by priority      │
 * │  POST    │  /api/todos                   │  Create a new todo       │
 * │  PUT     │  /api/todos/{id}              │  Update a todo           │
 * │  PATCH   │  /api/todos/{id}/toggle       │  Toggle complete/pending │
 * │  DELETE  │  /api/todos/{id}              │  Delete a todo           │
 * └─────────────────────────────────────────────────────────────────────┘
 */
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // Allow requests from any frontend (dev-friendly)
public class TodoController {

    private final TodoService todoService;

    // ─────────────────────────────────────────
    //  GET ALL TODOS
    //  GET /api/todos
    // ─────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Todo>> getAllTodos() {
        log.info("GET /api/todos");
        List<Todo> todos = todoService.getAllTodos();
        return ResponseEntity.ok(todos);
    }

    // ─────────────────────────────────────────
    //  GET ONE TODO BY ID
    //  GET /api/todos/1
    // ─────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Todo> getTodoById(@PathVariable Long id) {
        log.info("GET /api/todos/{}", id);
        Todo todo = todoService.getTodoById(id);
        return ResponseEntity.ok(todo);
    }

    // ─────────────────────────────────────────
    //  SEARCH TODOS
    //  GET /api/todos/search?q=groceries
    // ─────────────────────────────────────────
    @GetMapping("/search")
    public ResponseEntity<List<Todo>> searchTodos(@RequestParam("q") String keyword) {
        log.info("GET /api/todos/search?q={}", keyword);
        return ResponseEntity.ok(todoService.searchTodos(keyword));
    }

    // ─────────────────────────────────────────
    //  FILTER BY STATUS
    //  GET /api/todos/status?completed=true
    // ─────────────────────────────────────────
    @GetMapping("/status")
    public ResponseEntity<List<Todo>> getTodosByStatus(@RequestParam boolean completed) {
        log.info("GET /api/todos/status?completed={}", completed);
        return ResponseEntity.ok(todoService.getTodosByStatus(completed));
    }

    // ─────────────────────────────────────────
    //  FILTER BY PRIORITY
    //  GET /api/todos/priority/HIGH
    // ─────────────────────────────────────────
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<Todo>> getTodosByPriority(@PathVariable Todo.Priority priority) {
        log.info("GET /api/todos/priority/{}", priority);
        return ResponseEntity.ok(todoService.getTodosByPriority(priority));
    }

    // ─────────────────────────────────────────
    //  CREATE A NEW TODO
    //  POST /api/todos
    //  Body: { "title": "Buy milk", "priority": "HIGH" }
    // ─────────────────────────────────────────
    @PostMapping
    public ResponseEntity<Todo> createTodo(@Valid @RequestBody Todo todo) {
        log.info("POST /api/todos — creating: {}", todo.getTitle());
        Todo created = todoService.createTodo(todo);
        return new ResponseEntity<>(created, HttpStatus.CREATED); // 201
    }

    // ─────────────────────────────────────────
    //  UPDATE A TODO
    //  PUT /api/todos/1
    //  Body: { "title": "Buy oat milk", "completed": false, "priority": "LOW" }
    // ─────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<Todo> updateTodo(@PathVariable Long id,
                                           @Valid @RequestBody Todo todo) {
        log.info("PUT /api/todos/{}", id);
        Todo updated = todoService.updateTodo(id, todo);
        return ResponseEntity.ok(updated);
    }

    // ─────────────────────────────────────────
    //  TOGGLE COMPLETE / INCOMPLETE
    //  PATCH /api/todos/1/toggle
    // ─────────────────────────────────────────
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Todo> toggleComplete(@PathVariable Long id) {
        log.info("PATCH /api/todos/{}/toggle", id);
        Todo updated = todoService.toggleComplete(id);
        return ResponseEntity.ok(updated);
    }

    // ─────────────────────────────────────────
    //  DELETE A TODO
    //  DELETE /api/todos/1
    // ─────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTodo(@PathVariable Long id) {
        log.info("DELETE /api/todos/{}", id);
        todoService.deleteTodo(id);
        return ResponseEntity.ok(Map.of("message", "Todo with id " + id + " deleted successfully"));
    }
}
