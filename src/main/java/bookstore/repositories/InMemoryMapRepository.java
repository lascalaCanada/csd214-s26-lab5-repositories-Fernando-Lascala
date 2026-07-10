package bookstore.repositories;

import bookstore.entities.ProductEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * InMemoryMapRepository implementation.
 * Uses a HashMap structure, demonstrating O(1) search time-complexity.
 */
public class InMemoryMapRepository implements IRepository<ProductEntity> {
    // Internal HashMap storage using the entity's ID as the key
    private final Map<Long, ProductEntity> map = new HashMap<>();
    private Long idCounter = 1L; // Simulated auto-increment primary key counter

    @Override
    public ProductEntity save(ProductEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Cannot save a null entity.");
        }

        // Assign an ID if it is a new entity, mimicking database mechanics
        if (entity.getId() == null) {
            entity.setId(idCounter++);
            map.put(entity.getId(), entity);
        } else {
            // Upsert strategy: Overwrite or insert the entity using its existing ID
            map.put(entity.getId(), entity);
        }
        return entity;
    }

    @Override
    public ProductEntity findById(Long id) {
        if (id == null) {
            return null;
        }
        // Direct O(1) mapped lookup using hashing mechanisms
        return map.get(id);
    }

    public ProductEntity findByProductId(String productId) {
        if (productId == null) {
            return null;
        }
        // A loop is required because the map index key is the primary key Long, not the String UUID
        for (ProductEntity entity : map.values()) {
            if (Objects.equals(entity.getProductId(), productId)) {
                return entity;
            }
        }
        return null;
    }

    @Override
    public List<ProductEntity> findAll() {
        // Returns a copy of the collection values to satisfy the list return type
        return new ArrayList<>(map.values());
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            return;
        }
        // Direct map removal using the primary key index
        map.remove(id);
    }

    @Override
    public long count() {
        // Direct count aggregation using map size
        return map.size();
    }

    @Override
    public int deleteAll() {
        int itemsDeleted = map.size();
        map.clear();
        return itemsDeleted;
    }

    @Override
    public String getDataSourceType() {
        // Exact label required by Phase 0 / Part B guidelines
        return "VOLATILE RAM (HashMap - Indexed Search)";
    }

    @Override
    public void close() {
        System.out.println("Volatile memory cleared (InMemoryMapRepository).");
    }
}