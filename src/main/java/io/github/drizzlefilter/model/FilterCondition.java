package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Sealed interface representing all possible filter conditions.
 * Type-safe hierarchy prevents injection of arbitrary filter types.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = ComparisonCondition.class, name = "comparison"),
    @JsonSubTypes.Type(value = LogicalCondition.class, name = "logical"),
    @JsonSubTypes.Type(value = InCondition.class, name = "in"),
    @JsonSubTypes.Type(value = LikeCondition.class, name = "like"),
    @JsonSubTypes.Type(value = NullCondition.class, name = "null"),
    @JsonSubTypes.Type(value = JsonCondition.class, name = "json"),
    @JsonSubTypes.Type(value = FullTextCondition.class, name = "fulltext")
})
public sealed interface FilterCondition 
    permits ComparisonCondition, LogicalCondition, InCondition, 
            LikeCondition, NullCondition, JsonCondition, FullTextCondition {
    
    /**
     * Validates this condition against the schema.
     * @param schema The allowed schema
     * @throws SecurityException if validation fails
     */
    void validate(FilterSchema schema);
}
