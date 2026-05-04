package job.agent.handler;

import job.agent.service.ContextService;
import job.agent.service.TrashService;
import job.agent.service.ZipBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Chat;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CallbackHandlerTest {

    @Mock ContextService contextService;
    @Mock TrashService trashService;
    @Mock ZipBuilder zipBuilder;
    @Mock MenuBuilder menuBuilder;

    CallbackHandler handler;

    @BeforeEach
    void setUp() {
        handler = new CallbackHandler(contextService, trashService, zipBuilder, menuBuilder);
    }

    @Test
    void tempCallbackShowsTemporaryContent() {
        when(contextService.readTemporary()).thenReturn("временный контекст");

        BotReply reply = handler.handle(query(42L, 7, CallbackData.TEMP));

        assertThat(reply).isInstanceOf(BotReply.Edit.class);
        assertThat(((BotReply.Edit) reply).text()).isEqualTo("временный контекст");
    }

    @Test
    void permCallbackShowsPermanentContent() {
        when(contextService.readPermanent()).thenReturn("постоянный контекст");

        BotReply reply = handler.handle(query(42L, 7, CallbackData.PERM));

        assertThat(((BotReply.Edit) reply).text()).isEqualTo("постоянный контекст");
    }

    @Test
    void trashCallbackShowsTrashContent() {
        when(trashService.readTrash()).thenReturn("содержимое корзины");
        InlineKeyboardMarkup menu = mock(InlineKeyboardMarkup.class);
        when(menuBuilder.trashMenu()).thenReturn(menu);

        BotReply reply = handler.handle(query(42L, 7, CallbackData.TRASH));

        assertThat(((BotReply.Edit) reply).text()).isEqualTo("содержимое корзины");
        assertThat(((BotReply.Edit) reply).keyboard()).isSameAs(menu);
    }

    @Test
    void trashCallbackShowsEmptyMessageWhenTrashIsBlank() {
        when(trashService.readTrash()).thenReturn("");

        BotReply reply = handler.handle(query(42L, 7, CallbackData.TRASH));

        assertThat(((BotReply.Edit) reply).text()).isEqualTo("🗑 Корзина пуста.");
    }

    @Test
    void trashClearCallbackShowsConfirmationMenu() {
        InlineKeyboardMarkup menu = mock(InlineKeyboardMarkup.class);
        when(menuBuilder.trashConfirmMenu()).thenReturn(menu);

        BotReply reply = handler.handle(query(42L, 7, CallbackData.TRASH_CLEAR));

        assertThat(((BotReply.Edit) reply).keyboard()).isSameAs(menu);
    }

    @Test
    void trashConfirmCallbackClearsTrashAndReturnsContextMenu() {
        handler.handle(query(42L, 7, CallbackData.TRASH_CONFIRM));

        verify(trashService).clearTrash();
        verify(menuBuilder).contextSubMenu();
    }

    @Test
    void exportCallbackReturnsDocumentAttachment() {
        byte[] zip = {1, 2, 3};
        when(zipBuilder.createZip()).thenReturn(zip);

        BotReply reply = handler.handle(query(42L, 7, CallbackData.EXPORT));

        assertThat(reply).isInstanceOf(BotReply.WithDocument.class);
        assertThat(((BotReply.WithDocument) reply).document().bytes()).isEqualTo(zip);
        verify(menuBuilder).contextSubMenu();
    }

    @Test
    void trashCancelReturnsContextMenu() {
        handler.handle(query(42L, 7, CallbackData.TRASH_CANCEL));

        verify(menuBuilder).contextSubMenu();
        verifyNoInteractions(trashService);
    }

    @Test
    void contextCallbackReturnsContextMenu() {
        handler.handle(query(42L, 7, CallbackData.CONTEXT));

        verify(menuBuilder).contextSubMenu();
    }

    @Test
    void resultTargetsCorrectMessage() {
        when(contextService.readTemporary()).thenReturn("x");

        BotReply reply = handler.handle(query(99L, 13, CallbackData.TEMP));

        // chatId больше не в BotReply — TelegramBot берёт его из Update напрямую
        assertThat(((BotReply.Edit) reply).messageId()).isEqualTo(13);
    }

    private CallbackQuery query(long chatId, int messageId, String data) {
        Chat chat = new Chat();
        chat.setId(chatId);
        Message message = new Message();
        message.setMessageId(messageId);
        message.setChat(chat);
        CallbackQuery cq = new CallbackQuery();
        cq.setData(data);
        cq.setMessage(message);
        return cq;
    }
}
