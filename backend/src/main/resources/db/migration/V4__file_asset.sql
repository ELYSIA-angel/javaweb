-- 通用文件上传（文件中心）
create table file_asset
(
    id            bigserial primary key,
    original_name varchar(255) not null,
    stored_name   varchar(255) not null,
    content_type  varchar(128),
    size_bytes    bigint       not null,
    uploaded_by   bigint       not null references sys_user (id),
    created_at    timestamptz  not null default now()
);
create index idx_file_asset_uploaded_by on file_asset (uploaded_by);
