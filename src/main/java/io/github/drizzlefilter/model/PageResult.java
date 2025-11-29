package io.github.drizzlefilter.model;

import java.util.List;

/**
 * Paginated result wrapper.
 * 
 * @param <T> Entity type
 */
public record PageResult<T>(
    List<T> items,
    int page,
    int size,
    long total
) {
    public int getTotalPages() {
        return (int) Math.ceil((double) total / size);
    }
    
    public boolean hasNext() {
        return page < getTotalPages() - 1;
    }
    
    public boolean hasPrevious() {
        return page > 0;
    }
}
