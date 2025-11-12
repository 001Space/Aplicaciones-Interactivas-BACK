package com.tpo.cafe.service;

import com.tpo.cafe.entity.Carrito;
import com.tpo.cafe.repo.CarritoRepo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarritoExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(CarritoExpiryJob.class);
    private final CarritoRepo carritoRepo;

    @Scheduled(fixedDelay = 60000)
    public void expireCarts() {
        List<Carrito> vencidos = carritoRepo.findAllByEstadoAndVenceEnBefore(Carrito.Estado.ACTIVO, Instant.now());
        for (Carrito c : vencidos) {
            c.setEstado(Carrito.Estado.EXPIRADO);
            carritoRepo.save(c);
            log.info("Carrito {} marcado como EXPIRADO", c.getId());
        }
    }
}
