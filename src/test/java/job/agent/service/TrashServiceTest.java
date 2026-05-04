package job.agent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class TrashServiceTest {

    @TempDir
    Path dataDir;

    TrashService trashService;

    @BeforeEach
    void setUp() {
        trashService = new TrashService(dataDir.toString());
    }

    @Test
    void readTrashReturnsFileContent() throws Exception {
        Files.writeString(dataDir.resolve("trash.md"), "## [2025-10-01] [key:old_entry]\nСтарая запись.");

        assertThat(trashService.readTrash()).contains("Старая запись.");
    }

    @Test
    void readTrashReturnsEmptyStringWhenFileAbsent() {
        assertThat(trashService.readTrash()).isEmpty();
    }

    @Test
    void clearTrashEmptiesFile() throws Exception {
        Files.writeString(dataDir.resolve("trash.md"), "## old entry\nСодержимое.");

        trashService.clearTrash();

        assertThat(Files.readString(dataDir.resolve("trash.md"))).isEmpty();
    }

    @Test
    void clearTrashWhenFileAbsentDoesNotThrow() {
        assertThatCode(() -> trashService.clearTrash()).doesNotThrowAnyException();
    }
}
