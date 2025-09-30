package com.mvp.api.application.cliente.dto;

import jakarta.validation.constraints.*;

public record ClienteRequest(
        @NotBlank
        @Size(max = 120)
        String nome,

        @Size(max = 20)
        String telefone,

        @Email
        @Size(max = 120)
        String email
) {}