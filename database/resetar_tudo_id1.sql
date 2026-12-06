-- ========================================================
-- Limpa Clientes, Motos, Ordens de Servico e Itens,
-- reiniciando todos os codigos (IDs) para comecar em 1.
-- Mantem as contas de login (admin e funcionario) intactas.
-- ========================================================

USE oficina_motos;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE item_os;
TRUNCATE TABLE ordem_servico;
TRUNCATE TABLE moto;
TRUNCATE TABLE cliente;
SET FOREIGN_KEY_CHECKS = 1;

ALTER TABLE item_os AUTO_INCREMENT = 1;
ALTER TABLE ordem_servico AUTO_INCREMENT = 1;
ALTER TABLE moto AUTO_INCREMENT = 1;
ALTER TABLE cliente AUTO_INCREMENT = 1;
