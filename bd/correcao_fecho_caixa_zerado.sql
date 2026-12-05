-- =====================================================================
-- CORRECÇÃO: FECHOS DE CAIXA A ZERO  (2026-12-06)
-- =====================================================================
--
-- O problema
--   A tela de venda (Venda Moderna) grava a data do documento sem hora
--   (dataVenda = dia às 00:00). O fecho conta as vendas do operador entre a
--   ABERTURA da caixa (ex.: 08:15) e o fecho; uma venda às "00:00" fica
--   antes da abertura e não entra: o fecho sai a zero.
--   Na nossa base de testes isto não acontecia porque tem o trigger
--   trg_venda_numero_diario, que põe a hora do servidor (NOW()) em cada
--   venda. As bases dos clientes não o têm.
--
-- O que este script faz (na base de dados seleccionada)
--   1) Instala o trigger trg_venda_numero_diario em tb_venda:
--        - documento com a data de hoje  -> dataVenda = NOW() (hora do servidor,
--          a mesma que a abertura da caixa usa);
--        - documento com data anterior (retroactivo) e sem hora -> junta-se a
--          hora gravada em tb_venda.hora; a data escolhida mantém-se;
--        - tb_venda.cont = número da venda no dia (Nº do dia no talão A6);
--          proformas, ND, NC e recibos (3, 4, 5, 6) ficam com 0.
--      A partir daqui os fechos novos saem certos.
--   2) Caixas AINDA ABERTAS com vendas às 00:00 feitas antes da abertura:
--      a abertura passa para o início desse dia (ou para o fecho anterior do
--      mesmo operador, se for mais tarde). O fecho de hoje já as conta.
--   3) Caixas JÁ FECHADAS a zero desde 2026-11-03 (data em que a tela nova
--      entrou) que tenham essas vendas: o mesmo acerto da abertura, e o total
--      e o nº de vendas gravados no fecho são recalculados. A reimpressão do
--      fecho mostra as vendas.
--   Os valores antigos ficam guardados na tabela correcao_fecho_20261206
--   (para consulta ou para repor). As vendas (tb_venda) NÃO são alteradas:
--   a data entra na assinatura (hash) dos documentos.
--
-- Como executar (no servidor do cliente; fazer antes um backup da base)
--   mysql -u root -p kitanda_db < correcao_fecho_caixa_zerado.sql
--   (ou abrir no HeidiSQL / Workbench com a base kitanda_db seleccionada e
--   executar tudo). Funciona em MySQL 5.1 ou superior.
--   Pode ser executado mais de uma vez: o trigger é recriado e as caixas já
--   acertadas não voltam a ser mexidas.
--   Se houver espelho (kitanda_db_1), executar também nessa base.
-- =====================================================================

DELIMITER $$

-- ---------------------------------------------------------------------
-- 1) Trigger: data/hora real em cada venda
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS `tmp_cria_idx_dataVenda`$$
CREATE PROCEDURE `tmp_cria_idx_dataVenda`()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                    WHERE TABLE_SCHEMA = DATABASE()
                      AND TABLE_NAME   = 'tb_venda'
                      AND INDEX_NAME   = 'idx_tb_venda_dataVenda') THEN
        ALTER TABLE `tb_venda` ADD INDEX `idx_tb_venda_dataVenda` (`dataVenda`);
    END IF;
END$$
CALL `tmp_cria_idx_dataVenda`()$$
DROP PROCEDURE `tmp_cria_idx_dataVenda`$$

DROP TRIGGER IF EXISTS `trg_venda_numero_diario`$$
CREATE TRIGGER `trg_venda_numero_diario` BEFORE INSERT ON `tb_venda` FOR EACH ROW
BEGIN
    DECLARE v_numero_diario INT;

    IF NEW.dataVenda IS NULL OR DATE(NEW.dataVenda) = CURDATE() THEN
        -- venda de hoje: hora do servidor (a mesma da abertura/fecho da caixa)
        SET NEW.dataVenda = NOW();
    ELSEIF TIME(NEW.dataVenda) = '00:00:00' AND NEW.hora IS NOT NULL THEN
        -- documento com data anterior escolhida: mantém o dia, junta a hora
        SET NEW.dataVenda = TIMESTAMP(DATE(NEW.dataVenda), NEW.hora);
    END IF;

    IF NEW.fk_documento IN (3, 4, 5, 6) THEN
        -- PP, ND, NC, RE: fora da contagem diária
        SET NEW.cont = 0;
    ELSE
        SELECT IFNULL(MAX(cont), 0) + 1
          INTO v_numero_diario
          FROM tb_venda
         WHERE dataVenda >= DATE(NEW.dataVenda)
           AND dataVenda <  DATE(NEW.dataVenda) + INTERVAL 1 DAY
           AND fk_documento NOT IN (3, 4, 5, 6);

        SET NEW.cont = v_numero_diario;
    END IF;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 2) e 3) Acertar as caixas com vendas às 00:00 antes da abertura
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `correcao_fecho_20261206` (
    `pk_caixa`               INT NOT NULL PRIMARY KEY,
    `data_abertura_antiga`   DATETIME NULL,
    `data_abertura_nova`     DATETIME NULL,
    `total_vendas_antigo`    DOUBLE NULL,
    `numero_vendas_antigo`   INT NULL,
    `data_fecho`             DATETIME NULL,
    `corrigido_em`           DATETIME NULL
);

