package job.agent.handler;

import job.agent.agent.JobAgent;
import job.agent.service.ContactService;
import job.agent.service.ContextService;
import job.agent.service.StandupService;
import job.agent.service.TaskService;
import job.agent.service.TrashService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CommandHandlerTest {

    private JobAgent jobAgent;
    private StandupService standupService;
    private ContactService contactService;
    private TaskService taskService;
    private ContextService contextService;
    private TrashService trashService;
    private CommandHandler handler;

    @BeforeEach
    void setUp() {
        jobAgent = mock(JobAgent.class);
        standupService = mock(StandupService.class);
        contactService = mock(ContactService.class);
        taskService = mock(TaskService.class);
        contextService = mock(ContextService.class);
        trashService = mock(TrashService.class);
        // Используем реальный TriggerMatcher — чистая логика без зависимостей
        handler = new CommandHandler(jobAgent, standupService, contactService, taskService,
                contextService, trashService, new TriggerMatcher());
    }

    @Test
    void routesRegularTextToAgent() {
        when(jobAgent.chat("привет")).thenReturn("ответ агента");

        BotResponse response = handler.handle("привет");

        assertThat(response.text()).isEqualTo("ответ агента");
        assertThat(response.openContextMenu()).isFalse();
        verifyNoInteractions(standupService, contactService, taskService, contextService, trashService);
    }

    @Test
    void passesExactTextToAgent() {
        String text = "запланируй встречу на пятницу";
        when(jobAgent.chat(text)).thenReturn("ок");

        handler.handle(text);

        verify(jobAgent).chat(text);
    }

    @Test
    void contextTriggerReturnsContextMenuResponse() {
        BotResponse response = handler.handle("📁 Контекст");

        assertThat(response.openContextMenu()).isTrue();
        verifyNoInteractions(jobAgent, standupService);
    }

    @Test
    void standupKeywordRoutesToStandupService() {
        when(standupService.buildPrompt()).thenReturn("промпт для планёрки");
        when(jobAgent.chat("промпт для планёрки")).thenReturn("планёрка ответ");

        BotResponse response = handler.handle("хочу планёрку сейчас");

        assertThat(response.text()).isEqualTo("планёрка ответ");
        verify(standupService).buildPrompt();
        verify(jobAgent).chat("промпт для планёрки");
    }

    @Test
    void contactsKeywordRoutesToContactService() {
        when(contactService.listContacts()).thenReturn("список контактов");

        BotResponse response = handler.handle("покажи контакты");

        assertThat(response.text()).isEqualTo("список контактов");
        verifyNoInteractions(jobAgent, standupService);
    }

    @Test
    void tasksKeywordRoutesToTaskService() {
        when(taskService.listActiveTasks()).thenReturn("список задач");

        BotResponse response = handler.handle("мои задачи");

        assertThat(response.text()).isEqualTo("список задач");
        verifyNoInteractions(jobAgent, standupService);
    }

    @Test
    void temporaryKeywordRoutesToContextService() {
        when(contextService.readTemporary()).thenReturn("временный контент");

        BotResponse response = handler.handle("временный контекст");

        assertThat(response.text()).isEqualTo("временный контент");
        verifyNoInteractions(jobAgent, standupService);
    }

    @Test
    void permanentKeywordRoutesToContextService() {
        when(contextService.readPermanent()).thenReturn("бессрочный контент");

        BotResponse response = handler.handle("бессрочный контекст");

        assertThat(response.text()).isEqualTo("бессрочный контент");
        verifyNoInteractions(jobAgent, standupService);
    }

    @Test
    void trashKeywordRoutesToTrashService() {
        when(trashService.readTrash()).thenReturn("содержимое корзины");

        BotResponse response = handler.handle("что в корзине");

        assertThat(response.text()).isEqualTo("содержимое корзины");
        verifyNoInteractions(jobAgent, standupService);
    }
}
