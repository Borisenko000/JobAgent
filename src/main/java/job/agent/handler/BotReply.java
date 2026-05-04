package job.agent.handler;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

/**
 * Единый формат ответа handler-слоя.
 *
 * Все хэндлеры возвращают BotReply — TelegramBot получает его и сам решает как отправить.
 * Хэндлеры не знают про execute(), SendMessage и прочий Telegram API.
 *
 * Варианты:
 *   Text         — новое сообщение с постоянной клавиатурой (обычный ответ агента)
 *   ContextMenu  — новое сообщение с inline-меню контекста
 *   Edit         — редактировать существующее сообщение (ответ на нажатие inline-кнопки)
 *   WithDocument — отправить ZIP-архив и отредактировать меню (ответ на «Выгрузка»)
 */
public sealed interface BotReply
        permits BotReply.Text, BotReply.ContextMenu, BotReply.Edit, BotReply.WithDocument {

    /** Обычный ответ агента: новое сообщение, снизу постоянная клавиатура */
    record Text(String text) implements BotReply {}

    /** Триггер контекстного меню: новое сообщение с inline-меню контекста */
    record ContextMenu() implements BotReply {}

    /** Ответ на inline-кнопку: отредактировать то же сообщение с новым текстом и клавиатурой */
    record Edit(int messageId, String text, InlineKeyboardMarkup keyboard) implements BotReply {}

    /** Ответ на «Выгрузка»: отправить документ и отредактировать меню */
    record WithDocument(DocumentAttachment document, int messageId,
                        String text, InlineKeyboardMarkup keyboard) implements BotReply {}
}
