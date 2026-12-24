-- =====================================================================
-- Índices para a finalização da venda não ficar lenta com muitos dados.
--
-- Por cada artigo vendido o sistema procura o último movimento do produto
-- (movimentacao) e o trigger do stock procura/actualiza o registo do dia
-- (stock_diario). Sem índice, cada procura lê a tabela inteira e o UPDATE
-- do stock_diario bloqueia todas as linhas: os outros postos ficam à espera.
--
-- Instala na base ACTIVA (escolher a base antes de correr). Pode ser corrido
-- várias vezes. Correr com o caixa parado: a tabela fica bloqueada enquanto
-- o índice é criado. Também está no "Reajuste BD" (acerto_bd.sql).
-- =====================================================================
DELIMITER $$

DROP PROCEDURE IF EXISTS `tmp_indices_desempenho`$$
CREATE PROCEDURE `tmp_indices_desempenho`()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'movimentacao'
                      AND INDEX_NAME = 'idx_movimentacao_produto_data') THEN
        ALTER TABLE `movimentacao` ADD KEY `idx_movimentacao_produto_data` (`produto_id`,`data_mov`);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'stock_diario'
                      AND INDEX_NAME = 'idx_stock_diario_produto_armazem_data') THEN
        ALTER TABLE `stock_diario` ADD KEY `idx_stock_diario_produto_armazem_data` (`produto_id`,`armazem_id`,`data_registro`);
    END IF;
END$$
CALL `tmp_indices_desempenho`()$$
DROP PROCEDURE `tmp_indices_desempenho`$$

DELIMITER ;
