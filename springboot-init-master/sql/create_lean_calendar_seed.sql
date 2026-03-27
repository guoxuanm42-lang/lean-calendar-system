insert into Ethan_department (id, name, parent_id, leader_id, is_delete)
values (1, '生产制造部', 0, null, 0)
on duplicate key update name = values(name), parent_id = values(parent_id), leader_id = values(leader_id), is_delete = values(is_delete);

insert into Ethan_department (id, name, parent_id, leader_id, is_delete)
values (2, '质量管理部', 0, null, 0)
on duplicate key update name = values(name), parent_id = values(parent_id), leader_id = values(leader_id), is_delete = values(is_delete);

insert into Ethan_department (id, name, parent_id, leader_id, is_delete)
values (3, '供应链物流', 0, null, 0)
on duplicate key update name = values(name), parent_id = values(parent_id), leader_id = values(leader_id), is_delete = values(is_delete);

insert into Ethan_department (id, name, parent_id, leader_id, is_delete)
values (4, '工程技术部', 0, null, 0)
on duplicate key update name = values(name), parent_id = values(parent_id), leader_id = values(leader_id), is_delete = values(is_delete);

insert into Ethan_department (id, name, parent_id, leader_id, is_delete)
values (5, '行政人事部', 0, null, 0)
on duplicate key update name = values(name), parent_id = values(parent_id), leader_id = values(leader_id), is_delete = values(is_delete);

insert into Ethan_role (id, role_name, role_code, is_delete)
values (1, '管理员', 'ADMIN', 0)
on duplicate key update role_name = values(role_name), role_code = values(role_code), is_delete = values(is_delete);

insert into Ethan_role (id, role_name, role_code, is_delete)
values (2, '经理', 'MANAGER', 0)
on duplicate key update role_name = values(role_name), role_code = values(role_code), is_delete = values(is_delete);

insert into Ethan_role (id, role_name, role_code, is_delete)
values (3, '普通用户', 'USER', 0)
on duplicate key update role_name = values(role_name), role_code = values(role_code), is_delete = values(is_delete);

insert into Ethan_user (id, username, password, real_name, dept_id, role_id, status, is_delete)
values (1001, 'admin', 'admin123', '管理员', 1, 1, 1, 0)
on duplicate key update
    password = values(password),
    real_name = values(real_name),
    dept_id = values(dept_id),
    role_id = values(role_id),
    status = values(status),
    is_delete = values(is_delete);

insert into Ethan_user_role (id, user_id, role_id, is_delete)
values (1, 1001, 1, 0)
on duplicate key update user_id = values(user_id), role_id = values(role_id), is_delete = values(is_delete);