DROP TEMPORARY TABLE IF EXISTS `tmp_cx_corrigir`;
CREATE TEMPORARY TABLE `tmp_cx_corrigir` (
    `pk_caixa`      INT NOT NULL PRIMARY KEY,
    `usuario`       INT NOT NULL,
    `abertura`      DATETIME NULL,
    `fecho`         DATETIME NULL,
    `nova_abertura` DATETIME NULL
);

-- caixas abertas (qualquer data) e fechadas a zero desde 2026-11-03,
-- ainda não corrigidas; nova abertura = início do dia, ou o fecho
-- anterior do mesmo operador se for mais tarde
INSERT INTO `tmp_cx_corrigir` (`pk_caixa`, `usuario`, `abertura`, `fecho`, `nova_abertura`)
SELECT c.pk_caixa, c.cod_usuario_abertura, c.data_abertura, c.data_fecho,
       GREATEST(CAST(DATE(c.data_abertura) AS DATETIME),
                COALESCE((SELECT MAX(p.data_fecho) FROM caixa p
                           WHERE p.cod_usuario_abertura = c.cod_usuario_abertura
                             AND p.pk_caixa < c.pk_caixa
                             AND p.data_fecho IS NOT NULL), '1900-01-01 00:00:00'))
  FROM caixa c
 WHERE c.data_abertura IS NOT NULL
   AND (c.data_fecho IS NULL
        OR (c.data_fecho >= '2026-11-03' AND COALESCE(c.total_vendas, 0) = 0))
   AND c.pk_caixa NOT IN (SELECT x.pk_caixa FROM `correcao_fecho_20261206` x);

-- só as que têm de facto vendas/recibos do operador às 00:00 entre a nova
-- abertura e a abertura gravada
DELETE t FROM `tmp_cx_corrigir` t
 WHERE t.nova_abertura >= t.abertura
    OR NOT EXISTS (SELECT 1 FROM tb_venda v
                    WHERE v.codigo_usuario = t.usuario
                      AND v.fk_documento IN (1, 6)
                      AND (v.status_eliminado IS NULL OR v.status_eliminado = 'false')
                      AND TIME(v.dataVenda) = '00:00:00'
                      AND v.dataVenda >= t.nova_abertura
                      AND v.dataVenda <  t.abertura);

INSERT INTO `correcao_fecho_20261206`
       (`pk_caixa`, `data_abertura_antiga`, `data_abertura_nova`, `total_vendas_antigo`,
        `numero_vendas_antigo`, `data_fecho`, `corrigido_em`)
SELECT c.pk_caixa, c.data_abertura, t.nova_abertura, c.total_vendas, c.numero_vendas, c.data_fecho, NOW()
  FROM caixa c JOIN `tmp_cx_corrigir` t ON t.pk_caixa = c.pk_caixa;

UPDATE caixa c JOIN `tmp_cx_corrigir` t ON t.pk_caixa = c.pk_caixa
   SET c.data_abertura = t.nova_abertura;

-- caixas fechadas: recalcular o total (valor recebido das FR, como no fecho)
-- e o número de vendas gravados
UPDATE caixa c
  JOIN (SELECT t.pk_caixa,
               COUNT(*) AS n,
               SUM(COALESCE((SELECT SUM(i.valor_real) FROM forma_pagamento_item i
                              WHERE i.fk_venda = v.codigo), v.total_venda, 0)) AS total
          FROM `tmp_cx_corrigir` t
          JOIN tb_venda v ON v.codigo_usuario = t.usuario
                         AND v.fk_documento = 1
                         AND (v.status_eliminado IS NULL OR v.status_eliminado = 'false')
                         AND v.dataVenda BETWEEN t.nova_abertura AND t.fecho
         WHERE t.fecho IS NOT NULL
         GROUP BY t.pk_caixa) s ON s.pk_caixa = c.pk_caixa
   SET c.total_vendas = s.total,
       c.numero_vendas = s.n;

DROP TEMPORARY TABLE IF EXISTS `tmp_cx_corrigir`;

-- ---------------------------------------------------------------------
-- Verificação
-- ---------------------------------------------------------------------
-- deve mostrar o trigger trg_venda_numero_diario (BEFORE INSERT em tb_venda)
SELECT TRIGGER_NAME, EVENT_OBJECT_TABLE, ACTION_TIMING, EVENT_MANIPULATION
  FROM information_schema.TRIGGERS
 WHERE TRIGGER_SCHEMA = DATABASE() AND EVENT_OBJECT_TABLE = 'tb_venda';

-- caixas acertadas por este script
SELECT r.pk_caixa, r.data_abertura_antiga, r.data_abertura_nova, r.data_fecho,
       r.total_vendas_antigo, c.total_vendas AS total_vendas_agora, c.numero_vendas
  FROM `correcao_fecho_20261206` r JOIN caixa c ON c.pk_caixa = r.pk_caixa
 ORDER BY r.pk_caixa;
