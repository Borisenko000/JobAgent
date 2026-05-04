package job.agent.handler;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Определяет намерение пользователя по тексту сообщения.
 *
 * Единственная ответственность: знать какие слова и команды
 * соответствуют каким действиям. Не вызывает сервисы, не формирует ответы.
 *
 * CommandHandler спрашивает TriggerMatcher «что хочет пользователь»
 * и сам решает что делать дальше.
 *
 * Паттерны используют:
 *   (?<![а-яё]) — нет кириллицы перед словом (граница слова для UTF-8)
 *   (?!у)        — исключаем «задачу» (винительный падеж = разговорная речь, не команда)
 *   (?!е)        — исключаем «контакте» (предложный падеж = «в контакте с кем-то»)
 */
@Component
public class TriggerMatcher {

    // "задачи/задач/задачах" — да; "задачу" (вин. пад. = разговор) — нет
    private static final Pattern TASKS_PATTERN =
            Pattern.compile("(?<![а-яё])задач(?!у)");

    // "контакт/контакты" — да; "контакте" (предл. пад. = «в контакте с кем-то») — нет
    private static final Pattern CONTACTS_PATTERN =
            Pattern.compile("(?<![а-яё])контакт(?!е)");

    public boolean isContext(String lower) {
        return lower.equals("/context") || lower.equals("📁 контекст");
    }

    public boolean isStandup(String lower) {
        return lower.contains("планёрк") || lower.contains("планерк")
                || lower.strip().equals("/standup");
    }

    public boolean isContacts(String lower) {
        return CONTACTS_PATTERN.matcher(lower).find() || lower.strip().equals("/contacts");
    }

    public boolean isTasks(String lower) {
        return TASKS_PATTERN.matcher(lower).find() || lower.strip().equals("/tasks");
    }

    public boolean isTemporary(String lower) {
        return lower.contains("временный") || lower.contains("временной")
                || lower.strip().equals("/temp");
    }

    public boolean isPermanent(String lower) {
        return lower.contains("бессрочный") || lower.contains("бессрочной")
                || lower.contains("постоянный") || lower.strip().equals("/perm");
    }

    public boolean isTrash(String lower) {
        return lower.contains("корзин") || lower.strip().equals("/trash");
    }
}
