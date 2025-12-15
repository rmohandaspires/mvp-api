package com.mvp.api.application.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para cadastro de usuário interno")
public class UsuarioCadastroDTO {

    @Schema(description = "CPF do usuário (somente números)", example = "12345678901", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "CPF é obrigatório.")
    @Size(min = 11, max = 11, message = "CPF deve conter 11 caracteres.")
    private String cpf;

    @Schema(description = "Nome completo do usuário", example = "João Silva", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Nome completo é obrigatório.")
    private String nome;

    @Schema(description = "Email do usuário", example = "joao.silva@empresa.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Email é obrigatório.")
    @Email(message = "Email inválido.")
    private String email;

    @Schema(description = "Senha (mínimo 8 caracteres, deve conter letra e número)", example = "Senha123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Senha é obrigatória.")
    @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "A senha deve conter pelo menos uma letra e um número.")
    private String senha;

    @Schema(description = "Confirmação da senha (deve ser idêntica à senha)", example = "Senha123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Confirmação de senha é obrigatória.")
    private String confirmarSenha;
}