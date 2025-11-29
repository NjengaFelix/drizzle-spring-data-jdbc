package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Represents a comparison condition (e.g., age > 18).
 * Immutable record with validation.
 */
public record ComparisonCondition(
    String field,
    ComparisonOperator operator,
    Object value
) implements FilterCondition {
    
    @JsonCreator
    public ComparisonCondition(
        @JsonProperty("field") String field,
        @JsonProperty("operator") ComparisonOperator operator,
        @JsonProperty("value") Object value
    ) {
        this.field = Objects.requireNonNull(field, "Field cannot be null");
        this.operator = Objects.requireNonNull(operator, "Operator cannot be null");
        this.value = value; // Can be null for certain comparisons
        
        if (field.isBlank()) {
            throw new IllegalArgumentException("Field cannot be blank");
        }
    }
    
    @Override
    public void validate(FilterSchema schema) {
        schema.validateField(field);
        schema.validateFieldType(field, value);
    }
}
