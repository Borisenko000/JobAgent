package job.agent.bot;

import org.telegram.telegrambots.meta.api.objects.Update;

public class ChatIdFilter {

    private final long allowedChatId;

    public ChatIdFilter(long allowedChatId) {
        this.allowedChatId = allowedChatId;
    }

    public boolean isAllowed(Update update) {
        if (update.hasCallbackQuery()) {
            return allowedChatId == update.getCallbackQuery().getFrom().getId();
        }
        if (update.getMessage() == null) {
            return false;
        }
        return allowedChatId == update.getMessage().getChatId();
    }
}
