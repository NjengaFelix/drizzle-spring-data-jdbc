package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Represents JSON path queries for JSONB columns.
 * Uses parameterized queries to prevent JSON injection.
 */
public record JsonCondition(
    String field,
    String jsonPath,
    ComparisonOperator operator,
    Object value
) implements FilterCondition {
    
    private static final int MAX_PATH_LENGTH = 100;
    
    @JsonCreator
    public JsonCondition(
        @JsonProperty("field") String field,
        @JsonProperty("jsonPath") String jsonPath,
        @JsonProperty("operator") ComparisonOperator operator,
        @JsonProperty("value") Object value
    ) {
        this.field = Objects.requireNonNull(field, "Field cannot be null");
        this.jsonPath = Objects.requireNonNull(jsonPath, "JSON path cannot be null");
        this.operator = Objects.requireNonNull(operator, "Operator cannot be null");
        this.value = value;
        
        if (field.isBlank()) {
            throw new IllegalArgumentException("Field cannot be blank");
        }
        
        if (jsonPath.isBlank()) {
            throw new IllegalArgumentException("JSON path cannot be blank");
        }
        
        if (jsonPath.length() > MAX_PATH_LENGTH) {
            throw new SecurityException(
                "JSON path too long: " + jsonPath.length() + " (max: " + MAX_PATH_LENGTH + ")"
            );
        }
        
        validateJsonPath(jsonPath);
    }
    
    private static void validateJsonPath(String path) {
        // Validate JSONPath format (simple validation)
        if (!path.matches("^\\$[.\\[\\]a-zA-Z0-9_]*$")) {
            throw new IllegalArgumentException("Invalid JSON path format: " + path);
        }
    }
    
    @Override
    public void validate(FilterSchema schema) {
        schema.validateField(field);
        schema.validateJsonField(field);
    }
}
