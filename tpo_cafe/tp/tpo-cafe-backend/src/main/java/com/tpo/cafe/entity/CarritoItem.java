package com.tpo.cafe.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "carrito_items",
    uniqueConstraints = @UniqueConstraint(name="uk_carrito_producto", columnNames = {"id_carrito","id_producto"}))
public class CarritoItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "id_carrito")
    private Carrito carrito;

    @ManyToOne(optional = false) @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;
}
