create table if not exists roles (
  id bigserial primary key,
  name varchar(30) not null unique
);

create table if not exists users (
  id bigserial primary key,
  username varchar(60) not null unique,
  email varchar(120) not null unique,
  password varchar(100) not null,
  enabled boolean not null default true,
  created_at timestamp not null default now()
);

create table if not exists users_roles (
  user_id bigint not null references users(id) on delete cascade,
  role_id bigint not null references roles(id) on delete cascade,
  primary key (user_id, role_id)
);
