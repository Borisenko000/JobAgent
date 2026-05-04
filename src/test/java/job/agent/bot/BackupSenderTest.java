package job.agent.bot;

import job.agent.service.SettingService;
import job.agent.service.ZipBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BackupSenderTest {

    @Mock SettingService settingService;
    @Mock TelegramBot telegramBot;
    @Mock ZipBuilder zipBuilder;

    BackupSender backupSender;

    @BeforeEach
    void setUp() throws TelegramApiException {
        backupSender = new BackupSender(zipBuilder, settingService, telegramBot, 123456789L);

        Message sentMessage = new Message();
        sentMessage.setMessageId(999);
        when(telegramBot.execute(any(SendDocument.class))).thenReturn(sentMessage);
        when(settingService.get("backup_message_id")).thenReturn(Optional.empty());
    }

    @Test
    void savesNewMessageIdAfterSend() {
        backupSender.sendAndRecord(123456789L, new byte[]{1, 2, 3}, "backup.zip");

        verify(settingService).set("backup_message_id", "999");
    }

    @Test
    void deletesPreviousBackupBeforeSending() throws TelegramApiException {
        when(settingService.get("backup_message_id")).thenReturn(Optional.of("777"));
        when(telegramBot.execute(any(DeleteMessage.class))).thenReturn(true);

        backupSender.sendAndRecord(123456789L, new byte[]{1, 2, 3}, "backup.zip");

        // Верифицируем: сначала DELETE (generic overload), потом SEND (SendDocument overload)
        InOrder order = inOrder(telegramBot);
        ArgumentCaptor<DeleteMessage> deleteCaptor = ArgumentCaptor.forClass(DeleteMessage.class);
        order.verify(telegramBot).execute(deleteCaptor.capture()); // DeleteMessage → execute(BotApiMethod<T>)
        order.verify(telegramBot).execute(any(SendDocument.class)); // SendDocument → execute(SendDocument)
        assertThat(deleteCaptor.getValue().getMessageId()).isEqualTo(777);
    }

    @Test
    void noPreviousBackupNoDeletion() throws TelegramApiException {
        backupSender.sendAndRecord(123456789L, new byte[]{1, 2, 3}, "backup.zip");

        verify(telegramBot, never()).execute(any(DeleteMessage.class));
    }

    @Test
    void scheduledBackupUsesZipBuilderAndConfiguredChatId() throws TelegramApiException {
        when(zipBuilder.createZip()).thenReturn(new byte[]{1, 2, 3});

        backupSender.scheduledBackup();

        verify(zipBuilder).createZip();
        ArgumentCaptor<SendDocument> captor = ArgumentCaptor.forClass(SendDocument.class);
        verify(telegramBot).execute(captor.capture());
        assertThat(captor.getValue().getChatId()).isEqualTo("123456789");
    }
}
