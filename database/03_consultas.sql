-- ========================================================
-- Script 03: Consultas de Teste e Validacao
-- Sistema: Ordem de Servico - Oficina de Motos
-- ========================================================

USE oficina_motos;

-- 1. Historico de servicos de uma moto pela placa (exemplo: 'ABC1D23')
SELECT 
    m.placa,
    m.marca,
    m.modelo,
    c.nome AS cliente,
    c.telefone,
    os.id AS numero_os,
    os.data_entrada,
    os.data_saida,
    os.status,
    os.descricao_problema,
    os.valor_mao_obra,
    os.valor_total
FROM ordem_servico os
INNER JOIN moto m ON os.id_moto = m.id
INNER JOIN cliente c ON m.id_cliente = c.id
WHERE m.placa = 'ABC1D23'
ORDER BY os.data_entrada DESC;

-- 2. Detalhe dos itens (pecas e mao de obra) de uma OS especifica (exemplo: OS 1)
SELECT 
    ios.id,
    ios.tipo,
    ios.descricao,
    ios.quantidade,
    ios.preco_unitario,
    (ios.quantidade * ios.preco_unitario) AS subtotal
FROM item_os ios
WHERE ios.id_ordem_servico = 1;

-- 3. Regra de negocio: Verificar se uma moto ja possui OS ABERTA
SELECT id, id_moto, status, data_entrada
FROM ordem_servico
WHERE id_moto = 3 AND status = 'ABERTA';

-- 4. Calculo de conferencia do valor total da OS
SELECT 
    os.id AS numero_os,
    COALESCE(SUM(ios.quantidade * ios.preco_unitario), 0) AS total_calculado,
    os.valor_total AS total_gravado_na_os
FROM ordem_servico os
LEFT JOIN item_os ios ON os.id = ios.id_ordem_servico
GROUP BY os.id, os.valor_total;
