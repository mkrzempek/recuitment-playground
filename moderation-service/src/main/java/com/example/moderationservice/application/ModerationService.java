package com.example.moderationservice.application;

import com.example.moderationservice.domain.ModerationResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
/**
 * Application/domain service scoring comment text against moderation policy.
 *
 * A separate service captures policy logic that is not naturally owned by a
 * persistent aggregate in this lightweight context.
 */
public class ModerationService {
    private final List<String> offendingWords;

    public ModerationService(@Value(
            "${moderation.offending-words:spam,offensive,abuse,scam,hate,violence}") String words) {
        this.offendingWords = Arrays.stream(words.split(","))
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .map(word -> word.toLowerCase(Locale.ROOT))
                .collect(Collectors.toList());
    }

    public ModerationResult validate(String content) {
        if (content == null || content.isBlank()) {
            return ModerationResult.blocked("Comment is empty");
        }
        String normalized = content.toLowerCase(Locale.ROOT);
        for (String word : offendingWords) {
            if (normalized.contains(word)) {
                return ModerationResult.blocked("Comment contains offending word: " + word);
            }
        }
        return ModerationResult.allowed();
    }
}
