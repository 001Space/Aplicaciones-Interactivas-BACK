package com.tpo.cafe.dto;

import jakarta.validation.constraints.*;

public record ProductoEditarReq(
        String nombre,
        String descripcion,
        @Positive Double precio,
        @Min(0) Integer stock,
        Long categoriaId,
        Double descuento,
        String imagenUrl
) { }
