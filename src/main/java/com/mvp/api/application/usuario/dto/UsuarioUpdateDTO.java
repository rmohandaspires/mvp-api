package com.mvp.api.application.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para atualização de usuário")
public class UsuarioUpdateDTO {

    @Schema(description = "Nome completo do usuário", example = "João Silva Santos")
    @NotBlank(message = "Nome completo é obrigatório.")
    private String nome;

    @Schema(description = "Email do usuário", example = "joao.santos@empresa.com")
    @NotBlank(message = "Email é obrigatório.")
    @Email(message = "Email inválido.")
    private String email;

    @Schema(description = "Status do usuário", example = "true")
    private Boolean ativo;
}
