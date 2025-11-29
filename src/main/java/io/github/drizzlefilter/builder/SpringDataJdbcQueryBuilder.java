package io.github.drizzlefilter.builder;

import io.github.drizzlefilter.model.*;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest as SpringPageRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds Spring Data JDBC Query objects from Drizzle filters.
 * 
 * <p>Translates Drizzle ORM filter syntax to Spring Data JDBC's Criteria API.</p>
 * 
 * <p>Example:</p>
 * <pre>
 * FilterCondition filter = new ComparisonCondition("email", ComparisonOperator.EQ, "user@example.com");
 * Query query = builder.buildQuery(new FilterRequest(filter, List.of(), new PageRequest(0, 20)));
 * 
 * // Produces: Query with Criteria.where("email").is("user@example.com")
 * </pre>
 * 
 * <p>This is the bridge between Drizzle filters and Spring Data JDBC.</p>
 * 
 * @since 1.0.0
 */
public final class SpringDataJdbcQueryBuilder {
    
    private final FilterSchema schema;
    
    public SpringDataJdbcQueryBuilder(FilterSchema schema) {
        this.schema = schema;
    }
    
    /**
     * Build complete Spring Data JDBC Query with WHERE, ORDER BY, and pagination.
     * 
     * @param request Complete filter request
     * @return Spring Data JDBC Query object
     */
    public Query buildQuery(FilterRequest request) {
        request.validate(schema);
        
        Query query = Query.empty();
        
        // Add WHERE clause
        if (request.where() != null) {
            Criteria criteria = buildCriteria(request.where());
            query = Query.query(criteria);
        }
        
        // Add ORDER BY
        if (!request.orderBy().isEmpty()) {
            Sort sort = buildSort(request.orderBy());
            query = query.sort(sort);
        }
        
        // Add pagination
        query = query.limit(request.page().size())
                     .offset(request.page().getOffset());
        
        return query;
    }
    
    /**
     * Build count query (WHERE only, no ORDER BY or LIMIT).
     * 
     * @param where Filter condition (can be null)
     * @return Spring Data JDBC Query for counting
     */
    public Query buildCountQuery(FilterCondition where) {
        if (where != null) {
            where.validate(schema);
            Criteria criteria = buildCriteria(where);
            return Query.query(criteria);
        }
        return Query.empty();
    }
    
    /**
     * Recursively build Spring Data JDBC Criteria from filter condition.
     * 
     * <p>Uses pattern matching to handle all filter types type-safely.</p>
     * 
     * @param condition The filter condition
     * @return Spring Data JDBC Criteria
     */
    private Criteria buildCriteria(FilterCondition condition) {
        return switch (condition) {
            case ComparisonCondition c -> buildComparison(c);
            case LogicalCondition l -> buildLogical(l);
            case InCondition i -> buildIn(i);
            case LikeCondition like -> buildLike(like);
            case NullCondition n -> buildNull(n);
            case JsonCondition j -> buildJson(j);
            case FullTextCondition ft -> buildFullText(ft);
        };
    }
    
    /**
     * Build Criteria for simple comparison (EQ, GT, etc.).
     */
    private Criteria buildComparison(ComparisonCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        
        // Convert value to correct Java type for PostgreSQL
        Object convertedValue = schema.convertValue(condition.field(), condition.value());
        
        return switch (condition.operator()) {
            case EQ -> Criteria.where(columnName).is(convertedValue);
            case NE -> Criteria.where(columnName).not(convertedValue);
            case GT -> Criteria.where(columnName).greaterThan(convertedValue);
            case GTE -> Criteria.where(columnName).greaterThanOrEquals(convertedValue);
            case LT -> Criteria.where(columnName).lessThan(convertedValue);
            case LTE -> Criteria.where(columnName).lessThanOrEquals(convertedValue);
        };
    }
    
