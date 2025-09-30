package com.mvp.api.web.cliente;

import com.mvp.api.application.cliente.ClienteService;
import com.mvp.api.application.cliente.dto.ClienteRequest;
import com.mvp.api.application.cliente.dto.ClienteResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;

    @PostMapping
    public ResponseEntity<ClienteResponse> create(
            @Valid @RequestBody ClienteRequest req,
            UriComponentsBuilder uriBuilder) {

        var created = service.create(req);
        var location = uriBuilder.path("/api/clientes/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ClienteResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping
    public Page<ClienteResponse> list(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @RequestParam(required = false, defaultValue = "id,desc") String sort) {

        Sort sortObj = Sort.by(
                sort.contains(",") ? Sort.Order.by(sort.split(",")[0]).with(
                        "asc".equalsIgnoreCase(sort.split(",")[1]) ? Sort.Direction.ASC : Sort.Direction.DESC
                ) : Sort.Order.desc("id")
        );
        Pageable pageable = PageRequest.of(page, size, sortObj);
        return service.search(q, pageable);
    }

    @PutMapping("/{id}")
    public ClienteResponse update(@PathVariable Long id, @Valid @RequestBody ClienteRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
