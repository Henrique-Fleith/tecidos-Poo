-- Opcional: a aplicação já cria o banco e a tabela automaticamente.
-- Use este script apenas se preferir criar tudo manualmente no MySQL.
CREATE DATABASE IF NOT EXISTS tecnotecido_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tecnotecido_db;

CREATE TABLE IF NOT EXISTS tecidos (
  id              BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nome            VARCHAR(100)  NOT NULL,
  tipo            VARCHAR(100)  NOT NULL,
  cor             VARCHAR(50),
  quantidade      DECIMAL(10,2) NOT NULL,
  preco_por_metro DECIMAL(10,2) NOT NULL,
  estoque_minimo  DECIMAL(10,2) NOT NULL
);
