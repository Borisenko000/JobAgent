package job.agent.handler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class TriggerMatcherTest {

    private final TriggerMatcher matcher = new TriggerMatcher();

    @ParameterizedTest
    @ValueSource(strings = {"📁 контекст", "/context"})
    void detectsContextTrigger(String text) {
        assertThat(matcher.isContext(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"планёрка", "сделай планёрку", "планерка", "/standup"})
    void detectsStandupTrigger(String text) {
        assertThat(matcher.isStandup(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"контакты", "покажи контакты", "найди контакт", "/contacts"})
    void detectsContactsTrigger(String text) {
        assertThat(matcher.isContacts(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"задачи", "мои задачи", "список задач", "/tasks"})
    void detectsTasksTrigger(String text) {
        assertThat(matcher.isTasks(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"временный контекст", "временный", "временной", "/temp"})
    void detectsTemporaryTrigger(String text) {
        assertThat(matcher.isTemporary(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"бессрочный контекст", "постоянный", "бессрочной", "/perm"})
    void detectsPermanentTrigger(String text) {
        assertThat(matcher.isPermanent(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"корзина", "что в корзине", "корзину", "/trash"})
    void detectsTrashTrigger(String text) {
        assertThat(matcher.isTrash(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"привет", "как дела", "запланируй встречу"})
    void noTriggersForRegularText(String text) {
        assertThat(matcher.isContext(text)).isFalse();
        assertThat(matcher.isStandup(text)).isFalse();
        assertThat(matcher.isContacts(text)).isFalse();
        assertThat(matcher.isTasks(text)).isFalse();
        assertThat(matcher.isTemporary(text)).isFalse();
        assertThat(matcher.isPermanent(text)).isFalse();
        assertThat(matcher.isTrash(text)).isFalse();
    }

    @Test
    void tasksTriggerIgnoresAccusativeSingular() {
        // «задачу» (винительный падеж) — разговорная речь, не команда просмотра задач
        assertThat(matcher.isTasks("переформулируй задачу для алексея")).isFalse();
        assertThat(matcher.isTasks("помни про задачу")).isFalse();
    }

    @Test
    void contactsTriggerIgnoresPrepositionalCase() {
        // «контакте» (предложный падеж) — «в контакте с кем-то», не команда просмотра контактов
        assertThat(matcher.isContacts("в контакте с заказчиком")).isFalse();
        assertThat(matcher.isContacts("поддерживаю контакте")).isFalse();
    }
}
