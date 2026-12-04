-- =====================================================================
-- Lavandaria: peças de cada serviço (alterações à BD de 01/12/2026)
-- =====================================================================
--
-- Única alteração à base de dados feita hoje:
--   * tabela nova tb_produto_pecas  — as peças que um serviço leva, com
--     quantidade ("Fato completo" = Casaco 1, Calça 1, Colete 1).
--     Cada peça dá uma etiqueta na recolha; a factura mostra o serviço e,
--     por baixo, "Inclui: ...". Editada em Produtos -> "Peças do serviço".
--   * migração das associações antigas por tb_produto.cod_pai para a
--     tabela nova (e o cod_pai desses filhos volta a 0).
--
-- (A configuração das etiquetas — modo, colunas, distância da lâmina —
--  NÃO está na BD: fica em etiquetas.properties na pasta do programa.)
--
-- O programa faz isto sozinho ao abrir a Lavandaria, a Recolha, a Entrega
-- ou a Reimpressão (comercial.lavandaria.PecasServico.garantir). Este
-- script serve para preparar uma base à mão.
--
-- Execução (MySQL 5.1), indicando a base:
--   mysql -u root -p kitanda_db < bd/lavandaria_pecas_servico.sql
-- Pode ser executado várias vezes: a tabela só é criada se faltar e só se
-- migram os serviços que ainda não têm peças na tabela nova.
-- =====================================================================

CREATE TABLE IF NOT EXISTS tb_produto_pecas (
    pk_peca     INT          NOT NULL AUTO_INCREMENT,
    fk_produto  INT          NOT NULL,              -- tb_produto.codigo (o serviço vendido)
    designacao  VARCHAR(120) NOT NULL,              -- nome da peça na etiqueta
    quantidade  INT          NOT NULL DEFAULT 1,    -- etiquetas desta peça por unidade do serviço
    ordem       INT          NOT NULL DEFAULT 0,    -- ordem das etiquetas
    PRIMARY KEY (pk_peca),
    KEY idx_produto_pecas_produto (fk_produto)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;            -- latin1 como tb_produto

-- ---------------------------------------------------------------------
-- Migração das associações por cod_pai (só serviços ainda sem peças)
-- ---------------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS tmp_migrar_cod_pai;
CREATE TEMPORARY TABLE tmp_migrar_cod_pai AS
    SELECT f.codigo AS filho, f.cod_pai AS pai, f.designacao
      FROM tb_produto f
     WHERE f.cod_pai > 0
       AND f.cod_pai <> f.codigo
       AND NOT EXISTS (SELECT 1 FROM tb_produto_pecas pp WHERE pp.fk_produto = f.cod_pai);

START TRANSACTION;

INSERT INTO tb_produto_pecas (fk_produto, designacao, quantidade, ordem)
    SELECT pai, LEFT(designacao, 120), 1, 0
      FROM tmp_migrar_cod_pai
     ORDER BY pai, filho;

UPDATE tb_produto p
  JOIN tmp_migrar_cod_pai t ON t.filho = p.codigo
   SET p.cod_pai = 0;

COMMIT;

SELECT COUNT(*) AS associacoes_migradas FROM tmp_migrar_cod_pai;
DROP TEMPORARY TABLE IF EXISTS tmp_migrar_cod_pai;
