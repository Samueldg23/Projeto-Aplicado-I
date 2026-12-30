-- Executar a partir da raiz do projeto (o setup-db.ps1 -Reset já faz isso)
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE db_chamados.chamado_historico;
TRUNCATE TABLE db_chamados.chamados;
TRUNCATE TABLE db_catalogo.servicos;
TRUNCATE TABLE db_catalogo.slas;
TRUNCATE TABLE db_catalogo.categorias;

SET FOREIGN_KEY_CHECKS = 1;

SOURCE scripts/data-catalogo-servicos.sql
SOURCE scripts/data-chamados.sql
