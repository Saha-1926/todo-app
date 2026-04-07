package com.todo.service;

import com.todo.exception.ResourceNotFoundException;
import com.todo.model.Todo;
import com.todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;

    @Override
    public List<Todo> getAllTodos() {
        log.debug("Fetching all todos");
        return todoRepository.findAll();
    }

    @Override
    public Todo getTodoById(Long id) {
        log.debug("Fetching todo with id: {}", id);
        return todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found with id: " + id));
    }

    @Override
    public Todo createTodo(Todo todo) {
        log.debug("Creating todo: {}", todo.getTitle());
        return todoRepository.save(todo);
    }

    @Override
    public Todo updateTodo(Long id, Todo updatedTodo) {
        log.debug("Updating todo with id: {}", id);
        Todo existingTodo = getTodoById(id);
        existingTodo.setTitle(updatedTodo.getTitle());
        existingTodo.setDescription(updatedTodo.getDescription());
        existingTodo.setCompleted(updatedTodo.isCompleted());
        existingTodo.setPriority(updatedTodo.getPriority());
        return todoRepository.save(existingTodo);
    }

    @Override
    public void deleteTodo(Long id) {
        log.debug("Deleting todo with id: {}", id);
        getTodoById(id);
        todoRepository.deleteById(id);
    }

    @Override
    public List<Todo> getTodosByStatus(boolean completed) {
        return todoRepository.findByCompleted(completed);
    }

    @Override
    public List<Todo> getTodosByPriority(Todo.Priority priority) {
        return todoRepository.findByPriority(priority);
    }

    @Override
    public List<Todo> searchTodos(String keyword) {
        log.debug("Searching todos with keyword: {}", keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            return todoRepository.findAll();
        }
        return todoRepository.findByTitleContainingIgnoreCase(keyword);
    }

    @Override
    public Todo toggleComplete(Long id) {
        Todo todo = getTodoById(id);
        todo.setCompleted(!todo.isCompleted());
        return todoRepository.save(todo);
    }
}