# 🚀 Deploy no Railway

## Passo 1: Preparar Railway

1. Acesse https://railway.app e faça login com GitHub
2. Clique em "New Project"
3. Selecione "Deploy from GitHub repo"
4. Escolha o repositório `mvp-api`

## Passo 2: Adicionar PostgreSQL

1. No projeto Railway, clique em "+ New"
2. Selecione "Database" → "PostgreSQL"
3. Aguarde provisionamento (1-2 minutos)

## Passo 3: Configurar Variáveis de Ambiente

No serviço da aplicação, vá em "Variables" e adicione:

```
SPRING_PROFILES_ACTIVE=prod
DATABASE_URL=${{Postgres.DATABASE_URL}}
DB_USERNAME=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
JWT_SECRET=seu_jwt_secret_minimo_32_caracteres_aqui
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=seu_email@gmail.com
MAIL_PASSWORD=sua_senha_app
```

**Importante**: Railway conecta automaticamente o PostgreSQL usando `${{Postgres.DATABASE_URL}}`

## Passo 4: Deploy

1. Railway detecta o Dockerfile automaticamente
2. Build inicia automaticamente
3. Aguarde 3-5 minutos
4. Acesse a URL gerada: `https://seu-app.up.railway.app`

## Passo 5: Validar API

Teste os endpoints:

- **Health**: `https://seu-app.up.railway.app/actuator/health`
- **Swagger**: `https://seu-app.up.railway.app/swagger-ui.html`
- **Cadastro**: `POST https://seu-app.up.railway.app/api/usuarios/cadastro`

## Troubleshooting

**Build falha**: Verifique logs no Railway
**Conexão DB falha**: Confirme variáveis de ambiente
**Porta errada**: Railway injeta PORT automaticamente

## Domínio Customizado (Opcional)

1. Settings → Domains
2. Generate Domain ou adicione domínio próprio
