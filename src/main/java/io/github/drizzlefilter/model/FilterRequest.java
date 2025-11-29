package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Main filter request containing all query parameters.
 * Immutable and validated.
 */
public record FilterRequest(
    FilterCondition where,
    List<SortOrder> orderBy,
    PageRequest page
) {
    
    @JsonCreator
    public FilterRequest(
        @JsonProperty("where") FilterCondition where,
        @JsonProperty("orderBy") List<SortOrder> orderBy,
        @JsonProperty("page") PageRequest page
    ) {
        this.where = where;
        this.orderBy = orderBy != null ? List.copyOf(orderBy) : List.of();
        this.page = page != null ? page : new PageRequest(0, 20);
        
        if (!this.orderBy.isEmpty() && this.orderBy.size() > 10) {
            throw new SecurityException("Too many sort fields: " + this.orderBy.size());
        }
    }
    
    public void validate(FilterSchema schema) {
        if (where != null) {
            where.validate(schema);
        }
        
        for (SortOrder sort : orderBy) {
            sort.validate(schema);
        }
    }
}
