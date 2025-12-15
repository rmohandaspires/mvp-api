# Testes

## Executar

```cmd
run-tests.bat
```

## Cobertura: 30 testes

### UsuarioServiceTest (15)
- Cadastro com sucesso
- Email duplicado
- CPF duplicado
- Senhas diferentes
- Criptografia BCrypt
- Usuário ativo por padrão
- Validação de CPF
- Falha no repositório
- Falha no email
- Listar todos
- Buscar por CPF
- Usuário não encontrado
- Atualizar com sucesso
- Email duplicado na atualização
- Remover com sucesso

### UsuarioControllerTest (15)
- Cadastro válido (201)
- Email duplicado (400)
- CPF duplicado (400)
- Senhas diferentes (400)
- CPF inválido (400)
- Email inválido (400)
- Senha curta (400)
- Senha sem letra/número (400)
- Campos obrigatórios ausentes (400)
- Listar todos (200)
- Buscar por CPF (200)
- Usuário não encontrado (400)
- Atualizar com sucesso (200)
- Remover com sucesso (200)
- Remover inexistente (400)

## Teste Manual

Acesse: http://localhost:8080/swagger-ui.html

---

**Resultado**: 30/30 passando
