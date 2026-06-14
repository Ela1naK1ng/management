INSERT INTO role (id, name, description, create_time, update_time) VALUES (1, 'admin', '系统管理员', NOW(), NOW());
INSERT INTO role (id, name, description, create_time, update_time) VALUES (2, 'tenant', '普通租客用户', NOW(), NOW());
INSERT INTO role (id, name, description, create_time, update_time) VALUES (3, 'owner', '民宿房东用户', NOW(), NOW());

INSERT INTO user (id, username, password, phone, email, nickname, role_id, status, create_time, update_time) 
VALUES (1, 'admin', 'password', '13800138000', 'admin@example.com', 'system_admin', 1, 1, NOW(), NOW());
