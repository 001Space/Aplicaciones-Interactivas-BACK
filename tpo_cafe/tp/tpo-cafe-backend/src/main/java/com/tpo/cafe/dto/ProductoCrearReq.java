package com.tpo.cafe.dto;

import jakarta.validation.constraints.*;

public record ProductoCrearReq(
        @NotBlank String nombre,
        String descripcion,
        @NotNull @Positive Double precio,
        @NotNull @Min(0) Integer stock,
        @NotNull Long categoriaId,
        Double descuento,
        String imagenUrl
) { }
