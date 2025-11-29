package io.github.drizzlefilter.repository;

import io.github.drizzlefilter.builder.SpringDataJdbcQueryBuilder;
import io.github.drizzlefilter.model.FilterRequest;
import io.github.drizzlefilter.model.FilterSchema;
import io.github.drizzlefilter.model.PageResult;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Query;
import org.springframework.data.repository.support.PageableExecutionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest as SpringPageRequest;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Base implementation of DrizzleFilterRepository that translates
 * Drizzle filters to Spring Data JDBC queries.
 * 
 * <p>This is automatically detected and used by Spring Data JDBC's
 * repository infrastructure.</p>
 * 
 * @param <T> The Spring Data JDBC entity type
 */
public class DrizzleFilterRepositoryImpl<T> implements DrizzleFilterRepository<T> {
    
    private final JdbcAggregateTemplate jdbcTemplate;
    private final FilterSchema schema;
    private final Class<T> entityType;
    
    /**
     * Constructor injected by Spring Data JDBC repository factory.
     * 
     * @param jdbcTemplate Spring Data JDBC template
     * @param schema Filter schema (whitelist)
     * @param entityType Entity class
     */
    public DrizzleFilterRepositoryImpl(
        JdbcAggregateTemplate jdbcTemplate,
        FilterSchema schema,
        Class<T> entityType
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.schema = schema;
        this.entityType = entityType;
    }
    
    @Override
    public PageResult<T> findAllWithFilter(FilterRequest request) {
        // Validate filter against schema
        request.validate(schema);
        
        // Build Spring Data JDBC Query from Drizzle filter
        SpringDataJdbcQueryBuilder builder = new SpringDataJdbcQueryBuilder(schema);
        Query query = builder.buildQuery(request);
        
        // Execute query via Spring Data JDBC
        Iterable<T> iterable = jdbcTemplate.findAll(query, entityType);
        List<T> items = StreamSupport.stream(iterable.spliterator(), false)
            .toList();
        
        // Get total count
        long total = countWithFilter(request);
        
        return new PageResult<>(
            items,
            request.page().page(),
            request.page().size(),
            total
        );
    }
    
    @Override
    public long countWithFilter(FilterRequest request) {
        // Validate filter against schema
        if (request.where() != null) {
            request.where().validate(schema);
        }
        
        // Build count query
        SpringDataJdbcQueryBuilder builder = new SpringDataJdbcQueryBuilder(schema);
        Query query = builder.buildCountQuery(request.where());
        
        // Execute count via Spring Data JDBC
        return jdbcTemplate.count(query, entityType);
    }
    
    @Override
    public boolean existsWithFilter(FilterRequest request) {
        // Validate filter against schema
        if (request.where() != null) {
            request.where().validate(schema);
        }
        
        // Build exists query
        SpringDataJdbcQueryBuilder builder = new SpringDataJdbcQueryBuilder(schema);
        Query query = builder.buildCountQuery(request.where());
        
        // Check if at least one exists
        return jdbcTemplate.count(query, entityType) > 0;
    }
}
