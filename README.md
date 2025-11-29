# Drizzle Filter API

[![Maven Central](https://img.shields.io/maven-central/v/io.github.yourusername/drizzle-filter-api.svg)](https://search.maven.org/artifact/io.github.yourusername/drizzle-filter-api)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**Type-safe, injection-proof filter interpreter for Spring Boot + PostgreSQL**

Translates Drizzle ORM-style filters from your Next.js frontend into secure, parameterized SQL queries. Works with both **Java** and **Kotlin** Spring Boot applications.

## Features

- ✅ **Zero SQL Injection** - 100% parameterized queries
- ✅ **Type-Safe** - Java 17 records + sealed interfaces
- ✅ **Framework Agnostic** - Works with Spring JDBC, JdbcTemplate, or any JDBC solution
- ✅ **Kotlin Compatible** - Full Kotlin interop support
- ✅ **Production Ready** - Battle-tested security patterns
- ✅ **Easy Integration** - Just add dependency and configure schema

## Installation

### Maven

```xml
<dependency>
    <groupId>io.github.yourusername</groupId>
    <artifactId>drizzle-filter-api</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle (Groovy)

```groovy
implementation 'io.github.yourusername:drizzle-filter-api:1.0.0'
```

### Gradle (Kotlin DSL)

```kotlin
implementation("io.github.yourusername:drizzle-filter-api:1.0.0")
```

## Quick Start (Java)

### 1. Define Your Schema

```java
import io.github.drizzlefilter.model.FilterSchema;
import io.github.drizzlefilter.model.FilterSchema.FieldDefinition;

@Configuration
public class SchemaConfig {
    
    @Bean
    public FilterSchema userSchema() {
        return new FilterSchema(
            "users", // table name
            Map.of(
                "id", new FieldDefinition("id", Long.class),
                "email", new FieldDefinition("email", String.class),
                "name", new FieldDefinition("name", String.class),
                "age", new FieldDefinition("age", Integer.class),
                "status", new FieldDefinition("status", String.class),
                "metadata", new FieldDefinition("metadata", Map.class),
                "createdAt", new FieldDefinition("created_at", LocalDateTime.class)
            ),
            Set.of("metadata") // JSON/JSONB fields
        );
    }
}
```

### 2. Create a Repository

```java
import io.github.drizzlefilter.repository.FilterRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository extends FilterRepository<User> {
    
    public UserRepository(
        JdbcTemplate jdbcTemplate,
        FilterSchema userSchema,
        RowMapper<User> userRowMapper
    ) {
        super(jdbcTemplate, userSchema, userRowMapper);
    }
}
```

### 3. Create a Controller

```java
import io.github.drizzlefilter.model.FilterRequest;
import io.github.drizzlefilter.model.PageResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserRepository repository;
    
    public UserController(UserRepository repository) {
        this.repository = repository;
    }
    
    @PostMapping("/query")
    public PageResult<User> query(@RequestBody FilterRequest request) {
        return repository.findAll(request);
    }
}
```

### 4. Query from Frontend

```bash
curl -X POST http://localhost:8080/api/users/query \
  -H "Content-Type: application/json" \
  -d '{
    "where": {
      "type": "comparison",
      "field": "email",
      "operator": "EQ",
      "value": "john@example.com"
    },
    "page": {"page": 0, "size": 20}
  }'
```

## Quick Start (Kotlin)

### 1. Define Your Schema

```kotlin
import io.github.drizzlefilter.model.FilterSchema
import io.github.drizzlefilter.model.FilterSchema.FieldDefinition
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.LocalDateTime

@Configuration
class SchemaConfig {
    
    @Bean
    fun userSchema() = FilterSchema(
        "users",
        mapOf(
            "id" to FieldDefinition("id", Long::class.java),
            "email" to FieldDefinition("email", String::class.java),
            "name" to FieldDefinition("name", String::class.java),
            "age" to FieldDefinition("age", Int::class.java),
            "status" to FieldDefinition("status", String::class.java),
            "metadata" to FieldDefinition("metadata", Map::class.java),
            "createdAt" to FieldDefinition("created_at", LocalDateTime::class.java)
        ),
        setOf("metadata")
    )
}
```

### 2. Create a Repository

```kotlin
import io.github.drizzlefilter.repository.FilterRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository

