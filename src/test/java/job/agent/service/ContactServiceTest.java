package job.agent.service;

import job.agent.ai.VoiceTranscriber;
import job.agent.bot.TelegramBot;
import job.agent.db.entity.Contact;
import job.agent.db.repository.ContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class ContactServiceTest {

    @MockBean TelegramBot telegramBot;
    @MockBean VoiceTranscriber voiceTranscriber;

    @Autowired ContactService contactService;
    @Autowired ContactRepository contactRepository;

    @BeforeEach
    void cleanUp() {
        contactRepository.deleteAll();
    }

    @Test
    void addContactSavesContact() {
        contactService.addContact("Иван Иванов", "Менеджер", "Отдел продаж");

        assertThat(contactRepository.findAll())
                .anyMatch(c -> c.getName().equals("Иван Иванов"));
    }

    @Test
    void listContactsReturnsAllContacts() {
        contactService.addContact("Анна", "Дизайнер", "UI/UX");
        contactService.addContact("Борис", "Разработчик", "Backend");

        String result = contactService.listContacts();

        assertThat(result).contains("Анна");
        assertThat(result).contains("Борис");
    }

    @Test
    void findContactByNameReturnsMatchingContact() {
        contactService.addContact("Сергей Петров", "Директор", "CEO компании");

        List<Contact> result = contactService.findContact("Сергей");

        assertThat(result).anyMatch(c -> c.getName().equals("Сергей Петров"));
        assertThat(result).anyMatch(c -> c.getRole().equals("Директор"));
    }

    @Test
    void findContactReturnsEmptyListWhenMissing() {
        assertThat(contactService.findContact("Несуществующий")).isEmpty();
    }

    @Test
    void listContactsReturnsMessageWhenEmpty() {
        assertThat(contactService.listContacts()).contains("нет");
    }
}
