package com.tpo.cafe.dto;

public record ProductoDTO(
        Long id,
        String nombre,
        String descripcion,
        Double precio,
        Double precioConDescuento,
        Integer stock,
        Long categoriaId,
        String categoriaNombre,
        String imagenUrl
) { }
