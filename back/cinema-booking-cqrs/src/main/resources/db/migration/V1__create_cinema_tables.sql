create table city (
    id bigint primary key,
    name varchar(80) not null unique
);

create table cinema_complex (
    id bigint primary key,
    city_id bigint not null references city (id),
    name varchar(120) not null,
    address varchar(200) not null
);

create table auditorium (
    id bigint primary key,
    cinema_complex_id bigint not null references cinema_complex (id),
    name varchar(80) not null,
    screening_format varchar(30) not null,
    row_count integer not null,
    seats_per_row integer not null,
    unique (cinema_complex_id, name)
);

create table movie (
    id bigint primary key,
    title varchar(160) not null,
    duration_in_minutes integer not null,
    age_rating varchar(20) not null,
    genres varchar(40)[] not null
);

create table customer (
    id bigint primary key,
    full_name varchar(120) not null
);

create sequence screening_id_sequence start with 1000;

create table screening (
    id bigint primary key default nextval('screening_id_sequence'),
    movie_id bigint not null references movie (id),
    auditorium_id bigint not null references auditorium (id),
    starts_at timestamptz not null,
    screening_format varchar(30) not null,
    seat_price numeric(8, 2) not null,
    version bigint not null default 0,
    unique (auditorium_id, starts_at)
);

create table screening_sold_seat (
    screening_id bigint not null references screening (id),
    seat_code varchar(3) not null,
    unique (screening_id, seat_code)
);

create table ticket_purchase (
    id uuid primary key,
    customer_id bigint not null references customer (id),
    screening_id bigint not null references screening (id),
    total numeric(8, 2) not null,
    status varchar(20) not null,
    purchased_at timestamptz not null,
    version bigint not null default 0
);

create index ticket_purchase_customer_index on ticket_purchase (customer_id, purchased_at desc);

create table ticket_purchase_seat (
    ticket_purchase_id uuid not null references ticket_purchase (id),
    seat_code varchar(3) not null,
    primary key (ticket_purchase_id, seat_code)
);
