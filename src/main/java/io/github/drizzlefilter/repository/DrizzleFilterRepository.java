package io.github.drizzlefilter.repository;

import io.github.drizzlefilter.model.FilterRequest;
import io.github.drizzlefilter.model.PageResult;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Extension interface for Spring Data JDBC repositories that adds
 * dynamic Drizzle ORM filter support.
 * 
 * <p>Usage:</p>
 * <pre>
 * public interface UserRepository extends CrudRepository&lt;User, Long&gt;,
 *                                          DrizzleFilterRepository&lt;User&gt; {
 *     // Spring Data JDBC provides CRUD
 *     // This interface adds dynamic filtering
 * }
 * </pre>
 * 
 * <p>This interface works alongside Spring Data JDBC, not as a replacement.</p>
 * <p>All Spring Data JDBC features (entity mapping, transactions, auditing) are preserved.</p>
 * 
 * @param <T> The entity type (must be a Spring Data JDBC entity with @Table)
 * @since 1.0.0
 */
@NoRepositoryBean
public interface DrizzleFilterRepository<T> {
    
    /**
     * Find all entities matching the filter request.
     * 
     * <p>Translates Drizzle ORM filters to Spring Data JDBC queries.</p>
     * 
     * <p>Example:</p>
     * <pre>
     * FilterRequest request = new FilterRequest(
     *     new ComparisonCondition("email", ComparisonOperator.EQ, "user@example.com"),
     *     List.of(),
     *     new PageRequest(0, 20)
     * );
     * 
     * PageResult&lt;User&gt; result = repository.findAllWithFilter(request);
     * </pre>
     * 
     * @param request The filter request from frontend (validated against schema)
     * @return Paginated results with total count
     * @throws SecurityException if filter contains unauthorized fields
     * @throws IllegalArgumentException if filter structure is invalid
     */
    PageResult<T> findAllWithFilter(FilterRequest request);
    
    /**
     * Count all entities matching the filter condition.
     * 
     * @param request The filter request (only WHERE clause used)
     * @return Total count of matching entities
     * @throws SecurityException if filter contains unauthorized fields
     */
    long countWithFilter(FilterRequest request);
    
    /**
     * Check if any entity exists matching the filter condition.
     * 
     * @param request The filter request (only WHERE clause used)
     * @return true if at least one entity matches
     */
    boolean existsWithFilter(FilterRequest request);
}
