package com.tpo.cafe.service;

import com.tpo.cafe.dto.CarritoDTO;
import com.tpo.cafe.dto.CheckoutResp;
import com.tpo.cafe.entity.*;
import com.tpo.cafe.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarritoService {

    @org.springframework.beans.factory.annotation.Value("${app.cart.ttl-minutes:60}")
    private long ttlMinutes;

    private final CarritoRepo carritoRepo;
    private final CarritoItemRepo itemRepo;
    private final UsuarioRepo usuarioRepo;
    private final ProductoService productoService;

    // ================================
    // Usuario actual desde SecurityContext
    // ================================
    private Usuario actual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Usuario u)) {
            throw new RuntimeException("Usuario no autenticado");
        }
        return (Usuario) auth.getPrincipal();
    }

    // ================================
    // Obtener o crear carrito activo
    // ================================
    private Carrito obtenerOCrear() {
        Usuario user = actual();

        // Traer carrito activo con items
        Carrito carrito = carritoRepo.findByUsuarioWithItems(user)
                .filter(c -> c.getEstado() != Carrito.Estado.EXPIRADO && Instant.now().isBefore(c.getVenceEn()))
                .orElse(null);

        if (carrito == null) {
            // Crear uno nuevo
            carrito = Carrito.builder()
                    .usuario(user)
                    .estado(Carrito.Estado.ACTIVO)
                    .venceEn(Instant.now().plusSeconds(ttlMinutes * 60))
                    .items(new ArrayList<>())
                    .build();
            carrito = carritoRepo.save(carrito);
        }

        return carrito;
    }

    // ================================
    // Verificar si carrito venció
    // ================================
    private void assertNoVencido(Carrito c) {
        if (c.getEstado() == Carrito.Estado.EXPIRADO || Instant.now().isAfter(c.getVenceEn())) {
            c.setEstado(Carrito.Estado.EXPIRADO);
            carritoRepo.save(c);
            throw new IllegalStateException("El carrito está vencido.");
        }
    }

    // ================================
    // Renovar TTL
    // ================================
    private void renovarTTL(Carrito c) {
        c.setVenceEn(Instant.now().plusSeconds(ttlMinutes * 60));
    }

    // ================================
    // Obtener carrito actual
    // ================================
    @Transactional(readOnly = true)
    public CarritoDTO obtenerActual() {
        Carrito c = obtenerOCrear();
        assertNoVencido(c);
        renovarTTL(c);
        carritoRepo.save(c);
        return toDTO(c);
    }

    // ================================
    // Agregar item
    // ================================
    @Transactional
    public CarritoDTO agregarItem(Long productoId, Integer cantidad) {
        Carrito c = obtenerOCrear();
        assertNoVencido(c);
        renovarTTL(c);

        Producto p = productoService.getByIdOrThrow(productoId);
        if (p.getStock() < cantidad) throw new RuntimeException("Stock insuficiente");

        // Inicializar items si es null
        if (c.getItems() == null) c.setItems(new ArrayList<>());

        // Buscar item existente o crear uno nuevo
        CarritoItem item = c.getItems().stream()
                .filter(i -> i.getProducto().getId().equals(productoId))
                .findFirst()
                .orElseGet(() -> {
                    CarritoItem ni = CarritoItem.builder()
                            .carrito(c)
                            .producto(p)
                            .cantidad(0)
                            .build();
                    c.getItems().add(ni);
                    return ni;
                });

        item.setCantidad(item.getCantidad() + cantidad);

        carritoRepo.save(c);
        return toDTO(c);
    }

    // ================================
    // Cambiar cantidad de un item
    // ================================
    @Transactional
    public CarritoDTO cambiarCantidad(Long itemId, Integer cantidad) {
        Carrito c = obtenerOCrear();
        assertNoVencido(c);
        renovarTTL(c);

        CarritoItem item = c.getItems().stream()
                .filter(i -> i.getId() != null && i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item no existe o fue eliminado"));

        if (item.getProducto().getStock() < cantidad)
            throw new RuntimeException("Stock insuficiente");

        item.setCantidad(cantidad);
        carritoRepo.save(c);
        return toDTO(c);
    }

    // ================================
    // Quitar item
    // ================================
    @Transactional
    public CarritoDTO quitar(Long itemId) {
        Carrito c = obtenerOCrear();
        assertNoVencido(c);
        renovarTTL(c);

        CarritoItem item = c.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item no existe"));

        c.getItems().remove(item);
        itemRepo.delete(item);

        carritoRepo.save(c);
        return toDTO(c);
    }

    // ================================
    // Checkout
    // ================================
    @Transactional
    public CheckoutResp checkout() {
        Carrito c = obtenerOCrear();
        assertNoVencido(c);

        c.getItems().forEach(i -> {
            Producto p = i.getProducto();
            if (p.getStock() < i.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para " + p.getNombre());
            }
            p.setStock(p.getStock() - i.getCantidad());
        });

        double total = c.getItems().stream()
                .mapToDouble(i -> precioConDesc(i.getProducto()) * i.getCantidad())
                .sum();

        c.getItems().clear();
        c.setEstado(Carrito.Estado.CHECKOUT);
        carritoRepo.save(c);

        return new CheckoutResp("Checkout OK", total);
    }

    // ================================
    // Calcular precio con descuento
    // ================================
    private double precioConDesc(Producto p) {
        return p.getDescuento() != null ? p.getPrecio() * (1 - p.getDescuento() / 100.0) : p.getPrecio();
    }

    // ================================
    // Mapper a DTO
    // ================================
    private CarritoDTO toDTO(Carrito c) {
        var items = c.getItems().stream().map(i ->
                new CarritoDTO.Item(
                        i.getId(),
                        i.getProducto().getId(),
                        i.getProducto().getNombre(),
                        i.getCantidad(),
                        precioConDesc(i.getProducto()),
                        precioConDesc(i.getProducto()) * i.getCantidad()
                )
        ).collect(Collectors.toList());
        double total = items.stream().mapToDouble(CarritoDTO.Item::subtotal).sum();
        return new CarritoDTO(c.getId(), items, total);
    }
}
