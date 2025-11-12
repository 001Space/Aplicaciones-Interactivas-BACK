package com.tpo.cafe.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "productos")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private String nombre;
    @Column(columnDefinition = "TEXT") private String descripcion;
    @Column(nullable = false) private Double precio;
    @Column(nullable = false) private Integer stock;

    @ManyToOne(optional = false) @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    @ManyToOne(optional = false) @JoinColumn(name = "id_vendedor")
    private Usuario vendedor;

    private Double descuento;

    @Column(name = "imagen_url", length = 512)
    private String imagenUrl;

}