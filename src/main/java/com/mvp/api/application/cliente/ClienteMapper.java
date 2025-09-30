package com.mvp.api.application.cliente;

import com.mvp.api.application.cliente.dto.ClienteRequest;
import com.mvp.api.application.cliente.dto.ClienteResponse;
import com.mvp.api.domain.cliente.Cliente;

public final class ClienteMapper {

    private ClienteMapper() {}

    public static Cliente toEntity(ClienteRequest req) {
        return Cliente.builder()
                .nome(req.nome())
                .telefone(req.telefone())
                .email(req.email())
                .build();
    }

    public static void merge(Cliente target, ClienteRequest req) {
        target.setNome(req.nome());
        target.setTelefone(req.telefone());
        target.setEmail(req.email());
    }

    public static ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(
                c.getId(),
                c.getNome(),
                c.getTelefone(),
                c.getEmail(),
                c.getCreatedAt()
        );
    }
}
