\getenv password APP_DB_PASSWORD
create role expense_app login password :'password';
grant connect on database expense_splitter to expense_app;
grant usage, create on schema public to expense_app;
