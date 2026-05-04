package job.agent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ContextServiceTest {

    @TempDir
    Path dataDir;

    ContextService contextService;

    @BeforeEach
    void setUp() {
        contextService = new ContextService(dataDir.toString());
    }

    @Test
    void readPermanentReturnsFileContent() throws Exception {
        Files.writeString(dataDir.resolve("permanent.md"), "# Контекст\nВажная информация.");

        assertThat(contextService.readPermanent()).contains("Важная информация.");
    }

    @Test
    void readTemporaryReturnsFileContent() throws Exception {
        Files.writeString(dataDir.resolve("temporary.md"), "## [2026-04-25] [key:task]\nЗадача отложена.");

        assertThat(contextService.readTemporary()).contains("Задача отложена.");
    }

    @Test
    void appendTemporaryWritesKeyedEntry() throws Exception {
        contextService.appendTemporary("proj_alpha", "Проект Альфа задержан.");

        String content = Files.readString(dataDir.resolve("temporary.md"));
        assertThat(content).contains("[key:proj_alpha]");
        assertThat(content).contains("Проект Альфа задержан.");
    }

    @Test
    void appendPermanentWritesDateEntryWithoutKey() throws Exception {
        contextService.appendPermanent("Новый постоянный факт.");

        String content = Files.readString(dataDir.resolve("permanent.md"));
        assertThat(content).contains("## [" + LocalDate.now() + "]");
        assertThat(content).doesNotContain("[key:");
        assertThat(content).contains("Новый постоянный факт.");
    }

    @Test
    void readPermanentReturnsEmptyStringWhenFileAbsent() {
        assertThat(contextService.readPermanent()).isEmpty();
    }

    @Test
    void readTemporaryReturnsEmptyStringWhenFileAbsent() {
        assertThat(contextService.readTemporary()).isEmpty();
    }
}
