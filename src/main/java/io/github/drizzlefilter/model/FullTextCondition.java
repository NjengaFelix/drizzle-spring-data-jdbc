package io.github.drizzlefilter.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Represents PostgreSQL full-text search (tsvector).
 * Prevents injection by using parameterized to_tsquery.
 */
public record FullTextCondition(
    List<String> fields,
    String query,
    String language
) implements FilterCondition {
    
    private static final int MAX_QUERY_LENGTH = 500;
    private static final List<String> ALLOWED_LANGUAGES = List.of(
        "english", "simple", "spanish", "french", "german", "italian"
    );
    
    @JsonCreator
    public FullTextCondition(
        @JsonProperty("fields") List<String> fields,
        @JsonProperty("query") String query,
        @JsonProperty("language") String language
    ) {
        this.fields = List.copyOf(Objects.requireNonNull(fields, "Fields cannot be null"));
        this.query = Objects.requireNonNull(query, "Query cannot be null");
        this.language = language != null ? language : "english";
        
        if (fields.isEmpty()) {
            throw new IllegalArgumentException("Fields list cannot be empty");
        }
        
        if (query.isBlank()) {
            throw new IllegalArgumentException("Query cannot be blank");
        }
        
        if (query.length() > MAX_QUERY_LENGTH) {
            throw new SecurityException(
                "Query too long: " + query.length() + " (max: " + MAX_QUERY_LENGTH + ")"
            );
        }
        
        if (!ALLOWED_LANGUAGES.contains(this.language.toLowerCase())) {
            throw new IllegalArgumentException("Unsupported language: " + this.language);
        }
    }
    
    @Override
    public void validate(FilterSchema schema) {
        for (String field : fields) {
            schema.validateField(field);
        }
    }
}
