package job.agent.service;

import job.agent.memory.MarkdownReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Domain layer: корзина (trash.md).
 * Не зависит от AI-фреймворка. @Tool-обёртки — в tools/TrashTools.
 */
@Service
public class TrashService {

    private final Path trashFile;

    public TrashService(@Value("${DATA_DIR}") String dataDirStr) {
        this.trashFile = Path.of(dataDirStr).resolve("trash.md");
    }

    public String readTrash() {
        if (!Files.exists(trashFile)) return "";
        try {
            return new MarkdownReader(trashFile).readAll();
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать trash.md", e);
        }
    }

    public void clearTrash() {
        try {
            if (Files.exists(trashFile)) {
                Files.writeString(trashFile, "", StandardOpenOption.TRUNCATE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось очистить trash.md", e);
        }
    }
}
