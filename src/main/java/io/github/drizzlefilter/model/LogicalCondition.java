package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Represents logical operations (AND, OR, NOT).
 * Prevents deeply nested conditions to avoid DoS attacks.
 */
public record LogicalCondition(
    LogicalOperator operator,
    List<FilterCondition> conditions
) implements FilterCondition {
    
    private static final int MAX_DEPTH = 10;
    private static final int MAX_CONDITIONS = 50;
    
    @JsonCreator
    public LogicalCondition(
        @JsonProperty("operator") LogicalOperator operator,
        @JsonProperty("conditions") List<FilterCondition> conditions
    ) {
        this.operator = Objects.requireNonNull(operator, "Operator cannot be null");
        this.conditions = List.copyOf(Objects.requireNonNull(conditions, "Conditions cannot be null"));
        
        if (conditions.isEmpty()) {
            throw new IllegalArgumentException("Conditions list cannot be empty");
        }
        
        if (operator == LogicalOperator.NOT && conditions.size() != 1) {
            throw new IllegalArgumentException("NOT operator requires exactly one condition");
        }
        
        if (conditions.size() > MAX_CONDITIONS) {
            throw new SecurityException(
                "Too many conditions: " + conditions.size() + " (max: " + MAX_CONDITIONS + ")"
            );
        }
        
        validateDepth(this, 0);
    }
    
    private static void validateDepth(FilterCondition condition, int currentDepth) {
        if (currentDepth > MAX_DEPTH) {
            throw new SecurityException(
                "Filter nesting too deep: " + currentDepth + " (max: " + MAX_DEPTH + ")"
            );
        }
        
        if (condition instanceof LogicalCondition logical) {
            for (FilterCondition child : logical.conditions) {
                validateDepth(child, currentDepth + 1);
            }
        }
    }
    
    @Override
    public void validate(FilterSchema schema) {
        for (FilterCondition condition : conditions) {
            condition.validate(schema);
        }
    }
}