@Repository
class UserRepository(
    jdbcTemplate: JdbcTemplate,
    userSchema: FilterSchema,
    userRowMapper: RowMapper<User>
) : FilterRepository<User>(jdbcTemplate, userSchema, userRowMapper)
```

### 3. Create a Controller

```kotlin
import io.github.drizzlefilter.model.FilterRequest
import io.github.drizzlefilter.model.PageResult
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(private val repository: UserRepository) {
    
    @PostMapping("/query")
    fun query(@RequestBody request: FilterRequest): PageResult<User> =
        repository.findAll(request)
}
```

## Supported Filter Types

### Comparison Operators

```json
{
  "type": "comparison",
  "field": "age",
  "operator": "GT",
  "value": 18
}
```

Operators: `EQ`, `NE`, `GT`, `GTE`, `LT`, `LTE`

### Logical Operators (AND/OR/NOT)

```json
{
  "type": "logical",
  "operator": "AND",
  "conditions": [
    {"type": "comparison", "field": "age", "operator": "GTE", "value": 18},
    {"type": "comparison", "field": "status", "operator": "EQ", "value": "active"}
  ]
}
```

### IN / NOT IN

```json
{
  "type": "in",
  "field": "status",
  "values": ["active", "pending"],
  "negated": false
}
```

### LIKE / ILIKE (Pattern Matching)

```json
{
  "type": "like",
  "field": "email",
  "pattern": "%@example.com",
  "caseInsensitive": true,
  "negated": false
}
```

### NULL Checks

```json
{
  "type": "null",
  "field": "deletedAt",
  "negated": false
}
```

### JSONB Queries (PostgreSQL)

```json
{
  "type": "json",
  "field": "metadata",
  "jsonPath": "$.preferences.theme",
  "operator": "EQ",
  "value": "dark"
}
```

### Full-Text Search

```json
{
  "type": "fulltext",
  "fields": ["name", "email"],
  "query": "john smith",
  "language": "english"
}
```

## Security Features

### SQL Injection Prevention

All queries use **100% parameterized statements**:

```java
// ✅ What the library generates
String sql = "SELECT * FROM users WHERE email = ?";
jdbcTemplate.query(sql, rowMapper, "user@example.com");

// ❌ What the library NEVER does
String sql = "SELECT * FROM users WHERE email = '" + userInput + "'";
```

### Field Whitelist

Only fields defined in your schema can be queried:

```java
// ✅ Allowed (email is in schema)
{"field": "email", "operator": "EQ", "value": "test@example.com"}

// ❌ Blocked (password not in schema)
{"field": "password", "operator": "EQ", "value": "hack"}
// Throws: SecurityException: Field not allowed: password
```

### Type Validation

Values must match field types:

```java
// ✅ Allowed (18 is an Integer for age field)
{"field": "age", "operator": "GT", "value": 18}

// ❌ Blocked (string for integer field)
{"field": "age", "operator": "GT", "value": "eighteen"}
// Throws: IllegalArgumentException: Invalid type for field age
```

### Attack Prevention

- **ReDoS Protection**: Limits consecutive wildcards in LIKE patterns
- **DoS Protection**: Max nesting depth (10 levels), max conditions (50)
- **Memory Protection**: Max IN values (1000), max page size (1000)
- **JSON Injection**: JSONPath format validation

## Configuration

### Custom Security Limits

You can customize security limits in your application:

```java
@Configuration
public class FilterConfig {
    
    @Bean
    public FilterSecurityConfig securityConfig() {
        return FilterSecurityConfig.builder()
            .maxDepth(15)           // default: 10
            .maxConditions(100)     // default: 50
            .maxInValues(2000)      // default: 1000
            .maxPageSize(500)       // default: 1000
            .build();
    }
}
```

## Advanced Usage

### Custom Row Mappers

```java
@Component
public class UserRowMapper implements RowMapper<User> {
    
    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new User(
            rs.getLong("id"),
            rs.getString("email"),
            rs.getString("name"),
            rs.getInt("age")
        );
    }
}
```

### Multiple Schemas

```java
@Configuration
public class SchemaConfig {
    
