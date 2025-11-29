package io.github.drizzlefilter.converter;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * Handles type conversions from Drizzle ORM (JavaScript/JSON types) 
 * to Java types that work correctly with PostgreSQL.
 * 
 * <p>Common conversions:</p>
 * <ul>
 *   <li>String → UUID (for PostgreSQL UUID columns)</li>
 *   <li>String → LocalDateTime/OffsetDateTime (for TIMESTAMP columns)</li>
 *   <li>String → LocalDate (for DATE columns)</li>
 *   <li>Number → BigDecimal (for NUMERIC/DECIMAL columns)</li>
 *   <li>Number → Long/Integer (for BIGINT/INTEGER columns)</li>
 * </ul>
 * 
 * <p>This prevents "operator does not exist" errors from PostgreSQL
 * when comparing incompatible types (e.g., UUID = text)</p>
 * 
 * @since 1.0.0
 */
public final class TypeConverter {
    
    private static final Map<Class<?>, Function<Object, ?>> CONVERTERS = new HashMap<>();
    
    static {
        // UUID converters
        CONVERTERS.put(UUID.class, TypeConverter::toUUID);
        
        // Date/Time converters
        CONVERTERS.put(LocalDateTime.class, TypeConverter::toLocalDateTime);
        CONVERTERS.put(OffsetDateTime.class, TypeConverter::toOffsetDateTime);
        CONVERTERS.put(ZonedDateTime.class, TypeConverter::toZonedDateTime);
        CONVERTERS.put(LocalDate.class, TypeConverter::toLocalDate);
        CONVERTERS.put(LocalTime.class, TypeConverter::toLocalTime);
        CONVERTERS.put(Instant.class, TypeConverter::toInstant);
        
        // Numeric converters
        CONVERTERS.put(BigDecimal.class, TypeConverter::toBigDecimal);
        CONVERTERS.put(Long.class, TypeConverter::toLong);
        CONVERTERS.put(Integer.class, TypeConverter::toInteger);
        CONVERTERS.put(Short.class, TypeConverter::toShort);
        CONVERTERS.put(Double.class, TypeConverter::toDouble);
        CONVERTERS.put(Float.class, TypeConverter::toFloat);
        
        // Boolean converter
        CONVERTERS.put(Boolean.class, TypeConverter::toBoolean);
        
        // String (passthrough)
        CONVERTERS.put(String.class, value -> value);
    }
    
    /**
     * Convert a value from Drizzle/JSON type to the target Java type.
     * 
     * <p>Example:</p>
     * <pre>
     * // Frontend sends UUID as string
     * Object value = "550e8400-e29b-41d4-a716-446655440000";
     * UUID uuid = (UUID) convert(value, UUID.class);
     * // Now safe to use in PostgreSQL UUID column comparison
     * </pre>
     * 
     * @param value The value from JSON (String, Number, Boolean, null)
     * @param targetType The target Java type
     * @return Converted value
     * @throws IllegalArgumentException if conversion fails
     */
    public static Object convert(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }
        
        // Already correct type
        if (targetType.isAssignableFrom(value.getClass())) {
            return value;
        }
        
        // Get converter for target type
        Function<Object, ?> converter = CONVERTERS.get(targetType);
        if (converter == null) {
            throw new IllegalArgumentException(
                "No converter registered for type: " + targetType.getName() + 
                ". Received value: " + value + " (" + value.getClass().getName() + ")"
            );
        }
        
