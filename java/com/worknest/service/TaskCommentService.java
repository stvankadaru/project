package com.worknest.service;



import com.worknest.model.Task;
import com.worknest.model.TaskComment;
import com.worknest.model.User;
import com.worknest.repository.TaskRepository;
import com.worknest.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TaskCommentService {

    private final TaskRepository taskRepo;
    private final UserRepository userRepo;

    public TaskCommentService(TaskRepository taskRepo, UserRepository userRepo) {
        this.taskRepo = taskRepo;
        this.userRepo = userRepo;
    }

    /** Add a comment to a task */
    public TaskComment add(Long taskId, Long authorUserId, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }

        Task task = taskRepo.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        User author = userRepo.findById(authorUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Create comment using constructor instead of builder
        TaskComment comment = new TaskComment();
        comment.setAuthor(author);
        comment.setContent(content);
        comment.setTask(task);
        comment.setCreatedAt(LocalDateTime.now());

        // Maintain bidirectional relationship
        task.getComments().add(comment);

        // Save task, cascading will save the comment
        taskRepo.save(task);

        return comment;
    }

    /** List comments for a task */
    public List<TaskComment> listByTask(Long taskId) {
        Task task = taskRepo.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        return task.getComments();
    }
}
