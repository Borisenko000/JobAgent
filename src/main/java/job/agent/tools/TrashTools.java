package job.agent.tools;

import dev.langchain4j.agent.tool.Tool;
import job.agent.service.TrashService;
import org.springframework.stereotype.Component;

/**
 * AI-инструменты для работы с корзиной.
 * Тонкий слой между LangChain4j и TrashService — изолирует @Tool от бизнес-логики.
 */
@Component
public class TrashTools {

    private final TrashService trashService;

    public TrashTools(TrashService trashService) {
        this.trashService = trashService;
    }

    @Tool("Читает содержимое корзины (trash.md)")
    public String readTrash() {
        String content = trashService.readTrash();
        return content.isBlank() ? "Корзина пуста." : content;
    }

    @Tool("Очищает корзину (trash.md)")
    public String clearTrash() {
        trashService.clearTrash();
        return "Корзина очищена.";
    }
}
