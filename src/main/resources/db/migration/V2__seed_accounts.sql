insert into accounts (account_number, customer_name, balance, version)
values
    ('ACC1001', 'Alice', 5000.00, 0),
    ('ACC2001', 'Bob', 1000.00, 0),
    ('ACC3001', 'Charlie', 700.00, 0)
on conflict (account_number) do nothing;
