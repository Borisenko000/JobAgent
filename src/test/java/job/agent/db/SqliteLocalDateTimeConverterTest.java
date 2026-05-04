package job.agent.db;

import job.agent.db.entity.SqliteLocalDateTimeConverter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SqliteLocalDateTimeConverterTest {

    private final SqliteLocalDateTimeConverter converter = new SqliteLocalDateTimeConverter();

    @Test
    void writesInSqliteFormat() {
        LocalDateTime dt = LocalDateTime.of(2026, 5, 4, 10, 49, 14);

        assertThat(converter.convertToDatabaseColumn(dt)).isEqualTo("2026-05-04 10:49:14");
    }

    @Test
    void nanosAreTruncatedOnWrite() {
        LocalDateTime dt = LocalDateTime.of(2026, 5, 4, 10, 49, 14, 123_456_789);

        // миллисекунды и наносекунды не хранятся — отсекаются при форматировании
        assertThat(converter.convertToDatabaseColumn(dt)).isEqualTo("2026-05-04 10:49:14");
    }

    @Test
    void readsBackToSameValue() {
        LocalDateTime original = LocalDateTime.of(2026, 5, 4, 10, 49, 14);
        String stored = converter.convertToDatabaseColumn(original);

        assertThat(converter.convertToEntityAttribute(stored)).isEqualTo(original);
    }

    @Test
    void nullColumnReturnsNull() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
    }

    @Test
    void nullDbDataReturnsNull() {
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void unknownFormatThrowsException() {
        // ISO-формат с буквой T — не наш формат, должно падать, а не молча пробовать другие
        assertThatThrownBy(() -> converter.convertToEntityAttribute("2026-05-04T10:49:14"))
                .isInstanceOf(Exception.class);
    }
}
