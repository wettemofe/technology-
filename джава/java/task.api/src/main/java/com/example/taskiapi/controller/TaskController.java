package com.example.taskapi;

import com.example.taskapi.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static Long taskId;

    @Test
    @Order(1)
    @WithMockUser(username = "user", password = "password")
    void createTask() throws Exception {
        TaskCreateRequest request = TaskCreateRequest.builder()
                .title("Test task")
                .description("Description")
                .dueDate(LocalDate.now())
                .build();

        String response = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test task"))
                .andExpect(jsonPath("$.completed").value(false))
                .andReturn()
                .getResponse()
                .getContentAsString();

        TaskResponse taskResponse = objectMapper.readValue(response, TaskResponse.class);
        taskId = taskResponse.getId();
    }

    @Test
    @Order(2)
    @WithMockUser(username = "user", password = "password")
    void getTasksToday() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .param("period", "today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Test task"));
    }

    @Test
    @Order(3)
    @WithMockUser(username = "user", password = "password")
    void updateTask() throws Exception {
        TaskUpdateRequest update = TaskUpdateRequest.builder()
                .title("Updated title")
                .description("Updated desc")
                .dueDate(LocalDate.now().plusDays(1))
                .build();

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.dueDate").value(LocalDate.now().plusDays(1).toString()));
    }

    @Test
    @Order(4)
    @WithMockUser(username = "user", password = "password")
    void setCompleted() throws Exception {
        CompletionRequest req = new CompletionRequest(true);
        mockMvc.perform(patch("/api/tasks/{id}/complete", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    @Order(5)
    @WithMockUser(username = "user", password = "password")
    void filterByCompletion() throws Exception {
        // должен найти нашу задачу с completed=true сегодня
        mockMvc.perform(get("/api/tasks")
                        .param("period", "today")
                        .param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].completed").value(true));
    }

    @Test
    @Order(6)
    @WithMockUser(username = "user", password = "password")
    void deleteTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/{id}", taskId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks").param("period", "today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser(username = "user", password = "password")
    void unauthorizedAccess() throws Exception {
        // без аутентификации должен вернуть 401
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }
}