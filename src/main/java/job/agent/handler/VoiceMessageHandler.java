package job.agent.handler;

import job.agent.ai.VoiceTranscriber;
import org.springframework.stereotype.Component;

/**
 * Application layer: обработка голосового сообщения.
 *
 * TelegramBot скачивает байты голосового файла (это Telegram API, живёт в bot/).
 * VoiceMessageHandler транскрибирует байты и маршрутизирует текст в CommandHandler.
 *
 * Разделение ответственности:
 *   bot/   — получить данные из Telegram
 *   handler/ — обработать данные, вернуть BotReply
 */
@Component
public class VoiceMessageHandler {

    private final VoiceTranscriber transcriber;
    private final CommandHandler commandHandler;

    public VoiceMessageHandler(VoiceTranscriber transcriber, CommandHandler commandHandler) {
        this.transcriber = transcriber;
        this.commandHandler = commandHandler;
    }

    public BotReply handle(byte[] audioBytes) {
        String text = transcriber.transcribe(audioBytes);
        return commandHandler.handle(text);
    }
}
