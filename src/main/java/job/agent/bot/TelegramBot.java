package job.agent.bot;

import job.agent.config.BotConfig;
import job.agent.handler.BotReply;
import job.agent.handler.CallbackHandler;
import job.agent.handler.CommandHandler;
import job.agent.handler.MenuBuilder;
import job.agent.handler.VoiceMessageHandler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.io.InputStream;

/**
 * Telegram I/O слой. Единственная ответственность: получить update → отдать в handler → отправить ответ.
 *
 * Все handlers возвращают BotReply — унифицированный формат ответа.
 * send(chatId, reply) — единственная точка отправки: switch по sealed BotReply гарантирует
 * exhaustiveness на уровне компилятора — добавить вариант без обработки не получится.
 *
 * Голосовой путь: бот скачивает байты (Telegram API) → VoiceMessageHandler транскрибирует и маршрутизирует.
 */
@Component
public class TelegramBot extends TelegramLongPollingBot {

    private final BotConfig config;
    private final ChatIdFilter chatIdFilter;
    private final CommandHandler commandHandler;
    private final CallbackHandler callbackHandler;
    private final VoiceMessageHandler voiceMessageHandler;
    private final MenuBuilder menuBuilder;
    private final BackupSender backupSender;

    public TelegramBot(BotConfig config, ChatIdFilter chatIdFilter,
                       CommandHandler commandHandler, CallbackHandler callbackHandler,
                       VoiceMessageHandler voiceMessageHandler, MenuBuilder menuBuilder,
                       BackupSender backupSender) {
        super(config.getToken());
        this.config = config;
        this.chatIdFilter = chatIdFilter;
        this.commandHandler = commandHandler;
        this.callbackHandler = callbackHandler;
        this.voiceMessageHandler = voiceMessageHandler;
        this.menuBuilder = menuBuilder;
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
            long chatId = update.getCallbackQuery().getMessage().getChatId();
            BotReply reply = callbackHandler.handle(update.getCallbackQuery());
            send(chatId, reply);
            return;
        }

        Message message = update.getMessage();
        if (message == null) return;                           // edited_message, channel_post и т.д.
        if (!message.hasText() && !message.hasVoice()) return;

        long chatId = message.getChatId();
        BotReply reply = message.hasVoice()
                ? voiceMessageHandler.handle(downloadVoiceBytes(message.getVoice().getFileId()))
                : commandHandler.handle(message.getText());
        send(chatId, reply);
    }

    // --- Единая точка отправки ---
    // switch по sealed BotReply: компилятор гарантирует, что новый вариант не будет молча проигнорирован.

    private void send(long chatId, BotReply reply) {
        try {
            switch (reply) {
                case BotReply.Text t ->
                        execute(SendMessage.builder()
                                .chatId(chatId)
                                .text(t.text())
                                .replyMarkup(menuBuilder.persistentKeyboard())
                                .build());

                case BotReply.ContextMenu ignored ->
                        execute(SendMessage.builder()
                                .chatId(chatId)
                                .text(MenuBuilder.CONTEXT_MENU_TEXT)
                                .replyMarkup(menuBuilder.contextSubMenu())
                                .build());

                case BotReply.Edit edit ->
                        execute(EditMessageText.builder()
                                .chatId(chatId)
                                .messageId(edit.messageId())
                                .text(edit.text())
                                .replyMarkup(edit.keyboard())
                                .build());

                case BotReply.WithDocument doc -> {
                    backupSender.sendAndRecord(chatId, doc.document().bytes(), doc.document().filename());
                    execute(EditMessageText.builder()
                            .chatId(chatId)
                            .messageId(doc.messageId())
                            .text(doc.text())
                            .replyMarkup(doc.keyboard())
                            .build());
                }
            }
        } catch (TelegramApiException e) {
            throw new RuntimeException("Не удалось отправить ответ", e);
        }
    }

    // --- Telegram API: скачать голосовой файл (остаётся в bot/ — это Telegram I/O) ---

    private byte[] downloadVoiceBytes(String fileId) {
        try {
            File tgFile = execute(new GetFile(fileId));
            try (InputStream stream = downloadFileAsStream(tgFile)) {
                return stream.readAllBytes();
            }
        } catch (TelegramApiException | IOException e) {
            throw new RuntimeException("Не удалось загрузить голосовое сообщение", e);
        }
    }
}
