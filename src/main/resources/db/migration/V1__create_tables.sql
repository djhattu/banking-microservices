create table if not exists transfers (
    id bigserial primary key,
    transfer_ref varchar(100) not null unique,
    from_account varchar(30) not null,
    to_account varchar(30) not null,
    amount numeric(19,2) not null,
    status varchar(30) not null,
    created_at timestamp not null
);

create table if not exists outbox_events (
    id bigserial primary key,
    event_id varchar(100) not null unique,
    aggregate_type varchar(50) not null,
    aggregate_id varchar(100) not null,
    event_type varchar(100) not null,
    payload text not null,
    status varchar(20) not null,
    created_at timestamp not null,
    published_at timestamp
);

create table if not exists idempotency_records (
    id bigserial primary key,
    idempotency_key varchar(100) not null unique,
    request_hash varchar(128) not null,
    response_body text,
    status varchar(20) not null,
    created_at timestamp not null
);

create table if not exists processed_events (
    id bigserial primary key,
    event_id varchar(100) not null unique,
    processed_at timestamp not null
);

create index if not exists idx_accounts_account_number on accounts(account_number);
create index if not exists idx_outbox_events_status_created_at on outbox_events(status, created_at);
create index if not exists idx_processed_events_event_id on processed_events(event_id);
