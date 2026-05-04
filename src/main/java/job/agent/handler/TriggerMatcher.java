package job.agent.handler;

import org.springframework.stereotype.Component;

/**
 * Определяет намерение пользователя по тексту сообщения.
 *
 * Единственная ответственность: знать какие слова и команды
 * соответствуют каким действиям. Не вызывает сервисы, не формирует ответы.
 *
 * CommandHandler спрашивает TriggerMatcher «что хочет пользователь»
 * и сам решает что делать дальше.
 */
@Component
public class TriggerMatcher {

    public boolean isContext(String lower) {
        return lower.equals("/context") || lower.equals("📁 контекст");
    }

    public boolean isStandup(String lower) {
        return lower.contains("планёрк") || lower.contains("планерк")
                || lower.equals("/standup");
    }

    public boolean isContacts(String lower) {
        return lower.contains("контакт") || lower.equals("/contacts");
    }

    public boolean isTasks(String lower) {
        return lower.contains("задач") || lower.equals("/tasks");
    }

    public boolean isTemporary(String lower) {
        return lower.contains("временный") || lower.contains("временной")
                || lower.equals("/temp");
    }

    public boolean isPermanent(String lower) {
        return lower.contains("бессрочный") || lower.contains("бессрочной")
                || lower.contains("постоянный") || lower.equals("/perm");
    }

    public boolean isTrash(String lower) {
        return lower.contains("корзин") || lower.equals("/trash");
    }
}
