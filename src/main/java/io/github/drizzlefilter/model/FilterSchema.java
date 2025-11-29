package io.github.drizzlefilter.model;

import io.github.drizzlefilter.converter.TypeConverter;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Defines the schema (whitelist) of allowed fields and their types.
 * Prevents unauthorized field access and type confusion attacks.
 */
public final class FilterSchema {
    
    private final String tableName;
    private final Map<String, FieldDefinition> allowedFields;
    private final Set<String> jsonFields;
    
    public FilterSchema(
        String tableName,
        Map<String, FieldDefinition> allowedFields,
        Set<String> jsonFields
    ) {
        this.tableName = Objects.requireNonNull(tableName, "Table name cannot be null");
        this.allowedFields = Map.copyOf(Objects.requireNonNull(allowedFields, "Allowed fields cannot be null"));
        this.jsonFields = Set.copyOf(Objects.requireNonNull(jsonFields, "JSON fields cannot be null"));
        
        validateTableName(tableName);
    }
    
    private static void validateTableName(String tableName) {
        if (!tableName.matches("^[a-z_][a-z0-9_]*$")) {
            throw new IllegalArgumentException("Invalid table name: " + tableName);
        }
    }
    
    public void validateField(String fieldName) {
        if (!allowedFields.containsKey(fieldName)) {
            throw new SecurityException("Field not allowed: " + fieldName);
        }
    }
    
    public void validateFieldType(String fieldName, Object value) {
        validateField(fieldName);
        
        if (value == null) {
            return; // Null is valid for any type
        }
        
        FieldDefinition definition = allowedFields.get(fieldName);
        if (!definition.isValidType(value)) {
            throw new IllegalArgumentException(
                "Invalid type for field " + fieldName + ": expected " + 
                definition.javaType().getSimpleName() + ", got " + 
                value.getClass().getSimpleName()
            );
        }
    }
    
    public void validateJsonField(String fieldName) {
        validateField(fieldName);
        if (!jsonFields.contains(fieldName)) {
            throw new IllegalArgumentException("Field is not a JSON field: " + fieldName);
        }
    }
    
    public String getTableName() {
        return tableName;
    }
    
    public String getColumnName(String fieldName) {
        validateField(fieldName);
        return allowedFields.get(fieldName).columnName();
    }
    
    public FieldDefinition getFieldDefinition(String fieldName) {
        validateField(fieldName);
        return allowedFields.get(fieldName);
    }

    /**
     * Convert a value to the correct Java type for a field.
     * Uses TypeConverter to handle common conversions (String to UUID, etc.)
     */
    public Object convertValue(String fieldName, Object value) {
        if (value == null) {
            return null;
        }

        validateField(fieldName);
        FieldDefinition definition = allowedFields.get(fieldName);
        return TypeConverter.convert(value, definition.javaType());
    }

    /**
     * Defines a field with its database column name and Java type.
     */
    public record FieldDefinition(
        String columnName,
        Class<?> javaType
    ) {
        public FieldDefinition {
            Objects.requireNonNull(columnName, "Column name cannot be null");
            Objects.requireNonNull(javaType, "Java type cannot be null");
            
            if (!columnName.matches("^[a-z_][a-z0-9_]*$")) {
                throw new IllegalArgumentException("Invalid column name: " + columnName);
            }
        }
        
        public boolean isValidType(Object value) {
            if (value == null) {
                return true;
            }
            
            // Handle primitive wrappers
            return isAssignableFrom(value.getClass());
        }
        
        private boolean isAssignableFrom(Class<?> valueClass) {
            // Direct assignment
            if (javaType.isAssignableFrom(valueClass)) {
                return true;
            }
            
            // Number type flexibility
            if (Number.class.isAssignableFrom(javaType) && 
                Number.class.isAssignableFrom(valueClass)) {
                return true;
            }
            
            return false;
        }
    }
}
