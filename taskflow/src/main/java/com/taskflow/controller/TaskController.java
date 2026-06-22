package com.taskflow.controller;

import com.taskflow.dto.ApiResponseDTO;
import com.taskflow.dto.TaskDTO;
import com.taskflow.model.Task;
import com.taskflow.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Task Management", description = "Endpoints for managing tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Operation(summary = "Create a new task", description = "Creates a new task with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Task created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<ApiResponseDTO<TaskDTO>> createTask(@Valid @RequestBody TaskDTO taskDTO) {
        TaskDTO createdTask = taskService.createTask(taskDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Task created successfully", createdTask));
    }

    @Operation(summary = "Get all tasks", description = "Retrieves a list of all tasks")
    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<TaskDTO>>> getAllTasks() {
        List<TaskDTO> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(ApiResponseDTO.success("Task retrieved successfully", tasks));
    }

    @Operation(summary = "Get task by ID", description = "Retrieves a specific task by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<TaskDTO>> getTaskById(
            @Parameter(description = "Task ID", required = true, example = "1")
            @PathVariable Long id) {
        TaskDTO task = taskService.getTaskById(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Task retrieved successfully", task));
    }

    @Operation(summary = "Update a task", description = "Updates an existing task")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<TaskDTO>> updateTask(
            @Parameter(description = "Task ID", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TaskDTO taskDTO) {
        TaskDTO updatedTask = taskService.updateTask(id, taskDTO);
        return ResponseEntity.ok(ApiResponseDTO.success("Task updated successfully", updatedTask));
    }

    @Operation(summary = "Delete a task", description = "Deletes a task by its ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteTask(
            @Parameter(description = "Task ID", required = true, example = "1")
            @PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Task deleted successfully", null));
    }

    @Operation(summary = "Get tasks by status", description = "Retrieves all tasks with a specific status")
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponseDTO<List<TaskDTO>>> getTasksByStatus(
            @Parameter(description = "Task status", required = true,
                    example = "PENDING",
                    schema = @Schema(allowableValues = {"PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"}))
            @PathVariable String status) {
        List<TaskDTO> tasks = taskService.getTasksByStatus(status);
        return ResponseEntity.ok(ApiResponseDTO.success("Tasks retrieved successfully", tasks));
    }

    @Operation(summary ="Search tasks", description = "Search tasks by keyword in the title")
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<TaskDTO>>> searchTasks(@RequestParam String keyword){
        List<TaskDTO> tasks = taskService.searchTaskByKeword(keyword);
        return ResponseEntity.ok(ApiResponseDTO.success("Search Results", tasks));
    }

    @Operation(summary = "Search tasks with pagination", description = "Search tasks by keyword in title with pagination support")
    @GetMapping("/search/paginated")
    public ResponseEntity<ApiResponseDTO<Page<TaskDTO>>> searchTasksPaginated(
            @Parameter(description ="Search keyword", required = true)
            @RequestParam String keyword,
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size
    ){
        Page<TaskDTO> tasks = taskService.searchTasksPaginated(keyword, page, size);
        return ResponseEntity.ok(ApiResponseDTO.success("Search Results", tasks));
    }

    @Operation(summary = "Search in title or description", description = "Search tasks by keyword in title or description")
    @GetMapping("/search/all")
    public ResponseEntity<ApiResponseDTO<List<TaskDTO>>> searchTasksInTitleOrDescription(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword
    ){
        List<TaskDTO> tasks = taskService.searchTasksInTitleOrDescription(keyword);
        return ResponseEntity.ok(ApiResponseDTO.success("Search Results", tasks));
    }

    @Operation(summary = "Get all tasks with pagination")
    @GetMapping("/paginated")
    public ResponseEntity<ApiResponseDTO<Page<TaskDTO>>> getAlTasksPaginated(
            @Parameter(description = "Page number (0-based)", example ="0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example ="10")
            @RequestParam(defaultValue = "10") int size
    ){
        Page<TaskDTO> tasks = taskService.getAllTasksPaginated(page, size);
        return ResponseEntity.ok(ApiResponseDTO.success("Tasks retrieved", tasks));
    }

    @Operation(summary = "Search by status and keyword")
    @GetMapping("/search/filter")
    public ResponseEntity<ApiResponseDTO<Page<TaskDTO>>> searchByStatusAndKeyword(
         @Parameter(description = "Task status", required = true, schema = @Schema(allowableValues = {"PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"}))
         @RequestParam String status,
         @Parameter(description = "Search keyword", required = true)
         @RequestParam String keyword,
         @Parameter(description = "Page number (0-based)", example = "0")
         @RequestParam(defaultValue = "0") int page,
         @Parameter(description = "Page size", example = "10")
         @RequestParam(defaultValue = "10") int size
    ){
        Page<TaskDTO> tasks = taskService.searchTasksByStatusAndKeyword(status, keyword, page, size);
        return ResponseEntity.ok(ApiResponseDTO.success("Search Results", tasks));
    }

    @Operation(summary = "Get task statistics")
    @GetMapping("/stats")
    public ResponseEntity<ApiResponseDTO<Map<String, Object>>> getTaskStatistics() {
        Map<String, Object> stats = taskService.getTaskStatistics();
        return ResponseEntity.ok(ApiResponseDTO.success("Statistics retrieved", stats));
    }
}



//package com.taskflow.controller;
//
//import com.taskflow.model.Task;
//import com.taskflow.service.TaskService;
//import jakarta.validation.Valid;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import java.util.List;
//
//
//@RestController
//@RequestMapping("/api/tasks")
//public class TaskController {
//
//    @Autowired
//    private TaskService taskService;
//
//    // Post /api/tasks - Create a new task
//    @PostMapping
//    public ResponseEntity<Task> createTask(@Valid @RequestBody Task task) {
//        Task createdTask = taskService.createTask(task);
//        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
//    }
//
//    // GET /api/tasks - GET all tasks
//    @GetMapping
//    public ResponseEntity<List<Task>> getAllTasks() {
//        return ResponseEntity.ok(taskService.getAllTasks());
//    }
//
//    // GET /api/tasks/{id} - Get task by ID
//    @GetMapping("/{id}")
//    public ResponseEntity<Task> getTaskById(@PathVariable Long id){
//        return ResponseEntity.ok(taskService.getTaskById(id));
//    }
//
//    // PUT /api/tasks/{id} - Update task
//    @PutMapping("/{id}")
//    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody Task task) {
//        return ResponseEntity.ok(taskService.updateTask(id, task));
//    }
//
//    // DELETE /api/tasks/{id} - Delete task
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
//        taskService.deleteTask(id);
//        return ResponseEntity.noContent().build();
//    }
//
//    // GET /api/tasks/status/{status} - Get tasks by status
//    @GetMapping("/status/{status}")
//    public ResponseEntity<List<Task>> getTasksByStatus(@PathVariable String status) {
//        return ResponseEntity.ok(taskService.getTasksByStatus(status));
//    }
//}