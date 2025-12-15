package com.mvp.api.controller;

import com.mvp.api.application.usuario.UsuarioService;
import com.mvp.api.application.usuario.dto.UsuarioCadastroDTO;
import com.mvp.api.application.usuario.dto.UsuarioResponseDTO;
import com.mvp.api.application.usuario.dto.UsuarioUpdateDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Endpoints para gerenciamento de usuários internos")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/cadastro")
    @Operation(
            summary = "Cadastrar novo usuário interno",
            description = "Registra um novo usuário interno (coordenador, operador ou gestor) no sistema. " +
                    "Após o cadastro, o usuário pode fazer login imediatamente. " +
                    "Um email de confirmação será enviado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuário cadastrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"message\": \"Usuário cadastrado com sucesso! Você já pode fazer login.\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou email já cadastrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(name = "Email duplicado", value = "{\"error\": \"Este email já está cadastrado no sistema.\"}"),
                                    @ExampleObject(name = "Senhas diferentes", value = "{\"error\": \"As senhas informadas não são idênticas.\"}"),
                                    @ExampleObject(name = "Validação", value = "{\"error\": \"Dados inválidos\", \"fields\": {\"email\": \"Email inválido.\"}}")
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"error\": \"Erro interno do servidor. Tente novamente mais tarde.\"}")
                    )
            )
    })
    public ResponseEntity<Map<String, String>> cadastrar(@Valid @RequestBody UsuarioCadastroDTO dto) {
        usuarioService.cadastrar(dto);
        return ResponseEntity.status(201)
                .body(Map.of("message", "Usuário cadastrado com sucesso! Você já pode fazer login."));
    }

    @GetMapping
    @Operation(
            summary = "Listar todos os usuários",
            description = "Retorna a lista completa de usuários cadastrados no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de usuários retornada com sucesso")
    })
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{cpf}")
    @Operation(
            summary = "Buscar usuário por CPF",
            description = "Retorna os dados de um usuário específico pelo CPF"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Usuário não encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"error\": \"Usuário não encontrado com o CPF: 12345678901\"}")
                    )
            )
    })
    public ResponseEntity<UsuarioResponseDTO> buscarPorCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(usuarioService.buscarPorCpf(cpf));
    }

    @PutMapping("/{cpf}")
    @Operation(
            summary = "Atualizar usuário",
            description = "Atualiza os dados de um usuário existente. O CPF não pode ser alterado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou usuário não encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(name = "Usuário não encontrado", value = "{\"error\": \"Usuário não encontrado com o CPF: 12345678901\"}"),
                                    @ExampleObject(name = "Email duplicado", value = "{\"error\": \"Este email já está cadastrado no sistema.\"}")
                            }
                    )
            )
    })
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @PathVariable String cpf,
            @Valid @RequestBody UsuarioUpdateDTO dto) {
        return ResponseEntity.ok(usuarioService.atualizar(cpf, dto));
    }

    @DeleteMapping("/{cpf}")
    @Operation(
            summary = "Remover usuário",
            description = "Remove um usuário do sistema permanentemente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário removido com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"message\": \"Usuário removido com sucesso.\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Usuário não encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"error\": \"Usuário não encontrado com o CPF: 12345678901\"}")
                    )
            )
    })
    public ResponseEntity<Map<String, String>> remover(@PathVariable String cpf) {
        usuarioService.remover(cpf);
        return ResponseEntity.ok(Map.of("message", "Usuário removido com sucesso."));
    }
}