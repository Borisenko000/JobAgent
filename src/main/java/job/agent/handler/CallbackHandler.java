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
 * Для большинства кнопок: вызывает сервис → возвращает CallbackResult.edit().
 * Для кнопки «Выгрузка»: создаёт ZIP через ZipBuilder → возвращает CallbackResult.withDocument().
 * TelegramBot видит document и делегирует отправку файла в BackupSender.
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

    public CallbackResult handle(CallbackQuery query) {
        Message message = query.getMessage();
        long chatId = message.getChatId();
        int messageId = message.getMessageId();
        String data = query.getData();

        return switch (data) {
            case CallbackData.TEMP ->
                    edit(chatId, messageId, contextService.readTemporary(), menuBuilder.backMenu());
            case CallbackData.PERM ->
                    edit(chatId, messageId, contextService.readPermanent(), menuBuilder.backMenu());
            case CallbackData.TRASH ->
                    edit(chatId, messageId, trashContent(), menuBuilder.trashMenu());
            case CallbackData.TRASH_CLEAR ->
                    edit(chatId, messageId, "Удалить всё из корзины?", menuBuilder.trashConfirmMenu());
            case CallbackData.TRASH_CONFIRM -> {
                trashService.clearTrash();
                yield edit(chatId, messageId, "✅ Корзина очищена.", menuBuilder.contextSubMenu());
            }
            case CallbackData.EXPORT -> {
                byte[] zip = zipBuilder.createZip();
                String filename = "backup_" + LocalDate.now() + ".zip";
                yield CallbackResult.withDocument(chatId, messageId,
                        "📦 Резервная копия отправлена.", menuBuilder.contextSubMenu(),
                        new DocumentAttachment(zip, filename));
            }
            case CallbackData.CONTEXT, CallbackData.TRASH_CANCEL ->
                    edit(chatId, messageId, "Управление контекстом:", menuBuilder.contextSubMenu());
            default ->
                    edit(chatId, messageId, "Неизвестная команда.", menuBuilder.contextSubMenu());
        };
    }

    private String trashContent() {
        String content = trashService.readTrash();
        return content.isBlank() ? "🗑 Корзина пуста." : content;
    }

    private CallbackResult edit(long chatId, int messageId,
                                String text, InlineKeyboardMarkup keyboard) {
        return CallbackResult.edit(chatId, messageId, text, keyboard);
    }
}
