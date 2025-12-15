package com.mvp.api.application.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados de resposta do usuário")
public class UsuarioResponseDTO {

    @Schema(description = "CPF do usuário", example = "12345678901")
    private String cpf;

    @Schema(description = "Nome completo do usuário", example = "João Silva")
    private String nome;

    @Schema(description = "Email do usuário", example = "joao.silva@empresa.com")
    private String email;

    @Schema(description = "Status do usuário", example = "true")
    private Boolean ativo;

    @Schema(description = "Data de criação do cadastro", example = "2025-12-04T19:30:00")
    private LocalDateTime dataCriacao;
}
