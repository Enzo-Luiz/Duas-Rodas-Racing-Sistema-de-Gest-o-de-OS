-- ========================================================
-- Script 01: Estrutura do Banco de Dados (Schema)
-- Sistema: Ordem de Servico - Oficina de Motos
-- ========================================================

CREATE DATABASE IF NOT EXISTS oficina_motos
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE oficina_motos;

-- Tabela: usuario (atendentes e mecanicos com acesso ao sistema)
CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    perfil VARCHAR(20) NOT NULL DEFAULT 'FUNCIONARIO'
);

-- Tabela: cliente
CREATE TABLE IF NOT EXISTS cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20) NOT NULL
);

-- Tabela: moto (pertence a um cliente; placa e unica)
CREATE TABLE IF NOT EXISTS moto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    placa VARCHAR(10) NOT NULL UNIQUE,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    ano INT NOT NULL,
    CONSTRAINT fk_moto_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id)
);

-- Tabela: ordem_servico
CREATE TABLE IF NOT EXISTS ordem_servico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_moto INT NOT NULL,
    data_entrada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_saida DATETIME NULL,
    descricao_problema TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ABERTA',
    forma_pagamento VARCHAR(30) NULL,
    valor_mao_obra DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    valor_total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_os_moto FOREIGN KEY (id_moto) REFERENCES moto(id)
);

-- Tabela: item_os (itens e servicos registrados diretamente na OS, sem cadastro previo de estoque)
-- tipo: 'PECA' ou 'MAO_DE_OBRA'
CREATE TABLE IF NOT EXISTS item_os (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_ordem_servico INT NOT NULL,
    tipo VARCHAR(20) NOT NULL DEFAULT 'PECA',
    descricao VARCHAR(100) NOT NULL,
    quantidade INT NOT NULL DEFAULT 1,
    preco_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_item_os FOREIGN KEY (id_ordem_servico) REFERENCES ordem_servico(id) ON DELETE CASCADE
);
