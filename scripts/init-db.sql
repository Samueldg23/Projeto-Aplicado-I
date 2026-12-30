CREATE DATABASE IF NOT EXISTS db_catalogo
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS db_chamados
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Senhas simples somente para o laboratório local
CREATE USER IF NOT EXISTS 'user_catalogo'@'localhost' IDENTIFIED BY 'senha_catalogo_123';
CREATE USER IF NOT EXISTS 'user_chamados'@'localhost' IDENTIFIED BY 'senha_chamados_123';

-- Cada usuário só lê e grava no banco do seu próprio serviço
GRANT SELECT, INSERT, UPDATE, DELETE ON db_catalogo.* TO 'user_catalogo'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_chamados.* TO 'user_chamados'@'localhost';

FLUSH PRIVILEGES;
