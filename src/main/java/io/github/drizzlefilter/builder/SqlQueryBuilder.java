package io.github.drizzlefilter.builder;

import io.github.drizzlefilter.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds parameterized SQL queries from filter conditions.
 * NEVER concatenates user input - always uses prepared statement parameters.
 */
public final class SqlQueryBuilder {
    
    private final FilterSchema schema;
    private final List<Object> parameters;
    private int parameterIndex;
    
    public SqlQueryBuilder(FilterSchema schema) {
        this.schema = schema;
        this.parameters = new ArrayList<>();
        this.parameterIndex = 1;
    }
    
    /**
     * Builds complete SELECT query with WHERE, ORDER BY, and pagination.
     */
    public QueryResult buildQuery(FilterRequest request) {
        request.validate(schema);
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM ").append(schema.getTableName());
        
        // WHERE clause
        if (request.where() != null) {
            sql.append(" WHERE ");
            sql.append(buildCondition(request.where()));
        }
        
        // ORDER BY clause
        if (!request.orderBy().isEmpty()) {
            sql.append(" ORDER BY ");
            sql.append(buildOrderBy(request.orderBy()));
        }
        
        // LIMIT and OFFSET
        sql.append(" LIMIT ? OFFSET ?");
        parameters.add(request.page().getLimit());
        parameters.add(request.page().getOffset());
        
        return new QueryResult(sql.toString(), parameters);
    }
    
    /**
     * Builds COUNT query for pagination.
     */
    public QueryResult buildCountQuery(FilterCondition where) {
        if (where != null) {
            where.validate(schema);
        }
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) FROM ").append(schema.getTableName());
        
        if (where != null) {
            sql.append(" WHERE ");
            sql.append(buildCondition(where));
        }
        
        return new QueryResult(sql.toString(), parameters);
    }
    
    /**
     * Recursively builds WHERE condition SQL.
     * Uses pattern matching for type-safe condition handling.
     */
    private String buildCondition(FilterCondition condition) {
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
    
    private String buildComparison(ComparisonCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        parameters.add(condition.value());
        return columnName + " " + condition.operator().getSqlOperator() + " ?";
    }
    
    private String buildLogical(LogicalCondition condition) {
        return switch (condition.operator()) {
            case AND -> buildAndOr(condition, "AND");
            case OR -> buildAndOr(condition, "OR");
            case NOT -> "NOT (" + buildCondition(condition.conditions().get(0)) + ")";
        };
    }
    
    private String buildAndOr(LogicalCondition condition, String operator) {
        List<String> clauses = new ArrayList<>();
        for (FilterCondition child : condition.conditions()) {
            clauses.add(buildCondition(child));
        }
        return "(" + String.join(" " + operator + " ", clauses) + ")";
    }
    
    private String buildIn(InCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        
        // Build placeholders
        List<String> placeholders = new ArrayList<>();
        for (Object value : condition.values()) {
            placeholders.add("?");
            parameters.add(value);
        }
        
        String inClause = columnName + (condition.negated() ? " NOT IN (" : " IN (") +
                         String.join(", ", placeholders) + ")";
        
        return inClause;
    }
    
    private String buildLike(LikeCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        String operator = condition.caseInsensitive() ? "ILIKE" : "LIKE";
        
        if (condition.negated()) {
            operator = "NOT " + operator;
        }
        
        parameters.add(condition.pattern());
        return columnName + " " + operator + " ?";
    }
    
    private String buildNull(NullCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        return columnName + (condition.negated() ? " IS NOT NULL" : " IS NULL");
    }
    
    private String buildJson(JsonCondition condition) {
        String columnName = schema.getColumnName(condition.field());
        
        // Use jsonb_path_query_first for safe JSON querying
        // Example: jsonb_path_query_first(metadata, '$.age') > ?
        String jsonExtract = String.format(
            "jsonb_path_query_first(%s, ?::jsonpath)",
            columnName
        );
        
        parameters.add(condition.jsonPath());
        parameters.add(condition.value());
        
        return jsonExtract + " " + condition.operator().getSqlOperator() + " ?::jsonb";
    }
    
    private String buildFullText(FullTextCondition condition) {
        // Build tsvector concatenation for multiple fields
        List<String> tsvectors = new ArrayList<>();
        for (String field : condition.fields()) {
            String columnName = schema.getColumnName(field);
            tsvectors.add(String.format("to_tsvector(?::regconfig, %s)", columnName));
        }
        
        String combinedTsvector = String.join(" || ", tsvectors);
        
        // Use plainto_tsquery for safe query parsing
        parameters.add(condition.language());
        parameters.add(condition.language());
        parameters.add(condition.query());
        
        return String.format(
            "%s @@ plainto_tsquery(?::regconfig, ?)",
            combinedTsvector
        );
    }
    
    private String buildOrderBy(List<SortOrder> orderBy) {
        List<String> clauses = new ArrayList<>();
        for (SortOrder sort : orderBy) {
            String columnName = schema.getColumnName(sort.field());
            clauses.add(columnName + " " + sort.direction().toSql());
        }
        return String.join(", ", clauses);
    }
    
    /**
     * Result containing SQL and parameters.
     */
    public record QueryResult(
        String sql,
        List<Object> parameters
    ) {
        public QueryResult {
            sql = sql != null ? sql : "";
            parameters = parameters != null ? List.copyOf(parameters) : List.of();
        }
    }
}
