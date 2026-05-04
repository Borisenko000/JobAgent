package job.agent.config;

import job.agent.bot.ChatIdFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BotConfig {

    @Value("${bot.token}")
    private String token;

    @Value("${bot.username}")
    private String username;

    @Value("${bot.allowed-chat-id}")
    private long allowedChatId;

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    @Bean
    public ChatIdFilter chatIdFilter() {
        return new ChatIdFilter(allowedChatId);
    }
}
