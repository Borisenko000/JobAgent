package job.agent.memory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;

public class MarkdownWriter {

    private final Path file;

    public MarkdownWriter(Path file) {
        this.file = file;
    }

    public void append(String key, String content) throws IOException {
        String date = LocalDate.now().toString();
        String entry = "\n## [" + date + "] [key:" + key + "]\n" + content + "\n";
        Files.writeString(file, entry,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public void appendEntry(String content) throws IOException {
        String date = LocalDate.now().toString();
        String entry = "\n## [" + date + "]\n" + content + "\n";
        Files.writeString(file, entry,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
