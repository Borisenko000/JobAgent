package job.agent.db.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Конвертер LocalDateTime ↔ TEXT для SQLite.
 *
 * Единый формат: "yyyy-MM-dd HH:mm:ss" (пробел вместо T, без долей секунды).
 * Конвертер сам контролирует запись, поэтому в БД всегда один формат.
 * Неизвестный формат при чтении → исключение (fail-fast, а не молчаливый перебор).
 */
@Converter
public class SqliteLocalDateTimeConverter implements AttributeConverter<LocalDateTime, String> {

    static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String convertToDatabaseColumn(LocalDateTime attribute) {
        return attribute == null ? null : attribute.format(FORMAT);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return LocalDateTime.parse(dbData, FORMAT);
    }
}
