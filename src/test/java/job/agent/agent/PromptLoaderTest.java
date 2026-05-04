package job.agent.agent;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PromptLoaderTest {

    private final PromptLoader loader = new PromptLoader();

    @Test
    void loadsSystemPromptFromClasspath() {
        String prompt = loader.load("prompts/system_prompt.txt");
        assertThat(prompt).isNotBlank();
    }

    @Test
    void systemPromptContainsExpectedContent() {
        String prompt = loader.load("prompts/system_prompt.txt");
        assertThat(prompt).contains("JobAgent");
    }

    @Test
    void throwsWhenPromptFileIsMissing() {
        assertThatThrownBy(() -> loader.load("prompts/nonexistent.txt"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("prompts/nonexistent.txt");
    }
}
