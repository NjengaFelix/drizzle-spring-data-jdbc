package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Represents IN/NOT IN conditions.
 * Limits array size to prevent memory exhaustion.
 */
public record InCondition(
    String field,
    List<Object> values,
    boolean negated
) implements FilterCondition {
    
    private static final int MAX_IN_VALUES = 1000;
    
    @JsonCreator
    public InCondition(
        @JsonProperty("field") String field,
        @JsonProperty("values") List<Object> values,
        @JsonProperty("negated") boolean negated
    ) {
        this.field = Objects.requireNonNull(field, "Field cannot be null");
        this.values = List.copyOf(Objects.requireNonNull(values, "Values cannot be null"));
        this.negated = negated;
        
        if (field.isBlank()) {
            throw new IllegalArgumentException("Field cannot be blank");
        }
        
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Values list cannot be empty");
        }
        
        if (values.size() > MAX_IN_VALUES) {
            throw new SecurityException(
                "Too many IN values: " + values.size() + " (max: " + MAX_IN_VALUES + ")"
            );
        }
    }
    
    @Override
    public void validate(FilterSchema schema) {
        schema.validateField(field);
        // Validate each value matches the field type
        for (Object value : values) {
            schema.validateFieldType(field, value);
        }
    }
}
