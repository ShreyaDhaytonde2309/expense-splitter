alter table refresh_tokens add column rotated boolean not null default false;

alter table settlements add column reversed_at timestamptz;
