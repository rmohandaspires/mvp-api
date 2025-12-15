package com.mvp.api.domain.usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @Column(nullable = false, unique = true, length = 11)
    @NotBlank(message = "CPF é obrigatório.")
    private String cpf;

    @Column(nullable = false)
    @NotBlank(message = "Nome é obrigatório.")
    private String nome;

    @Column(nullable = false, unique = true)
    @Email(message = "Email inválido.")
    @NotBlank(message = "Email é obrigatório.")
    private String email;

    @Column(nullable = false)
    @NotBlank(message = "Senha é obrigatória.")
    @Length(min = 8, message = "A senha deve ter no mínimo 8 caracteres.")
    private String senha;

    @Builder.Default
    @Column(nullable = false)
    private Boolean ativo = true;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();
}
