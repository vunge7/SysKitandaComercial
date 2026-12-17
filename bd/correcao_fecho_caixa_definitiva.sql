-- =====================================================================
-- FECHO DE CAIXA A ZERO - CORRECÇÃO DEFINITIVA  (2026-12-07)
-- Script único: substitui correcao_fecho_caixa_zerado.sql (06/12).
-- =====================================================================
--
-- Porque o fecho sai a zero
--   O fecho de um operador conta as FR e os RC FEITOS POR ELE entre a
--   ABERTURA e o FECHO da caixa dele. Nas bases dos clientes encontrámos:
--   a) vendas gravadas às 00:00 (tela de venda sem hora) -> ficam antes da
--      abertura;
--   b) abertura gravada com a hora do PC do posto e vendas com outra hora
--      (servidor ou outro PC): relógios diferentes empurram as vendas para
--      fora da caixa;
--   c) vendas feitas ANTES de abrir a caixa (versões antigas deixavam vender
--      sem caixa aberta; a caixa era aberta depois, horas mais tarde);
--   d) vendas feitas DEPOIS de fechar a caixa, no mesmo dia.
--
-- O que este script faz (na base seleccionada; pode correr-se várias vezes)
--   1) Triggers que impedem o problema daqui em diante, seja qual for a
--      versão do programa instalada nos postos:
--      - trg_venda_numero_diario (tb_venda): venda de hoje -> hora do
--        servidor; documento com data anterior e sem hora -> dia + hora;
--        cont = nº da venda no dia (como antes);
--      - trg_caixa_abertura (caixa): abertura com a hora do servidor; se o
--        operador já tiver vendido hoje sem caixa aberta (depois do último
--        fecho dele), a abertura recua até à primeira dessas vendas;
--      - trg_caixa_fecho (caixa): o fecho nunca fica antes da hora do
--        servidor (PC atrasado deixava as últimas vendas de fora).
--   2) Acerta as caixas desde @desde (por omissão 2026-11-01):
--      - abertura: recua até à primeira venda do operador feita antes da
--        abertura, no mesmo dia, depois do fecho anterior dele;
--      - fecho: estende-se até à última venda do operador feita depois do
--        fecho, no mesmo dia, que nenhuma caixa seguinte dele apanhou;
--      - nas caixas fechadas recalcula total_vendas e numero_vendas.
--      Os valores antigos ficam em correcao_fecho_caixa_log.
--      As vendas (tb_venda) NÃO são alteradas: a data entra no hash.
--   3) Mostra o diagnóstico: triggers, hora do servidor, caixas acertadas,
--      vendas que continuam sem caixa (ex.: vendidas por um utilizador que
--      nunca abriu caixa nesse dia) e caixas esquecidas abertas.
--
-- Como executar (no servidor do cliente; fazer antes um backup da base)
--   mysql -u root -p kitanda_db < correcao_fecho_caixa_definitiva.sql
--   ou no HeidiSQL / Workbench, com a base kitanda_db seleccionada:
--   abrir o ficheiro e executar tudo. MySQL 5.1 ou superior.
--   Se houver espelho (kitanda_db_1), executar também nessa base.
--   Atenção: em MySQL 5.1 só pode haver UM trigger BEFORE INSERT e UM
--   BEFORE UPDATE por tabela. Se a criação falhar com "multiple triggers",
--   ver SHOW TRIGGERS e apagar o trigger antigo da tabela indicada.
-- =====================================================================

SET @desde = '2026-11-01 00:00:00';

DELIMITER $$

-- ---------------------------------------------------------------------
-- 1) Índices e triggers
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS `tmp_fecho_indices`$$
CREATE PROCEDURE `tmp_fecho_indices`()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'tb_venda'
                      AND INDEX_NAME = 'idx_tb_venda_dataVenda') THEN
        ALTER TABLE `tb_venda` ADD INDEX `idx_tb_venda_dataVenda` (`dataVenda`);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'tb_venda'
                      AND INDEX_NAME = 'idx_tb_venda_usuario_data') THEN
        ALTER TABLE `tb_venda` ADD INDEX `idx_tb_venda_usuario_data` (`codigo_usuario`, `dataVenda`);
    END IF;
