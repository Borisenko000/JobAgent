package job.agent.bot;

import job.agent.ai.VoiceTranscriber;
import job.agent.config.BotConfig;
import job.agent.handler.BotResponse;
import job.agent.handler.CallbackHandler;
import job.agent.handler.CallbackResult;
import job.agent.handler.CommandHandler;
import job.agent.handler.MenuBuilder;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.InputStream;

/**
 * Telegram I/O слой. Единственная ответственность: получить update → отдать в handler → отправить ответ.
 * Не содержит бизнес-логики. Не знает про команды, ключевые слова или содержимое меню.
 */
@Component
public class TelegramBot extends TelegramLongPollingBot {

    private final BotConfig config;
    private final ChatIdFilter chatIdFilter;
    private final CommandHandler commandHandler;
    private final CallbackHandler callbackHandler;
    private final MenuBuilder menuBuilder;
    private final VoiceTranscriber voiceTranscriber;
    private final BackupSender backupSender;

    public TelegramBot(BotConfig config, ChatIdFilter chatIdFilter,
                       CommandHandler commandHandler, CallbackHandler callbackHandler,
                       MenuBuilder menuBuilder, VoiceTranscriber voiceTranscriber,
                       BackupSender backupSender) {
        super(config.getToken());
        this.config = config;
        this.chatIdFilter = chatIdFilter;
        this.commandHandler = commandHandler;
        this.callbackHandler = callbackHandler;
        this.menuBuilder = menuBuilder;
        this.voiceTranscriber = voiceTranscriber;
        this.backupSender = backupSender;
    }

    @Override
    public String getBotUsername() {
        return config.getUsername();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!chatIdFilter.isAllowed(update)) return;

        if (update.hasCallbackQuery()) {
            CallbackResult result = callbackHandler.handle(update.getCallbackQuery());
            result.document().ifPresent(doc ->
                    backupSender.sendAndRecord(result.chatId(), doc.bytes(), doc.filename()));
            editMessage(result.chatId(), result.messageId(), result.text(), result.keyboard());
            return;
        }

        Message message = update.getMessage();
        if (!message.hasText() && !message.hasVoice()) return;

        String text = message.hasVoice()
                ? transcribeVoice(message.getVoice().getFileId())
                : message.getText();

        BotResponse response = commandHandler.handle(text);
        sendResponse(message.getChatId(), response);
    }

    // --- Отправка ---

    private void sendResponse(long chatId, BotResponse response) {
        if (response.openContextMenu()) {
            sendMessage(SendMessage.builder()
                    .chatId(chatId)
                    .text(response.text())
                    .replyMarkup(menuBuilder.contextSubMenu())
                    .build());
        } else {
            sendMessage(SendMessage.builder()
                    .chatId(chatId)
                    .text(response.text())
                    .replyMarkup(menuBuilder.persistentKeyboard())
                    .build());
        }
    }

    private void editMessage(long chatId, int messageId, String text, InlineKeyboardMarkup keyboard) {
        try {
            execute(EditMessageText.builder()
                    .chatId(chatId)
                    .messageId(messageId)
                    .text(text)
                    .replyMarkup(keyboard)
                    .build());
        } catch (TelegramApiException e) {
            throw new RuntimeException("Не удалось обновить сообщение", e);
        }
    }

    private void sendMessage(SendMessage message) {
        try {
            execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException("Не удалось отправить сообщение", e);
        }
    }

    // --- Голос ---

    private String transcribeVoice(String fileId) {
        try {
            File tgFile = execute(new GetFile(fileId));
            try (InputStream stream = downloadFileAsStream(tgFile)) {
                return voiceTranscriber.transcribe(stream.readAllBytes());
            }
        } catch (Exception e) {
            throw new RuntimeException("Не удалось транскрибировать голосовое сообщение", e);
        }
    }
}
