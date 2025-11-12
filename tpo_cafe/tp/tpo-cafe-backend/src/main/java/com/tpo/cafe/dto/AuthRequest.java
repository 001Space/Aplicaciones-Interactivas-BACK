package com.tpo.cafe.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @NotBlank String usuario,
        @NotBlank String contrasenia
) { }
