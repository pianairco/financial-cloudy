CREATE SEQUENCE users_id_seq START WITH 100;

CREATE TABLE users
(
    id       BIGINT DEFAULT NEXTVAL('users_id_seq') PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    enabled  BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ALTER SEQUENCE users_id_seq RESTART WITH 100;

INSERT INTO users (id, username, password, enabled)
SELECT 1, 'user', '$2a$10$tGZ5cpHofQrK2DCKbO0C9e9nSFWfJUKVkyiULN/JvCQZlG7I.BscW', true
WHERE NOT EXISTS (SELECT 1 FROM users WHERE users.id = 1);

CREATE SEQUENCE roles_id_seq START WITH 100;

CREATE TABLE roles
(
    id   BIGINT DEFAULT NEXTVAL('roles_id_seq') PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- ALTER SEQUENCE roles_id_seq RESTART WITH 100;

INSERT INTO roles (id, name)
SELECT 1, 'user'
    WHERE NOT EXISTS (SELECT 1 FROM roles WHERE roles.id = 1);

CREATE TABLE user_roles
(
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (role_id) REFERENCES roles (id)
);

INSERT INTO user_roles (user_id, role_id)
SELECT 1, 1
    WHERE NOT EXISTS (SELECT 1 FROM user_roles WHERE user_roles.user_id = 1);
