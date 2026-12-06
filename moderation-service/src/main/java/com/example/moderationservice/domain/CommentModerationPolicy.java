package com.example.moderationservice.domain;

import org.jmolecules.ddd.annotation.Service;

import java.util.List;
import java.util.Locale;

@Service
public final class CommentModerationPolicy {
    private final List<String> offendingWords;

    public CommentModerationPolicy(List<String> offendingWords) {
        this.offendingWords = offendingWords.stream()
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .map(word -> word.toLowerCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    public ModerationResult evaluate(CommentText text) {
        if (text == null || text.isBlank()) {
            return ModerationResult.blocked("Comment is empty");
        }
        String normalized = text.normalized();
        for (String word : offendingWords) {
            if (normalized.contains(word)) {
                return ModerationResult.blocked(
                        "Comment contains offending word: " + word);
            }
        }
        return ModerationResult.allowed();
    }
}
