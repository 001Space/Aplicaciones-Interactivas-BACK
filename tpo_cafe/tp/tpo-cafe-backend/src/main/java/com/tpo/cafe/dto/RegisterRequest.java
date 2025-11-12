package com.tpo.cafe.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank String usuario,
        @NotBlank @Email String email,
        @NotBlank String contrasenia,
        @NotBlank String nombre,
        @NotBlank String apellido,
        @NotBlank String rol
) { }
