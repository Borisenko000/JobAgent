package job.agent.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TrashRotationService {

    private static final Pattern HEADER = Pattern.compile("^## \\[(\\d{4}-\\d{2}-\\d{2})\\]");

    private final Path tempFile;
    private final Path trashFile;

    public TrashRotationService(@Value("${DATA_DIR}") String dataDirStr) {
        Path dataDir = Path.of(dataDirStr);
        this.tempFile = dataDir.resolve("temporary.md");
        this.trashFile = dataDir.resolve("trash.md");
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void rotate() {
        if (!Files.exists(tempFile)) return;

        try {
            String content = Files.readString(tempFile);
            List<String> keepSections = new ArrayList<>();
            List<String> trashSections = new ArrayList<>();

            for (String section : splitSections(content)) {
                if (isOlderThanSixMonths(section)) {
                    trashSections.add(section);
                } else {
                    keepSections.add(section);
                }
            }

            if (!trashSections.isEmpty()) {
                String trashAppend = String.join("", trashSections);
                Files.writeString(trashFile, trashAppend,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }

            String remaining = String.join("", keepSections);
            Files.writeString(tempFile, remaining, StandardOpenOption.TRUNCATE_EXISTING);

        } catch (IOException e) {
            throw new IllegalStateException("Ошибка ротации мусора", e);
        }
    }

    private List<String> splitSections(String content) {
        List<String> sections = new ArrayList<>();
        String[] parts = content.split("(?m)(?=^## \\[\\d{4}-\\d{2}-\\d{2}\\])");
        for (String part : parts) {
            if (!part.isBlank()) sections.add(part);
        }
        return sections;
    }

    private boolean isOlderThanSixMonths(String section) {
        for (String line : section.split("\n")) {
            Matcher m = HEADER.matcher(line.trim());
            if (m.find()) {
                LocalDate date = LocalDate.parse(m.group(1));
                return date.isBefore(LocalDate.now().minusMonths(6));
            }
        }
        return false;
    }
}