END$$
CALL `tmp_fecho_indices`()$$
DROP PROCEDURE `tmp_fecho_indices`$$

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

DROP TRIGGER IF EXISTS `trg_caixa_abertura`$$
CREATE TRIGGER `trg_caixa_abertura` BEFORE INSERT ON `caixa` FOR EACH ROW
BEGIN
    DECLARE v_abertas INT DEFAULT 0;
    DECLARE v_ultimo_fecho DATETIME;
    DECLARE v_primeira DATETIME;

    IF NEW.data_fecho IS NULL THEN
        SET NEW.data_abertura = NOW();

        -- vendas de hoje do operador ainda sem caixa: entram nesta
        SELECT COUNT(*) INTO v_abertas FROM caixa
         WHERE cod_usuario_abertura = NEW.cod_usuario_abertura AND data_fecho IS NULL;
        IF v_abertas = 0 THEN
            SELECT MAX(data_fecho) INTO v_ultimo_fecho FROM caixa
             WHERE cod_usuario_abertura = NEW.cod_usuario_abertura;
            SELECT MIN(IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                          TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda))
              INTO v_primeira
              FROM tb_venda v
             WHERE v.codigo_usuario = NEW.cod_usuario_abertura
               AND v.fk_documento IN (1, 6)
               AND v.dataVenda >= CURDATE()
               AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                      TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda)
                   > IFNULL(v_ultimo_fecho, '1900-01-01 00:00:00');
            IF v_primeira IS NOT NULL AND v_primeira < NEW.data_abertura THEN
                SET NEW.data_abertura = v_primeira;
            END IF;
        END IF;
    END IF;
END$$

DROP TRIGGER IF EXISTS `trg_caixa_fecho`$$
CREATE TRIGGER `trg_caixa_fecho` BEFORE UPDATE ON `caixa` FOR EACH ROW
BEGIN
    -- ao fechar: nunca antes da hora do servidor (PC atrasado)
    IF OLD.data_fecho IS NULL AND NEW.data_fecho IS NOT NULL AND NEW.data_fecho < NOW() THEN
        SET NEW.data_fecho = NOW();
    END IF;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 2) Acertar as caixas já gravadas
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `correcao_fecho_caixa_log` (
    `id`                     INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `pk_caixa`               INT NOT NULL,
    `operador`               INT NULL,
    `data_abertura_antiga`   DATETIME NULL,
    `data_abertura_nova`     DATETIME NULL,
    `data_fecho_antiga`      DATETIME NULL,
    `data_fecho_nova`        DATETIME NULL,
    `total_vendas_antigo`    DOUBLE NULL,
    `numero_vendas_antigo`   INT NULL,
    `corrigido_em`           DATETIME NULL
);

SET @agora = NOW();

-- 2a) abertura (primeiro): vendas do operador antes da abertura, no mesmo dia, depois do
--     fecho anterior dele -> ficam na caixa em que ele as cobrou depois
DROP TEMPORARY TABLE IF EXISTS `tmp_ab`;
CREATE TEMPORARY TABLE `tmp_ab` (
    `pk_caixa` INT NOT NULL PRIMARY KEY,
    `nova_abertura` DATETIME NULL
);
INSERT INTO `tmp_ab` (`pk_caixa`, `nova_abertura`)
SELECT c.pk_caixa,
       (SELECT MIN(IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                      TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda))
          FROM tb_venda v
         WHERE v.codigo_usuario = c.cod_usuario_abertura
           AND v.fk_documento IN (1, 6)
           AND (v.status_eliminado IS NULL OR v.status_eliminado = 'false')
           AND v.dataVenda >= DATE(c.data_abertura)
           AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                  TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda) < c.data_abertura
           AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                  TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda)
               > IFNULL((SELECT MAX(p.data_fecho) FROM caixa p
                          WHERE p.cod_usuario_abertura = c.cod_usuario_abertura
                            AND p.pk_caixa < c.pk_caixa), '1900-01-01 00:00:00'))
  FROM caixa c
 WHERE c.data_abertura IS NOT NULL
   AND (c.data_abertura >= @desde OR c.data_fecho IS NULL);
