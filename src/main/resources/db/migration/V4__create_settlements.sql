create table settlements (
    id uuid primary key,
    group_id uuid not null references expense_groups (id) on delete cascade,
    from_user uuid not null references users (id),
    to_user uuid not null references users (id),
    amount_minor bigint not null check (amount_minor > 0),
    created_by uuid not null references users (id),
    created_at timestamptz not null,
    idempotency_key varchar(100) not null,
    request_hash char(64) not null,
    check (from_user <> to_user),
    unique (created_by, idempotency_key)
);

create index settlements_group_id_idx on settlements (group_id, created_at desc);
