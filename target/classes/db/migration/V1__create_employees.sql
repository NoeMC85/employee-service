CREATE TABLE employees (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 version BIGINT NOT NULL,
 first_name VARCHAR(80) NOT NULL,
 second_name VARCHAR(80),
 last_name VARCHAR(80) NOT NULL,
 mother_last_name VARCHAR(80),
 gender VARCHAR(20) NOT NULL,
 birth_date DATE NOT NULL,
 position VARCHAR(120) NOT NULL,
 created_at TIMESTAMP(6) NOT NULL,
 active BOOLEAN NOT NULL
);
