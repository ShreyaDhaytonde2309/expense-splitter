create table expenses (
    id uuid primary key,
    group_id uuid not null references expense_groups (id) on delete cascade,
    paid_by uuid not null references users (id),
    description varchar(200) not null,
    amount_minor bigint not null check (amount_minor > 0),
    split_type varchar(10) not null check (split_type in ('EQUAL', 'EXACT', 'PERCENTAGE')),
    created_by uuid not null references users (id),
    created_at timestamptz not null,
    deleted_at timestamptz,
    version bigint not null,
    idempotency_key varchar(100) not null,
    request_hash char(64) not null,
    unique (created_by, idempotency_key)
);

create index expenses_group_id_idx on expenses (group_id, created_at desc);

create table expense_shares (
    expense_id uuid not null references expenses (id) on delete cascade,
    user_id uuid not null references users (id),
    share_minor bigint not null check (share_minor >= 0),
    primary key (expense_id, user_id)
);
