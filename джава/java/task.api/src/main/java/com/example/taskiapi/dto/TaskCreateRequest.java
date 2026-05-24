package com.example.taskapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskCreateRequest {
    @NotBlank(message = "Title is mandatory")
    private String title;
    private String description;
    @NotNull(message = "Due date is mandatory")
    private LocalDate dueDate;
}