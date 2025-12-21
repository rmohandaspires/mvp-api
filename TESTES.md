# Guia de Testes

> Documentação completa da suite de testes automatizados.

## 🎯 Cobertura de Testes

**Total**: 30 testes automatizados (100% passando)

- ✅ 15 testes unitários (UsuarioServiceTest)
- ✅ 15 testes de integração (UsuarioControllerTest)

---

## 🚀 Executar Testes

### Windows

```cmd
run-tests.bat
```

### Maven

```bash
# Todos os testes
mvnw test

# Classe específica
mvnw test -Dtest=UsuarioServiceTest

# Método específico
mvnw test -Dtest=UsuarioServiceTest#deveCadastrarUsuarioComSucesso
```

---

## 🧪 Testes Unitários (UsuarioServiceTest)

### Cadastro

1. ✅ `deveCadastrarUsuarioComSucesso` - Cadastro válido
2. ✅ `deveLancarExcecaoQuandoEmailDuplicado` - Email já existe
3. ✅ `deveLancarExcecaoQuandoCpfDuplicado` - CPF já existe
4. ✅ `deveLancarExcecaoQuandoSenhasDiferentes` - Senhas não conferem
5. ✅ `deveCriptografarSenhaComBCrypt` - Senha criptografada
6. ✅ `deveDefinirUsuarioComoAtivoPorPadrao` - Usuário ativo
7. ✅ `deveValidarFormatoCpf` - CPF inválido
8. ✅ `deveLancarExcecaoQuandoFalhaNoRepositorio` - Erro no banco
9. ✅ `deveLancarExcecaoQuandoFalhaNoEnvioEmail` - Erro no email

### Consulta

10. ✅ `deveListarTodosUsuarios` - Lista todos
11. ✅ `deveBuscarUsuarioPorCpf` - Busca por CPF
12. ✅ `deveLancarExcecaoQuandoUsuarioNaoEncontrado` - CPF inexistente

### Atualização

13. ✅ `deveAtualizarUsuarioComSucesso` - Atualização válida
14. ✅ `deveLancarExcecaoQuandoEmailDuplicadoNaAtualizacao` - Email duplicado

### Remoção

15. ✅ `deveRemoverUsuarioComSucesso` - Remoção válida

---

## 🌐 Testes de Integração (UsuarioControllerTest)

### Cadastro (POST /api/usuarios/cadastro)

1. ✅ `deveCadastrarUsuarioComSucesso` - Retorna 201
2. ✅ `deveRetornar400QuandoEmailDuplicado` - Email existe
3. ✅ `deveRetornar400QuandoCpfDuplicado` - CPF existe
4. ✅ `deveRetornar400QuandoSenhasDiferentes` - Senhas diferentes
5. ✅ `deveRetornar400QuandoCpfInvalido` - CPF inválido
6. ✅ `deveRetornar400QuandoEmailInvalido` - Email inválido
7. ✅ `deveRetornar400QuandoSenhaCurta` - Senha < 8 caracteres
8. ✅ `deveRetornar400QuandoSenhaSemLetraOuNumero` - Senha fraca
9. ✅ `deveRetornar400QuandoCamposObrigatoriosAusentes` - Campos vazios

### Consulta

10. ✅ `deveListarTodosUsuarios` - GET retorna 200
11. ✅ `deveBuscarUsuarioPorCpf` - GET /{cpf} retorna 200
12. ✅ `deveRetornar404QuandoUsuarioNaoEncontrado` - CPF inexistente

### Atualização

13. ✅ `deveAtualizarUsuarioComSucesso` - PUT retorna 200

### Remoção

14. ✅ `deveRemoverUsuarioComSucesso` - DELETE retorna 200
15. ✅ `deveRetornar404QuandoRemoverUsuarioInexistente` - DELETE 404

---

## 🛠 Tecnologias de Teste

- **JUnit 5** - Framework de testes
- **Mockito** - Mocks e stubs
- **Spring Boot Test** - Testes de integração
- **H2 Database** - Banco em memória para testes
- **MockMvc** - Testes de controllers

---

## 📊 Relatórios

Após executar os testes, os relatórios são gerados em:

```
target/surefire-reports/
```

- **XML**: Relatórios detalhados
- **TXT**: Sumário de execução

---

## 🧑‍💻 Teste Manual

Acesse a interface Swagger para testes manuais:

```
http://localhost:8080/swagger-ui.html
```

### Fluxo de Teste Manual

1. **Cadastrar usuário** via `POST /api/usuarios/cadastro`
2. **Fazer login** via `POST /auth/login` (obter token)
3. **Listar usuários** via `GET /api/usuarios` (com token)
4. **Buscar por CPF** via `GET /api/usuarios/{cpf}`
5. **Atualizar** via `PUT /api/usuarios/{cpf}`
6. **Remover** via `DELETE /api/usuarios/{cpf}`

---

## ✅ Resultado Esperado

```
[INFO] Tests run: 30, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

**Última execução**: 30/30 testes passando ✅
