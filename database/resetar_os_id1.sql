-- ========================================================
-- Limpa apenas as Ordens de Servico e Itens, reiniciando o ID em 1
-- Mantem Clientes, Motos e Usuarios cadastrados intactos.
-- ========================================================

USE oficina_motos;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE item_os;
TRUNCATE TABLE ordem_servico;
SET FOREIGN_KEY_CHECKS = 1;

ALTER TABLE item_os AUTO_INCREMENT = 1;
ALTER TABLE ordem_servico AUTO_INCREMENT = 1;
