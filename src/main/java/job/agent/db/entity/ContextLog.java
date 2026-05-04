package job.agent.db.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Журнал изменений контекста.
 * Каждая запись в temporary.md или permanent.md оставляет след здесь.
 *
 * Используется для аудита: «что и когда было добавлено в контекст агента».
 */
@Entity
@Table(name = "context_log")
public class ContextLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Convert(converter = SqliteLocalDateTimeConverter.class)
    @Column(name = "logged_at", columnDefinition = "TEXT")
    private LocalDateTime loggedAt;

    /** Для JPA */
    protected ContextLog() {}

    public ContextLog(String content) {
        this.content = content;
        this.loggedAt = LocalDateTime.now();
    }

    public Long getId()              { return id; }
    public String getContent()       { return content; }
    public LocalDateTime getLoggedAt() { return loggedAt; }
}
