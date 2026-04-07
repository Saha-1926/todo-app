package com.todo.service;

import com.todo.exception.ResourceNotFoundException;
import com.todo.model.Todo;
import com.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TodoServiceImpl.
 *
 * @Mock     — creates a fake TodoRepository (no DB needed)
 * @InjectMocks — creates real TodoServiceImpl with the mock injected
 */
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoServiceImpl todoService;

    private Todo sampleTodo;

    @BeforeEach
    void setUp() {
        sampleTodo = new Todo();
        sampleTodo.setId(1L);
        sampleTodo.setTitle("Buy milk");
        sampleTodo.setDescription("From the supermarket");
        sampleTodo.setCompleted(false);
        sampleTodo.setPriority(Todo.Priority.MEDIUM);
        sampleTodo.setCreatedAt(LocalDateTime.now());
        sampleTodo.setUpdatedAt(LocalDateTime.now());
    }

    // ─── GET ALL ────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Should return all todos")
    void getAllTodos_ShouldReturnList() {
        when(todoRepository.findAll()).thenReturn(List.of(sampleTodo));

        List<Todo> result = todoService.getAllTodos();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Buy milk");
        verify(todoRepository, times(1)).findAll();
    }

    // ─── GET BY ID ──────────────────────────────────────────────────────────
    @Test
    @DisplayName("Should return todo when valid ID given")
    void getTodoById_ValidId_ReturnsTodo() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));

        Todo result = todoService.getTodoById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Buy milk");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for invalid ID")
    void getTodoById_InvalidId_ThrowsException() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.getTodoById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ─── CREATE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Should create and return new todo")
    void createTodo_ShouldSaveAndReturnTodo() {
        when(todoRepository.save(any(Todo.class))).thenReturn(sampleTodo);

        Todo newTodo = new Todo();
        newTodo.setTitle("Buy milk");

        Todo result = todoService.createTodo(newTodo);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Buy milk");
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    // ─── UPDATE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Should update existing todo")
    void updateTodo_ValidId_UpdatesAndReturnsTodo() {
        Todo updatedData = new Todo();
        updatedData.setTitle("Buy oat milk");
        updatedData.setCompleted(true);
        updatedData.setPriority(Todo.Priority.HIGH);

        Todo savedTodo = new Todo();
        savedTodo.setId(1L);
        savedTodo.setTitle("Buy oat milk");
        savedTodo.setCompleted(true);
        savedTodo.setPriority(Todo.Priority.HIGH);

        when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        Todo result = todoService.updateTodo(1L, updatedData);

        assertThat(result.getTitle()).isEqualTo("Buy oat milk");
        assertThat(result.isCompleted()).isTrue();
        assertThat(result.getPriority()).isEqualTo(Todo.Priority.HIGH);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent todo")
    void updateTodo_InvalidId_ThrowsException() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.updateTodo(99L, sampleTodo))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ─── DELETE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Should delete todo successfully")
    void deleteTodo_ValidId_DeletesTodo() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
        doNothing().when(todoRepository).deleteById(1L);

        assertThatCode(() -> todoService.deleteTodo(1L)).doesNotThrowAnyException();
        verify(todoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent todo")
    void deleteTodo_InvalidId_ThrowsException() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.deleteTodo(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ─── TOGGLE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Should toggle completed status from false to true")
    void toggleComplete_ShouldFlipStatus() {
        sampleTodo.setCompleted(false);
        Todo toggledTodo = new Todo();
        toggledTodo.setId(1L);
        toggledTodo.setCompleted(true);
        toggledTodo.setTitle("Buy milk");

        when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(toggledTodo);

        Todo result = todoService.toggleComplete(1L);

        assertThat(result.isCompleted()).isTrue();
    }

    // ─── FILTER BY STATUS ───────────────────────────────────────────────────
    @Test
    @DisplayName("Should return only completed todos")
    void getTodosByStatus_Completed_ReturnsList() {
        Todo completed = new Todo();
        completed.setTitle("Done task");
        completed.setCompleted(true);

        when(todoRepository.findByCompleted(true)).thenReturn(List.of(completed));

        List<Todo> result = todoService.getTodosByStatus(true);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isCompleted()).isTrue();
    }

    // ─── SEARCH ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Should search todos by keyword")
    void searchTodos_WithKeyword_ReturnsList() {
        when(todoRepository.findByTitleContainingIgnoreCase("milk"))
                .thenReturn(List.of(sampleTodo));

        List<Todo> result = todoService.searchTodos("milk");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).containsIgnoringCase("milk");
    }
}
