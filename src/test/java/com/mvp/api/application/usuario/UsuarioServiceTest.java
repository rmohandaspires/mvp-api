package com.mvp.api.application.usuario;

import com.mvp.api.application.email.EmailService;
import com.mvp.api.application.usuario.dto.UsuarioCadastroDTO;
import com.mvp.api.application.usuario.dto.UsuarioResponseDTO;
import com.mvp.api.application.usuario.dto.UsuarioUpdateDTO;
import com.mvp.api.domain.usuario.Usuario;
import com.mvp.api.domain.usuario.UsuarioRepository;
import com.mvp.api.user.Role;
import com.mvp.api.user.RoleName;
import com.mvp.api.user.RoleRepository;
import com.mvp.api.user.User;
import com.mvp.api.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @InjectMocks
    private UsuarioService usuarioService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @Mock
    private UsuarioMapper usuarioMapper;

    @Test
    void deveCadastrarUsuarioComSucesso() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("MinhaSenh@123")
                .confirmarSenha("MinhaSenh@123")
                .build();
        
        Role roleUser = new Role();
        roleUser.setName(RoleName.ROLE_USER);
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(false);
        given(usuarioRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(userRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(passwordEncoder.encode(dto.getSenha())).willReturn("senhaCriptografada123");
        given(roleRepository.findByName(RoleName.ROLE_USER)).willReturn(Optional.of(roleUser));
        
        try {
            willDoNothing().given(emailService).sendConfirmationEmail(anyString(), anyString());
        } catch (Exception e) {
            // Expected
        }
        
        // Act
        usuarioService.cadastrar(dto);
        
        // Assert
        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        then(usuarioRepository).should().save(usuarioCaptor.capture());
        
        Usuario usuarioSalvo = usuarioCaptor.getValue();
        assertThat(usuarioSalvo.getCpf()).isEqualTo("12345678901");
        assertThat(usuarioSalvo.getNome()).isEqualTo("João Silva");
        assertThat(usuarioSalvo.getEmail()).isEqualTo("joao@email.com");
        assertThat(usuarioSalvo.getSenha()).isEqualTo("senhaCriptografada123");
        assertThat(usuarioSalvo.getAtivo()).isTrue();
        
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        then(userRepository).should().save(userCaptor.capture());
        
        User userSalvo = userCaptor.getValue();
        assertThat(userSalvo.getUsername()).isEqualTo("joao@email.com");
        assertThat(userSalvo.getEmail()).isEqualTo("joao@email.com");
        assertThat(userSalvo.getPassword()).isEqualTo("senhaCriptografada123");
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaExistir() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("MinhaSenh@123")
                .confirmarSenha("MinhaSenh@123")
                .build();
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(false);
        given(usuarioRepository.existsByEmail(dto.getEmail())).willReturn(true);
        
        // Act & Assert
        assertThatThrownBy(() -> usuarioService.cadastrar(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Este email já está cadastrado no sistema.");
        
        then(usuarioRepository).should(never()).save(any(Usuario.class));
        then(userRepository).should(never()).save(any(User.class));
        then(passwordEncoder).should(never()).encode(anyString());
    }

    @Test
    void deveLancarExcecaoQuandoCpfJaExistir() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("MinhaSenh@123")
                .confirmarSenha("MinhaSenh@123")
                .build();
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(true);
        
        // Act & Assert
        assertThatThrownBy(() -> usuarioService.cadastrar(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Este CPF já está cadastrado no sistema.");
        
        then(usuarioRepository).should(never()).save(any(Usuario.class));
        then(userRepository).should(never()).save(any(User.class));
        then(passwordEncoder).should(never()).encode(anyString());
    }

    @Test
    void deveLancarExcecaoQuandoSenhasNaoConferem() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("12345678901")
                .nome("João Silva")
                .email("joao@email.com")
                .senha("MinhaSenh@123")
                .confirmarSenha("SenhaDiferente123")
                .build();
        
        // Act & Assert
        assertThatThrownBy(() -> usuarioService.cadastrar(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("As senhas informadas não são idênticas.");
        
        then(usuarioRepository).should(never()).existsById(anyString());
        then(usuarioRepository).should(never()).save(any(Usuario.class));
        then(userRepository).should(never()).save(any(User.class));
    }

    @Test
    void deveValidarCriptografiaDaSenha() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("98765432100")
                .nome("Maria Santos")
                .email("maria@email.com")
                .senha("SenhaForte123")
                .confirmarSenha("SenhaForte123")
                .build();
        
        String senhaCriptografada = "$2a$10$encrypted.password.hash";
        Role roleUser = new Role();
        roleUser.setName(RoleName.ROLE_USER);
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(false);
        given(usuarioRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(userRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(passwordEncoder.encode(dto.getSenha())).willReturn(senhaCriptografada);
        given(roleRepository.findByName(RoleName.ROLE_USER)).willReturn(Optional.of(roleUser));
        
        // Act
        usuarioService.cadastrar(dto);
        
        // Assert
        then(passwordEncoder).should().encode("SenhaForte123");
        
        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        then(usuarioRepository).should().save(usuarioCaptor.capture());
        
        Usuario usuarioSalvo = usuarioCaptor.getValue();
        assertThat(usuarioSalvo.getSenha()).isEqualTo(senhaCriptografada);
        assertThat(usuarioSalvo.getSenha()).isNotEqualTo(dto.getSenha());
    }

    @Test
    void deveDefinirUsuarioComoAtivoAoCadastrar() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("11122233344")
                .nome("Pedro Oliveira")
                .email("pedro@email.com")
                .senha("Password123")
                .confirmarSenha("Password123")
                .build();
        
        Role roleUser = new Role();
        roleUser.setName(RoleName.ROLE_USER);
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(false);
        given(usuarioRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(userRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(passwordEncoder.encode(dto.getSenha())).willReturn("senhaEncriptada");
        given(roleRepository.findByName(RoleName.ROLE_USER)).willReturn(Optional.of(roleUser));
        
        // Act
        usuarioService.cadastrar(dto);
        
        // Assert
        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        then(usuarioRepository).should().save(usuarioCaptor.capture());
        
        Usuario usuarioSalvo = usuarioCaptor.getValue();
        assertThat(usuarioSalvo.getAtivo()).isTrue();
    }

    @Test
    void deveValidarCpfAoCadastrarUsuario() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("55566677788")
                .nome("Ana Costa")
                .email("ana@email.com")
                .senha("ValidPass123")
                .confirmarSenha("ValidPass123")
                .build();
        
        Role roleUser = new Role();
        roleUser.setName(RoleName.ROLE_USER);
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(false);
        given(usuarioRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(userRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(passwordEncoder.encode(dto.getSenha())).willReturn("senhaHash");
        given(roleRepository.findByName(RoleName.ROLE_USER)).willReturn(Optional.of(roleUser));
        
        // Act
        usuarioService.cadastrar(dto);
        
        // Assert
        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        then(usuarioRepository).should().save(usuarioCaptor.capture());
        
        Usuario usuarioSalvo = usuarioCaptor.getValue();
        assertThat(usuarioSalvo.getCpf()).isEqualTo("55566677788");
        assertThat(usuarioSalvo.getCpf()).hasSize(11);
    }

    @Test
    void deveLancarExcecaoQuandoRepositorioFalhar() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("99988877766")
                .nome("Carlos Silva")
                .email("carlos@email.com")
                .senha("StrongPass123")
                .confirmarSenha("StrongPass123")
                .build();
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(false);
        given(usuarioRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(userRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(passwordEncoder.encode(dto.getSenha())).willReturn("senhaEncoded");
        given(usuarioRepository.save(any(Usuario.class))).willThrow(new RuntimeException("Erro de conexão com banco"));
        
        // Act & Assert
        assertThatThrownBy(() -> usuarioService.cadastrar(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Erro de conexão com banco");
        
        then(passwordEncoder).should().encode(dto.getSenha());
        then(usuarioRepository).should().save(any(Usuario.class));
    }

    @Test
    void deveContinuarCadastroMesmoComFalhaNoEnvioDeEmail() {
        // Arrange
        UsuarioCadastroDTO dto = UsuarioCadastroDTO.builder()
                .cpf("11111111111")
                .nome("Teste Email")
                .email("teste@email.com")
                .senha("Senha123")
                .confirmarSenha("Senha123")
                .build();
        
        Role roleUser = new Role();
        roleUser.setName(RoleName.ROLE_USER);
        
        given(usuarioRepository.existsById(dto.getCpf())).willReturn(false);
        given(usuarioRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(userRepository.existsByEmail(dto.getEmail())).willReturn(false);
        given(passwordEncoder.encode(dto.getSenha())).willReturn("senhaHash");
        given(roleRepository.findByName(RoleName.ROLE_USER)).willReturn(Optional.of(roleUser));
        
        try {
            doThrow(new RuntimeException("Falha no envio de email"))
                    .when(emailService).sendConfirmationEmail(dto.getEmail(), dto.getNome());
        } catch (Exception e) {
            // Expected
        }
        
        // Act - não deve lançar exceção
        usuarioService.cadastrar(dto);
        
        // Assert
        then(usuarioRepository).should().save(any(Usuario.class));
        then(userRepository).should().save(any(User.class));
    }

    @Test
    void deveListarTodosOsUsuarios() {
        // Arrange
        Usuario usuario1 = Usuario.builder()
                .cpf("11111111111")
                .nome("Usuario 1")
                .email("usuario1@email.com")
                .ativo(true)
                .build();
        
        Usuario usuario2 = Usuario.builder()
                .cpf("22222222222")
                .nome("Usuario 2")
                .email("usuario2@email.com")
                .ativo(true)
                .build();
        
        given(usuarioRepository.findAll()).willReturn(java.util.List.of(usuario1, usuario2));
        given(usuarioMapper.toResponse(any(Usuario.class))).willReturn(new UsuarioResponseDTO());
        
        // Act
        var resultado = usuarioService.listarTodos();
        
        // Assert
        assertThat(resultado).hasSize(2);
        then(usuarioRepository).should().findAll();
        then(usuarioMapper).should(times(2)).toResponse(any(Usuario.class));
    }

    @Test
    void deveBuscarUsuarioPorCpf() {
        // Arrange
        String cpf = "12345678901";
        Usuario usuario = Usuario.builder()
                .cpf(cpf)
                .nome("João Silva")
                .email("joao@email.com")
                .ativo(true)
                .build();
        
        UsuarioResponseDTO responseDTO = UsuarioResponseDTO.builder()
                .cpf(cpf)
                .nome("João Silva")
                .email("joao@email.com")
                .ativo(true)
                .build();
        
        given(usuarioRepository.findById(cpf)).willReturn(Optional.of(usuario));
        given(usuarioMapper.toResponse(usuario)).willReturn(responseDTO);
        
        // Act
        UsuarioResponseDTO resultado = usuarioService.buscarPorCpf(cpf);
        
        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getCpf()).isEqualTo(cpf);
        then(usuarioRepository).should().findById(cpf);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontrado() {
        // Arrange
        String cpf = "99999999999";
        given(usuarioRepository.findById(cpf)).willReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> usuarioService.buscarPorCpf(cpf))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuário não encontrado com o CPF: " + cpf);
    }

    @Test
    void deveAtualizarUsuarioComSucesso() {
        // Arrange
        String cpf = "12345678901";
        Usuario usuarioExistente = Usuario.builder()
                .cpf(cpf)
                .nome("João Silva")
                .email("joao@email.com")
                .ativo(true)
                .build();
        
        UsuarioUpdateDTO updateDTO = UsuarioUpdateDTO.builder()
                .nome("João Silva Santos")
                .email("joao.santos@email.com")
                .ativo(true)
                .build();
        
        User user = User.builder()
                .email("joao@email.com")
                .username("joao@email.com")
                .build();
        
        given(usuarioRepository.findById(cpf)).willReturn(Optional.of(usuarioExistente));
        given(usuarioRepository.existsByEmail(updateDTO.getEmail())).willReturn(false);
        given(userRepository.existsByEmail(updateDTO.getEmail())).willReturn(false);
        given(userRepository.findByEmail(anyString())).willReturn(Optional.of(user));
        given(usuarioRepository.save(any(Usuario.class))).willReturn(usuarioExistente);
        given(usuarioMapper.toResponse(any(Usuario.class))).willReturn(new UsuarioResponseDTO());
        
        // Act
        usuarioService.atualizar(cpf, updateDTO);
        
        // Assert
        then(usuarioRepository).should().save(any(Usuario.class));
        then(userRepository).should().save(any(User.class));
    }

    @Test
    void deveLancarExcecaoAoAtualizarComEmailDuplicado() {
        // Arrange
        String cpf = "12345678901";
        Usuario usuarioExistente = Usuario.builder()
                .cpf(cpf)
                .nome("João Silva")
                .email("joao@email.com")
                .ativo(true)
                .build();
        
        UsuarioUpdateDTO updateDTO = UsuarioUpdateDTO.builder()
                .nome("João Silva")
                .email("outro@email.com")
                .ativo(true)
                .build();
        
        given(usuarioRepository.findById(cpf)).willReturn(Optional.of(usuarioExistente));
        given(usuarioRepository.existsByEmail(updateDTO.getEmail())).willReturn(true);
        
        // Act & Assert
        assertThatThrownBy(() -> usuarioService.atualizar(cpf, updateDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Este email já está cadastrado no sistema.");
        
        then(usuarioRepository).should(never()).save(any(Usuario.class));
    }

    @Test
    void deveRemoverUsuarioComSucesso() {
        // Arrange
        String cpf = "12345678901";
        Usuario usuario = Usuario.builder()
                .cpf(cpf)
                .nome("João Silva")
                .email("joao@email.com")
                .ativo(true)
                .build();
        
        User user = User.builder()
                .email("joao@email.com")
                .username("joao@email.com")
                .build();
        
        given(usuarioRepository.findById(cpf)).willReturn(Optional.of(usuario));
        given(userRepository.findByEmail(usuario.getEmail())).willReturn(Optional.of(user));
        
        // Act
        usuarioService.remover(cpf);
        
        // Assert
        then(usuarioRepository).should().delete(usuario);
        then(userRepository).should().delete(user);
    }

    @Test
    void deveLancarExcecaoAoRemoverUsuarioInexistente() {
        // Arrange
        String cpf = "99999999999";
        given(usuarioRepository.findById(cpf)).willReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> usuarioService.remover(cpf))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Usuário não encontrado com o CPF: " + cpf);
        
        then(usuarioRepository).should(never()).delete(any(Usuario.class));
    }
}