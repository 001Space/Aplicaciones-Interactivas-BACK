package com.tpo.cafe.dto;

import java.util.List;

public record CarritoDTO(
        Long id,
        List<Item> items,
        Double total
) {
    public record Item(Long itemId, Long productoId, String nombre, Integer cantidad, Double precioUnitario, Double subtotal){}
}
