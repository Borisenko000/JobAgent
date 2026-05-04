package job.agent.service;

import job.agent.memory.MarkdownReader;
import job.agent.memory.MarkdownWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Domain layer: работа с Markdown-контекстом.
 * Не зависит от AI-фреймворка. @Tool-обёртки — в tools/ContextTools.
 */
@Service
public class ContextService {

    private final Path dataDir;

    public ContextService(@Value("${DATA_DIR}") String dataDirStr) {
        this.dataDir = Path.of(dataDirStr);
    }

    public String readPermanent() {
        return readFile("permanent.md");
    }

    public String readTemporary() {
        return readFile("temporary.md");
    }

    public void appendTemporary(String key, String content) {
        try {
            new MarkdownWriter(dataDir.resolve("temporary.md")).append(key, content);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать в temporary.md", e);
        }
    }

    public void appendPermanent(String content) {
        try {
            new MarkdownWriter(dataDir.resolve("permanent.md")).appendEntry(content);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать в permanent.md", e);
        }
    }

    private String readFile(String filename) {
        Path file = dataDir.resolve(filename);
        if (!Files.exists(file)) return "";
        try {
            return new MarkdownReader(file).readAll();
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать " + filename, e);
        }
    }
}