        try {
            return converter.apply(value);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                "Failed to convert value '" + value + "' to type " + targetType.getName(), e
            );
        }
    }
    
    /**
     * Convert to UUID from String.
     * Handles both standard and PostgreSQL UUID formats.
     */
    private static UUID toUUID(Object value) {
        if (value instanceof UUID) {
            return (UUID) value;
        }
        if (value instanceof String str) {
            return UUID.fromString(str);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to UUID. Expected String."
        );
    }
    
    /**
     * Convert to LocalDateTime from String or Number (epoch millis).
     * 
     * Supports:
     * - ISO-8601 strings: "2024-01-15T10:30:00"
     * - Epoch milliseconds: 1705318200000
     */
    private static LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }
        if (value instanceof String str) {
            return parseDateTime(str);
        }
        if (value instanceof Number num) {
            return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(num.longValue()),
                ZoneId.systemDefault()
            );
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to LocalDateTime"
        );
    }
    
    /**
     * Convert to OffsetDateTime from String or Number.
     */
    private static OffsetDateTime toOffsetDateTime(Object value) {
        if (value instanceof OffsetDateTime) {
            return (OffsetDateTime) value;
        }
        if (value instanceof String str) {
            return OffsetDateTime.parse(str, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        }
        if (value instanceof Number num) {
            return OffsetDateTime.ofInstant(
                Instant.ofEpochMilli(num.longValue()),
                ZoneId.systemDefault()
            );
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to OffsetDateTime"
        );
    }
    
    /**
     * Convert to ZonedDateTime from String or Number.
     */
    private static ZonedDateTime toZonedDateTime(Object value) {
        if (value instanceof ZonedDateTime) {
            return (ZonedDateTime) value;
        }
        if (value instanceof String str) {
            return ZonedDateTime.parse(str, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        }
        if (value instanceof Number num) {
            return ZonedDateTime.ofInstant(
                Instant.ofEpochMilli(num.longValue()),
                ZoneId.systemDefault()
            );
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to ZonedDateTime"
        );
    }
    
    /**
     * Convert to LocalDate from String.
     */
    private static LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate) {
            return (LocalDate) value;
        }
        if (value instanceof String str) {
            return LocalDate.parse(str, DateTimeFormatter.ISO_LOCAL_DATE);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to LocalDate"
        );
    }
    
    /**
     * Convert to LocalTime from String.
     */
    private static LocalTime toLocalTime(Object value) {
        if (value instanceof LocalTime) {
            return (LocalTime) value;
        }
        if (value instanceof String str) {
            return LocalTime.parse(str, DateTimeFormatter.ISO_LOCAL_TIME);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to LocalTime"
        );
    }
    
    /**
     * Convert to Instant from String or Number.
     */
    private static Instant toInstant(Object value) {
        if (value instanceof Instant) {
            return (Instant) value;
        }
        if (value instanceof String str) {
            return Instant.parse(str);
        }
        if (value instanceof Number num) {
            return Instant.ofEpochMilli(num.longValue());
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to Instant"
        );
    }
    
    /**
     * Convert to BigDecimal from String or Number.
     */
    private static BigDecimal toBigDecimal(Object value) {
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof String str) {
            return new BigDecimal(str);
        }
        if (value instanceof Number num) {
            return BigDecimal.valueOf(num.doubleValue());
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to BigDecimal"
        );
    }
    
    /**
     * Convert to Long from String or Number.
     */
    private static Long toLong(Object value) {
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Number num) {
            return num.longValue();
        }
        if (value instanceof String str) {
            return Long.parseLong(str);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to Long"
        );
    }
    
    /**
     * Convert to Integer from String or Number.
     */
    private static Integer toInteger(Object value) {
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number num) {
            return num.intValue();
        }
        if (value instanceof String str) {
            return Integer.parseInt(str);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to Integer"
        );
    }
    
    /**
     * Convert to Short from String or Number.
     */
    private static Short toShort(Object value) {
        if (value instanceof Short) {
            return (Short) value;
        }
        if (value instanceof Number num) {
            return num.shortValue();
        }
        if (value instanceof String str) {
            return Short.parseShort(str);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to Short"
        );
    }
    
    /**
     * Convert to Double from String or Number.
     */
    private static Double toDouble(Object value) {
        if (value instanceof Double) {
            return (Double) value;
        }
        if (value instanceof Number num) {
            return num.doubleValue();
        }
        if (value instanceof String str) {
            return Double.parseDouble(str);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to Double"
        );
    }
    
    /**
     * Convert to Float from String or Number.
     */
    private static Float toFloat(Object value) {
        if (value instanceof Float) {
            return (Float) value;
        }
        if (value instanceof Number num) {
            return num.floatValue();
        }
        if (value instanceof String str) {
            return Float.parseFloat(str);
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to Float"
        );
    }
    
    /**
     * Convert to Boolean from String, Number, or Boolean.
     * 
     * String conversions:
     * - "true", "1", "yes" → true
     * - "false", "0", "no" → false
     */
    private static Boolean toBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String str) {
            String lower = str.toLowerCase().trim();
            return switch (lower) {
                case "true", "1", "yes", "y", "t" -> true;
                case "false", "0", "no", "n", "f" -> false;
                default -> throw new IllegalArgumentException(
                    "Cannot convert string '" + str + "' to Boolean"
                );
            };
        }
        if (value instanceof Number num) {
            return num.intValue() != 0;
        }
        throw new IllegalArgumentException(
            "Cannot convert " + value.getClass() + " to Boolean"
        );
    }
    
    /**
     * Parse DateTime string with multiple format attempts.
     */
    private static LocalDateTime parseDateTime(String str) {
        // Try ISO-8601 with time
        try {
            return LocalDateTime.parse(str, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException ignored) {}
        
        // Try ISO-8601 with offset
        try {
            return OffsetDateTime.parse(str, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                .toLocalDateTime();
        } catch (DateTimeParseException ignored) {}
        
        // Try ISO-8601 with zone
        try {
            return ZonedDateTime.parse(str, DateTimeFormatter.ISO_ZONED_DATE_TIME)
                .toLocalDateTime();
        } catch (DateTimeParseException ignored) {}
        
        // Try date only (add midnight time)
        try {
            return LocalDate.parse(str, DateTimeFormatter.ISO_LOCAL_DATE)
                .atStartOfDay();
        } catch (DateTimeParseException ignored) {}
        
        throw new IllegalArgumentException(
            "Cannot parse '" + str + "' as LocalDateTime. " +
            "Expected ISO-8601 format (e.g., '2024-01-15T10:30:00')"
        );
    }
    
    /**
     * Register a custom converter for a type.
     * 
     * @param type The target type
     * @param converter The conversion function
     */
    public static <T> void registerConverter(Class<T> type, Function<Object, T> converter) {
        CONVERTERS.put(type, converter);
    }
}
