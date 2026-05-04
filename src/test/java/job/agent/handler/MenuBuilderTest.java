package job.agent.handler;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MenuBuilderTest {

    private final MenuBuilder builder = new MenuBuilder();

    @Test
    void contextSubMenuHasFourButtons() {
        InlineKeyboardMarkup markup = builder.contextSubMenu();
        long count = markup.getKeyboard().stream().flatMap(List::stream).count();
        assertThat(count).isEqualTo(4);
    }

    @Test
    void contextSubMenuUsesCorrectCallbackData() {
        InlineKeyboardMarkup markup = builder.contextSubMenu();
        List<String> data = callbackDataOf(markup);

        assertThat(data).containsExactlyInAnyOrder(
                CallbackData.TEMP, CallbackData.PERM,
                CallbackData.EXPORT, CallbackData.TRASH
        );
    }

    @Test
    void trashMenuHasTwoButtons() {
        InlineKeyboardMarkup markup = builder.trashMenu();
        long count = markup.getKeyboard().stream().flatMap(List::stream).count();
        assertThat(count).isEqualTo(2);
    }

    @Test
    void trashMenuUsesCorrectCallbackData() {
        List<String> data = callbackDataOf(builder.trashMenu());
        assertThat(data).containsExactlyInAnyOrder(CallbackData.TRASH_CLEAR, CallbackData.CONTEXT);
    }

    @Test
    void trashConfirmMenuHasTwoButtons() {
        InlineKeyboardMarkup markup = builder.trashConfirmMenu();
        long count = markup.getKeyboard().stream().flatMap(List::stream).count();
        assertThat(count).isEqualTo(2);
    }

    @Test
    void trashConfirmMenuUsesCorrectCallbackData() {
        List<String> data = callbackDataOf(builder.trashConfirmMenu());
        assertThat(data).containsExactlyInAnyOrder(CallbackData.TRASH_CONFIRM, CallbackData.TRASH_CANCEL);
    }

    @Test
    void backMenuHasSingleContextButton() {
        List<String> data = callbackDataOf(builder.backMenu());
        assertThat(data).containsExactly(CallbackData.CONTEXT);
    }

    @Test
    void persistentKeyboardHasFourButtons() {
        ReplyKeyboardMarkup markup = builder.persistentKeyboard();
        long count = markup.getKeyboard().stream().mapToLong(row -> row.size()).sum();
        assertThat(count).isEqualTo(4);
    }

    @Test
    void persistentKeyboardContainsExpectedTexts() {
        ReplyKeyboardMarkup markup = builder.persistentKeyboard();
        List<String> texts = markup.getKeyboard().stream()
                .flatMap(row -> row.stream().map(btn -> btn.getText()))
                .toList();

        assertThat(texts).containsExactlyInAnyOrder(
                "📅 Планёрка", "📁 Контекст", "👥 Контакты", "✅ Задачи"
        );
    }

    private List<String> callbackDataOf(InlineKeyboardMarkup markup) {
        return markup.getKeyboard().stream()
                .flatMap(List::stream)
                .map(InlineKeyboardButton::getCallbackData)
                .toList();
    }
}
