package job.agent.handler;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

/**
 * Строит клавиатуры для Telegram.
 * Единственная ответственность: знать какие кнопки существуют и что они делают.
 * Все коды кнопок берёт из CallbackData — не содержит строковых литералов.
 *
 * CONTEXT_MENU_TEXT — единственный источник текста для заголовка меню контекста.
 * Используется и при открытии меню командой, и при возврате через inline-кнопку.
 */
@Component
public class MenuBuilder {

    public static final String CONTEXT_MENU_TEXT = "Управление контекстом:";

    // --- Постоянная клавиатура (всегда видна под полем ввода) ---

    public ReplyKeyboardMarkup persistentKeyboard() {
        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton("📅 Планёрка"));
        row1.add(new KeyboardButton("📁 Контекст"));
        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("👥 Контакты"));
        row2.add(new KeyboardButton("✅ Задачи"));
        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(row1, row2))
                .resizeKeyboard(true)
                .build();
    }

    // --- Inline-меню (появляются внутри сообщения) ---

    /** Главное подменю контекста */
    public InlineKeyboardMarkup contextSubMenu() {
        return markup(
                row(btn("📝 Временный", CallbackData.TEMP), btn("📌 Бессрочный", CallbackData.PERM)),
                row(btn("📦 Выгрузка",  CallbackData.EXPORT), btn("🗑 Корзина",   CallbackData.TRASH))
        );
    }

    /** Подменю корзины: просмотр содержимого + очистить + назад */
    public InlineKeyboardMarkup trashMenu() {
        return markup(
                row(btn("🧹 Очистить корзину", CallbackData.TRASH_CLEAR),
                    btn("← Назад",             CallbackData.CONTEXT))
        );
    }

    /** Подтверждение удаления корзины */
    public InlineKeyboardMarkup trashConfirmMenu() {
        return markup(
                row(btn("✅ Да, удалить", CallbackData.TRASH_CONFIRM),
                    btn("❌ Отмена",      CallbackData.TRASH_CANCEL))
        );
    }

    /** Кнопка возврата к подменю контекста */
    public InlineKeyboardMarkup backMenu() {
        return markup(
                row(btn("← Назад", CallbackData.CONTEXT))
        );
    }

    // --- Вспомогательные методы ---

    @SafeVarargs
    private InlineKeyboardMarkup markup(List<InlineKeyboardButton>... rows) {
        return InlineKeyboardMarkup.builder().keyboard(List.of(rows)).build();
    }

    private List<InlineKeyboardButton> row(InlineKeyboardButton... buttons) {
        return List.of(buttons);
    }

    private InlineKeyboardButton btn(String text, String callbackData) {
        return InlineKeyboardButton.builder().text(text).callbackData(callbackData).build();
    }
}
