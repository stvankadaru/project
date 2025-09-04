package com.worknest.repository;



import com.worknest.model.Task;
import com.worknest.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    /** ---------------- FIND BY STATUS ---------------- */
    List<Task> findByStatus(TaskStatus status);

    long countByStatus(TaskStatus status);

    /** ---------------- ASSIGNEE QUERIES ---------------- */
    List<Task> findByAssignee_Id(Long userId);

    /** ---------------- DUE DATE QUERIES ---------------- */
    // Overdue tasks (before given date, not completed)
    List<Task> findByDueDateBeforeAndStatusNot(LocalDate date, TaskStatus status);

    long countByDueDateBeforeAndStatusNot(LocalDate date, TaskStatus status);

    // Tasks due between two dates
    List<Task> findByDueDateBetween(LocalDate start, LocalDate end);

    // Find upcoming tasks (due date after today)
    List<Task> findByDueDateAfter(LocalDate date);

    /** ---------------- GROUP QUERIES ---------------- */
    List<Task> findByGroup_Members_Id(Long userId);

    List<Task> findByGroupIsNotNull();

    /** ---------------- SINGLE TASK LOOKUPS ---------------- */
    Optional<Task> findByIdAndAssignee_Id(Long taskId, Long userId);

    /** ---------------- SORTING HELPERS ---------------- */
    List<Task> findByAssignee_IdOrderByDueDateAsc(Long userId);

    List<Task> findByStatusOrderByDueDateAsc(TaskStatus status);
}
