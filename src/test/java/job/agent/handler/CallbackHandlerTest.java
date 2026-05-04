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

        CallbackResult result = handler.handle(query(42L, 7, CallbackData.TEMP));

        assertThat(result.text()).isEqualTo("временный контекст");
    }

    @Test
    void permCallbackShowsPermanentContent() {
        when(contextService.readPermanent()).thenReturn("постоянный контекст");

        CallbackResult result = handler.handle(query(42L, 7, CallbackData.PERM));

        assertThat(result.text()).isEqualTo("постоянный контекст");
    }

    @Test
    void trashCallbackShowsTrashContent() {
        when(trashService.readTrash()).thenReturn("содержимое корзины");
        InlineKeyboardMarkup menu = mock(InlineKeyboardMarkup.class);
        when(menuBuilder.trashMenu()).thenReturn(menu);

        CallbackResult result = handler.handle(query(42L, 7, CallbackData.TRASH));

        assertThat(result.text()).isEqualTo("содержимое корзины");
        assertThat(result.keyboard()).isSameAs(menu);
    }

    @Test
    void trashCallbackShowsEmptyMessageWhenTrashIsBlank() {
        when(trashService.readTrash()).thenReturn("");

        CallbackResult result = handler.handle(query(42L, 7, CallbackData.TRASH));

        assertThat(result.text()).isEqualTo("🗑 Корзина пуста.");
    }

    @Test
    void trashClearCallbackShowsConfirmationMenu() {
        InlineKeyboardMarkup menu = mock(InlineKeyboardMarkup.class);
        when(menuBuilder.trashConfirmMenu()).thenReturn(menu);

        CallbackResult result = handler.handle(query(42L, 7, CallbackData.TRASH_CLEAR));

        assertThat(result.keyboard()).isSameAs(menu);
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

        CallbackResult result = handler.handle(query(42L, 7, CallbackData.EXPORT));

        assertThat(result.document()).isPresent();
        assertThat(result.document().get().bytes()).isEqualTo(zip);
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
    void resultTargetsCorrectChatAndMessage() {
        when(contextService.readTemporary()).thenReturn("x");

        CallbackResult result = handler.handle(query(99L, 13, CallbackData.TEMP));

        assertThat(result.chatId()).isEqualTo(99L);
        assertThat(result.messageId()).isEqualTo(13);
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
