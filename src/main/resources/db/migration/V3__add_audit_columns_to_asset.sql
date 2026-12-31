alter table asset add column created_at timestamp with time zone;
alter table asset add column updated_at timestamp with time zone;
alter table asset add column created_by varchar(100);
alter table asset add column updated_by varchar(100);