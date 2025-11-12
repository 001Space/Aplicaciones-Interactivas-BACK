package com.tpo.cafe.repo;

import com.tpo.cafe.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategoriaRepo extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findByNombre(String nombre);
}
