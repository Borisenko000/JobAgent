package job.agent.service;

import job.agent.db.entity.Contact;
import job.agent.db.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Domain layer: управление контактами.
 * Не зависит от AI-фреймворка. @Tool-обёртки — в tools/ContactTools.
 */
@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public String listContacts() {
        List<Contact> contacts = contactRepository.findAll();
        if (contacts.isEmpty()) return "Контактов нет.";
        return contacts.stream()
                .map(c -> c.getName() + " (" + c.getRole() + ")")
                .collect(Collectors.joining("\n"));
    }

    public void addContact(String name, String role, String notes) {
        Contact contact = new Contact();
        contact.setName(name);
        contact.setRole(role);
        contact.setNotes(notes);
        contactRepository.save(contact);
    }

    public List<Contact> findContact(String name) {
        return contactRepository.findByNameContainingIgnoreCase(name);
    }
}
