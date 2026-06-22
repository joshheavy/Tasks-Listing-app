package com.taskflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description= "Task Data Transfer Object")
public class TaskDTO {

    @Schema(description = "Task ID", example = "1")
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    @Schema(description = "Task title", required = true, example = "Complete Spring Boot project")
    private String title;

    @Size(max=500, message = "Description cannot exceed 500 characters")
    @Schema(description= "Task description", example = "Build a complete Task Management API")
    private String description;

    @NotNull(message = "Status is required")
    @Schema(description= "Task status", example="PENDING", allowableValues = {"PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"})
    private String status;

    @NotNull(message = "Priority is required")
    @Schema(description = "Task priority", example = "HIGH", allowableValues = {"LOW", "MEDIUM", "HIGH", "URGENT"})
    private String priority;

    @Schema(description = "Creation timestamp", example = "2024-01-15T14:45:00")
    private String createdAt;

    @Schema(description = "Last update timestamp", example = "2024-01-15T14:45:00")
    private String updatedAt;

    @Schema(description = "Tasks Due Date", example = "2024-01-15")
    private LocalDate dueDate;
}
