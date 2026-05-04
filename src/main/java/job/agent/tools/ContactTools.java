package job.agent.tools;

import dev.langchain4j.agent.tool.Tool;
import job.agent.db.entity.Contact;
import job.agent.service.ContactService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AI-инструменты для управления контактами.
 * Тонкий слой между LangChain4j и ContactService — изолирует @Tool от бизнес-логики.
 */
@Component
public class ContactTools {

    private final ContactService contactService;

    public ContactTools(ContactService contactService) {
        this.contactService = contactService;
    }

    @Tool("Возвращает список всех контактов")
    public String listContacts() {
        return contactService.listContacts();
    }

    @Tool("Добавляет новый контакт с именем, ролью и заметками")
    public String addContact(String name, String role, String notes) {
        contactService.addContact(name, role, notes);
        return "Контакт добавлен: " + name;
    }

    @Tool("Ищет контакт по имени (регистронезависимо, частичное совпадение)")
    public String findContact(String name) {
        List<Contact> found = contactService.findContact(name);
        if (found.isEmpty()) return "Контакт '" + name + "' не найден.";
        return found.stream()
                .map(c -> c.getName() + " — " + c.getRole() + "\n" + c.getNotes())
                .collect(Collectors.joining("\n\n"));
    }
}
