package com.mvp.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mvp.api.application.usuario.dto.UsuarioCadastroDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UsuarioControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCadastrarUsuarioComSucesso() throws Exception {
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("MinhaSenh@123")
                .confirmarSenha("MinhaSenh@123")
                .build();

        mockMvc.perform(post("/api/usuarios/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Usuário cadastrado com sucesso! Você já pode fazer login."));
    }

    @Test
    void deveRetornarErroQuandoSenhasDiferentes() throws Exception {
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("MinhaSenh@123")
                .confirmarSenha("SenhaDiferente123")
                .build();

        mockMvc.perform(post("/api/usuarios/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("As senhas informadas não são idênticas."));
    }

    @Test
    void deveRetornarErroQuandoEmailDuplicado() throws Exception {
        UsuarioCadastroDTO dto1 = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("MinhaSenh@123")
                .confirmarSenha("MinhaSenh@123")
                .build();

        UsuarioCadastroDTO dto2 = UsuarioCadastroDTO.builder()
                .cpf("98765432100")
                .nome("Maria Santos")
                .email("joao@email.com")
                .senha("OutraSenh@456")
                .confirmarSenha("OutraSenh@456")
                .build();

        mockMvc.perform(post("/api/usuarios/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/usuarios/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Este email já está cadastrado no sistema."));
    }

    @Test
    void deveRetornarErroQuandoCamposObrigatoriosVazios() throws Exception {
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("")
                .nome("")
                .email("")
                .senha("")
                .confirmarSenha("")
                .build();

        mockMvc.perform(post("/api/usuarios/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Dados inválidos"))
                .andExpect(jsonPath("$.fields.cpf").exists())
                .andExpect(jsonPath("$.fields.nome").exists())
                .andExpect(jsonPath("$.fields.email").exists())
                .andExpect(jsonPath("$.fields.senha").exists());
    }

    @Test
    void deveRetornarErroQuandoSenhaForaDosPadroes() throws Exception {
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("123")
                .confirmarSenha("123")
                .build();

        mockMvc.perform(post("/api/usuarios/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.senha").exists());
    }
}