package job.agent.bot;

import job.agent.config.BotConfig;
import job.agent.handler.BotReply;
import job.agent.handler.CallbackHandler;
import job.agent.handler.CommandHandler;
import job.agent.handler.MenuBuilder;
import job.agent.handler.VoiceMessageHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.ByteArrayInputStream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TelegramBotTest {

    private ChatIdFilter filter;
    private CommandHandler commandHandler;
    private CallbackHandler callbackHandler;
    private VoiceMessageHandler voiceMessageHandler;
    private TelegramBot bot;

    @BeforeEach
    void setUp() throws TelegramApiException {
        BotConfig config = mock(BotConfig.class);
        filter = mock(ChatIdFilter.class);
        commandHandler = mock(CommandHandler.class);
        callbackHandler = mock(CallbackHandler.class);
        voiceMessageHandler = mock(VoiceMessageHandler.class);

        when(config.getToken()).thenReturn("dummy-token");
        when(config.getUsername()).thenReturn("dummy_bot");
        when(filter.isAllowed(any())).thenReturn(true);
        when(commandHandler.handle(any())).thenReturn(new BotReply.Text("ответ"));

        bot = spy(new TelegramBot(config, filter, commandHandler, callbackHandler,
                voiceMessageHandler, mock(MenuBuilder.class), mock(BackupSender.class)));
        doReturn(mock(Message.class)).when(bot).execute(any(SendMessage.class));
    }

    // --- Текстовые сообщения ---

    @Test
    void textMessageIsPassedToCommandHandler() throws TelegramApiException {
        bot.onUpdateReceived(textUpdate(123L, "привет"));

        verify(commandHandler).handle("привет");
    }

    @Test
    void commandHandlerResponseIsSentToChat() throws TelegramApiException {
        when(commandHandler.handle(any())).thenReturn(new BotReply.Text("ответ агента"));

        bot.onUpdateReceived(textUpdate(123L, "вопрос"));

        verify(bot).execute(argThat((SendMessage m) -> m.getText().equals("ответ агента")));
    }

    @Test
    void messageBlockedWhenChatNotAllowed() {
        when(filter.isAllowed(any())).thenReturn(false);

        bot.onUpdateReceived(textUpdate(999L, "взлом"));

        verifyNoInteractions(commandHandler);
    }

    // --- Контекстное меню ---

    @Test
    void contextTriggerSendsMessageWithInlineKeyboard() throws TelegramApiException {
        when(commandHandler.handle(any())).thenReturn(new BotReply.ContextMenu());

        bot.onUpdateReceived(textUpdate(1L, "📁 Контекст"));

        verify(commandHandler).handle("📁 Контекст");
        verify(bot).execute(any(SendMessage.class));
    }

    // --- Callback кнопки ---

    @Test
    void callbackQueryIsRoutedToCallbackHandler() throws TelegramApiException {
        when(callbackHandler.handle(any())).thenReturn(new BotReply.Edit(5, "текст", null));
        doReturn(null).when(bot).execute(any(EditMessageText.class));

        bot.onUpdateReceived(callbackUpdate(1L, 5, "ctx:temp"));

        verify(callbackHandler).handle(any(CallbackQuery.class));
    }

    @Test
    void callbackBlockedWhenChatNotAllowed() throws TelegramApiException {
        when(filter.isAllowed(any())).thenReturn(false);

        bot.onUpdateReceived(callbackUpdate(999L, 5, "ctx:temp"));

        verifyNoInteractions(callbackHandler);
    }

    // --- Голосовые сообщения ---

    @Test
    void voiceIsTranscribedAndPassedToCommandHandler() throws TelegramApiException {
        File tgFile = new File();
        tgFile.setFilePath("voice/file.oga");
        doReturn(tgFile).when(bot).execute(any(GetFile.class));

        byte[] audioBytes = {1, 2, 3};
        doReturn(new ByteArrayInputStream(audioBytes)).when(bot).downloadFileAsStream(tgFile);
        when(voiceMessageHandler.handle(audioBytes)).thenReturn(new BotReply.Text("привет агент"));

        bot.onUpdateReceived(voiceUpdate(123L, "file-id-abc"));

        verify(voiceMessageHandler).handle(audioBytes);
        verify(bot).execute(any(SendMessage.class));
    }

    @Test
    void voiceBlockedWhenChatNotAllowed() {
        when(filter.isAllowed(any())).thenReturn(false);

        bot.onUpdateReceived(voiceUpdate(999L, "file-id-abc"));

        verifyNoInteractions(voiceMessageHandler, commandHandler);
    }

    // --- Вспомогательные методы ---

    private Update textUpdate(long chatId, String text) {
        Message message = new Message();
        message.setChat(chatWith(chatId));
        message.setText(text);
        Update update = new Update();
        update.setMessage(message);
        return update;
    }

    private Update callbackUpdate(long chatId, int messageId, String data) {
        Message message = new Message();
        message.setChat(chatWith(chatId));
        message.setMessageId(messageId);
        CallbackQuery cq = new CallbackQuery();
        cq.setData(data);
        cq.setMessage(message);
        Update update = new Update();
        update.setCallbackQuery(cq);
        return update;
    }

    private Update voiceUpdate(long chatId, String fileId) {
        Voice voice = new Voice();
        voice.setFileId(fileId);
        Message message = new Message();
        message.setChat(chatWith(chatId));
        message.setVoice(voice);
        Update update = new Update();
        update.setMessage(message);
        return update;
    }

    private Chat chatWith(long chatId) {
        Chat chat = new Chat();
        chat.setId(chatId);
        return chat;
    }
}
