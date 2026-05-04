package job.agent.handler;

/**
 * Ответ handler-слоя боту.
 * text            — текст для отправки пользователю
 * openContextMenu — если true, бот покажет inline-меню контекста вместо обычного ответа
 */
public record BotResponse(String text, boolean openContextMenu) {

    public static BotResponse of(String text) {
        return new BotResponse(text, false);
    }

    public static BotResponse contextMenu() {
        return new BotResponse("Управление контекстом:", true);
    }
}
