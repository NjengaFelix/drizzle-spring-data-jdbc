package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Represents IS NULL / IS NOT NULL conditions.
 */
public record NullCondition(
    String field,
    boolean negated
) implements FilterCondition {
    
    @JsonCreator
    public NullCondition(
        @JsonProperty("field") String field,
        @JsonProperty("negated") boolean negated
    ) {
        this.field = Objects.requireNonNull(field, "Field cannot be null");
        this.negated = negated;
        
        if (field.isBlank()) {
            throw new IllegalArgumentException("Field cannot be blank");
        }
    }
    
    @Override
    public void validate(FilterSchema schema) {
        schema.validateField(field);
    }
}
