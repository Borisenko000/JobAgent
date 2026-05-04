package job.agent.db;

import job.agent.bot.TelegramBot;
import job.agent.db.entity.Task;
import job.agent.db.entity.TaskStatus;
import job.agent.db.repository.TaskRepository;
import job.agent.ai.VoiceTranscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class TaskRepositoryTest {

    @MockBean TelegramBot telegramBot;
    @MockBean VoiceTranscriber voiceTranscriber;

    @Autowired TaskRepository taskRepository;

    @BeforeEach
    void cleanUp() {
        taskRepository.deleteAll();
    }

    @Test
    void savesAndFindsTaskById() {
        Task task = new Task();
        task.setTitle("Подготовить отчёт");
        task.setStatus(TaskStatus.ACTIVE);

        Task saved = taskRepository.save(task);

        Optional<Task> found = taskRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Подготовить отчёт");
    }

    @Test
    void findsTasksByStatus() {
        Task active = new Task();
        active.setTitle("Активная задача");
        active.setStatus(TaskStatus.ACTIVE);
        taskRepository.save(active);

        Task frozen = new Task();
        frozen.setTitle("Замороженная задача");
        frozen.setStatus(TaskStatus.FROZEN);
        taskRepository.save(frozen);

        List<Task> activeTasks = taskRepository.findByStatus(TaskStatus.ACTIVE);
        assertThat(activeTasks).anyMatch(t -> t.getTitle().equals("Активная задача"));
        assertThat(activeTasks).noneMatch(t -> t.getStatus() == TaskStatus.FROZEN);
    }

    @Test
    void statusTransitionActiveToFrozen() {
        Task task = new Task();
        task.setTitle("Перевести в заморозку");
        task.setStatus(TaskStatus.ACTIVE);
        Task saved = taskRepository.save(task);

        saved.setStatus(TaskStatus.FROZEN);
        taskRepository.save(saved);

        Task reloaded = taskRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(TaskStatus.FROZEN);
    }
}
