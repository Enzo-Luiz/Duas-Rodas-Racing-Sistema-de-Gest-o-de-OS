-- ========================================================
-- Script 02: Carga Inicial de Dados (Seed)
-- Sistema: Ordem de Servico - Oficina de Motos
-- ========================================================

USE oficina_motos;

-- Usuarios para teste de login
INSERT IGNORE INTO usuario (login, senha, nome, perfil) VALUES
('admin', 'admin123', 'Administrador', 'ADMIN'),
('funcionario', 'func123', 'Funcionário', 'FUNCIONARIO');

-- Clientes iniciais
INSERT IGNORE INTO cliente (nome, cpf, telefone) VALUES
('Joao Silva', '111.222.333-44', '(11) 98765-4321'),
('Maria Oliveira', '222.333.444-55', '(11) 91234-5678'),
('Pedro Santos', '333.444.555-66', '(11) 99887-7665');

-- Motos vinculadas aos clientes
INSERT IGNORE INTO moto (id_cliente, placa, marca, modelo, ano) VALUES
(1, 'ABC1D23', 'Honda', 'CG 160 Titan', 2021),
(1, 'XYZ9K87', 'Yamaha', 'Fazer 250', 2020),
(2, 'BRA2E19', 'Honda', 'Biz 125', 2022),
(3, 'MOT3F45', 'Suzuki', 'Yes 125', 2018);

-- Exemplo 1: Ordem de servico FINALIZADA
-- Moto ABC1D23 (Joao Silva)
INSERT IGNORE INTO ordem_servico (id, id_moto, data_entrada, data_saida, descricao_problema, status, forma_pagamento, valor_mao_obra, valor_total)
VALUES (1, 1, '2026-10-15 08:30:00', '2026-10-15 16:00:00', 'Troca de oleo e revisao de freios', 'FINALIZADA', 'PIX', 60.00, 143.00);

-- Itens da OS 1: pecas e mao de obra lancados diretamente na OS
INSERT IGNORE INTO item_os (id, id_ordem_servico, tipo, descricao, quantidade, preco_unitario) VALUES
(1, 1, 'PECA', 'Oleo do Motor 10W30 1L', 1, 38.00),
(2, 1, 'PECA', 'Pastilha de Freio Dianteira', 1, 45.00),
(3, 1, 'MAO_DE_OBRA', 'Mao de obra troca de oleo e revisao', 1, 60.00);

-- Exemplo 2: Ordem de servico ABERTA
-- Moto BRA2E19 (Maria Oliveira)
INSERT IGNORE INTO ordem_servico (id, id_moto, data_entrada, data_saida, descricao_problema, status, valor_mao_obra, valor_total)
VALUES (2, 3, '2026-11-09 09:00:00', NULL, 'Motor falhando na aceleracao e barulho na corrente', 'ABERTA', 80.00, 280.00);

INSERT IGNORE INTO item_os (id, id_ordem_servico, tipo, descricao, quantidade, preco_unitario) VALUES
(4, 2, 'PECA', 'Vela de Ignicao', 1, 28.00),
(5, 2, 'PECA', 'Filtro de Ar', 1, 32.00),
(6, 2, 'PECA', 'Kit Relacao (Coroa, Pinhao, Corrente)', 1, 140.00),
(7, 2, 'MAO_DE_OBRA', 'Mao de obra regulagem e instalacao', 1, 80.00);
