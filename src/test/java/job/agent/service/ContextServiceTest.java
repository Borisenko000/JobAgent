package job.agent.service;

import job.agent.db.entity.ContextLog;
import job.agent.db.repository.ContextLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ContextServiceTest {

    @TempDir
    Path dataDir;

    ContextLogRepository contextLogRepository;
    ContextService contextService;

    @BeforeEach
    void setUp() {
        contextLogRepository = mock(ContextLogRepository.class);
        when(contextLogRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        contextService = new ContextService(dataDir.toString(), contextLogRepository);
    }

    @Test
    void readPermanentReturnsFileContent() throws Exception {
        Files.writeString(dataDir.resolve("permanent.md"), "# Контекст\nВажная информация.");

        assertThat(contextService.readPermanent()).contains("Важная информация.");
    }

    @Test
    void readTemporaryReturnsFileContent() throws Exception {
        Files.writeString(dataDir.resolve("temporary.md"), "## [2026-04-25] [key:task]\nЗадача отложена.");

        assertThat(contextService.readTemporary()).contains("Задача отложена.");
    }

    @Test
    void appendTemporaryWritesKeyedEntry() throws Exception {
        contextService.appendTemporary("proj_alpha", "Проект Альфа задержан.");

        String content = Files.readString(dataDir.resolve("temporary.md"));
        assertThat(content).contains("[key:proj_alpha]");
        assertThat(content).contains("Проект Альфа задержан.");
    }

    @Test
    void appendPermanentWritesDateEntryWithoutKey() throws Exception {
        contextService.appendPermanent("Новый постоянный факт.");

        String content = Files.readString(dataDir.resolve("permanent.md"));
        assertThat(content).contains("## [" + LocalDate.now() + "]");
        assertThat(content).doesNotContain("[key:");
        assertThat(content).contains("Новый постоянный факт.");
    }

    @Test
    void readPermanentReturnsEmptyStringWhenFileAbsent() {
        assertThat(contextService.readPermanent()).isEmpty();
    }

    @Test
    void readTemporaryReturnsEmptyStringWhenFileAbsent() {
        assertThat(contextService.readTemporary()).isEmpty();
    }

    @Test
    void appendTemporaryLogsToRepository() {
        contextService.appendTemporary("proj_alpha", "Проект Альфа задержан.");

        ArgumentCaptor<ContextLog> captor = ArgumentCaptor.forClass(ContextLog.class);
        verify(contextLogRepository).save(captor.capture());
        assertThat(captor.getValue().getContent())
                .contains("[temporary]")
                .contains("proj_alpha")
                .contains("Проект Альфа задержан.");
    }

    @Test
    void appendPermanentLogsToRepository() {
        contextService.appendPermanent("Новый факт о заказчике.");

        ArgumentCaptor<ContextLog> captor = ArgumentCaptor.forClass(ContextLog.class);
        verify(contextLogRepository).save(captor.capture());
        assertThat(captor.getValue().getContent())
                .contains("[permanent]")
                .contains("Новый факт о заказчике.");
    }

    @Test
    void getRecentHistoryDelegatesToRepository() {
        ContextLog log = new ContextLog("тест");
        when(contextLogRepository.findTop10ByOrderByLoggedAtDesc()).thenReturn(List.of(log));

        List<ContextLog> history = contextService.getRecentHistory();

        assertThat(history).containsExactly(log);
        verify(contextLogRepository).findTop10ByOrderByLoggedAtDesc();
    }
}
