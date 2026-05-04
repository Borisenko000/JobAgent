package job.agent.service;

import job.agent.ai.VoiceTranscriber;
import job.agent.bot.TelegramBot;
import job.agent.db.entity.TaskStatus;
import job.agent.db.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class TaskServiceTest {

    @MockBean TelegramBot telegramBot;
    @MockBean VoiceTranscriber voiceTranscriber;

    @Autowired TaskService taskService;
    @Autowired TaskRepository taskRepository;

    @BeforeEach
    void cleanUp() {
        taskRepository.deleteAll();
    }

    @Test
    void addTaskCreatesActiveTask() {
        taskService.addTask("Написать документацию");

        var tasks = taskRepository.findByStatus(TaskStatus.ACTIVE);
        assertThat(tasks).anyMatch(t -> t.getTitle().equals("Написать документацию"));
    }

    @Test
    void listActiveTasksExcludesFrozenTasks() {
        taskService.addTask("Заморозить это");
        long idToFreeze = taskRepository.findByStatus(TaskStatus.ACTIVE).get(0).getId();
        taskService.addTask("Оставить активной");
        taskService.changeStatus(idToFreeze, TaskStatus.FROZEN);

        String result = taskService.listActiveTasks();

        assertThat(result).contains("Оставить активной");
        assertThat(result).doesNotContain("Заморозить это");
    }

    @Test
    void freezeTaskChangesStatusToFrozen() {
        taskService.addTask("Задача для заморозки");
        long id = taskRepository.findByStatus(TaskStatus.ACTIVE).get(0).getId();

        taskService.changeStatus(id, TaskStatus.FROZEN);

        assertThat(taskRepository.findById(id).orElseThrow().getStatus()).isEqualTo(TaskStatus.FROZEN);
    }

    @Test
    void cancelTaskChangesStatusToCancelled() {
        taskService.addTask("Задача для отмены");
        long id = taskRepository.findByStatus(TaskStatus.ACTIVE).get(0).getId();

        taskService.changeStatus(id, TaskStatus.CANCELLED);

        assertThat(taskRepository.findById(id).orElseThrow().getStatus()).isEqualTo(TaskStatus.CANCELLED);
    }

    @Test
    void completeTaskChangesStatusToDone() {
        taskService.addTask("Задача для завершения");
        long id = taskRepository.findByStatus(TaskStatus.ACTIVE).get(0).getId();

        taskService.changeStatus(id, TaskStatus.DONE);

        assertThat(taskRepository.findById(id).orElseThrow().getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void listActiveTasksReturnsMessageWhenEmpty() {
        assertThat(taskService.listActiveTasks()).contains("нет");
    }
}
