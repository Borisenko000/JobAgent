package job.agent.bot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Chat;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;

import static org.assertj.core.api.Assertions.assertThat;

class ChatIdFilterTest {

    private static final long ALLOWED_ID = 123456789L;

    private final ChatIdFilter filter = new ChatIdFilter(ALLOWED_ID);

    @Test
    void allowsMessageFromCorrectChatId() {
        Update update = updateWithChatId(ALLOWED_ID);
        assertThat(filter.isAllowed(update)).isTrue();
    }

    @Test
    void blocksMessageFromWrongChatId() {
        Update update = updateWithChatId(999999999L);
        assertThat(filter.isAllowed(update)).isFalse();
    }

    @Test
    void blocksUpdateWithNoMessage() {
        Update update = new Update();
        assertThat(filter.isAllowed(update)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, Long.MIN_VALUE})
    void blocksEdgeCaseChatIds(long chatId) {
        Update update = updateWithChatId(chatId);
        assertThat(filter.isAllowed(update)).isFalse();
    }

    @Test
    void allowsCallbackFromCorrectUserId() {
        Update update = callbackUpdateWithUserId(ALLOWED_ID);
        assertThat(filter.isAllowed(update)).isTrue();
    }

    @Test
    void blocksCallbackFromWrongUserId() {
        Update update = callbackUpdateWithUserId(999999999L);
        assertThat(filter.isAllowed(update)).isFalse();
    }

    private Update updateWithChatId(long chatId) {
        Chat chat = new Chat();
        chat.setId(chatId);

        Message message = new Message();
        message.setChat(chat);

        Update update = new Update();
        update.setMessage(message);
        return update;
    }

    private Update callbackUpdateWithUserId(long userId) {
        User user = new User();
        user.setId(userId);

        CallbackQuery callbackQuery = new CallbackQuery();
        callbackQuery.setFrom(user);
        callbackQuery.setData("ctx:temp");

        Update update = new Update();
        update.setCallbackQuery(callbackQuery);
        return update;
    }
}