DELETE FROM `tmp_ab` WHERE `nova_abertura` IS NULL;

INSERT INTO `correcao_fecho_caixa_log`
       (`pk_caixa`, `operador`, `data_abertura_antiga`, `data_abertura_nova`, `data_fecho_antiga`,
        `data_fecho_nova`, `total_vendas_antigo`, `numero_vendas_antigo`, `corrigido_em`)
SELECT c.pk_caixa, c.cod_usuario_abertura, c.data_abertura, t.nova_abertura, c.data_fecho,
       c.data_fecho, c.total_vendas, c.numero_vendas, @agora
  FROM caixa c JOIN `tmp_ab` t ON t.pk_caixa = c.pk_caixa;

UPDATE caixa c JOIN `tmp_ab` t ON t.pk_caixa = c.pk_caixa
   SET c.data_abertura = t.nova_abertura;

-- 2b) fecho: vendas do operador depois do fecho, no mesmo dia, que continuam sem caixa
--     (não há caixa seguinte dele nesse dia que as apanhe)
DROP TEMPORARY TABLE IF EXISTS `tmp_fx`;
CREATE TEMPORARY TABLE `tmp_fx` (
    `pk_caixa` INT NOT NULL PRIMARY KEY,
    `novo_fecho` DATETIME NULL
);
INSERT INTO `tmp_fx` (`pk_caixa`, `novo_fecho`)
SELECT c.pk_caixa,
       (SELECT MAX(IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                      TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda))
          FROM tb_venda v
         WHERE v.codigo_usuario = c.cod_usuario_abertura
           AND v.fk_documento IN (1, 6)
           AND (v.status_eliminado IS NULL OR v.status_eliminado = 'false')
           AND v.dataVenda >= DATE(c.data_fecho)
           AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                  TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda) > c.data_fecho
           AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                  TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda) < DATE(c.data_fecho) + INTERVAL 1 DAY
           AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                  TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda)
               < IFNULL((SELECT MIN(n.data_abertura) FROM caixa n
                          WHERE n.cod_usuario_abertura = c.cod_usuario_abertura
                            AND n.pk_caixa > c.pk_caixa), '9999-12-31 00:00:00'))
  FROM caixa c
 WHERE c.data_fecho IS NOT NULL
   AND c.data_abertura >= @desde;
DELETE FROM `tmp_fx` WHERE `novo_fecho` IS NULL;

INSERT INTO `correcao_fecho_caixa_log`
       (`pk_caixa`, `operador`, `data_abertura_antiga`, `data_abertura_nova`, `data_fecho_antiga`,
        `data_fecho_nova`, `total_vendas_antigo`, `numero_vendas_antigo`, `corrigido_em`)
SELECT c.pk_caixa, c.cod_usuario_abertura, c.data_abertura, c.data_abertura, c.data_fecho,
       t.novo_fecho, c.total_vendas, c.numero_vendas, @agora
  FROM caixa c JOIN `tmp_fx` t ON t.pk_caixa = c.pk_caixa;

UPDATE caixa c JOIN `tmp_fx` t ON t.pk_caixa = c.pk_caixa
   SET c.data_fecho = t.novo_fecho;

