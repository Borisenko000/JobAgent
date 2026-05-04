package job.agent.handler;

import job.agent.service.ContextService;
import job.agent.service.TrashService;
import job.agent.service.ZipBuilder;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.time.LocalDate;

/**
 * Application layer: маршрутизация нажатий inline-кнопок.
 *
 * Возвращает BotReply — TelegramBot сам решает как отправить ответ.
 * chatId намеренно отсутствует в BotReply: TelegramBot всегда знает его из входящего Update.
 *
 * BotReply.Edit         — отредактировать сообщение (большинство кнопок)
 * BotReply.WithDocument — отправить ZIP + отредактировать меню (кнопка «Выгрузка»)
 */
@Component
public class CallbackHandler {

    private final ContextService contextService;
    private final TrashService trashService;
    private final ZipBuilder zipBuilder;
    private final MenuBuilder menuBuilder;

    public CallbackHandler(ContextService contextService, TrashService trashService,
                           ZipBuilder zipBuilder, MenuBuilder menuBuilder) {
        this.contextService = contextService;
        this.trashService = trashService;
        this.zipBuilder = zipBuilder;
        this.menuBuilder = menuBuilder;
    }

    public BotReply handle(CallbackQuery query) {
        Message message = query.getMessage();
        int messageId = message.getMessageId();
        String data = query.getData();

        return switch (data) {
            case CallbackData.TEMP ->
                    edit(messageId, contextService.readTemporary(), menuBuilder.backMenu());
            case CallbackData.PERM ->
                    edit(messageId, contextService.readPermanent(), menuBuilder.backMenu());
            case CallbackData.TRASH ->
                    edit(messageId, trashContent(), menuBuilder.trashMenu());
            case CallbackData.TRASH_CLEAR ->
                    edit(messageId, "Удалить всё из корзины?", menuBuilder.trashConfirmMenu());
            case CallbackData.TRASH_CONFIRM -> {
                trashService.clearTrash();
                yield edit(messageId, "✅ Корзина очищена.", menuBuilder.contextSubMenu());  // возврат в меню контекста
            }
            case CallbackData.EXPORT -> {
                byte[] zip = zipBuilder.createZip();
                String filename = "backup_" + LocalDate.now() + ".zip";
                yield new BotReply.WithDocument(
                        new DocumentAttachment(zip, filename),
                        messageId,
                        "📦 Резервная копия отправлена.",
                        menuBuilder.contextSubMenu());
            }
            case CallbackData.CONTEXT, CallbackData.TRASH_CANCEL ->
                    edit(messageId, MenuBuilder.CONTEXT_MENU_TEXT, menuBuilder.contextSubMenu());
            default ->
                    edit(messageId, "Неизвестная команда.", menuBuilder.contextSubMenu());
        };
    }

    private String trashContent() {
        String content = trashService.readTrash();
        return content.isBlank() ? "🗑 Корзина пуста." : content;
    }

    private BotReply.Edit edit(int messageId, String text, InlineKeyboardMarkup keyboard) {
        return new BotReply.Edit(messageId, text, keyboard);
    }
}
