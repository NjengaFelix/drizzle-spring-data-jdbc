package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Pagination parameters with security limits.
 */
public record PageRequest(
    int page,
    int size
) {
    private static final int MAX_PAGE_SIZE = 1000;
    private static final int DEFAULT_PAGE_SIZE = 20;
    
    @JsonCreator
    public PageRequest(
        @JsonProperty("page") Integer page,
        @JsonProperty("size") Integer size
    ) {
        this.page = page != null && page >= 0 ? page : 0;
        this.size = size != null && size > 0 ? size : DEFAULT_PAGE_SIZE;
        
        if (this.size > MAX_PAGE_SIZE) {
            throw new SecurityException(
                "Page size too large: " + this.size + " (max: " + MAX_PAGE_SIZE + ")"
            );
        }
    }
    
    public long getOffset() {
        return (long) page * size;
    }
    
    public int getLimit() {
        return size;
    }
}
