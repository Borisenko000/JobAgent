package job.agent.config;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import job.agent.agent.JobAgent;
import job.agent.tools.ContactTools;
import job.agent.tools.ContextTools;
import job.agent.tools.TaskTools;
import job.agent.tools.TrashTools;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public JobAgent jobAgent(@Value("${OPENAI_API_KEY}") String apiKey,
                             ContextTools contextTools,
                             TaskTools taskTools,
                             ContactTools contactTools,
                             TrashTools trashTools) {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gpt-4o")
                .build();

        return AiServices.builder(JobAgent.class)
                .chatLanguageModel(model)
                .tools(contextTools, taskTools, contactTools, trashTools)
                .build();
    }
}
