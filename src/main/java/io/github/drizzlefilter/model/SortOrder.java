package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Represents a single sort criterion.
 */
public record SortOrder(
    String field,
    SortDirection direction
) {
    @JsonCreator
    public SortOrder(
        @JsonProperty("field") String field,
        @JsonProperty("direction") SortDirection direction
    ) {
        this.field = Objects.requireNonNull(field, "Field cannot be null");
        this.direction = direction != null ? direction : SortDirection.ASC;
        
        if (field.isBlank()) {
            throw new IllegalArgumentException("Field cannot be blank");
        }
    }
    
    public void validate(FilterSchema schema) {
        schema.validateField(field);
    }
}
