package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Sort direction enum.
 */
public enum SortDirection {
    ASC,
    DESC;
    
    public String toSql() {
        return this.name();
    }
}
