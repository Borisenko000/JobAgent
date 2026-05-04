package job.agent.service;

import job.agent.agent.PromptLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StandupServiceTest {

    @Mock TaskService taskService;
    @Mock PromptLoader promptLoader;

    @TempDir Path tempDir;

    StandupService standupService;

    @BeforeEach
    void setUp() {
        standupService = new StandupService(taskService, promptLoader, tempDir.toString());
        when(promptLoader.load("prompts/standup_prompt.txt")).thenReturn("Задачи:\n{tasks}");
        when(taskService.listActiveTasks()).thenReturn("Активных задач нет.");
    }

    @Test
    void buildPromptSubstitutesTasksPlaceholder() {
        String prompt = standupService.buildPrompt();
        assertThat(prompt).contains("Задачи:");
        assertThat(prompt).contains("Активных задач нет.");
        assertThat(prompt).doesNotContain("{tasks}");
    }

    @Test
    void buildPromptIncludesActiveTaskTitles() {
        when(taskService.listActiveTasks()).thenReturn("#1 Написать отчёт");

        String prompt = standupService.buildPrompt();

        assertThat(prompt).contains("Написать отчёт");
    }

    @Test
    void buildPromptUsesCustomTemplate() {
        when(promptLoader.load("prompts/standup_prompt.txt")).thenReturn("ШАБЛОН {tasks} КОНЕЦ");

        String prompt = standupService.buildPrompt();

        assertThat(prompt).contains("ШАБЛОН");
        assertThat(prompt).contains("КОНЕЦ");
    }

    @Test
    void buildPromptPrependsRoleProfileWhenFileExists() throws IOException {
        Files.writeString(tempDir.resolve("role_profile.md"), "Ты — опытный менеджер проектов.");

        String prompt = standupService.buildPrompt();

        assertThat(prompt).contains("Ты — опытный менеджер проектов.");
    }

    @Test
    void buildPromptWorksWithoutRoleProfileFile() {
        String prompt = standupService.buildPrompt();
        assertThat(prompt).isNotBlank();
    }

    @Test
    void buildPromptRoleProfileComesBeforeTasks() throws IOException {
        Files.writeString(tempDir.resolve("role_profile.md"), "РОЛЬ");
        when(promptLoader.load("prompts/standup_prompt.txt")).thenReturn("ЗАДАЧИ {tasks}");

        String prompt = standupService.buildPrompt();

        assertThat(prompt.indexOf("РОЛЬ")).isLessThan(prompt.indexOf("ЗАДАЧИ"));
    }
}
