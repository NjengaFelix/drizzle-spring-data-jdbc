package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Represents LIKE/ILIKE conditions with pattern validation.
 * Prevents ReDoS attacks by validating pattern complexity.
 */
public record LikeCondition(
    String field,
    String pattern,
    boolean caseInsensitive,
    boolean negated
) implements FilterCondition {
    
    private static final int MAX_PATTERN_LENGTH = 200;
    
    @JsonCreator
    public LikeCondition(
        @JsonProperty("field") String field,
        @JsonProperty("pattern") String pattern,
        @JsonProperty("caseInsensitive") boolean caseInsensitive,
        @JsonProperty("negated") boolean negated
    ) {
        this.field = Objects.requireNonNull(field, "Field cannot be null");
        this.pattern = Objects.requireNonNull(pattern, "Pattern cannot be null");
        this.caseInsensitive = caseInsensitive;
        this.negated = negated;
        
        if (field.isBlank()) {
            throw new IllegalArgumentException("Field cannot be blank");
        }
        
        if (pattern.length() > MAX_PATTERN_LENGTH) {
            throw new SecurityException(
                "Pattern too long: " + pattern.length() + " (max: " + MAX_PATTERN_LENGTH + ")"
            );
        }
        
        validatePattern(pattern);
    }
    
    private static void validatePattern(String pattern) {
        // Count consecutive wildcards to prevent ReDoS
        int consecutiveWildcards = 0;
        for (char c : pattern.toCharArray()) {
            if (c == '%' || c == '_') {
                consecutiveWildcards++;
                if (consecutiveWildcards > 5) {
                    throw new SecurityException("Too many consecutive wildcards in pattern");
                }
            } else {
                consecutiveWildcards = 0;
            }
        }
    }
    
    @Override
    public void validate(FilterSchema schema) {
        schema.validateField(field);
        schema.validateFieldType(field, pattern); // Should be string
    }
}
