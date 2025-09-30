package com.mvp.api.application.cliente.dto;

import java.time.Instant;

public record ClienteResponse(
        Long id,
        String nome,
        String telefone,
        String email,
        Instant createdAt
) {}
