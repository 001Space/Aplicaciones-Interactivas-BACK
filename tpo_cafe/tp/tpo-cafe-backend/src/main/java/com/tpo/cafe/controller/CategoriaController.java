package com.tpo.cafe.controller;

import com.tpo.cafe.dto.CategoriaRequest;
import com.tpo.cafe.dto.CategoriaResponse;
import com.tpo.cafe.entity.Categoria;
import com.tpo.cafe.repo.CategoriaRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaRepo categoriaRepo;

    @GetMapping
    public List<CategoriaResponse> listar() {
        return categoriaRepo.findAll().stream()
                .map(c -> new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion()))
                .toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<CategoriaResponse> crear(@RequestBody CategoriaRequest req) {
        Categoria c = new Categoria();
        c.setNombre(req.nombre());
        c.setDescripcion(req.descripcion());
        categoriaRepo.save(c);
        return ResponseEntity.ok(new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('VENDEDOR')")
    public ResponseEntity<CategoriaResponse> editar(@PathVariable Long id, @RequestBody CategoriaRequest req) {
        return categoriaRepo.findById(id)
                .map(c -> {
                    c.setNombre(req.nombre());
                    c.setDescripcion(req.descripcion());
                    categoriaRepo.save(c);
                    return ResponseEntity.ok(new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion()));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
