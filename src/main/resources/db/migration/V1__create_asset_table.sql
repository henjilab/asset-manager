create sequence asset_seq start with 1 increment by 50;

create table asset (
    id bigint primary key,
    asset_tag varchar(6) unique,
    category varchar(255),
    brand varchar(255),
    model varchar(255),
    location varchar(255),
    owner varchar(255)
);