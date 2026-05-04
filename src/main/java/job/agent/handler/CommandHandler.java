package job.agent.handler;

import job.agent.agent.JobAgent;
import job.agent.service.ContactService;
import job.agent.service.ContextService;
import job.agent.service.StandupService;
import job.agent.service.TaskService;
import job.agent.service.TrashService;
import org.springframework.stereotype.Component;

/**
 * Application layer: маршрутизация текстовых команд.
 *
 * Спрашивает TriggerMatcher что хочет пользователь,
 * затем вызывает нужный сервис и возвращает BotResponse.
 *
 * Знает про: сервисы (domain layer), TriggerMatcher (handler layer).
 * Не знает про: Telegram API, ключевые слова, регулярные выражения.
 */
@Component
public class CommandHandler {

    private final JobAgent agent;
    private final StandupService standupService;
    private final ContactService contactService;
    private final TaskService taskService;
    private final ContextService contextService;
    private final TrashService trashService;
    private final TriggerMatcher triggers;

    public CommandHandler(JobAgent agent, StandupService standupService,
                          ContactService contactService, TaskService taskService,
                          ContextService contextService, TrashService trashService,
                          TriggerMatcher triggers) {
        this.agent = agent;
        this.standupService = standupService;
        this.contactService = contactService;
        this.taskService = taskService;
        this.contextService = contextService;
        this.trashService = trashService;
        this.triggers = triggers;
    }

    public BotResponse handle(String text) {
        if (text == null || text.isBlank()) return BotResponse.of("Не могу обработать пустое сообщение.");
        String lower = text.strip().toLowerCase();

        if (triggers.isContext(lower))   return BotResponse.contextMenu();
        if (triggers.isStandup(lower))   return BotResponse.of(agent.chat(standupService.buildPrompt()));
        if (triggers.isContacts(lower))  return BotResponse.of(contactService.listContacts());
        if (triggers.isTasks(lower))     return BotResponse.of(taskService.listActiveTasks());
        if (triggers.isTemporary(lower)) return BotResponse.of(contextService.readTemporary());
        if (triggers.isPermanent(lower)) return BotResponse.of(contextService.readPermanent());
        if (triggers.isTrash(lower))     return BotResponse.of(trashService.readTrash());

        return BotResponse.of(agent.chat(text));
    }
}
