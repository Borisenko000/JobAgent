package job.agent.bot;

import job.agent.service.SettingService;
import job.agent.service.ZipBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;

/**
 * Отправляет резервные копии в Telegram и управляет message_id последнего бэкапа.
 *
 * Живёт в bot/ — единственный слой который имеет право вызывать Telegram API для отправки файлов.
 * @Lazy на TelegramBot разрывает инициализационный цикл внутри одного слоя (bot/ → bot/).
 * Это допустимо: оба компонента в одном слое, цикл структурный, а не архитектурный.
 */
@Component
public class BackupSender {

    private static final String BACKUP_MESSAGE_ID_KEY = "backup_message_id";

    private final ZipBuilder zipBuilder;
    private final SettingService settingService;
    private final TelegramBot telegramBot;
    private final long scheduledChatId;

    public BackupSender(ZipBuilder zipBuilder,
                        SettingService settingService,
                        @Lazy TelegramBot telegramBot,
                        @Value("${bot.allowed-chat-id}") long scheduledChatId) {
        this.zipBuilder = zipBuilder;
        this.settingService = settingService;
        this.telegramBot = telegramBot;
        this.scheduledChatId = scheduledChatId;
    }

    /** Ежедневный автоматический бэкап в 03:01 (после ротации корзины в 03:00) */
    @Scheduled(cron = "0 1 3 * * *")
    public void scheduledBackup() {
        byte[] zip = zipBuilder.createZip();
        String filename = "backup_" + LocalDate.now() + ".zip";
        sendAndRecord(scheduledChatId, zip, filename);
    }

    /** Отправляет ZIP в Telegram, удаляет старый бэкап, сохраняет новый message_id */
    public void sendAndRecord(long chatId, byte[] zip, String filename) {
        deletePrevious(chatId);

        try {
            Message sent = telegramBot.execute(SendDocument.builder()
                    .chatId(chatId)
                    .document(new InputFile(new ByteArrayInputStream(zip), filename))
                    .caption("💾 Резервная копия " + LocalDate.now())
                    .build());
            settingService.set(BACKUP_MESSAGE_ID_KEY, String.valueOf(sent.getMessageId()));
        } catch (TelegramApiException e) {
            throw new RuntimeException("Не удалось отправить резервную копию", e);
        }
    }

    private void deletePrevious(long chatId) {
        settingService.get(BACKUP_MESSAGE_ID_KEY).ifPresent(messageId -> {
            try {
                telegramBot.execute(new DeleteMessage(
                        String.valueOf(chatId),
                        Integer.parseInt(messageId)
                ));
            } catch (TelegramApiException ignored) {
                // сообщение уже удалено или не найдено — продолжаем
            }
        });
    }
}
