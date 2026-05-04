package job.agent.service;

import job.agent.db.entity.Task;
import job.agent.db.entity.TaskStatus;
import job.agent.db.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Domain layer: управление задачами.
 * Не зависит от AI-фреймворка. @Tool-обёртки — в tools/TaskTools.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public String listActiveTasks() {
        List<Task> tasks = taskRepository.findByStatus(TaskStatus.ACTIVE);
        if (tasks.isEmpty()) return "Активных задач нет.";
        return tasks.stream()
                .map(t -> "#" + t.getId() + " " + t.getTitle())
                .collect(Collectors.joining("\n"));
    }

    public void addTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        task.setStatus(TaskStatus.ACTIVE);
        taskRepository.save(task);
    }

    public void changeStatus(long id, TaskStatus status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Задача не найдена: " + id));
        task.setStatus(status);
        taskRepository.save(task);
    }
}
