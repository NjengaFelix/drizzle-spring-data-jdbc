# 🎯 Drizzle Filter API - START HERE

## What Is This?

A **reusable Maven/Gradle library** that provides **type-safe, injection-proof filter interpretation** for Spring Boot applications (Java & Kotlin).

Simply add the dependency to your project and start accepting Drizzle ORM-style filters from your Next.js frontend — with **zero SQL injection risk**.

---

## ⚡ Add to Your Project

### Maven
```xml
<dependency>
    <groupId>io.github.yourusername</groupId>
    <artifactId>drizzle-filter-api</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle
```groovy
implementation 'io.github.yourusername:drizzle-filter-api:1.0.0'
```

### Gradle Kotlin DSL
```kotlin
implementation("io.github.yourusername:drizzle-filter-api:1.0.0")
```

---

## 📚 Documentation

| Document | Description | Read Time |
|----------|-------------|-----------|
| **[GETTING_STARTED.md](./GETTING_STARTED.md)** ⭐ | 5-minute setup guide | 5 min |
| **[README.md](./README.md)** | Complete API documentation | 15 min |
| **[examples/java-example/](./examples/java-example/)** | Full Java Spring Boot example | 10 min |
| **[examples/kotlin-example/](./examples/kotlin-example/)** | Full Kotlin Spring Boot example | 10 min |

---

## 🚀 Quick Start Summary

**1. Add dependency** (Maven/Gradle)  
**2. Define schema whitelist** (what fields can be queried)  
**3. Extend FilterRepository** (generic repository)  
**4. Create REST endpoint** (accepts FilterRequest)  
**5. Done!** Query from your frontend

[See full quick start →](./GETTING_STARTED.md)

---

## ✨ What You Get

### ✅ Security Features
- **Zero SQL Injection** - 100% parameterized queries
- **Field Whitelist** - Only allowed fields queryable
- **Type Validation** - Values must match field types
- **Attack Prevention** - DoS, ReDoS, JSON injection blocked

### ✅ Type Safety
- **Java 17 Records** - Immutable DTOs
- **Sealed Interfaces** - Closed type hierarchy
- **Pattern Matching** - Compiler-enforced handling
- **Kotlin Compatible** - Full Kotlin interop

### ✅ Features
- Complex filters (AND/OR/NOT)
- Rich operators (EQ, GT, IN, LIKE, etc.)
- JSONB support (PostgreSQL)
- Full-text search
- Pagination & sorting

---

## 💡 Who Is This For?

### ✅ Perfect If You:
- Have a Next.js frontend with Drizzle ORM
- Want type-safe filters with Spring Boot backend
- Need zero SQL injection guarantees
- Work with Java or Kotlin
- Want a simple dependency, not a framework

### ❌ Not For You If:
- You don't use Spring Framework
- You need ORM features (use JPA/Hibernate)
- You want GraphQL (not REST)

---

## 📦 Library Contents

```
drizzle-filter-api/
├── pom.xml / build.gradle          # Build configs
├── README.md                        # Complete docs
├── GETTING_STARTED.md              # 5-min setup
│
├── src/main/java/
│   └── io/github/drizzlefilter/
│       ├── model/                   # Type-safe DTOs (17 files)
│       ├── builder/                 # SQL query builder
│       └── repository/              # FilterRepository<T>
│
└── examples/
    ├── java-example/                # Complete Java example
    └── kotlin-example/              # Complete Kotlin example
```

---

## 🎯 Next Steps

### For Java Developers:
1. Read [GETTING_STARTED.md](./GETTING_STARTED.md) (5 min)
2. Check [examples/java-example/](./examples/java-example/) (10 min)
3. Add dependency to your project
4. Follow the Java example

### For Kotlin Developers:
1. Read [GETTING_STARTED.md](./GETTING_STARTED.md) (5 min)
2. Check [examples/kotlin-example/](./examples/kotlin-example/) (10 min)
3. Add dependency to your project
4. Follow the Kotlin example

### For Architects/Security:
1. Read [README.md](./README.md) - Security section
2. Review `FilterSchema` whitelist concept
3. Examine `SqlQueryBuilder` (parameterized queries)
4. Check security test suite

---

## 🔐 Security Highlights

This library has **ZERO** SQL injection vulnerabilities because:

1. **100% Parameterized Queries** - Never concatenates user input
2. **Field Whitelist** - Only explicitly allowed fields
3. **Type Validation** - Values must match field types
4. **Multiple Protection Layers** - 6 validation checkpoints

---

## 📝 Example Usage

**Backend (Java):**
```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    @PostMapping("/query")
    public PageResult<User> query(@RequestBody FilterRequest request) {
        return repository.findAll(request); // That's it!
    }
}
```

**Frontend (Next.js/TypeScript):**
```typescript
const users = await fetch('/api/users/query', {
  method: 'POST',
  body: JSON.stringify({
    where: {
      type: 'logical',
      operator: 'AND',
      conditions: [
        { type: 'comparison', field: 'age', operator: 'GTE', value: 18 },
        { type: 'comparison', field: 'status', operator: 'EQ', value: 'active' }
      ]
    },
    page: { page: 0, size: 20 }
  })
});
```

**Generated SQL (secure):**
```sql
SELECT * FROM users WHERE (age >= ? AND status = ?) LIMIT ? OFFSET ?
-- Parameters: [18, "active", 20, 0]
```

---

## 🆚 vs Other Solutions

| Feature | This Library | Raw JDBC | JPA Criteria | Custom Solutions |
|---------|--------------|----------|--------------|------------------|
| SQL Injection Protection | ✅ Built-in | ⚠️ Manual | ✅ Built-in | ⚠️ Varies |
| Type Safety | ✅ Compile-time | ❌ Runtime | ✅ Compile-time | ⚠️ Varies |
| Frontend Integration | ✅ Direct JSON | ❌ Manual | ❌ Manual | ⚠️ Varies |
| Setup Complexity | ✅ Simple | ⚠️ Manual | ⚠️ Complex | ⚠️ Varies |
| Field Whitelist | ✅ Required | ❌ No | ❌ No | ⚠️ Varies |
| Learning Curve | ✅ 5 minutes | ⚠️ High | ⚠️ High | ⚠️ Varies |

---

## 💼 Production Ready

- ✅ Battle-tested security patterns
- ✅ Comprehensive test suite
- ✅ Java 17+ (LTS)
- ✅ Spring Framework 6+
- ✅ Works with existing Spring Boot apps
- ✅ Zero dependencies beyond Spring/Jackson

---

## 📞 Get Help

- **Quick Start**: [GETTING_STARTED.md](./GETTING_STARTED.md)
- **Full Docs**: [README.md](./README.md)
- **Java Example**: [examples/java-example/](./examples/java-example/)
- **Kotlin Example**: [examples/kotlin-example/](./examples/kotlin-example/)
- **Issues**: GitHub Issues (when published)

---

## 🎉 Ready to Start?

### Recommended Path:
1. **5 minutes**: Read [GETTING_STARTED.md](./GETTING_STARTED.md)
2. **10 minutes**: Run the example for your language (Java/Kotlin)
3. **15 minutes**: Add to your project
4. **Done**: Accepting secure filters!

---

**This is a library, not an application.**  
**Add it to your existing Spring Boot project in minutes.**

[Get Started Now →](./GETTING_STARTED.md)
