package job.agent.handler;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.Optional;

/**
 * Результат обработки нажатия inline-кнопки.
 *
 * document — Optional.empty() для обычного ответа (редактирование сообщения).
 *            Optional.of(doc) когда нужно отправить файл + отредактировать меню.
 *
 * TelegramBot читает document и сам решает что делать — Telegram API не просачивается в handler.
 */
public record CallbackResult(
        long chatId,
        int messageId,
        String text,
        InlineKeyboardMarkup keyboard,
        Optional<DocumentAttachment> document
) {
    /** Обычный ответ: отредактировать сообщение с новым текстом и клавиатурой */
    public static CallbackResult edit(long chatId, int messageId,
                                      String text, InlineKeyboardMarkup keyboard) {
        return new CallbackResult(chatId, messageId, text, keyboard, Optional.empty());
    }

    /** Ответ с файлом: отправить документ и отредактировать меню */
    public static CallbackResult withDocument(long chatId, int messageId,
                                              String text, InlineKeyboardMarkup keyboard,
                                              DocumentAttachment document) {
        return new CallbackResult(chatId, messageId, text, keyboard, Optional.of(document));
    }
}
