package job.agent.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Создаёт ZIP-архив резервной копии.
 *
 * Единственная ответственность: собрать файлы БД и контекста в ZIP и вернуть byte[].
 * Не знает про Telegram, расписание или хранение message_id.
 */
@Service
public class ZipBuilder {

    private static final String[] CONTEXT_FILES = {
            "permanent.md", "temporary.md", "trash.md", "role_profile.md"
    };

    private final Path dataDir;

    public ZipBuilder(@Value("${DATA_DIR}") String dataDirStr) {
        this.dataDir = Path.of(dataDirStr);
    }

    public byte[] createZip() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(buffer)) {
            addDb(zip);
            addContextFiles(zip);
            addMeta(zip);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать ZIP", e);
        }
        return buffer.toByteArray();
    }

    private void addDb(ZipOutputStream zip) throws IOException {
        Path dbFile = dataDir.resolve("jobagent.db");
        if (Files.exists(dbFile)) {
            // Копируем live-файл БД. Для личного бота с низкой нагрузкой это безопасно:
            // TrashRotationService отрабатывает в 03:00, бэкап в 03:01 (см. cron-настройки).
            // При высокой нагрузке используйте SQLite BACKUP API (VACUUM INTO 'file').
            zip.putNextEntry(new ZipEntry("db/jobagent.db"));
            Files.copy(dbFile, zip);
            zip.closeEntry();
        }
    }

    private void addContextFiles(ZipOutputStream zip) throws IOException {
        for (String filename : CONTEXT_FILES) {
            Path file = dataDir.resolve(filename);
            if (Files.exists(file)) {
                zip.putNextEntry(new ZipEntry("context/" + filename));
                Files.copy(file, zip);
                zip.closeEntry();
            }
        }
    }

    private void addMeta(ZipOutputStream zip) throws IOException {
        String meta = "Дата: " + LocalDate.now() + "\n\n"
                + "Восстановление:\n"
                + "1. Распаковать ZIP\n"
                + "2. db/jobagent.db → DATA_DIR/jobagent.db\n"
                + "3. context/*.md → DATA_DIR/*.md\n"
                + "4. Перезапустить сервис\n";
        zip.putNextEntry(new ZipEntry("META.txt"));
        zip.write(meta.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
