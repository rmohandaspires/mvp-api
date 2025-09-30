package com.mvp.api.application.cliente;

import com.mvp.api.application.cliente.dto.ClienteRequest;
import com.mvp.api.application.cliente.dto.ClienteResponse;
import com.mvp.api.domain.cliente.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repository;

    @Transactional
    public ClienteResponse create(ClienteRequest req) {
        var entity = ClienteMapper.toEntity(req);
        return ClienteMapper.toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public ClienteResponse findById(Long id) {
        var c = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
        return ClienteMapper.toResponse(c);
    }

    @Transactional
    public ClienteResponse update(Long id, ClienteRequest req) {
        var c = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
        ClienteMapper.merge(c, req);
        return ClienteMapper.toResponse(repository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Cliente não encontrado");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> search(String q, Pageable pageable) {
        return repository.search(q, pageable)
                .map(ClienteMapper::toResponse);
    }
}