    /**
     * Build Criteria for logical operations (AND/OR/NOT).
     */
    private Criteria buildLogical(LogicalCondition condition) {
        return switch (condition.operator()) {
            case AND -> buildAnd(condition.conditions());
            case OR -> buildOr(condition.conditions());
            case NOT -> buildCriteria(condition.conditions().get(0)).not();
        };
    }
    
    /**
     * Build AND criteria.
     */
    private Criteria buildAnd(List<FilterCondition> conditions) {
        if (conditions.isEmpty()) {
            throw new IllegalArgumentException("AND requires at least one condition");
        }
        
        Criteria result = buildCriteria(conditions.get(0));
        for (int i = 1; i < conditions.size(); i++) {
            result = result.and(buildCriteria(conditions.get(i)));
        }
        return result;
    }
    
    /**
     * Build OR criteria.
     */
    private Criteria buildOr(List<FilterCondition> conditions) {
        if (conditions.isEmpty()) {
            throw new IllegalArgumentException("OR requires at least one condition");
        }
        
        Criteria result = buildCriteria(conditions.get(0));
        for (int i = 1; i < conditions.size(); i++) {
            result = result.or(buildCriteria(conditions.get(i)));
        }
        return result;
    }
    
    /**
     * Build Criteria for IN clause.
     */
    private Criteria buildIn(InCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        
        // Convert all values to correct Java type
        List<Object> convertedValues = condition.values().stream()
            .map(value -> schema.convertValue(condition.field(), value))
            .toList();
        
        if (condition.negated()) {
            return Criteria.where(columnName).notIn(convertedValues);
        } else {
            return Criteria.where(columnName).in(convertedValues);
        }
    }
    
    /**
     * Build Criteria for LIKE pattern matching.
     */
    private Criteria buildLike(LikeCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        
        // Spring Data JDBC uses like() for both LIKE and ILIKE
        // Case sensitivity is determined by database collation
        Criteria criteria = Criteria.where(columnName).like(condition.pattern());
        
        if (condition.negated()) {
            criteria = criteria.not();
        }
        
        return criteria;
    }
    
    /**
     * Build Criteria for NULL checks.
     */
    private Criteria buildNull(NullCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        
        if (condition.negated()) {
            return Criteria.where(columnName).isNotNull();
        } else {
            return Criteria.where(columnName).isNull();
        }
    }
    
    /**
     * Build Criteria for JSON path queries (PostgreSQL JSONB).
     * 
     * Note: Spring Data JDBC doesn't have built-in JSONB support,
     * so this requires custom SQL function.
     */
    private Criteria buildJson(JsonCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        
        // For PostgreSQL JSONB queries, we need to use SQL function
        // This is a limitation of Spring Data JDBC - may need custom query
        throw new UnsupportedOperationException(
            "JSON path queries require custom @Query annotation. " +
            "Use: @Query(\"SELECT * FROM table WHERE jsonb_path_query_first(column, ?::jsonpath) = ?::jsonb\")"
        );
    }
    
    /**
     * Build Criteria for full-text search.
     * 
     * Note: Spring Data JDBC doesn't have built-in full-text search,
     * so this requires custom SQL function.
     */
    private Criteria buildFullText(FullTextCondition condition) {
        // Full-text search requires PostgreSQL-specific functions
        // This is a limitation of Spring Data JDBC - may need custom query
        throw new UnsupportedOperationException(
            "Full-text search requires custom @Query annotation. " +
            "Use: @Query(\"SELECT * FROM table WHERE to_tsvector('english', column) @@ plainto_tsquery('english', ?)\")"
        );
    }
    
    /**
     * Build Spring Data Sort from order specifications.
     */
    private Sort buildSort(List<SortOrder> orderBy) {
        List<Sort.Order> orders = new ArrayList<>();
        
        for (SortOrder sortOrder : orderBy) {
            String columnName = schema.getColumnName(sortOrder.field());
            
            Sort.Order order = sortOrder.direction() == SortDirection.ASC
                ? Sort.Order.asc(columnName)
                : Sort.Order.desc(columnName);
            
            orders.add(order);
        }
        
        return Sort.by(orders);
    }
}
