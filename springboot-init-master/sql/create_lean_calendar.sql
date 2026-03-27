-- Active: 1760602126865@@127.0.0.1@3306
create table if not exists Ethan_department
(
    id          bigint auto_increment primary key,
    name        varchar(100)                       not null,
    parent_id   bigint                             null,
    leader_id   bigint                             null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    index idx_parent_id (parent_id),
    index idx_leader_id (leader_id)
) engine=InnoDB default charset=utf8mb4;

create table if not exists Ethan_role
(
    id          bigint auto_increment primary key,
    role_name   varchar(100)                       not null,
    role_code   varchar(50)                        not null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    unique key uk_role_code (role_code)
) engine=InnoDB default charset=utf8mb4;

create table if not exists Ethan_user
(
    id          bigint auto_increment primary key,
    username    varchar(100)                       not null,
    password    varchar(200)                       not null,
    real_name   varchar(100)                       null,
    dept_id     bigint                             null,
    role_id     bigint                             null,
    avatar      varchar(512)                       null,
    status      tinyint  default 1                 not null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    unique key uk_username (username),
    index idx_dept_id (dept_id),
    index idx_role_id (role_id)
) engine=InnoDB default charset=utf8mb4;

create table if not exists Ethan_user_role
(
    id          bigint auto_increment primary key,
    user_id     bigint                             not null,
    role_id     bigint                             not null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    unique key uk_user_role (user_id, role_id),
    index idx_role_id (role_id)
) engine=InnoDB default charset=utf8mb4;

create table if not exists Ethan_event
(
    id          bigint auto_increment primary key,
    title       varchar(200)                       not null,
    type        varchar(50)                        not null,
    dept_id     bigint                             null,
    start_date  date                               not null,
    end_date    date                               null,
    priority    varchar(20)                        not null,
    status      varchar(20)                        not null,
    description text                               null,
    participants text                              null,
    creator_id  bigint                             null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    index idx_start_date (start_date),
    index idx_type (type),
    index idx_dept_id (dept_id),
    index idx_status (status),
    index idx_creator_id (creator_id),
    index idx_dept_date (dept_id, start_date)
) engine=InnoDB default charset=utf8mb4;

create table if not exists Ethan_event_participant
(
    id          bigint auto_increment primary key,
    event_id    bigint                             not null,
    user_id     bigint                             not null,
    join_time   datetime default current_timestamp not null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    unique key uk_event_user (event_id, user_id),
    index idx_user_id (user_id)
) engine=InnoDB default charset=utf8mb4;

create table if not exists Ethan_notification
(
    id          bigint auto_increment primary key,
    notice_id   bigint                             not null,
    title       varchar(200)                       not null,
    content     text                               not null,
    type        varchar(50)                        not null,
    event_id    bigint                             null,
    sender_id   bigint                             null,
    receiver_id bigint                             null,
    is_read     tinyint  default 0                 not null,
    publish_time datetime                          null,
    read_time   datetime                           null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    index idx_notice_id (notice_id),
    index idx_event_id (event_id),
    index idx_receiver_id (receiver_id),
    index idx_is_read (is_read),
    index idx_receiver_read (receiver_id, is_read)
) engine=InnoDB default charset=utf8mb4;

create table if not exists Ethan_operation_log
(
    id          bigint auto_increment primary key,
    user_id     bigint                             not null,
    operation   varchar(200)                       not null,
    method      varchar(200)                       not null,
    ip          varchar(50)                        null,
    create_time datetime default current_timestamp not null,
    update_time datetime default current_timestamp not null on update current_timestamp,
    is_delete   tinyint  default 0                 not null,
    index idx_user_id (user_id)
) engine=InnoDB default charset=utf8mb4;
