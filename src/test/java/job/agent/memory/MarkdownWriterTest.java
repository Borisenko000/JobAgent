package job.agent.memory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void writesEntryWithKeyTagAndDate() throws Exception {
        Path file = tempDir.resolve("temporary.md");
        MarkdownWriter writer = new MarkdownWriter(file);

        writer.append("proj_alpha_delay", "Проект Альфа сдвинулся на 2 недели.");

        String content = Files.readString(file);
        String today = LocalDate.now().toString();
        assertThat(content).contains("## [" + today + "] [key:proj_alpha_delay]");
        assertThat(content).contains("Проект Альфа сдвинулся на 2 недели.");
    }

    @Test
    void appendsMultipleEntries() throws Exception {
        Path file = tempDir.resolve("temporary.md");
        MarkdownWriter writer = new MarkdownWriter(file);

        writer.append("key_one", "Первая запись.");
        writer.append("key_two", "Вторая запись.");

        String content = Files.readString(file);
        assertThat(content).contains("[key:key_one]");
        assertThat(content).contains("[key:key_two]");
        assertThat(content).contains("Первая запись.");
        assertThat(content).contains("Вторая запись.");
    }

    @Test
    void readsAllContent() throws Exception {
        Path file = tempDir.resolve("permanent.md");
        Files.writeString(file, "# Постоянный контекст\n\nВажная информация.");

        MarkdownReader reader = new MarkdownReader(file);

        assertThat(reader.readAll()).isEqualTo("# Постоянный контекст\n\nВажная информация.");
    }

    @Test
    void appendEntryWritesDateHeaderWithoutKey() throws Exception {
        Path file = tempDir.resolve("permanent.md");
        MarkdownWriter writer = new MarkdownWriter(file);

        writer.appendEntry("Важный постоянный факт.");

        String content = Files.readString(file);
        String today = LocalDate.now().toString();
        assertThat(content).contains("## [" + today + "]");
        assertThat(content).doesNotContain("[key:");
        assertThat(content).contains("Важный постоянный факт.");
    }

    @Test
    void readsEmptyFileAsEmptyString() throws Exception {
        Path file = tempDir.resolve("empty.md");
        Files.createFile(file);

        MarkdownReader reader = new MarkdownReader(file);

        assertThat(reader.readAll()).isEmpty();
    }
}
