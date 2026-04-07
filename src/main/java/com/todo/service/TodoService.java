package com.todo.service;

import com.todo.model.Todo;

import java.util.List;

public interface TodoService {
    List<Todo> getAllTodos();
    Todo getTodoById(Long id);
    Todo createTodo(Todo todo);
    Todo updateTodo(Long id, Todo todo);
    void deleteTodo(Long id);
    List<Todo> getTodosByStatus(boolean completed);
    List<Todo> getTodosByPriority(Todo.Priority priority);
    List<Todo> searchTodos(String keyword);
    Todo toggleComplete(Long id);
}
