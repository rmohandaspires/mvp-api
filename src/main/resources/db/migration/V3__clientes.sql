create table if not exists clientes (
  id           bigserial primary key,
  nome         varchar(120) not null,
  telefone     varchar(20),
  email        varchar(120),
  created_at   timestamp not null default now()
);

-- Índices úteis (busca por nome/email)
create index if not exists idx_clientes_nome on clientes (nome);
create index if not exists idx_clientes_email on clientes (email);
