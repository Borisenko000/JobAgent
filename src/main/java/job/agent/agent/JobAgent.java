package job.agent.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface JobAgent {

    @SystemMessage(fromResource = "prompts/system_prompt.txt")
    String chat(@UserMessage String userMessage);
}