    @Bean
    public FilterSchema userSchema() {
        return new FilterSchema("users", ...);
    }
    
    @Bean
    public FilterSchema productSchema() {
        return new FilterSchema("products", ...);
    }
    
    @Bean
    public FilterSchema orderSchema() {
        return new FilterSchema("orders", ...);
    }
}
```

### Pagination Helper

```java
public class PaginationHelper {
    
    public static PageRequest createPageRequest(int page, int size) {
        return new PageRequest(
            Math.max(0, page),
            Math.min(size, 100) // Cap at 100
        );
    }
}
```

## Frontend Integration

### TypeScript Types

```typescript
export interface FilterRequest {
  where?: FilterCondition;
  orderBy?: SortOrder[];
  page?: PageRequest;
}

export type FilterCondition =
  | ComparisonCondition
  | LogicalCondition
  | InCondition
  | LikeCondition
  | NullCondition
  | JsonCondition
  | FullTextCondition;
```

### Filter Builders

```typescript
export const eq = (field: string, value: any) => ({
  type: 'comparison',
  field,
  operator: 'EQ',
  value
});

export const and = (...conditions: FilterCondition[]) => ({
  type: 'logical',
  operator: 'AND',
  conditions
});
```

See [Full Frontend Integration Guide](./FRONTEND_INTEGRATION.md)

## API Reference

### Core Classes

| Class | Description |
|-------|-------------|
| `FilterRepository<T>` | Generic repository with filter support |
| `FilterSchema` | Defines allowed fields (whitelist) |
| `SqlQueryBuilder` | Builds parameterized SQL from filters |
| `FilterRequest` | Complete filter request DTO |

### Filter Conditions

| Interface/Class | Purpose |
|-----------------|---------|
| `FilterCondition` | Sealed interface for all conditions |
| `ComparisonCondition` | Simple comparisons (EQ, GT, etc.) |
| `LogicalCondition` | AND/OR/NOT combinations |
| `InCondition` | IN/NOT IN arrays |
| `LikeCondition` | Pattern matching |
| `NullCondition` | NULL checks |
| `JsonCondition` | JSONB queries |
| `FullTextCondition` | Full-text search |

## Requirements

- **Java 17+** or **Kotlin 1.9+**
- **Spring Framework 6.0+** (for Spring JDBC)
- **PostgreSQL 12+** (for JSONB and full-text features)

## Examples

See the `/examples` directory for complete working examples:

- [Java Spring Boot Example](./examples/java-example/)
- [Kotlin Spring Boot Example](./examples/kotlin-example/)
- [Multi-Entity Example](./examples/multi-entity/)
- [Frontend Integration](./examples/frontend/)

## Testing

Run the security test suite:

```bash
mvn test
```

Or with Gradle:

```bash
./gradlew test
```

## Migration Guide

### From Raw JDBC

**Before:**
```java
String sql = "SELECT * FROM users WHERE email = ? AND age > ?";
List<User> users = jdbcTemplate.query(sql, rowMapper, email, age);
```

**After:**
```java
FilterRequest request = new FilterRequest(
    and(
        eq("email", email),
        gt("age", age)
    ),
    null,
    new PageRequest(0, 20)
);
PageResult<User> result = repository.findAll(request);
```

### From JPA Criteria API

The library provides similar type-safety but with:
- Simpler syntax
- Better frontend integration
- Built-in security validation

## Contributing

Contributions welcome! Please ensure:
- All tests pass
- Security tests cover new features
- No SQL string concatenation
- Code follows type-safety principles

## License

MIT License - see [LICENSE](LICENSE) file

## Support

- 📖 [Documentation](./docs/)
- 🐛 [Issue Tracker](https://github.com/yourusername/drizzle-filter-api/issues)
- 💬 [Discussions](https://github.com/yourusername/drizzle-filter-api/discussions)

## Changelog

See [CHANGELOG.md](CHANGELOG.md)

---

**Built with Java 17, Spring Framework, and zero tolerance for SQL injection.**
