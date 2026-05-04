package job.agent.tools;

import dev.langchain4j.agent.tool.Tool;
import job.agent.service.ContextService;
import org.springframework.stereotype.Component;

/**
 * AI-инструменты для работы с контекстом.
 * Тонкий слой между LangChain4j и ContextService — изолирует @Tool от бизнес-логики.
 */
@Component
public class ContextTools {

    private final ContextService contextService;

    public ContextTools(ContextService contextService) {
        this.contextService = contextService;
    }

    @Tool("Читает постоянный контекст агента из permanent.md")
    public String readPermanent() {
        return contextService.readPermanent();
    }

    @Tool("Читает временный контекст агента из temporary.md")
    public String readTemporary() {
        return contextService.readTemporary();
    }

    @Tool("Добавляет запись во временный контекст (temporary.md) с указанным ключом")
    public String appendTemporary(String key, String content) {
        contextService.appendTemporary(key, content);
        return "Запись добавлена в temporary.md";
    }

    @Tool("Добавляет запись в постоянный контекст (permanent.md)")
    public String appendPermanent(String content) {
        contextService.appendPermanent(content);
        return "Запись добавлена в permanent.md";
    }
}
