package com.tpo.cafe.repo;

import com.tpo.cafe.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductoRepo extends JpaRepository<Producto, Long> {

    @Query("""
        SELECT p FROM Producto p
        WHERE p.stock > 0
          AND (:catId IS NULL OR p.categoria.id = :catId)
          AND (:q IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<Producto> buscarConStock(@Param("catId") Long catId,
                                  @Param("q") String q,
                                  Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> findByIdForUpdate(@Param("id") Long id);

    
}
