-- H2初始数据
INSERT INTO users (username, password, enabled, phone) VALUES ('admin', '{noop}admin', 'true', '13011112222');
INSERT INTO users (username, password, enabled, phone) VALUES ('user1', '{noop}user1', 'true', '13011112223');
INSERT INTO users (username, password, enabled, phone) VALUES ('user2', '{noop}user2', 'true', '13011112224');
INSERT INTO user_auth (username, authority) VALUES ('admin', 'ADMIN');
INSERT INTO user_auth (username, authority) VALUES ('admin', 'USER');
INSERT INTO user_auth (username, authority) VALUES ('user1', 'USER');
INSERT INTO user_auth (username, authority) VALUES ('user2', 'USER');