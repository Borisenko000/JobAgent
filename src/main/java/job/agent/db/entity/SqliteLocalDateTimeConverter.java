package job.agent.db.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Конвертер LocalDateTime ↔ TEXT для SQLite.
 *
 * SQLite datetime('now') возвращает "2026-05-04 10:49:14" (пробел, не T).
 * Java LocalDateTime.toString() возвращает ISO-8601 "2026-05-04T10:49:14.148".
 * Конвертер унифицирует оба формата при чтении и пишет в SQLite-формат.
 */
@Converter
public class SqliteLocalDateTimeConverter implements AttributeConverter<LocalDateTime, String> {

    private static final DateTimeFormatter SQLITE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String convertToDatabaseColumn(LocalDateTime attribute) {
        return attribute == null ? null : attribute.format(SQLITE_FORMAT);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        for (DateTimeFormatter fmt : List.of(
                SQLITE_FORMAT,                                      // "2026-05-04 10:49:14"
                DateTimeFormatter.ISO_LOCAL_DATE_TIME,              // "2026-05-04T10:49:14"
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"), // с миллисекундами
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS") // с наносекундами
        )) {
            try {
                return LocalDateTime.parse(dbData, fmt);
            } catch (DateTimeParseException ignored) {}
        }
        throw new IllegalArgumentException("Не удалось распознать дату: " + dbData);
    }
}
