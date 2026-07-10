package bookstore.repositories;

import bookstore.entities.ProductEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.List;

/**
 * H2Repository implementation for transient testing.
 * This class talks to a real SQL engine inside the JVM memory using JPA/Hibernate.
 */
public class H2Repository implements IRepository<ProductEntity> {
    // These objects manage our database connection and lifecycle
    private final EntityManagerFactory emf;
    private final EntityManager em;

    public H2Repository() {
        // We load the "h2-pu" configuration unit defined in persistence.xml
        // This sets up our transient, in-memory SQL database structure
        this.emf = Persistence.createEntityManagerFactory("h2-pu");
        this.em = emf.createEntityManager();
    }

    @Override
    public ProductEntity save(ProductEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Cannot save a null entity.");
        }

        // We need a transaction block for any operation that modifies data
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Start the transaction block

            // If the entity has no ID, it means it is a completely new record
            if (entity.getId() == null) {
                em.persist(entity); // Insert row into the H2 table
            } else {
                // If it already has an ID, we merge the changes into the database row
                entity = em.merge(entity); // Update row in the H2 table
            }

            tx.commit(); // Save changes permanently to this transient session
            return entity;
        } catch (Exception e) {
            // If anything goes wrong, cancel the changes to avoid data corruption
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e; // Pass the error forward
        }
    }

    @Override
    public ProductEntity findById(Long id) {
        if (id == null) {
            return null;
        }
        // Simple direct lookup using the Hibernate build-in finder strategy
        return em.find(ProductEntity.class, id);
    }

    public ProductEntity findByProductId(String productId) {
        if (productId == null) {
            return null;
        }
        try {
            // Using parameterized JPQL syntax to block SQL injection issues completely
            return em.createQuery(
                            "SELECT p FROM ProductEntity p WHERE p.productId = :prodId",
                            ProductEntity.class)
                    .setParameter("prodId", productId)
                    .getSingleResult(); // Fetch the single matching record
        } catch (jakarta.persistence.NoResultException e) {
            // Return null cleanly if no matching product UUID string is found
            return null;
        }
    }

    @Override
    public List<ProductEntity> findAll() {
        // Query language to fetch every row from the database table mapping
        return em.createQuery("SELECT p FROM ProductEntity p", ProductEntity.class).getResultList();
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            return;
        }
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Start transaction for deletion change

            // First locate the managed instance inside the current database session context
            ProductEntity entity = em.find(ProductEntity.class, id);
            if (entity != null) {
                em.remove(entity); // Schedule physical SQL removal execution
            }

            tx.commit(); // Push structural delete changes to database state
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback(); // Undo if database locking or reference problems happen
            }
            throw e;
        }
    }

    @Override
    public long count() {
        // Count aggregate function executed directly inside the SQL storage engine side
        return em.createQuery("SELECT COUNT(p) FROM ProductEntity p", Long.class)
                .getSingleResult();
    }

    @Override
    public int deleteAll() {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin(); // Group deletion execution into a single database block context

            // High performance bulk removal logic to bypass loading rows sequentially
            int deletedCount = em.createQuery("DELETE FROM ProductEntity").executeUpdate();

            tx.commit(); // Finalize clean slate state update execution loop
            return deletedCount; // Return number of entries removed
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    @Override
    public String getDataSourceType() {
        // Exact identity identifier string required by the Part C rules specification
        return "TRANSIENT H2 (In-Memory SQL)";
    }

    @Override
    public void close() {
        // Clean up open connections to avoid system context leaks during shutdown steps
        if (em != null && em.isOpen()) {
            em.close();
        }
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        System.out.println("Transient H2 connection pool closed cleanly.");
    }
}