package io.github.drizzlefilter.model;

/**
 * Whitelisted comparison operators.
 * Enum ensures only valid operators can be used.
 */
public enum ComparisonOperator {
    EQ("="),
    NE("!="),
    GT(">"),
    GTE(">="),
    LT("<"),
    LTE("<=");
    
    private final String sqlOperator;
    
    ComparisonOperator(String sqlOperator) {
        this.sqlOperator = sqlOperator;
    }
    
    public String getSqlOperator() {
        return sqlOperator;
    }
}
