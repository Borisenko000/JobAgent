package job.agent.memory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MarkdownReader {

    private final Path file;

    public MarkdownReader(Path file) {
        this.file = file;
    }

    public String readAll() throws IOException {
        return Files.readString(file);
    }
}
