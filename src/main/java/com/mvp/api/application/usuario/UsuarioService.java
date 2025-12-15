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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final UsuarioMapper usuarioMapper;

    @Transactional
    public void cadastrar(UsuarioCadastroDTO dto) {
        // Validar senhas iguais
        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new IllegalArgumentException("As senhas informadas não são idênticas.");
        }

        // Verificar CPF duplicado
        if (usuarioRepository.existsById(dto.getCpf())) {
            throw new IllegalArgumentException("Este CPF já está cadastrado no sistema.");
        }

        // Verificar email duplicado em ambas as tabelas
        if (usuarioRepository.existsByEmail(dto.getEmail()) || userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Este email já está cadastrado no sistema.");
        }

        String senhaCriptografada = passwordEncoder.encode(dto.getSenha());

        // 1. Criar registro na tabela Usuario (dados de negócio)
        Usuario usuario = Usuario.builder()
                .cpf(dto.getCpf())
                .nome(dto.getNome())
                .email(dto.getEmail())
                .senha(senhaCriptografada)
                .ativo(true)
                .build();
        usuarioRepository.save(usuario);

        // 2. Criar registro na tabela User (autenticação)
        Role roleUser = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("Role ROLE_USER não encontrada no sistema"));
        
        User user = User.builder()
                .username(dto.getEmail())
                .email(dto.getEmail())
                .password(senhaCriptografada)
                .enabled(true)
                .roles(Set.of(roleUser))
                .build();
        userRepository.save(user);

        log.info("Usuário cadastrado com sucesso: {}", dto.getEmail());

        // Enviar email de confirmação
        try {
            emailService.sendConfirmationEmail(dto.getEmail(), dto.getNome());
        } catch (Exception e) {
            log.warn("Usuário cadastrado mas falha no envio de email: {}", dto.getEmail(), e);
        }
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toResponse)
                .collect(Collectors.toList());
    }

    public UsuarioResponseDTO buscarPorCpf(String cpf) {
        Usuario usuario = usuarioRepository.findById(cpf)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com o CPF: " + cpf));
        return usuarioMapper.toResponse(usuario);
    }

    @Transactional
    public UsuarioResponseDTO atualizar(String cpf, UsuarioUpdateDTO dto) {
        Usuario usuario = usuarioRepository.findById(cpf)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com o CPF: " + cpf));

        // Verificar email duplicado (exceto o próprio usuário)
        if (!usuario.getEmail().equals(dto.getEmail())) {
            if (usuarioRepository.existsByEmail(dto.getEmail()) || userRepository.existsByEmail(dto.getEmail())) {
                throw new IllegalArgumentException("Este email já está cadastrado no sistema.");
            }
        }

        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        if (dto.getAtivo() != null) {
            usuario.setAtivo(dto.getAtivo());
        }

        // Atualizar também na tabela User
        User user = userRepository.findByEmail(usuario.getEmail())
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado na tabela de autenticação"));
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getEmail());
        user.setEnabled(usuario.getAtivo());
        userRepository.save(user);

        Usuario atualizado = usuarioRepository.save(usuario);
        log.info("Usuário atualizado: {}", cpf);
        return usuarioMapper.toResponse(atualizado);
    }

    @Transactional
    public void remover(String cpf) {
        Usuario usuario = usuarioRepository.findById(cpf)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com o CPF: " + cpf));

        // Remover da tabela User
        userRepository.findByEmail(usuario.getEmail())
                .ifPresent(userRepository::delete);

        // Remover da tabela Usuario
        usuarioRepository.delete(usuario);
        log.info("Usuário removido: {}", cpf);
    }
}