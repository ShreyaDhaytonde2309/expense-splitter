psql -v ON_ERROR_STOP=1 -v password="$APP_DB_PASSWORD" --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<'SQL'
create role expense_app login password :'password';
grant connect on database expense_splitter to expense_app;
grant usage, create on schema public to expense_app;
SQL
