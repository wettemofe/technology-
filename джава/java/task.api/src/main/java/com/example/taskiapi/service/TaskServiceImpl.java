package com.example.taskapi.service;

import com.example.taskapi.dto.*;
import com.example.taskapi.entity.Task;
import com.example.taskapi.exception.TaskNotFoundException;
import com.example.taskapi.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;

    @Override
    public List<TaskResponse> getTasks(String period, Boolean completed) {
        LocalDate today = LocalDate.now();
        LocalDate start, end;

        switch (period.toLowerCase()) {
            case "today":
                start = today;
                end = today;
                break;
            case "week":
                WeekFields weekFields = WeekFields.of(Locale.getDefault());
                start = today.with(weekFields.dayOfWeek(), 1);
                end = today.with(weekFields.dayOfWeek(), 7);
                break;
            case "month":
                start = today.withDayOfMonth(1);
                end = today.withDayOfMonth(today.lengthOfMonth());
                break;
            default:
                throw new IllegalArgumentException("Invalid period: " + period);
        }

        List<Task> tasks;
        if (completed != null) {
            tasks = repository.findByDueDateBetweenAndCompleted(start, end, completed);
        } else {
            tasks = repository.findByDueDateBetween(start, end);
        }

        return tasks.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public TaskResponse createTask(TaskCreateRequest request) {
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .completed(false)
                .build();
        task = repository.save(task);
        return toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        return toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse setCompleted(Long id, boolean completed) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        task.setCompleted(completed);
        return toResponse(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .dueDate(task.getDueDate())
                .completed(task.isCompleted())
                .createdAt(task.getCreatedAt())
                .build();
    }
}