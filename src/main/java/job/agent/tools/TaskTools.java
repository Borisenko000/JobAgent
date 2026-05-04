package job.agent.tools;

import dev.langchain4j.agent.tool.Tool;
import job.agent.db.entity.TaskStatus;
import job.agent.service.TaskService;
import org.springframework.stereotype.Component;

/**
 * AI-инструменты для управления задачами.
 * Тонкий слой между LangChain4j и TaskService — изолирует @Tool от бизнес-логики.
 */
@Component
public class TaskTools {

    private final TaskService taskService;

    public TaskTools(TaskService taskService) {
        this.taskService = taskService;
    }

    @Tool("Возвращает список активных задач")
    public String listActiveTasks() {
        return taskService.listActiveTasks();
    }

    @Tool("Добавляет новую задачу со статусом ACTIVE")
    public String addTask(String title) {
        taskService.addTask(title);
        return "Задача добавлена: " + title;
    }

    @Tool("Замораживает задачу по ID (статус FROZEN)")
    public String freezeTask(long id) {
        taskService.changeStatus(id, TaskStatus.FROZEN);
        return "Задача #" + id + " заморожена";
    }

    @Tool("Отменяет задачу по ID (статус CANCELLED)")
    public String cancelTask(long id) {
        taskService.changeStatus(id, TaskStatus.CANCELLED);
        return "Задача #" + id + " отменена";
    }

    @Tool("Завершает задачу по ID (статус DONE)")
    public String completeTask(long id) {
        taskService.changeStatus(id, TaskStatus.DONE);
        return "Задача #" + id + " завершена";
    }
}
