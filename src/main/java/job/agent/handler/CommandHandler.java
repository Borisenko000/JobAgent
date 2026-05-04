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
 * затем вызывает нужный сервис и возвращает BotReply.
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

    public BotReply handle(String text) {
        if (text == null || text.isBlank()) return new BotReply.Text("Не могу обработать пустое сообщение.");
        String lower = text.strip().toLowerCase();

        if (triggers.isContext(lower))   return new BotReply.ContextMenu();
        if (triggers.isStandup(lower))   return new BotReply.Text(agent.chat(standupService.buildPrompt()));
        if (triggers.isContacts(lower))  return new BotReply.Text(contactService.listContacts());
        if (triggers.isTasks(lower))     return new BotReply.Text(taskService.listActiveTasks());
        if (triggers.isTemporary(lower)) return new BotReply.Text(contextService.readTemporary());
        if (triggers.isPermanent(lower)) return new BotReply.Text(contextService.readPermanent());
        if (triggers.isTrash(lower))     return new BotReply.Text(trashService.readTrash());

        return new BotReply.Text(agent.chat(text));
    }
}
