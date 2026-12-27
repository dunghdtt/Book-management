CREATE TABLE users(
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50) NOT NUll UNIQUE,
    password    VARCHAR(100) NOT NUll, -- chuoi bam 60 ky tu
    role    VARCHAR(20) NOT NULL 
);
