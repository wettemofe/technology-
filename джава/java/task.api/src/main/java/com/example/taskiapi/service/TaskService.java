package com.example.taskapi.service;

import com.example.taskapi.dto.*;
import java.util.List;

public interface TaskService {
    List<TaskResponse> getTasks(String period, Boolean completed);
    TaskResponse createTask(TaskCreateRequest request);
    TaskResponse updateTask(Long id, TaskUpdateRequest request);
    TaskResponse setCompleted(Long id, boolean completed);
    void deleteTask(Long id);
}