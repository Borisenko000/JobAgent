package job.agent.agent;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Загружает текстовые файлы промптов из classpath.
 * Единственная ответственность: читать файл → вернуть строку.
 */
@Component
public class PromptLoader {

    public String load(String path) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load prompt file: " + path, e);
        }
    }
}
