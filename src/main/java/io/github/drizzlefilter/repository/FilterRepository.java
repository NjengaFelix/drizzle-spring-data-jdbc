package io.github.drizzlefilter.repository;

import io.github.drizzlefilter.builder.SqlQueryBuilder;
import io.github.drizzlefilter.builder.SqlQueryBuilder.QueryResult;
import io.github.drizzlefilter.model.FilterCondition;
import io.github.drizzlefilter.model.FilterRequest;
import io.github.drizzlefilter.model.FilterSchema;
import io.github.drizzlefilter.model.PageResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

/**
 * Generic repository that executes parameterized queries.
 * Thread-safe and injection-proof.
 */
public class FilterRepository<T> {
    
    private final JdbcTemplate jdbcTemplate;
    private final FilterSchema schema;
    private final RowMapper<T> rowMapper;
    
    public FilterRepository(
        JdbcTemplate jdbcTemplate,
        FilterSchema schema,
        RowMapper<T> rowMapper
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.schema = schema;
        this.rowMapper = rowMapper;
    }
    
    /**
     * Execute filter query with pagination.
     */
    public PageResult<T> findAll(FilterRequest request) {
        // Validate before building query
        request.validate(schema);
        
        // Build and execute count query
        long total = count(request.where());
        
        // Build and execute data query
        SqlQueryBuilder builder = new SqlQueryBuilder(schema);
        QueryResult query = builder.buildQuery(request);
        
        List<T> items = jdbcTemplate.query(
            query.sql(),
            rowMapper,
            query.parameters().toArray()
        );
        
        return new PageResult<>(
            items,
            request.page().page(),
            request.page().size(),
            total
        );
    }
    
    /**
     * Execute count query.
     */
    public long count(FilterCondition where) {
        SqlQueryBuilder builder = new SqlQueryBuilder(schema);
        QueryResult query = builder.buildCountQuery(where);
        
        Long count = jdbcTemplate.queryForObject(
            query.sql(),
            Long.class,
            query.parameters().toArray()
        );
        
        return count != null ? count : 0L;
    }
    
    /**
     * Execute query without pagination.
     */
    public List<T> findAll(FilterCondition where) {
        if (where != null) {
            where.validate(schema);
        }
        
        SqlQueryBuilder builder = new SqlQueryBuilder(schema);
        StringBuilder sql = new StringBuilder("SELECT * FROM ")
            .append(schema.getTableName());
        
        if (where != null) {
            sql.append(" WHERE ");
            SqlQueryBuilder whereBuilder = new SqlQueryBuilder(schema);
            QueryResult whereQuery = whereBuilder.buildCountQuery(where);
            
            // Extract WHERE clause (remove SELECT COUNT(*) FROM table_name)
            String fullSql = whereQuery.sql();
            String whereClause = fullSql.substring(fullSql.indexOf("WHERE") + 6);
            sql.append(whereClause);
            
            return jdbcTemplate.query(
                sql.toString(),
                rowMapper,
                whereQuery.parameters().toArray()
            );
        }
        
        return jdbcTemplate.query(sql.toString(), rowMapper);
    }
}
