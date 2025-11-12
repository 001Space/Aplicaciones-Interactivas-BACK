package com.tpo.cafe.controller;

import com.tpo.cafe.dto.*;
import com.tpo.cafe.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService service;

    @GetMapping
    public ResponseEntity<Page<ProductoDTO>> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 12) Pageable pageable
    ) {
        return ResponseEntity.ok(service.buscarSoloConStock(categoriaId, q, pageable));
    }

    @PreAuthorize("hasRole('VENDEDOR')")
    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoCrearReq req, Principal p) {
        return ResponseEntity.ok(service.crear(req, p.getName()));
    }

    @PreAuthorize("hasRole('VENDEDOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoDTO> editar(@PathVariable Long id, @Valid @RequestBody ProductoEditarReq req, Principal p) {
        return ResponseEntity.ok(service.editar(id, req, p.getName()));
    }

    @PreAuthorize("hasRole('VENDEDOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Principal p) {
        service.eliminar(id, p.getName());
        return ResponseEntity.noContent().build();
    }
}
