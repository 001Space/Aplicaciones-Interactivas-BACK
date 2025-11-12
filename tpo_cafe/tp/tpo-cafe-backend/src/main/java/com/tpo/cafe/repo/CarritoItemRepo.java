package com.tpo.cafe.repo;

import com.tpo.cafe.entity.CarritoItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoItemRepo extends JpaRepository<CarritoItem, Long> { }
