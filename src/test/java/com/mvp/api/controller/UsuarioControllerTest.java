package com.mvp.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mvp.api.application.usuario.UsuarioService;
import com.mvp.api.application.usuario.dto.UsuarioCadastroDTO;
import com.mvp.api.application.usuario.dto.UsuarioResponseDTO;
import com.mvp.api.application.usuario.dto.UsuarioUpdateDTO;
import com.mvp.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private JwtService jwtService;

    @Test
    void deveCadastrarUsuarioComSucesso() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("Senha123")
                .confirmarSenha("Senha123")
                .build();

        willDoNothing().given(usuarioService).cadastrar(any(UsuarioCadastroDTO.class));

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Usuário cadastrado com sucesso! Você já pode fazer login."));
    }

    @Test
    void deveRejeitarCadastroComEmailDuplicado() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("Senha123")
                .confirmarSenha("Senha123")
                .build();

        willThrow(new IllegalArgumentException("Este email já está cadastrado no sistema."))
                .given(usuarioService).cadastrar(any(UsuarioCadastroDTO.class));

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComCpfDuplicado() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("Senha123")
                .confirmarSenha("Senha123")
                .build();

        willThrow(new IllegalArgumentException("Este CPF já está cadastrado no sistema."))
                .given(usuarioService).cadastrar(any(UsuarioCadastroDTO.class));

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComSenhasDiferentes() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("Senha123")
                .confirmarSenha("SenhaDiferente123")
                .build();

        willThrow(new IllegalArgumentException("As senhas informadas não são idênticas."))
                .given(usuarioService).cadastrar(any(UsuarioCadastroDTO.class));

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComCpfInvalido() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("123") // CPF inválido
                .nome("João Silva")
                .email("joao@email.com")
                .senha("Senha123")
                .confirmarSenha("Senha123")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComEmailInvalido() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("emailinvalido") // Email inválido
                .senha("Senha123")
                .confirmarSenha("Senha123")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComSenhaCurta() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("Sen1") // Senha muito curta
                .confirmarSenha("Sen1")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComSenhaSemLetraOuNumero() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("senhasemnum") // Senha sem número
                .confirmarSenha("senhasemnum")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComCamposObrigatoriosAusentes() throws Exception {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("") // Campo vazio
                .nome("")
                .email("")
                .senha("")
                .confirmarSenha("")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deveListarTodosOsUsuarios() throws Exception {
        // Arrange
        UsuarioResponseDTO usuario1 = UsuarioResponseDTO.builder()
                .cpf("11111111111")
                .nome("Usuario 1")
                .email("usuario1@email.com")
                .ativo(true)
                .dataCriacao(LocalDateTime.now())
                .build();

        UsuarioResponseDTO usuario2 = UsuarioResponseDTO.builder()
                .cpf("22222222222")
                .nome("Usuario 2")
                .email("usuario2@email.com")
                .ativo(true)
                .dataCriacao(LocalDateTime.now())
                .build();

        given(usuarioService.listarTodos()).willReturn(List.of(usuario1, usuario2));

        // Act & Assert
        mockMvc.perform(get("/api/usuarios")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    void deveBuscarUsuarioPorCpf() throws Exception {
        // Arrange
        String cpf = "12345678901";
        UsuarioResponseDTO usuario = UsuarioResponseDTO.builder()
                .cpf(cpf)
                .nome("João Silva")
                .email("joao@email.com")
                .ativo(true)
                .dataCriacao(LocalDateTime.now())
                .build();

        given(usuarioService.buscarPorCpf(cpf)).willReturn(usuario);

        // Act & Assert
        mockMvc.perform(get("/api/usuarios/{cpf}", cpf)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value(cpf))
                .andExpect(jsonPath("$.nome").value("João Silva"));
    }

    @Test
    @WithMockUser
    void deveRetornarErroQuandoUsuarioNaoEncontrado() throws Exception {
        // Arrange
        String cpf = "99999999999";
        given(usuarioService.buscarPorCpf(cpf))
                .willThrow(new IllegalArgumentException("Usuário não encontrado com o CPF: " + cpf));

        // Act & Assert
        mockMvc.perform(get("/api/usuarios/{cpf}", cpf)
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deveAtualizarUsuarioComSucesso() throws Exception {
        // Arrange
        String cpf = "12345678901";
        UsuarioUpdateDTO updateDTO = UsuarioUpdateDTO.builder()
                .nome("João Silva Santos")
                .email("joao.santos@email.com")
                .ativo(true)
                .build();

        UsuarioResponseDTO responseDTO = UsuarioResponseDTO.builder()
                .cpf(cpf)
                .nome("João Silva Santos")
                .email("joao.santos@email.com")
                .ativo(true)
                .dataCriacao(LocalDateTime.now())
                .build();

        given(usuarioService.atualizar(eq(cpf), any(UsuarioUpdateDTO.class))).willReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(put("/api/usuarios/{cpf}", cpf)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value(cpf))
                .andExpect(jsonPath("$.nome").value("João Silva Santos"));
    }

    @Test
    @WithMockUser
    void deveRemoverUsuarioComSucesso() throws Exception {
        // Arrange
        String cpf = "12345678901";
        willDoNothing().given(usuarioService).remover(cpf);

        // Act & Assert
        mockMvc.perform(delete("/api/usuarios/{cpf}", cpf)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usuário removido com sucesso."));
    }

    @Test
    @WithMockUser
    void deveRetornarErroAoRemoverUsuarioInexistente() throws Exception {
        // Arrange
        String cpf = "99999999999";
        willThrow(new IllegalArgumentException("Usuário não encontrado com o CPF: " + cpf))
                .given(usuarioService).remover(cpf);

        // Act & Assert
        mockMvc.perform(delete("/api/usuarios/{cpf}", cpf)
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }
}
