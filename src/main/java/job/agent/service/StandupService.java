package job.agent.service;

import job.agent.agent.PromptLoader;
import job.agent.memory.MarkdownReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Domain layer: собирает промпт для утренней планёрки.
 *
 * Загружает шаблон, подставляет задачи и роль — возвращает готовую строку.
 * AI-вызов (jobAgent.chat) делает CommandHandler, не этот сервис.
 */
@Service
public class StandupService {

    private final TaskService taskService;
    private final PromptLoader promptLoader;
    private final Path dataDir;

    public StandupService(TaskService taskService,
                          PromptLoader promptLoader,
                          @Value("${DATA_DIR}") String dataDirStr) {
        this.taskService = taskService;
        this.promptLoader = promptLoader;
        this.dataDir = Path.of(dataDirStr);
    }

    public String buildPrompt() {
        String taskList = taskService.listActiveTasks();
        String prompt = promptLoader.load("prompts/standup_prompt.txt")
                .replace("{tasks}", taskList);

        String role = readRoleProfile();
        if (!role.isBlank()) {
            prompt = role + "\n\n" + prompt;
        }

        return prompt;
    }

    private String readRoleProfile() {
        Path file = dataDir.resolve("role_profile.md");
        if (!Files.exists(file)) return "";
        try {
            return new MarkdownReader(file).readAll();
        } catch (IOException e) {
            // role_profile.md необязателен: пользователь создаёт его вручную один раз.
            // Если файл отсутствует или нечитаем — планёрка работает без профиля роли.
            return "";
        }
    }
}
