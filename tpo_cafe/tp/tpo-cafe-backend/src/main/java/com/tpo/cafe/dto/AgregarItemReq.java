package com.tpo.cafe.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AgregarItemReq(
        @NotNull Long productoId,
        @NotNull @Min(1) Integer cantidad
) { }
