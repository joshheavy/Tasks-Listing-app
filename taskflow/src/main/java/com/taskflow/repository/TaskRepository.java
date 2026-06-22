package com.taskflow.repository;

import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.model.TaskPriority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Spring data JPS automatically implements these methods!
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByPriority(TaskPriority priority);
    List<Task> findByTitleContainingIgnoreCase(String keyword);

    // NEW: Paginated search
    Page<Task> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

    // NEW: Search by multiple fields (title OR description)
    List<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String titleKeyword, String descriptionKeyword);

    // NEW: Paginated search with status filter
    Page<Task> findByStatusAndTitleContainingIgnoreCase(TaskStatus status, String keyword, Pageable pageable);

    // In TaskRepository.java
    List<Task> findByDueDateBefore(LocalDate date);
    List<Task> findByDueDateAfter(LocalDate date);
    List<Task> findByDueDateBetween(LocalDate startDate, LocalDate endDate);
    List<Task> findByDueDateIsNull();
}