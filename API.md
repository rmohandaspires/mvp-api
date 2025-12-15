# API de Usuários

## Endpoints

### POST /api/usuarios/cadastro
Cadastra novo usuário (público).

**Request**:
```json
{
  "cpf": "12345678901",
  "nome": "João Silva",
  "email": "joao@empresa.com",
  "senha": "Senha123",
  "confirmarSenha": "Senha123"
}
```

**Response 201**:
```json
{
  "message": "Usuário cadastrado com sucesso! Você já pode fazer login."
}
```

---

### GET /api/usuarios
Lista todos os usuários (requer auth).

**Response 200**:
```json
[
  {
    "cpf": "12345678901",
    "nome": "João Silva",
    "email": "joao@empresa.com",
    "ativo": true,
    "dataCriacao": "2025-12-04T19:30:00"
  }
]
```

---

### GET /api/usuarios/{cpf}
Busca usuário por CPF (requer auth).

**Response 200**: Dados do usuário  
**Response 400**: Usuário não encontrado

---

### PUT /api/usuarios/{cpf}
Atualiza usuário (requer auth).

**Request**:
```json
{
  "nome": "João Silva Santos",
  "email": "joao.santos@empresa.com",
  "ativo": true
}
```

**Response 200**: Dados atualizados

---

### DELETE /api/usuarios/{cpf}
Remove usuário (requer auth).

**Response 200**:
```json
{
  "message": "Usuário removido com sucesso."
}
```

---

## Validações

- **CPF**: 11 caracteres, único
- **Email**: formato válido, único
- **Senha**: mínimo 8 caracteres, 1 letra + 1 número
- **Confirmar Senha**: igual à senha

## Autenticação

Endpoints protegidos requerem JWT:
```
Authorization: Bearer {token}
```

Obtenha token em `/auth/login`.

---

**Swagger**: http://localhost:8080/swagger-ui.html
