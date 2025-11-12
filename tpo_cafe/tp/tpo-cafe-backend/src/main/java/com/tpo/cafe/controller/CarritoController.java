package com.tpo.cafe.controller;

import com.tpo.cafe.dto.*;
import com.tpo.cafe.service.CarritoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService service;

    @GetMapping
    public ResponseEntity<CarritoDTO> ver() {
        return ResponseEntity.ok(service.obtenerActual());
    }

    @PostMapping("/items")
    public ResponseEntity<CarritoDTO> agregar(@Valid @RequestBody AgregarItemReq req) {
        return ResponseEntity.ok(service.agregarItem(req.productoId(), req.cantidad()));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CarritoDTO> cambiar(@PathVariable Long itemId, @Valid @RequestBody CambiarCantidadReq req) {
        return ResponseEntity.ok(service.cambiarCantidad(itemId, req.cantidad()));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CarritoDTO> quitar(@PathVariable Long itemId) {
        return ResponseEntity.ok(service.quitar(itemId));
    }

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResp> checkout() {
        return ResponseEntity.ok(service.checkout());
    }
}
