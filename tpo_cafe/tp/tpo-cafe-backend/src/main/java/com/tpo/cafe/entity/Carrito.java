package com.tpo.cafe.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Data
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "carritos")
public class Carrito {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @OneToMany(mappedBy = "carrito", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CarritoItem> items = new ArrayList<>();
    public enum Estado { ACTIVO, EXPIRADO, CHECKOUT, CANCELADO }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.ACTIVO;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private java.time.Instant creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private java.time.Instant actualizadoEn;

    @Column(name = "vence_en", nullable = false)
    private java.time.Instant venceEn;

    @PrePersist
    void prePersist() {
        java.time.Instant now = java.time.Instant.now();
        this.creadoEn = now;
        this.actualizadoEn = now;
        if (this.venceEn == null) this.venceEn = now.plusSeconds(3600);
        if (this.estado == null) this.estado = Estado.ACTIVO;
    }

    @PreUpdate
    void preUpdate() {
        this.actualizadoEn = java.time.Instant.now();
    }

    public boolean estaVencido() {
        return estado == Estado.EXPIRADO || java.time.Instant.now().isAfter(venceEn);
    }

}