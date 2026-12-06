package com.example.moderationservice.infrastructure;

import com.example.moderationservice.domain.CommentModerationPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class ModerationPolicyConfiguration {
    @Bean
    public CommentModerationPolicy commentModerationPolicy(
            @Value("${moderation.offending-words:spam,offensive,abuse,scam,hate,violence}")
            String offendingWords) {
        return new CommentModerationPolicy(Arrays.asList(offendingWords.split(",")));
    }
}
