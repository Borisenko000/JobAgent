package job.agent.service;

import job.agent.db.entity.ContextLog;
import job.agent.db.repository.ContextLogRepository;
import job.agent.memory.MarkdownReader;
import job.agent.memory.MarkdownWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Domain layer: работа с Markdown-контекстом.
 * Каждое изменение контекста дополнительно логируется в context_log (SQLite).
 * Не зависит от AI-фреймворка. @Tool-обёртки — в tools/ContextTools.
 */
@Service
public class ContextService {

    private final Path dataDir;
    private final ContextLogRepository contextLogRepository;

    public ContextService(@Value("${DATA_DIR}") String dataDirStr,
                          ContextLogRepository contextLogRepository) {
        this.dataDir = Path.of(dataDirStr);
        this.contextLogRepository = contextLogRepository;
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
            contextLogRepository.save(new ContextLog("[temporary][" + key + "] " + content));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать в temporary.md", e);
        }
    }

    public void appendPermanent(String content) {
        try {
            new MarkdownWriter(dataDir.resolve("permanent.md")).appendEntry(content);
            contextLogRepository.save(new ContextLog("[permanent] " + content));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать в permanent.md", e);
        }
    }

    /**
     * Возвращает последние 10 изменений контекста (для аудита / отображения истории).
     */
    public List<ContextLog> getRecentHistory() {
        return contextLogRepository.findTop10ByOrderByLoggedAtDesc();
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
