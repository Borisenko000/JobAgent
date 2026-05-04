package job.agent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class TrashRotationServiceTest {

    @TempDir
    Path dataDir;

    TrashRotationService service;

    @BeforeEach
    void setUp() {
        service = new TrashRotationService(dataDir.toString());
    }

    @Test
    void rotateMovesEntryOlderThanSixMonthsToTrash() throws Exception {
        String oldDate = LocalDate.now().minusMonths(7).toString();
        Files.writeString(dataDir.resolve("temporary.md"),
                "## [" + oldDate + "] [key:old_entry]\nСтарая запись.\n");

        service.rotate();

        String trash = Files.readString(dataDir.resolve("trash.md"));
        assertThat(trash).contains("Старая запись.");
    }

    @Test
    void rotateRemovesOldEntryFromTemporary() throws Exception {
        String oldDate = LocalDate.now().minusMonths(7).toString();
        Files.writeString(dataDir.resolve("temporary.md"),
                "## [" + oldDate + "] [key:old]\nСтарая запись.\n");

        service.rotate();

        String temp = Files.readString(dataDir.resolve("temporary.md"));
        assertThat(temp).doesNotContain("Старая запись.");
    }

    @Test
    void rotateKeepsRecentEntryInTemporary() throws Exception {
        String recentDate = LocalDate.now().minusMonths(1).toString();
        Files.writeString(dataDir.resolve("temporary.md"),
                "## [" + recentDate + "] [key:recent]\nСвежая запись.\n");

        service.rotate();

        String temp = Files.readString(dataDir.resolve("temporary.md"));
        assertThat(temp).contains("Свежая запись.");
    }

    @Test
    void rotateSplitsOldAndRecentCorrectly() throws Exception {
        String oldDate = LocalDate.now().minusMonths(8).toString();
        String recentDate = LocalDate.now().minusMonths(2).toString();
        Files.writeString(dataDir.resolve("temporary.md"),
                "## [" + oldDate + "] [key:old]\nСтарая запись.\n" +
                "## [" + recentDate + "] [key:recent]\nСвежая запись.\n");

        service.rotate();

        String trash = Files.readString(dataDir.resolve("trash.md"));
        String temp = Files.readString(dataDir.resolve("temporary.md"));
        assertThat(trash).contains("Старая запись.");
        assertThat(trash).doesNotContain("Свежая запись.");
        assertThat(temp).contains("Свежая запись.");
        assertThat(temp).doesNotContain("Старая запись.");
    }

    @Test
    void rotateAppendsToExistingTrash() throws Exception {
        String oldDate = LocalDate.now().minusMonths(7).toString();
        Files.writeString(dataDir.resolve("temporary.md"),
                "## [" + oldDate + "] [key:new_old]\nНовая старая запись.\n");
        Files.writeString(dataDir.resolve("trash.md"), "## ранее удалённое\nСтарое.\n");

        service.rotate();

        String trash = Files.readString(dataDir.resolve("trash.md"));
        assertThat(trash).contains("Старое.");
        assertThat(trash).contains("Новая старая запись.");
    }

    @Test
    void rotateHandlesFileWithoutLeadingNewline() throws Exception {
        String oldDate = LocalDate.now().minusMonths(7).toString();
        String recentDate = LocalDate.now().minusMonths(1).toString();
        // файл без ведущего \n — имитирует ручное создание файла
        Files.writeString(dataDir.resolve("temporary.md"),
                "## [" + oldDate + "] [key:old]\nСтарая запись.\n" +
                "## [" + recentDate + "] [key:recent]\nСвежая запись.\n");

        service.rotate();

        String trash = Files.readString(dataDir.resolve("trash.md"));
        String temp = Files.readString(dataDir.resolve("temporary.md"));
        assertThat(trash).contains("Старая запись.");
        assertThat(temp).contains("Свежая запись.");
        assertThat(temp).doesNotContain("Старая запись.");
    }

    @Test
    void rotateDoesNothingWhenTemporaryAbsent() {
        assertThatCode(() -> service.rotate()).doesNotThrowAnyException();
    }
}
