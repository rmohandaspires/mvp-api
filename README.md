# MVP API - Sistema de Gestão de Usuários

> API REST para gerenciamento de usuários internos com autenticação JWT, validações robustas e testes automatizados.

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14-blue)](https://www.postgresql.org/)
[![Tests](https://img.shields.io/badge/Tests-30%2F30-success)](./TESTES.md)

---

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Instalação](#instalação)
- [Uso](#uso)
- [Documentação](#documentação)
- [Deploy](#deploy)
- [Testes](#testes)
- [Licença](#licença)

---

## 🎯 Sobre o Projeto

API REST desenvolvida em Spring Boot para gerenciamento de usuários internos, incluindo:

- ✅ CRUD completo de usuários
- ✅ Autenticação JWT
- ✅ Validações de CPF, email e senha
- ✅ Criptografia BCrypt
- ✅ Notificações por email
- ✅ Documentação Swagger/OpenAPI
- ✅ 30 testes automatizados (100% passando)

---

## 🛠 Tecnologias

- **Java 17**
- **Spring Boot 3.2.0**
  - Spring Security
  - Spring Data JPA
  - Spring Mail
- **PostgreSQL 14**
- **Flyway** (migrations)
- **JWT** (autenticação)
- **Swagger/OpenAPI** (documentação)
- **JUnit 5 + Mockito** (testes)

---

## ⚙️ Pré-requisitos

- Java 17 ou superior
- PostgreSQL 12 ou superior
- Maven 3.6 ou superior
- Git

---

## 🚀 Instalação

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/mvp-api.git
cd mvp-api
```

### 2. Configure as variáveis de ambiente

```cmd
copy .env.example .env
```

Edite o arquivo `.env` com suas credenciais:

```properties
DB_URL=jdbc:postgresql://localhost:15432/appdb
DB_USERNAME=appuser
DB_PASSWORD=sua_senha
JWT_SECRET=seu_jwt_secret_minimo_32_caracteres
MAIL_HOST=localhost
MAIL_PORT=1025
```

### 3. Inicie o banco de dados

```bash
docker-compose up -d
```

### 4. Execute a aplicação

```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-17
mvnw.cmd spring-boot:run
```

A API estará disponível em: `http://localhost:8080`

---

## 💻 Uso

### Endpoints Principais

| Método | Endpoint | Descrição | Auth |
|--------|----------|-----------|------|
| POST | `/api/usuarios/cadastro` | Cadastrar usuário | Não |
| POST | `/auth/login` | Autenticar usuário | Não |
| GET | `/api/usuarios` | Listar usuários | Sim |
| GET | `/api/usuarios/{cpf}` | Buscar por CPF | Sim |
| PUT | `/api/usuarios/{cpf}` | Atualizar usuário | Sim |
| DELETE | `/api/usuarios/{cpf}` | Remover usuário | Sim |

### Exemplo de Requisição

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

---

## 📚 Documentação

- **[API.md](./API.md)** - Referência completa da API
- **[TESTES.md](./TESTES.md)** - Guia de testes
- **[DEPLOY.md](./DEPLOY.md)** - Guia de deploy no Railway
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

---

## 🚢 Deploy

Veja o guia completo em **[DEPLOY.md](./DEPLOY.md)** para instruções de deploy no Railway.

**Quick Deploy:**

1. Push para GitHub
2. Conecte repositório no Railway
3. Adicione PostgreSQL
4. Configure variáveis de ambiente
5. Deploy automático

---

## 🧪 Testes

### Executar todos os testes

```cmd
run-tests.bat
```

Ou:

```cmd
mvnw.cmd test
```

### Cobertura

- **30 testes automatizados** (100% passando)
- 15 testes unitários (UsuarioServiceTest)
- 15 testes de integração (UsuarioControllerTest)

Detalhes em **[TESTES.md](./TESTES.md)**

---

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](./LICENSE) para mais detalhes.

---

## 👤 Autor

Desenvolvido com ☕ por [Seu Nome]

---

**Status do Projeto**: ✅ Pronto para produção