-- 2c) caixas fechadas acertadas agora: recalcular o total (valor recebido das FR,
--     como no fecho) e o número de vendas gravados
UPDATE caixa c
  JOIN (SELECT k.pk_caixa,
               COUNT(v.codigo) AS n,
               IFNULL(SUM(IFNULL((SELECT SUM(i.valor_real) FROM forma_pagamento_item i
                                   WHERE i.fk_venda = v.codigo), IFNULL(v.total_venda, 0))), 0) AS total
          FROM caixa k
          LEFT JOIN tb_venda v
                 ON v.codigo_usuario = k.cod_usuario_abertura
                AND v.fk_documento = 1
                AND (v.status_eliminado IS NULL OR v.status_eliminado = 'false')
                AND v.dataVenda >= DATE(k.data_abertura)
                AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                       TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda)
                    BETWEEN k.data_abertura AND k.data_fecho
         WHERE k.data_fecho IS NOT NULL
           AND k.pk_caixa IN (SELECT l.pk_caixa FROM `correcao_fecho_caixa_log` l WHERE l.corrigido_em = @agora)
         GROUP BY k.pk_caixa) s ON s.pk_caixa = c.pk_caixa
   SET c.total_vendas = s.total,
       c.numero_vendas = s.n;

DROP TEMPORARY TABLE IF EXISTS `tmp_fx`;
DROP TEMPORARY TABLE IF EXISTS `tmp_ab`;

-- ---------------------------------------------------------------------
-- 3) Diagnóstico
-- ---------------------------------------------------------------------
-- 3.1 devem aparecer os 3 triggers
SELECT TRIGGER_NAME, EVENT_OBJECT_TABLE, ACTION_TIMING, EVENT_MANIPULATION
  FROM information_schema.TRIGGERS
 WHERE TRIGGER_SCHEMA = DATABASE() AND EVENT_OBJECT_TABLE IN ('tb_venda', 'caixa')
 ORDER BY EVENT_OBJECT_TABLE, TRIGGER_NAME;

-- 3.2 hora do servidor: comparar com o relógio dos postos (deve ser igual)
SELECT NOW() AS hora_do_servidor;

-- 3.3 caixas acertadas nesta execução
SELECT l.pk_caixa, l.operador, l.data_abertura_antiga, l.data_abertura_nova,
       l.data_fecho_antiga, l.data_fecho_nova,
       l.total_vendas_antigo, c.total_vendas AS total_vendas_agora, c.numero_vendas
  FROM `correcao_fecho_caixa_log` l JOIN caixa c ON c.pk_caixa = l.pk_caixa
 WHERE l.corrigido_em = @agora
 ORDER BY l.pk_caixa, l.id;

-- 3.4 FR/RC que continuam fora de qualquer caixa do próprio operador
--     (vendeu num dia em que não abriu caixa, ou vendeu na caixa de outro
--     utilizador). Não se mexe nestas: decidir com o cliente.
SELECT v.codigo_usuario AS operador, u.nome, DATE(v.dataVenda) AS dia,
       COUNT(*) AS documentos, SUM(IFNULL(v.total_venda, 0)) AS total
  FROM tb_venda v
  LEFT JOIN tb_usuario u ON u.codigo = v.codigo_usuario
 WHERE v.fk_documento IN (1, 6)
   AND (v.status_eliminado IS NULL OR v.status_eliminado = 'false')
   AND v.dataVenda >= @desde
   AND NOT EXISTS (SELECT 1 FROM caixa k
                    WHERE k.cod_usuario_abertura = v.codigo_usuario
                      AND IF(TIME(v.dataVenda) = '00:00:00' AND v.hora IS NOT NULL,
                             TIMESTAMP(DATE(v.dataVenda), v.hora), v.dataVenda)
                          BETWEEN k.data_abertura AND IFNULL(k.data_fecho, NOW()))
 GROUP BY v.codigo_usuario, u.nome, DATE(v.dataVenda)
 ORDER BY dia, operador;

-- 3.5 caixas abertas há mais de um dia (esquecidas): fechar no programa
SELECT c.pk_caixa, c.cod_usuario_abertura AS operador, c.usuario_abertura, c.data_abertura
  FROM caixa c
 WHERE c.data_fecho IS NULL AND c.data_abertura < CURDATE()
 ORDER BY c.data_abertura;
