package com.tpo.cafe.service;

import com.tpo.cafe.dto.ProductoCrearReq;
import com.tpo.cafe.dto.ProductoDTO;
import com.tpo.cafe.dto.ProductoEditarReq;
import com.tpo.cafe.entity.Categoria;
import com.tpo.cafe.entity.Producto;
import com.tpo.cafe.entity.Usuario;
import com.tpo.cafe.repo.CategoriaRepo;
import com.tpo.cafe.repo.ProductoRepo;
import com.tpo.cafe.repo.UsuarioRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {
    private final ProductoRepo productoRepo;
    private final CategoriaRepo categoriaRepo;
    private final UsuarioRepo usuarioRepo;

    @Transactional(readOnly = true)
    public Page<ProductoDTO> listar(Long catId, String q, Pageable pageable) {
        return productoRepo.buscarConStock(catId, q, pageable).map(this::toDTO);
    }

    @Transactional
    public ProductoDTO crear(ProductoCrearReq req, String vendedorUsuario) {
        Usuario vendedor = usuarioRepo.findByUsuario(vendedorUsuario)
                .orElseThrow(() -> new RuntimeException("Vendedor no existe"));
        Categoria cat = categoriaRepo.findById(req.categoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no existe"));

        Producto p = Producto.builder()
                .nombre(req.nombre())
                .descripcion(req.descripcion())
                .precio(req.precio())
                .stock(req.stock())
                .categoria(cat)
                .vendedor(vendedor)
                .descuento(req.descuento())
                .imagenUrl(req.imagenUrl()) 
                .build();

        productoRepo.save(p);
        return toDTO(p);
    }

    @Transactional
    public ProductoDTO editar(Long id, ProductoEditarReq req, String vendedorUsuario) {
        Producto p = productoRepo.findById(id).orElseThrow(() -> new RuntimeException("Producto no existe"));
        if (!p.getVendedor().getUsuario().equals(vendedorUsuario)) throw new RuntimeException("No es dueño del producto");

        if (req.nombre() != null) p.setNombre(req.nombre());
        if (req.descripcion() != null) p.setDescripcion(req.descripcion());
        if (req.precio() != null) p.setPrecio(req.precio());
        if (req.stock() != null) p.setStock(req.stock());
        if (req.descuento() != null) p.setDescuento(req.descuento());
        if (req.imagenUrl() != null) p.setImagenUrl(req.imagenUrl());
        if (req.categoriaId() != null) {
            Categoria cat = categoriaRepo.findById(req.categoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoría no existe"));
            p.setCategoria(cat);
        }
        return toDTO(p);
    }

    @Transactional
    public void eliminar(Long id, String vendedorUsuario) {
        Producto p = productoRepo.findById(id).orElseThrow(() -> new RuntimeException("Producto no existe"));
        if (!p.getVendedor().getUsuario().equals(vendedorUsuario)) throw new RuntimeException("No es dueño del producto");
        productoRepo.delete(p);
    }

    public Producto getByIdOrThrow(Long id) {
        return productoRepo.findById(id).orElseThrow(() -> new RuntimeException("Producto no existe"));
    }

    @Transactional(readOnly = true)
    public ProductoDTO toDTO(Producto p) {
        Double precioConDesc = p.getDescuento() != null ? p.getPrecio() * (1 - p.getDescuento()/100.0) : p.getPrecio();
        return new ProductoDTO(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                precioConDesc,
                p.getStock(),
                p.getCategoria() != null ? p.getCategoria().getId() : null,
                p.getCategoria() != null ? p.getCategoria().getNombre() : null,
                p.getImagenUrl()
        );
    }

    @Transactional(readOnly = true)
    public Page<ProductoDTO> buscarSoloConStock(Long catId, String q, Pageable pageable) {  
        return productoRepo.buscarConStock(catId, q, pageable).map(this::toDTO);
    }

}
