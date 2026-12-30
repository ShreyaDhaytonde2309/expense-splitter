create table expense_groups (
    id uuid primary key,
    name varchar(80) not null,
    currency char(3) not null,
    created_at timestamptz not null
);

create table group_members (
    id uuid primary key,
    group_id uuid not null references expense_groups (id) on delete cascade,
    user_id uuid not null references users (id),
    role varchar(10) not null check (role in ('OWNER', 'MEMBER')),
    joined_at timestamptz not null,
    unique (group_id, user_id)
);

create index group_members_user_id_idx on group_members (user_id);
