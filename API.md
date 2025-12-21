# Referência da API

> Documentação completa dos endpoints da API de Gestão de Usuários.

## 🔑 Autenticação

Endpoints protegidos requerem token JWT no header:

```http
Authorization: Bearer {seu_token_jwt}
```

**Obter token**: `POST /auth/login`

---

## 📌 Endpoints

### 1. Cadastrar Usuário

**Endpoint**: `POST /api/usuarios/cadastro`  
**Autenticação**: Não requerida  
**Descrição**: Cadastra um novo usuário no sistema.

#### Request Body

```json
{
  "cpf": "12345678901",
  "nome": "João Silva",
  "email": "joao@empresa.com",
  "senha": "Senha123",
  "confirmarSenha": "Senha123"
}
```

#### Validações

- `cpf`: Obrigatório, 11 dígitos, único
- `nome`: Obrigatório, mínimo 3 caracteres
- `email`: Obrigatório, formato válido, único
- `senha`: Obrigatório, mínimo 8 caracteres, 1 letra + 1 número
- `confirmarSenha`: Deve ser igual a `senha`

#### Responses

**201 Created**
```json
{
  "message": "Usuário cadastrado com sucesso! Você já pode fazer login."
}
```

**400 Bad Request**
```json
{
  "error": "Email já cadastrado"
}
```

---

### 2. Listar Usuários

**Endpoint**: `GET /api/usuarios`  
**Autenticação**: Requerida  
**Descrição**: Retorna lista de todos os usuários cadastrados.

#### Response

**200 OK**
```json
[
  {
    "cpf": "12345678901",
    "nome": "João Silva",
    "email": "joao@empresa.com",
    "ativo": true,
    "dataCriacao": "2025-12-04T19:30:00"
  },
  {
    "cpf": "98765432100",
    "nome": "Maria Santos",
    "email": "maria@empresa.com",
    "ativo": true,
    "dataCriacao": "2025-12-05T10:15:00"
  }
]
```

---

### 3. Buscar Usuário por CPF

**Endpoint**: `GET /api/usuarios/{cpf}`  
**Autenticação**: Requerida  
**Descrição**: Retorna dados de um usuário específico.

#### Path Parameters

- `cpf` (string): CPF do usuário (11 dígitos)

#### Response

**200 OK**
```json
{
  "cpf": "12345678901",
  "nome": "João Silva",
  "email": "joao@empresa.com",
  "ativo": true,
  "dataCriacao": "2025-12-04T19:30:00"
}
```

**404 Not Found**
```json
{
  "error": "Usuário não encontrado"
}
```

---

### 4. Atualizar Usuário

**Endpoint**: `PUT /api/usuarios/{cpf}`  
**Autenticação**: Requerida  
**Descrição**: Atualiza dados de um usuário existente.

#### Path Parameters

- `cpf` (string): CPF do usuário (11 dígitos)

#### Request Body

```json
{
  "nome": "João Silva Santos",
  "email": "joao.santos@empresa.com",
  "ativo": true
}
```

#### Response

**200 OK**
```json
{
  "cpf": "12345678901",
  "nome": "João Silva Santos",
  "email": "joao.santos@empresa.com",
  "ativo": true,
  "dataCriacao": "2025-12-04T19:30:00"
}
```

**400 Bad Request**
```json
{
  "error": "Email já cadastrado para outro usuário"
}
```

---

### 5. Remover Usuário

**Endpoint**: `DELETE /api/usuarios/{cpf}`  
**Autenticação**: Requerida  
**Descrição**: Remove um usuário do sistema.

#### Path Parameters

- `cpf` (string): CPF do usuário (11 dígitos)

#### Response

**200 OK**
```json
{
  "message": "Usuário removido com sucesso."
}
```

**404 Not Found**
```json
{
  "error": "Usuário não encontrado"
}
```

---

## ⚠️ Códigos de Status HTTP

| Código | Descrição |
|--------|-------------|
| 200 | Requisição bem-sucedida |
| 201 | Recurso criado com sucesso |
| 400 | Erro de validação ou dados inválidos |
| 401 | Não autenticado |
| 403 | Não autorizado |
| 404 | Recurso não encontrado |
| 500 | Erro interno do servidor |

---

## 📝 Exemplos com cURL

### Cadastrar Usuário

```bash
curl -X POST http://localhost:8080/api/usuarios/cadastro \
  -H "Content-Type: application/json" \
  -d '{
    "cpf": "12345678901",
    "nome": "João Silva",
    "email": "joao@empresa.com",
    "senha": "Senha123",
    "confirmarSenha": "Senha123"
  }'
```

### Listar Usuários (com autenticação)

```bash
curl -X GET http://localhost:8080/api/usuarios \
  -H "Authorization: Bearer seu_token_jwt_aqui"
```

### Buscar por CPF

```bash
curl -X GET http://localhost:8080/api/usuarios/12345678901 \
  -H "Authorization: Bearer seu_token_jwt_aqui"
```

---

## 🛠 Ferramentas de Teste

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Postman**: Importe a coleção OpenAPI de `/v3/api-docs`
- **cURL**: Exemplos acima

---

**Documentação gerada automaticamente**: http://localhost:8080/v3/api-docs
