package com.tpo.cafe.repo;

import com.tpo.cafe.entity.Carrito;
import com.tpo.cafe.entity.Carrito.Estado;
import com.tpo.cafe.entity.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CarritoRepo extends JpaRepository<Carrito, Long> {

    Optional<Carrito> findByUsuario(Usuario usuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Carrito c WHERE c.id = :id")
    Optional<Carrito> findByIdForUpdate(@Param("id") Long id);

    List<Carrito> findAllByEstadoAndVenceEnBefore(Estado estado, Instant antesDe);

     // Traer carrito activo de un usuario con items (JOIN FETCH)
    @Query("SELECT c FROM Carrito c LEFT JOIN FETCH c.items WHERE c.usuario = :usuario AND c.estado = 'ACTIVO'")
    Optional<Carrito> findByUsuarioWithItems(Usuario usuario);



}
