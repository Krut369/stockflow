package io.github.krut369.stockflow.product;

import java.math.BigDecimal;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySkuIgnoreCase(String sku);

    Optional<Product> findBySkuIgnoreCase(String sku);

    boolean existsByCategoryId(Long categoryId);

    /** Locks the row so two people moving the same stock at once cannot both pass the availability check. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select p from Product p
            where (:search is null
                   or lower(p.name) like lower(concat('%', cast(:search as string), '%'))
                   or lower(p.sku) like lower(concat('%', cast(:search as string), '%')))
              and (:categoryId is null or p.category.id = :categoryId)
              and (:lowStock = false or p.quantity <= p.reorderLevel)
            """)
    Page<Product> search(@Param("search") String search, @Param("categoryId") Long categoryId,
                         @Param("lowStock") boolean lowStock, Pageable pageable);

    @Query("select count(p) from Product p where p.quantity <= p.reorderLevel")
    long countLowStock();

    @Query("select coalesce(sum(p.quantity), 0) from Product p")
    long totalUnits();

    @Query("select coalesce(sum(p.unitPrice * p.quantity), 0) from Product p")
    BigDecimal inventoryValue();
}
