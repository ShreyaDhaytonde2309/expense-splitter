create table users (
    id uuid primary key,
    email varchar(254) not null unique,
    display_name varchar(80) not null,
    password_hash varchar(72) not null,
    created_at timestamptz not null
);

create table refresh_tokens (
    id uuid primary key,
    user_id uuid not null references users (id) on delete cascade,
    token_hash char(64) not null unique,
    expires_at timestamptz not null,
    revoked_at timestamptz
);

create index refresh_tokens_user_id_idx on refresh_tokens (user_id);
