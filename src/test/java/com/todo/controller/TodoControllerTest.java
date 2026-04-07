package com.todo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.model.Todo;
import com.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for TodoController.
 *
 * Uses H2 in-memory DB (see src/test/resources/application-test.properties)
 * so MySQL is NOT required to run tests.
 *
 * MockMvc fires real HTTP requests at the controller and checks responses.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Todo savedTodo;

    @BeforeEach
    void setUp() {
        todoRepository.deleteAll(); // Fresh DB for each test

        Todo todo = new Todo();
        todo.setTitle("Buy milk");
        todo.setDescription("From supermarket");
        todo.setCompleted(false);
        todo.setPriority(Todo.Priority.MEDIUM);
        savedTodo = todoRepository.save(todo);
    }

    // ─── GET ALL ────────────────────────────────────────────────────────────
    @Test
    @DisplayName("GET /api/todos — returns 200 with list")
    void getAllTodos_Returns200() throws Exception {
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].title", is("Buy milk")));
    }

    // ─── GET BY ID ──────────────────────────────────────────────────────────
    @Test
    @DisplayName("GET /api/todos/{id} — returns 200 with todo")
    void getTodoById_ValidId_Returns200() throws Exception {
        mockMvc.perform(get("/api/todos/" + savedTodo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedTodo.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Buy milk")));
    }

    @Test
    @DisplayName("GET /api/todos/9999 — returns 404")
    void getTodoById_InvalidId_Returns404() throws Exception {
        mockMvc.perform(get("/api/todos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    // ─── CREATE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("POST /api/todos — creates and returns 201")
    void createTodo_ValidBody_Returns201() throws Exception {
        Todo newTodo = new Todo();
        newTodo.setTitle("Do laundry");
        newTodo.setPriority(Todo.Priority.HIGH);

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newTodo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("Do laundry")))
                .andExpect(jsonPath("$.priority", is("HIGH")));
    }

    @Test
    @DisplayName("POST /api/todos with blank title — returns 400")
    void createTodo_BlankTitle_Returns400() throws Exception {
        Todo invalidTodo = new Todo();
        invalidTodo.setTitle(""); // blank — should fail validation

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidTodo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation Failed")));
    }

    // ─── UPDATE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("PUT /api/todos/{id} — updates and returns 200")
    void updateTodo_ValidId_Returns200() throws Exception {
        Todo updatedTodo = new Todo();
        updatedTodo.setTitle("Buy oat milk");
        updatedTodo.setCompleted(true);
        updatedTodo.setPriority(Todo.Priority.LOW);

        mockMvc.perform(put("/api/todos/" + savedTodo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedTodo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Buy oat milk")))
                .andExpect(jsonPath("$.completed", is(true)));
    }

    // ─── TOGGLE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("PATCH /api/todos/{id}/toggle — flips completed status")
    void toggleComplete_Returns200() throws Exception {
        boolean original = savedTodo.isCompleted(); // false

        mockMvc.perform(patch("/api/todos/" + savedTodo.getId() + "/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed", is(!original))); // now true
    }

    // ─── DELETE ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("DELETE /api/todos/{id} — deletes and returns 200 with message")
    void deleteTodo_ValidId_Returns200() throws Exception {
        mockMvc.perform(delete("/api/todos/" + savedTodo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("deleted successfully")));
    }

    @Test
    @DisplayName("DELETE /api/todos/9999 — returns 404")
    void deleteTodo_InvalidId_Returns404() throws Exception {
        mockMvc.perform(delete("/api/todos/9999"))
                .andExpect(status().isNotFound());
    }

    // ─── SEARCH ─────────────────────────────────────────────────────────────
    @Test
    @DisplayName("GET /api/todos/search?q=milk — returns matching todos")
    void searchTodos_Returns200() throws Exception {
        mockMvc.perform(get("/api/todos/search?q=milk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    // ─── FILTER BY STATUS ───────────────────────────────────────────────────
    @Test
    @DisplayName("GET /api/todos/status?completed=false — returns pending todos")
    void getTodosByStatus_Returns200() throws Exception {
        mockMvc.perform(get("/api/todos/status?completed=false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].completed", is(false)));
    }
}
