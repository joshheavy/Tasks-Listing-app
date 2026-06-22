package com.taskflow.service;


import com.taskflow.dto.TaskDTO;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.Task;
import com.taskflow.model.TaskPriority;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ModelMapper modelMapper;

    // Convert Entity to DTO
    private TaskDTO convertToDTO(Task task) {
        TaskDTO dto = modelMapper.map(task, TaskDTO.class);
        dto.setCreatedAt(task.getCreatedAt() != null ? task.getCreatedAt().toString() : null);
        dto.setUpdatedAt(task.getUpdatedAt() != null ? task.getUpdatedAt().toString() : null);
        dto.setStatus(task.getStatus().name());
        dto.setPriority(task.getPriority().name());
        dto.setDueDate(task.getDueDate());
        return dto;
    }

    // Convert DTO to Entity
    private Task convertToEntity(TaskDTO dto) {
        Task task = modelMapper.map(dto, Task.class);
        if (dto.getStatus() != null) {
            task.setStatus(TaskStatus.valueOf(dto.getStatus()));
        }
        if (dto.getPriority() != null) {
            task.setPriority(TaskPriority.valueOf(dto.getPriority()));
        }
        task.setDueDate(task.getDueDate());
        return task;
    }

    // Create a new task
    public TaskDTO createTask(TaskDTO taskDTO) {
        logger.info("Creating new task with title: {}", taskDTO.getTitle());
        Task task = convertToEntity(taskDTO);
        Task savedTask = taskRepository.save(task);
        return convertToDTO(savedTask);
    }

    // Get all tasks
    public List<TaskDTO> getAllTasks() {
        logger.debug("Fetching all tasks");

        return taskRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get task by ID
    public TaskDTO getTaskById(Long id) {
        logger.info("Fetching task with ID: {}", id);
        Task task = taskRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Task", id));
        return convertToDTO(task);
    }

    // Update task
    public TaskDTO updateTask(Long id, TaskDTO taskDTO) {
        logger.info("Updating task with Id: {}", id);
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task" + id));

        // Update only the fields that are provided (not null)
        if (taskDTO.getTitle() != null) {
            existingTask.setTitle(taskDTO.getTitle());
        }
        if (taskDTO.getDescription() != null) {
            existingTask.setDescription(taskDTO.getDescription());
        }
        if (taskDTO.getStatus() != null) {
            existingTask.setStatus(TaskStatus.valueOf(taskDTO.getStatus()));
        }
        if (taskDTO.getPriority() != null) {
            existingTask.setPriority(TaskPriority.valueOf(taskDTO.getPriority()));
        }

        Task updatedTask = taskRepository.save(existingTask);
        logger.info("Task updated successfully: {}", id);
        return convertToDTO(updatedTask);
    }

    // Delete task
    public void deleteTask(Long id) {
        logger.info("Deleting task with ID: {}", id);
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        taskRepository.delete(task);
        logger.info("Task deleted successfully: {}", id);
    }

    // Get tasks by status
    public List<TaskDTO> getTasksByStatus(String status) {
        logger.debug("Fetching tasks with status: {}", status);
        TaskStatus taskStatus = TaskStatus.valueOf(status.toUpperCase());
        return taskRepository.findByStatus(taskStatus)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Search tasks with keyword "something"
    public List<TaskDTO> searchTaskByKeword(String keyWord){
        return taskRepository.findByTitleContainingIgnoreCase(keyWord)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // NEW: Paginated Search
    public Page<TaskDTO> searchTasksPaginated(String keyword, int page, int size) {
        logger.info("Searching tasks with keyword: {}, page: {}, size: {}", keyword, page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Task> taskPage = taskRepository.findByTitleContainingIgnoreCase(keyword , pageable);
        return taskPage.map(this::convertToDTO);
    }

    // NEW: Search by multiple fields
    public List<TaskDTO> searchTasksInTitleOrDescription(String keyword){
        logger.info("Searching tasks with keyword in title or description: {}", keyword);
        return taskRepository
                .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // NEW: Get tasks with pagination (no Search)
    public Page<TaskDTO> getAllTasksPaginated(int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Task> taskPage = taskRepository.findAll(pageable);
        return taskPage.map(this:: convertToDTO);
    }

    // NEW: Search with status filter
    public Page<TaskDTO> searchTasksByStatusAndKeyword(String status, String keyword, int page, int size){
        TaskStatus taskStatus = TaskStatus.valueOf(status.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Task> taskPage = taskRepository.findByStatusAndTitleContainingIgnoreCase(taskStatus, keyword, pageable);
        return taskPage.map(this::convertToDTO);
    }

    public Map<String, Object> getTaskStatistics() {
        logger.info("Generating task statistics");
        Map<String, Object> stats = new HashMap<>();

        //Total Count
        stats.put("totalTasks", taskRepository.count());

        // Count by status
        Map<String, Long> statusCount = new HashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            long count = taskRepository.findByStatus(status).size();
            statusCount.put(status.name(), count);
        }
        stats.put("tasksByStatus", statusCount);

        // Count by priority
        Map<String, Long> priorityCount = new HashMap<>();
        for (TaskPriority priority: TaskPriority.values()) {
            long count = taskRepository.findByPriority(priority).size();
            priorityCount.put(priority.name(), count);
        }
        stats.put("tasksByPriority", priorityCount);

        // Overdue tasks (assuming due date passed)
        if(taskRepository.findByDueDateBefore(LocalDate.now()) != null){
            stats.put("overdueTasks", taskRepository.findByDueDateBefore(LocalDate.now()).size());
        }

        return stats;
    }
}