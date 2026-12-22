-- =====================================================================
-- acerto_bd.sql — Reajuste BD (botão do login, só para o utilizador nº 15)
-- Estrutura da última versão (kitanda_db_rest), gerado em 14/12/2026 03:37 por bd/gerar_acerto_bd.py
-- Só estrutura e ENUM; dos registos, só a tb_permissao é completada.
-- As linhas "-- @..." são verificadas pelo programa (util.acerto.AcertoBD) antes de cada passo:
--   @coluna t|c          cria a coluna só se faltar
--   @tipo t|c|tipo|nulo|omissão   alarga o tipo (nunca estreita), junta os valores do ENUM
--   @indice t|nome|colunas   cria o índice só se não houver um com as mesmas colunas
--   @fk t|nome|coluna|tabela  cria a chave estrangeira só se faltar
--   @rotina TIPO|nome / @vista nome   cria se faltar, senão substitui pela última versão
-- =====================================================================

SET NAMES utf8;
SET FOREIGN_KEY_CHECKS = 0;
SET @modo_antes = @@sql_mode;
SET sql_mode = '';

-- ---------------------------------------------------------------------
-- 1. Colunas em falta nas tabelas que já existem
-- ---------------------------------------------------------------------
-- @coluna accesso_armazem|pk_accesso_armazem
ALTER TABLE `accesso_armazem` ADD COLUMN `pk_accesso_armazem` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna accesso_armazem|fk_usuario
ALTER TABLE `accesso_armazem` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `pk_accesso_armazem`;
-- @coluna accesso_armazem|fk_armazem
ALTER TABLE `accesso_armazem` ADD COLUMN `fk_armazem` int(10) unsigned NOT NULL AFTER `fk_usuario`;
-- @coluna accesso_armazem|data_time
ALTER TABLE `accesso_armazem` ADD COLUMN `data_time` datetime DEFAULT NULL AFTER `fk_armazem`;
-- @coluna acerto_stock|pk_acerto_stock
ALTER TABLE `acerto_stock` ADD COLUMN `pk_acerto_stock` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna acerto_stock|data_hora
ALTER TABLE `acerto_stock` ADD COLUMN `data_hora` datetime NOT NULL AFTER `pk_acerto_stock`;
-- @coluna acerto_stock|cod_produto
ALTER TABLE `acerto_stock` ADD COLUMN `cod_produto` int(10) unsigned NOT NULL AFTER `data_hora`;
-- @coluna acerto_stock|designacao_produto
ALTER TABLE `acerto_stock` ADD COLUMN `designacao_produto` varchar(150) NOT NULL AFTER `cod_produto`;
-- @coluna acerto_stock|cod_usuario
ALTER TABLE `acerto_stock` ADD COLUMN `cod_usuario` int(10) unsigned NOT NULL AFTER `designacao_produto`;
-- @coluna acerto_stock|nome_usuario
ALTER TABLE `acerto_stock` ADD COLUMN `nome_usuario` varchar(100) NOT NULL AFTER `cod_usuario`;
-- @coluna acerto_stock|qtd_anterior
ALTER TABLE `acerto_stock` ADD COLUMN `qtd_anterior` double NOT NULL AFTER `nome_usuario`;
-- @coluna acerto_stock|qtd_acerto
ALTER TABLE `acerto_stock` ADD COLUMN `qtd_acerto` double NOT NULL AFTER `qtd_anterior`;
-- @coluna acerto_stock|qtd_depois
ALTER TABLE `acerto_stock` ADD COLUMN `qtd_depois` double NOT NULL AFTER `qtd_acerto`;
-- @coluna acerto_stock|cod_armazem
ALTER TABLE `acerto_stock` ADD COLUMN `cod_armazem` int(10) unsigned NOT NULL AFTER `qtd_depois`;
-- @coluna acerto_stock|designcao_armazem
ALTER TABLE `acerto_stock` ADD COLUMN `designcao_armazem` varchar(100) NOT NULL AFTER `cod_armazem`;
-- @coluna acerto_stock|motivo_acerto
ALTER TABLE `acerto_stock` ADD COLUMN `motivo_acerto` varchar(500) DEFAULT NULL AFTER `designcao_armazem`;
-- @coluna agregado_familiar|pk_agregado_familiar
ALTER TABLE `agregado_familiar` ADD COLUMN `pk_agregado_familiar` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna agregado_familiar|nome_filho
ALTER TABLE `agregado_familiar` ADD COLUMN `nome_filho` varchar(100) DEFAULT NULL AFTER `pk_agregado_familiar`;
-- @coluna agregado_familiar|data_nascimento
ALTER TABLE `agregado_familiar` ADD COLUMN `data_nascimento` date DEFAULT NULL AFTER `nome_filho`;
-- @coluna agregado_familiar|valor
ALTER TABLE `agregado_familiar` ADD COLUMN `valor` double DEFAULT NULL AFTER `data_nascimento`;
-- @coluna agregado_familiar|fk_funcionario
ALTER TABLE `agregado_familiar` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `valor`;
-- @coluna amortizacao|pk_amortizacao
ALTER TABLE `amortizacao` ADD COLUMN `pk_amortizacao` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna amortizacao|data
ALTER TABLE `amortizacao` ADD COLUMN `data` date DEFAULT NULL AFTER `pk_amortizacao`;
-- @coluna amortizacao|hora
ALTER TABLE `amortizacao` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna amortizacao|valor
ALTER TABLE `amortizacao` ADD COLUMN `valor` double DEFAULT NULL AFTER `hora`;
-- @coluna amortizacao|fk_venda
ALTER TABLE `amortizacao` ADD COLUMN `fk_venda` int(11) NOT NULL AFTER `valor`;
-- @coluna amortizacao|fk_usuario
ALTER TABLE `amortizacao` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `fk_venda`;
-- @coluna amortizacao|cod_fact
ALTER TABLE `amortizacao` ADD COLUMN `cod_fact` varchar(100) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna amortizacao|ref_cod_fact
ALTER TABLE `amortizacao` ADD COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL AFTER `cod_fact`;
-- @coluna amortizacao_divida|pk_amortizacao_divida
ALTER TABLE `amortizacao_divida` ADD COLUMN `pk_amortizacao_divida` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna amortizacao_divida|fk_usuario
ALTER TABLE `amortizacao_divida` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `pk_amortizacao_divida`;
-- @coluna amortizacao_divida|data
ALTER TABLE `amortizacao_divida` ADD COLUMN `data` datetime DEFAULT NULL AFTER `fk_usuario`;
-- @coluna amortizacao_divida|valor_pendente
ALTER TABLE `amortizacao_divida` ADD COLUMN `valor_pendente` double DEFAULT NULL AFTER `data`;
-- @coluna amortizacao_divida|valor_entregue
ALTER TABLE `amortizacao_divida` ADD COLUMN `valor_entregue` double DEFAULT NULL AFTER `valor_pendente`;
-- @coluna amortizacao_divida|troco
ALTER TABLE `amortizacao_divida` ADD COLUMN `troco` double DEFAULT NULL AFTER `valor_entregue`;
-- @coluna amortizacao_divida|obs
ALTER TABLE `amortizacao_divida` ADD COLUMN `obs` varchar(200) DEFAULT NULL AFTER `troco`;
-- @coluna amortizacao_divida|desconto
ALTER TABLE `amortizacao_divida` ADD COLUMN `desconto` double DEFAULT NULL AFTER `obs`;
-- @coluna amortizacao_divida|fk_venda
ALTER TABLE `amortizacao_divida` ADD COLUMN `fk_venda` int(11) DEFAULT NULL AFTER `desconto`;
-- @coluna amortizacao_divida|ref_cod_fact
ALTER TABLE `amortizacao_divida` ADD COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL AFTER `fk_venda`;
-- @coluna amortizacao_divida|total_venda_fact
ALTER TABLE `amortizacao_divida` ADD COLUMN `total_venda_fact` double DEFAULT NULL AFTER `ref_cod_fact`;
-- @coluna amortizacao_divida|valor_pago
ALTER TABLE `amortizacao_divida` ADD COLUMN `valor_pago` decimal(30,2) DEFAULT NULL AFTER `total_venda_fact`;
-- @coluna amortizacao_divida|net_total
ALTER TABLE `amortizacao_divida` ADD COLUMN `net_total` decimal(30,2) DEFAULT '0.00' AFTER `valor_pago`;
-- @coluna amortizacao_divida|tax
ALTER TABLE `amortizacao_divida` ADD COLUMN `tax` decimal(10,2) DEFAULT '0.00' AFTER `net_total`;
-- @coluna anexos|pk_anexos
ALTER TABLE `anexos` ADD COLUMN `pk_anexos` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna anexos|data_hora
ALTER TABLE `anexos` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `pk_anexos`;
-- @coluna anexos|nome_ficheiro
ALTER TABLE `anexos` ADD COLUMN `nome_ficheiro` varchar(100) DEFAULT NULL AFTER `data_hora`;
-- @coluna anexos|descricao
ALTER TABLE `anexos` ADD COLUMN `descricao` varchar(200) DEFAULT NULL AFTER `nome_ficheiro`;
-- @coluna anexos|fk_funcionario
ALTER TABLE `anexos` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `descricao`;
-- @coluna anexos|fk_usuario
ALTER TABLE `anexos` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `fk_funcionario`;
-- @coluna anexos|caminho
ALTER TABLE `anexos` ADD COLUMN `caminho` varchar(100) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna anexos|caminho_ficheiro
ALTER TABLE `anexos` ADD COLUMN `caminho_ficheiro` varchar(45) DEFAULT NULL AFTER `caminho`;
-- @coluna ano_economico|pk_ano_economico
ALTER TABLE `ano_economico` ADD COLUMN `pk_ano_economico` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna ano_economico|designacao
ALTER TABLE `ano_economico` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_ano_economico`;
-- @coluna ano_economico|serie
ALTER TABLE `ano_economico` ADD COLUMN `serie` varchar(45) DEFAULT NULL AFTER `designacao`;
-- @coluna ano_economico|data_inicio
ALTER TABLE `ano_economico` ADD COLUMN `data_inicio` date DEFAULT NULL AFTER `serie`;
-- @coluna ano_economico|data_fim
ALTER TABLE `ano_economico` ADD COLUMN `data_fim` date DEFAULT NULL AFTER `data_inicio`;
-- @coluna caixa|pk_caixa
ALTER TABLE `caixa` ADD COLUMN `pk_caixa` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna caixa|data_abertura
ALTER TABLE `caixa` ADD COLUMN `data_abertura` datetime DEFAULT NULL AFTER `pk_caixa`;
-- @coluna caixa|data_fecho
ALTER TABLE `caixa` ADD COLUMN `data_fecho` datetime DEFAULT NULL AFTER `data_abertura`;
-- @coluna caixa|total_vendas
ALTER TABLE `caixa` ADD COLUMN `total_vendas` double DEFAULT NULL AFTER `data_fecho`;
-- @coluna caixa|numero_vendas
ALTER TABLE `caixa` ADD COLUMN `numero_vendas` int(11) DEFAULT NULL AFTER `total_vendas`;
-- @coluna caixa|valor_inicial
ALTER TABLE `caixa` ADD COLUMN `valor_inicial` double DEFAULT NULL AFTER `numero_vendas`;
-- @coluna caixa|usuario_fecho
ALTER TABLE `caixa` ADD COLUMN `usuario_fecho` varchar(100) DEFAULT NULL AFTER `valor_inicial`;
-- @coluna caixa|usuario_abertura
ALTER TABLE `caixa` ADD COLUMN `usuario_abertura` varchar(100) DEFAULT NULL AFTER `usuario_fecho`;
-- @coluna caixa|cod_usuario_abertura
ALTER TABLE `caixa` ADD COLUMN `cod_usuario_abertura` int(10) unsigned DEFAULT NULL AFTER `usuario_abertura`;
-- @coluna caixa|cod_usuario_fecho
ALTER TABLE `caixa` ADD COLUMN `cod_usuario_fecho` int(10) unsigned DEFAULT NULL AFTER `cod_usuario_abertura`;
-- @coluna caixa|total_desconto
ALTER TABLE `caixa` ADD COLUMN `total_desconto` decimal(30,2) DEFAULT NULL AFTER `cod_usuario_fecho`;
-- @coluna caixa|total_iva
ALTER TABLE `caixa` ADD COLUMN `total_iva` decimal(30,2) DEFAULT NULL AFTER `total_desconto`;
-- @coluna caixa|total_iliquido
ALTER TABLE `caixa` ADD COLUMN `total_iliquido` decimal(30,2) DEFAULT NULL AFTER `total_iva`;
-- @coluna caixa|numero_fecho
ALTER TABLE `caixa` ADD COLUMN `numero_fecho` int(11) DEFAULT NULL AFTER `total_iliquido`;
-- @coluna cambio|pk_cambio
ALTER TABLE `cambio` ADD COLUMN `pk_cambio` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna cambio|valor
ALTER TABLE `cambio` ADD COLUMN `valor` double DEFAULT NULL AFTER `pk_cambio`;
-- @coluna cambio|data_hora
ALTER TABLE `cambio` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `valor`;
-- @coluna cambio|fk_moeda
ALTER TABLE `cambio` ADD COLUMN `fk_moeda` int(11) NOT NULL AFTER `data_hora`;
-- @coluna compras|pk_compra
ALTER TABLE `compras` ADD COLUMN `pk_compra` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna compras|data_compra
ALTER TABLE `compras` ADD COLUMN `data_compra` datetime DEFAULT NULL AFTER `pk_compra`;
-- @coluna compras|total_compra
ALTER TABLE `compras` ADD COLUMN `total_compra` double DEFAULT NULL AFTER `data_compra`;
-- @coluna compras|nome_fornecedor
ALTER TABLE `compras` ADD COLUMN `nome_fornecedor` varchar(100) DEFAULT NULL AFTER `total_compra`;
-- @coluna compras|hash_cod
ALTER TABLE `compras` ADD COLUMN `hash_cod` varchar(1000) DEFAULT NULL AFTER `nome_fornecedor`;
-- @coluna compras|cod_fact
ALTER TABLE `compras` ADD COLUMN `cod_fact` varchar(100) DEFAULT NULL AFTER `hash_cod`;
-- @coluna compras|ref_cod_fact
ALTER TABLE `compras` ADD COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL AFTER `cod_fact`;
-- @coluna compras|total_iva
ALTER TABLE `compras` ADD COLUMN `total_iva` double DEFAULT NULL AFTER `ref_cod_fact`;
-- @coluna compras|assinatura
ALTER TABLE `compras` ADD COLUMN `assinatura` varchar(50) DEFAULT NULL AFTER `total_iva`;
-- @coluna compras|total_por_extenso
ALTER TABLE `compras` ADD COLUMN `total_por_extenso` varchar(200) DEFAULT NULL AFTER `assinatura`;
-- @coluna compras|codigo_usuario
ALTER TABLE `compras` ADD COLUMN `codigo_usuario` int(11) DEFAULT NULL AFTER `total_por_extenso`;
-- @coluna compras|desconto_comercial
ALTER TABLE `compras` ADD COLUMN `desconto_comercial` double DEFAULT NULL AFTER `codigo_usuario`;
-- @coluna compras|desconto_financeiro
ALTER TABLE `compras` ADD COLUMN `desconto_financeiro` double DEFAULT NULL AFTER `desconto_comercial`;
-- @coluna compras|desconto_total
ALTER TABLE `compras` ADD COLUMN `desconto_total` double DEFAULT NULL AFTER `desconto_financeiro`;
-- @coluna compras|total_incidencia
ALTER TABLE `compras` ADD COLUMN `total_incidencia` double DEFAULT NULL AFTER `desconto_total`;
-- @coluna compras|obs
ALTER TABLE `compras` ADD COLUMN `obs` varchar(200) DEFAULT NULL AFTER `total_incidencia`;
-- @coluna compras|total_geral
ALTER TABLE `compras` ADD COLUMN `total_geral` double DEFAULT NULL AFTER `obs`;
-- @coluna compras|valor_entregue
ALTER TABLE `compras` ADD COLUMN `valor_entregue` double DEFAULT NULL AFTER `total_geral`;
-- @coluna compras|troco
ALTER TABLE `compras` ADD COLUMN `troco` double DEFAULT NULL AFTER `valor_entregue`;
-- @coluna compras|total_incidencia_isento
ALTER TABLE `compras` ADD COLUMN `total_incidencia_isento` double DEFAULT NULL AFTER `troco`;
-- @coluna compras|data_limite_levantamento
ALTER TABLE `compras` ADD COLUMN `data_limite_levantamento` date DEFAULT NULL AFTER `total_incidencia_isento`;
-- @coluna compras|fk_documento
ALTER TABLE `compras` ADD COLUMN `fk_documento` int(11) NOT NULL AFTER `data_limite_levantamento`;
-- @coluna compras|fk_fornecedor
ALTER TABLE `compras` ADD COLUMN `fk_fornecedor` int(11) DEFAULT NULL AFTER `fk_documento`;
-- @coluna compras|idArmazemFK
ALTER TABLE `compras` ADD COLUMN `idArmazemFK` int(10) unsigned DEFAULT '1' AFTER `fk_fornecedor`;
-- @coluna compras|fornecedor_nif
ALTER TABLE `compras` ADD COLUMN `fornecedor_nif` varchar(75) DEFAULT NULL AFTER `idArmazemFK`;
-- @coluna compras|fk_ano_economico
ALTER TABLE `compras` ADD COLUMN `fk_ano_economico` int(11) DEFAULT NULL AFTER `fornecedor_nif`;
-- @coluna compras|autorizado
ALTER TABLE `compras` ADD COLUMN `autorizado` tinyint(1) DEFAULT '0' AFTER `fk_ano_economico`;
-- @coluna compras|despacho_encomenda
ALTER TABLE `compras` ADD COLUMN `despacho_encomenda` tinyint(1) DEFAULT '0' AFTER `autorizado`;
-- @coluna compras|encomendado
ALTER TABLE `compras` ADD COLUMN `encomendado` tinyint(1) DEFAULT '0' AFTER `despacho_encomenda`;
-- @coluna compras|status_eliminado
ALTER TABLE `compras` ADD COLUMN `status_eliminado` varchar(45) DEFAULT 'false' AFTER `encomendado`;
-- @coluna compras|status_recibo
ALTER TABLE `compras` ADD COLUMN `status_recibo` tinyint(4) DEFAULT '0' AFTER `status_eliminado`;
-- @coluna compras|valor_por_pagar
ALTER TABLE `compras` ADD COLUMN `valor_por_pagar` decimal(30,2) DEFAULT NULL AFTER `status_recibo`;
-- @coluna compras|valor_pago
ALTER TABLE `compras` ADD COLUMN `valor_pago` decimal(30,2) DEFAULT NULL AFTER `valor_por_pagar`;
-- @coluna compras|doc_vosso
ALTER TABLE `compras` ADD COLUMN `doc_vosso` varchar(45) DEFAULT NULL AFTER `valor_pago`;
-- @coluna compras|doc_vosso_numero
ALTER TABLE `compras` ADD COLUMN `doc_vosso_numero` varchar(45) DEFAULT NULL AFTER `doc_vosso`;
-- @coluna compras|doc_vosso_data
ALTER TABLE `compras` ADD COLUMN `doc_vosso_data` date DEFAULT NULL AFTER `doc_vosso_numero`;
-- @coluna compras|doc_vosso_data_vencimento
ALTER TABLE `compras` ADD COLUMN `doc_vosso_data_vencimento` date DEFAULT NULL AFTER `doc_vosso_data`;
-- @coluna configuracao_mes_comeco|id
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna configuracao_mes_comeco|data_cadastro
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `data_cadastro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER `id`;
-- @coluna configuracao_mes_comeco|mes_id
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `mes_id` int(11) NOT NULL AFTER `data_cadastro`;
-- @coluna configuracao_mes_comeco|produto_id
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `produto_id` int(11) NOT NULL AFTER `mes_id`;
-- @coluna configuracao_mes_comeco|usuario_id
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `usuario_id` int(11) NOT NULL AFTER `produto_id`;
-- @coluna configuracao_mes_comeco|duracao
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `duracao` int(11) NOT NULL AFTER `usuario_id`;
-- @coluna configuracao_mes_comeco|cliente_id
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `cliente_id` int(11) NOT NULL AFTER `duracao`;
-- @coluna configuracao_mes_comeco|ano_inicio
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `ano_inicio` int(11) NOT NULL DEFAULT '0' AFTER `cliente_id`;
-- @coluna configuracao_mes_comeco|dia_pagamento
ALTER TABLE `configuracao_mes_comeco` ADD COLUMN `dia_pagamento` int(11) NOT NULL DEFAULT '0' AFTER `ano_inicio`;
-- @coluna conta_movimentos|pk_conta_movimento
ALTER TABLE `conta_movimentos` ADD COLUMN `pk_conta_movimento` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna conta_movimentos|data_hora
ALTER TABLE `conta_movimentos` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `pk_conta_movimento`;
-- @coluna conta_movimentos|conta_id
ALTER TABLE `conta_movimentos` ADD COLUMN `conta_id` int(10) unsigned DEFAULT NULL AFTER `data_hora`;
-- @coluna conta_movimentos|conta_designacao
ALTER TABLE `conta_movimentos` ADD COLUMN `conta_designacao` varchar(100) DEFAULT NULL AFTER `conta_id`;
-- @coluna conta_movimentos|saldo_anterior
ALTER TABLE `conta_movimentos` ADD COLUMN `saldo_anterior` decimal(30,2) DEFAULT NULL AFTER `conta_designacao`;
-- @coluna conta_movimentos|valor_entrada
ALTER TABLE `conta_movimentos` ADD COLUMN `valor_entrada` decimal(30,2) DEFAULT NULL AFTER `saldo_anterior`;
-- @coluna conta_movimentos|valor_saida
ALTER TABLE `conta_movimentos` ADD COLUMN `valor_saida` decimal(30,2) DEFAULT NULL AFTER `valor_entrada`;
-- @coluna conta_movimentos|saldo_final
ALTER TABLE `conta_movimentos` ADD COLUMN `saldo_final` decimal(30,2) DEFAULT NULL AFTER `valor_saida`;
-- @coluna conta_movimentos|tipo
ALTER TABLE `conta_movimentos` ADD COLUMN `tipo` enum('Entrada','Saida') DEFAULT NULL AFTER `saldo_final`;
-- @coluna conta_movimentos|descricao
ALTER TABLE `conta_movimentos` ADD COLUMN `descricao` varchar(500) DEFAULT NULL AFTER `tipo`;
-- @coluna conta_movimentos|documento
ALTER TABLE `conta_movimentos` ADD COLUMN `documento` varchar(75) DEFAULT NULL AFTER `descricao`;
-- @coluna conta_movimentos|cod_operacao
ALTER TABLE `conta_movimentos` ADD COLUMN `cod_operacao` bigint(20) unsigned DEFAULT NULL AFTER `documento`;
-- @coluna conta_operacoes|pk_conta_operacao
ALTER TABLE `conta_operacoes` ADD COLUMN `pk_conta_operacao` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna conta_operacoes|data_hora
ALTER TABLE `conta_operacoes` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `pk_conta_operacao`;
-- @coluna conta_operacoes|tipo
ALTER TABLE `conta_operacoes` ADD COLUMN `tipo` enum('Entrada','Saida','Transferencia','Anulacao') NOT NULL AFTER `data_hora`;
-- @coluna conta_operacoes|valor
ALTER TABLE `conta_operacoes` ADD COLUMN `valor` decimal(30,2) NOT NULL AFTER `tipo`;
-- @coluna conta_operacoes|user_id
ALTER TABLE `conta_operacoes` ADD COLUMN `user_id` int(11) DEFAULT NULL AFTER `valor`;
-- @coluna conta_operacoes|user_name
ALTER TABLE `conta_operacoes` ADD COLUMN `user_name` varchar(75) DEFAULT NULL AFTER `user_id`;
-- @coluna conta_operacoes|beneficiario
ALTER TABLE `conta_operacoes` ADD COLUMN `beneficiario` varchar(150) DEFAULT NULL AFTER `user_name`;
-- @coluna conta_permissoes|pk_conta_permissao
ALTER TABLE `conta_permissoes` ADD COLUMN `pk_conta_permissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna conta_permissoes|cod_usuario
ALTER TABLE `conta_permissoes` ADD COLUMN `cod_usuario` int(10) unsigned DEFAULT NULL AFTER `pk_conta_permissao`;
-- @coluna conta_permissoes|cod_conta
ALTER TABLE `conta_permissoes` ADD COLUMN `cod_conta` int(10) unsigned DEFAULT NULL AFTER `cod_usuario`;
-- @coluna conta_permissoes|entrada
ALTER TABLE `conta_permissoes` ADD COLUMN `entrada` tinyint(1) DEFAULT NULL AFTER `cod_conta`;
-- @coluna conta_permissoes|saida
ALTER TABLE `conta_permissoes` ADD COLUMN `saida` tinyint(1) DEFAULT NULL AFTER `entrada`;
-- @coluna conta_permissoes|transferencia
ALTER TABLE `conta_permissoes` ADD COLUMN `transferencia` tinyint(1) DEFAULT NULL AFTER `saida`;
-- @coluna conta_permissoes|vis_entrato
ALTER TABLE `conta_permissoes` ADD COLUMN `vis_entrato` tinyint(1) DEFAULT NULL AFTER `transferencia`;
-- @coluna conta_permissoes|anulacao
ALTER TABLE `conta_permissoes` ADD COLUMN `anulacao` tinyint(1) DEFAULT NULL AFTER `vis_entrato`;
-- @coluna contas|pk_contas
ALTER TABLE `contas` ADD COLUMN `pk_contas` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna contas|designacao
ALTER TABLE `contas` ADD COLUMN `designacao` varchar(75) DEFAULT NULL AFTER `pk_contas`;
-- @coluna contas|numero
ALTER TABLE `contas` ADD COLUMN `numero` varchar(75) DEFAULT NULL AFTER `designacao`;
-- @coluna contas|iban
ALTER TABLE `contas` ADD COLUMN `iban` varchar(100) DEFAULT NULL AFTER `numero`;
-- @coluna contas|titular_1
ALTER TABLE `contas` ADD COLUMN `titular_1` varchar(45) DEFAULT NULL AFTER `iban`;
-- @coluna contas|titular_2
ALTER TABLE `contas` ADD COLUMN `titular_2` varchar(45) DEFAULT NULL AFTER `titular_1`;
-- @coluna contas|saldo
ALTER TABLE `contas` ADD COLUMN `saldo` decimal(30,2) DEFAULT NULL AFTER `titular_2`;
-- @coluna contas|objecto
ALTER TABLE `contas` ADD COLUMN `objecto` enum('Pessoal','Profissional') DEFAULT NULL AFTER `saldo`;
-- @coluna contas|data_criacao
ALTER TABLE `contas` ADD COLUMN `data_criacao` datetime DEFAULT NULL AFTER `objecto`;
-- @coluna contas|user_id
ALTER TABLE `contas` ADD COLUMN `user_id` int(10) unsigned DEFAULT NULL AFTER `data_criacao`;
-- @coluna contas|tipo_conta_id
ALTER TABLE `contas` ADD COLUMN `tipo_conta_id` int(10) unsigned DEFAULT NULL AFTER `user_id`;
-- @coluna correcao_fecho_caixa_log|id
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna correcao_fecho_caixa_log|pk_caixa
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `pk_caixa` int(11) NOT NULL AFTER `id`;
-- @coluna correcao_fecho_caixa_log|operador
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `operador` int(11) DEFAULT NULL AFTER `pk_caixa`;
-- @coluna correcao_fecho_caixa_log|data_abertura_antiga
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `data_abertura_antiga` datetime DEFAULT NULL AFTER `operador`;
-- @coluna correcao_fecho_caixa_log|data_abertura_nova
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `data_abertura_nova` datetime DEFAULT NULL AFTER `data_abertura_antiga`;
-- @coluna correcao_fecho_caixa_log|data_fecho_antiga
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `data_fecho_antiga` datetime DEFAULT NULL AFTER `data_abertura_nova`;
-- @coluna correcao_fecho_caixa_log|data_fecho_nova
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `data_fecho_nova` datetime DEFAULT NULL AFTER `data_fecho_antiga`;
-- @coluna correcao_fecho_caixa_log|total_vendas_antigo
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `total_vendas_antigo` double DEFAULT NULL AFTER `data_fecho_nova`;
-- @coluna correcao_fecho_caixa_log|numero_vendas_antigo
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `numero_vendas_antigo` int(11) DEFAULT NULL AFTER `total_vendas_antigo`;
-- @coluna correcao_fecho_caixa_log|corrigido_em
ALTER TABLE `correcao_fecho_caixa_log` ADD COLUMN `corrigido_em` datetime DEFAULT NULL AFTER `numero_vendas_antigo`;
-- @coluna db_backup_schedule|pk_db_backup_schedule
ALTER TABLE `db_backup_schedule` ADD COLUMN `pk_db_backup_schedule` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna db_backup_schedule|ano
ALTER TABLE `db_backup_schedule` ADD COLUMN `ano` int(10) unsigned DEFAULT '0' AFTER `pk_db_backup_schedule`;
-- @coluna db_backup_schedule|mes
ALTER TABLE `db_backup_schedule` ADD COLUMN `mes` int(10) unsigned DEFAULT '0' AFTER `ano`;
-- @coluna db_backup_schedule|dia
ALTER TABLE `db_backup_schedule` ADD COLUMN `dia` int(10) unsigned DEFAULT '0' AFTER `mes`;
-- @coluna db_backup_schedule|hora
ALTER TABLE `db_backup_schedule` ADD COLUMN `hora` int(10) unsigned DEFAULT '0' AFTER `dia`;
-- @coluna db_backup_schedule|minuto
ALTER TABLE `db_backup_schedule` ADD COLUMN `minuto` int(10) unsigned DEFAULT '0' AFTER `hora`;
-- @coluna db_backup_schedule|segundo
ALTER TABLE `db_backup_schedule` ADD COLUMN `segundo` int(10) unsigned DEFAULT '0' AFTER `minuto`;
-- @coluna db_backup_schedule|dataUltimoBackup
ALTER TABLE `db_backup_schedule` ADD COLUMN `dataUltimoBackup` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER `segundo`;
-- @coluna db_backup_schedule|dataProximoBackup
ALTER TABLE `db_backup_schedule` ADD COLUMN `dataProximoBackup` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00' AFTER `dataUltimoBackup`;
-- @coluna deposito_bancario|pk_deposito
ALTER TABLE `deposito_bancario` ADD COLUMN `pk_deposito` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna deposito_bancario|data
ALTER TABLE `deposito_bancario` ADD COLUMN `data` date DEFAULT NULL AFTER `pk_deposito`;
-- @coluna deposito_bancario|hora
ALTER TABLE `deposito_bancario` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna deposito_bancario|nborderaux
ALTER TABLE `deposito_bancario` ADD COLUMN `nborderaux` varchar(45) DEFAULT NULL AFTER `hora`;
-- @coluna deposito_bancario|valor
ALTER TABLE `deposito_bancario` ADD COLUMN `valor` double DEFAULT NULL AFTER `nborderaux`;
-- @coluna deposito_bancario|fk_banco
ALTER TABLE `deposito_bancario` ADD COLUMN `fk_banco` int(11) DEFAULT NULL AFTER `valor`;
-- @coluna deposito_bancario|fk_usuario
ALTER TABLE `deposito_bancario` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `fk_banco`;
-- @coluna deposito_bancario|descricao
ALTER TABLE `deposito_bancario` ADD COLUMN `descricao` varchar(900) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna destino|id
ALTER TABLE `destino` ADD COLUMN `id` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna destino|designacao
ALTER TABLE `destino` ADD COLUMN `designacao` varchar(75) DEFAULT NULL AFTER `id`;
-- @coluna detalhes_documento|pk_detalhes_documento
ALTER TABLE `detalhes_documento` ADD COLUMN `pk_detalhes_documento` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna detalhes_documento|ar_condicionado
ALTER TABLE `detalhes_documento` ADD COLUMN `ar_condicionado` varchar(45) DEFAULT NULL AFTER `pk_detalhes_documento`;
-- @coluna detalhes_documento|bateria
ALTER TABLE `detalhes_documento` ADD COLUMN `bateria` varchar(45) DEFAULT NULL AFTER `ar_condicionado`;
-- @coluna detalhes_documento|camara
ALTER TABLE `detalhes_documento` ADD COLUMN `camara` varchar(45) DEFAULT NULL AFTER `bateria`;
-- @coluna detalhes_documento|canicos
ALTER TABLE `detalhes_documento` ADD COLUMN `canicos` varchar(45) DEFAULT NULL AFTER `camara`;
-- @coluna detalhes_documento|chave_roda
ALTER TABLE `detalhes_documento` ADD COLUMN `chave_roda` varchar(45) DEFAULT NULL AFTER `canicos`;
-- @coluna detalhes_documento|cinto_seguranca
ALTER TABLE `detalhes_documento` ADD COLUMN `cinto_seguranca` varchar(45) DEFAULT NULL AFTER `chave_roda`;
-- @coluna detalhes_documento|colete
ALTER TABLE `detalhes_documento` ADD COLUMN `colete` varchar(45) DEFAULT NULL AFTER `cinto_seguranca`;
-- @coluna detalhes_documento|elevador
ALTER TABLE `detalhes_documento` ADD COLUMN `elevador` varchar(45) DEFAULT NULL AFTER `colete`;
-- @coluna detalhes_documento|extintor
ALTER TABLE `detalhes_documento` ADD COLUMN `extintor` varchar(45) DEFAULT NULL AFTER `elevador`;
-- @coluna detalhes_documento|farois
ALTER TABLE `detalhes_documento` ADD COLUMN `farois` varchar(45) DEFAULT NULL AFTER `extintor`;
-- @coluna detalhes_documento|guincho
ALTER TABLE `detalhes_documento` ADD COLUMN `guincho` varchar(45) DEFAULT NULL AFTER `farois`;
-- @coluna detalhes_documento|isqueiro
ALTER TABLE `detalhes_documento` ADD COLUMN `isqueiro` varchar(45) DEFAULT NULL AFTER `guincho`;
-- @coluna detalhes_documento|limpa_parabrisa
ALTER TABLE `detalhes_documento` ADD COLUMN `limpa_parabrisa` varchar(45) DEFAULT NULL AFTER `isqueiro`;
-- @coluna detalhes_documento|livrete
ALTER TABLE `detalhes_documento` ADD COLUMN `livrete` varchar(45) DEFAULT NULL AFTER `limpa_parabrisa`;
-- @coluna detalhes_documento|titulo
ALTER TABLE `detalhes_documento` ADD COLUMN `titulo` varchar(45) DEFAULT NULL AFTER `livrete`;
-- @coluna detalhes_documento|longos
ALTER TABLE `detalhes_documento` ADD COLUMN `longos` varchar(45) DEFAULT NULL AFTER `titulo`;
-- @coluna detalhes_documento|macaco
ALTER TABLE `detalhes_documento` ADD COLUMN `macaco` varchar(45) DEFAULT NULL AFTER `longos`;
-- @coluna detalhes_documento|manipulo_ext
ALTER TABLE `detalhes_documento` ADD COLUMN `manipulo_ext` varchar(45) DEFAULT NULL AFTER `macaco`;
-- @coluna detalhes_documento|manipulo_int
ALTER TABLE `detalhes_documento` ADD COLUMN `manipulo_int` varchar(45) DEFAULT NULL AFTER `manipulo_ext`;
-- @coluna detalhes_documento|painel
ALTER TABLE `detalhes_documento` ADD COLUMN `painel` varchar(45) DEFAULT NULL AFTER `manipulo_int`;
-- @coluna detalhes_documento|piscas
ALTER TABLE `detalhes_documento` ADD COLUMN `piscas` varchar(45) DEFAULT NULL AFTER `painel`;
-- @coluna detalhes_documento|porcas_jantes
ALTER TABLE `detalhes_documento` ADD COLUMN `porcas_jantes` varchar(45) DEFAULT NULL AFTER `piscas`;
-- @coluna detalhes_documento|presenca
ALTER TABLE `detalhes_documento` ADD COLUMN `presenca` varchar(45) DEFAULT NULL AFTER `porcas_jantes`;
-- @coluna detalhes_documento|radio
ALTER TABLE `detalhes_documento` ADD COLUMN `radio` varchar(45) DEFAULT NULL AFTER `presenca`;
-- @coluna detalhes_documento|reflectores
ALTER TABLE `detalhes_documento` ADD COLUMN `reflectores` varchar(45) DEFAULT NULL AFTER `radio`;
-- @coluna detalhes_documento|retrovisores
ALTER TABLE `detalhes_documento` ADD COLUMN `retrovisores` varchar(45) DEFAULT NULL AFTER `reflectores`;
-- @coluna detalhes_documento|sensor
ALTER TABLE `detalhes_documento` ADD COLUMN `sensor` varchar(45) DEFAULT NULL AFTER `retrovisores`;
-- @coluna detalhes_documento|sobresalente
ALTER TABLE `detalhes_documento` ADD COLUMN `sobresalente` varchar(45) DEFAULT NULL AFTER `sensor`;
-- @coluna detalhes_documento|stop
ALTER TABLE `detalhes_documento` ADD COLUMN `stop` varchar(45) DEFAULT NULL AFTER `sobresalente`;
-- @coluna detalhes_documento|tampas_jantes
ALTER TABLE `detalhes_documento` ADD COLUMN `tampas_jantes` varchar(45) DEFAULT NULL AFTER `stop`;
-- @coluna detalhes_documento|tampoes
ALTER TABLE `detalhes_documento` ADD COLUMN `tampoes` varchar(45) DEFAULT NULL AFTER `tampas_jantes`;
-- @coluna detalhes_documento|tapetes
ALTER TABLE `detalhes_documento` ADD COLUMN `tapetes` varchar(45) DEFAULT NULL AFTER `tampoes`;
-- @coluna detalhes_documento|tejadilho
ALTER TABLE `detalhes_documento` ADD COLUMN `tejadilho` varchar(45) DEFAULT NULL AFTER `tapetes`;
-- @coluna detalhes_documento|triangulo
ALTER TABLE `detalhes_documento` ADD COLUMN `triangulo` varchar(45) DEFAULT NULL AFTER `tejadilho`;
-- @coluna detalhes_documento|vidros
ALTER TABLE `detalhes_documento` ADD COLUMN `vidros` varchar(45) DEFAULT NULL AFTER `triangulo`;
-- @coluna detalhes_documento|cod_venda
ALTER TABLE `detalhes_documento` ADD COLUMN `cod_venda` int(10) unsigned DEFAULT NULL AFTER `vidros`;
-- @coluna detalhes_documento|data_entrada
ALTER TABLE `detalhes_documento` ADD COLUMN `data_entrada` datetime DEFAULT NULL AFTER `cod_venda`;
-- @coluna detalhes_documento|notas
ALTER TABLE `detalhes_documento` ADD COLUMN `notas` varchar(2500) DEFAULT NULL AFTER `data_entrada`;
-- @coluna detalhes_documento_seccao|pk_detalhes_documento_seccao
ALTER TABLE `detalhes_documento_seccao` ADD COLUMN `pk_detalhes_documento_seccao` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna detalhes_documento_seccao|fk_detalhes_documento
ALTER TABLE `detalhes_documento_seccao` ADD COLUMN `fk_detalhes_documento` int(10) unsigned DEFAULT NULL AFTER `pk_detalhes_documento_seccao`;
-- @coluna detalhes_documento_seccao|fk_seccao
ALTER TABLE `detalhes_documento_seccao` ADD COLUMN `fk_seccao` int(10) unsigned DEFAULT NULL AFTER `fk_detalhes_documento`;
-- @coluna documento|pk_documento
ALTER TABLE `documento` ADD COLUMN `pk_documento` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna documento|designacao
ALTER TABLE `documento` ADD COLUMN `designacao` varchar(50) DEFAULT NULL AFTER `pk_documento`;
-- @coluna documento|abreviacao
ALTER TABLE `documento` ADD COLUMN `abreviacao` varchar(45) DEFAULT NULL AFTER `designacao`;
-- @coluna documento|cod_ultimo_doc
ALTER TABLE `documento` ADD COLUMN `cod_ultimo_doc` int(11) DEFAULT NULL AFTER `abreviacao`;
-- @coluna documento|descricao_ultimo_doc
ALTER TABLE `documento` ADD COLUMN `descricao_ultimo_doc` varchar(45) DEFAULT NULL AFTER `cod_ultimo_doc`;
-- @coluna documento|ultima_data
ALTER TABLE `documento` ADD COLUMN `ultima_data` datetime DEFAULT NULL AFTER `descricao_ultimo_doc`;
-- @coluna empresa|pk_empresa
ALTER TABLE `empresa` ADD COLUMN `pk_empresa` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna empresa|nome
ALTER TABLE `empresa` ADD COLUMN `nome` varchar(100) DEFAULT NULL AFTER `pk_empresa`;
-- @coluna empresa|telefone
ALTER TABLE `empresa` ADD COLUMN `telefone` varchar(100) DEFAULT NULL AFTER `nome`;
-- @coluna empresa|endereco
ALTER TABLE `empresa` ADD COLUMN `endereco` varchar(100) DEFAULT NULL AFTER `telefone`;
-- @coluna empresa|NIF
ALTER TABLE `empresa` ADD COLUMN `NIF` varchar(75) DEFAULT NULL AFTER `endereco`;
-- @coluna empresa|email
ALTER TABLE `empresa` ADD COLUMN `email` varchar(75) DEFAULT NULL AFTER `NIF`;
-- @coluna empresa|logo_tipo
ALTER TABLE `empresa` ADD COLUMN `logo_tipo` longblob AFTER `email`;
-- @coluna entrada_tesouraria|pk_entrada_tesouraria
ALTER TABLE `entrada_tesouraria` ADD COLUMN `pk_entrada_tesouraria` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna entrada_tesouraria|descricao
ALTER TABLE `entrada_tesouraria` ADD COLUMN `descricao` varchar(900) DEFAULT NULL AFTER `pk_entrada_tesouraria`;
-- @coluna entrada_tesouraria|valor
ALTER TABLE `entrada_tesouraria` ADD COLUMN `valor` double DEFAULT NULL AFTER `descricao`;
-- @coluna entrada_tesouraria|data_entrada
ALTER TABLE `entrada_tesouraria` ADD COLUMN `data_entrada` date DEFAULT NULL AFTER `valor`;
-- @coluna entrada_tesouraria|hora_entrada
ALTER TABLE `entrada_tesouraria` ADD COLUMN `hora_entrada` time DEFAULT NULL AFTER `data_entrada`;
-- @coluna entrada_tesouraria|fk_usuario
ALTER TABLE `entrada_tesouraria` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `hora_entrada`;
-- @coluna entrada_tesouraria|fk_banco
ALTER TABLE `entrada_tesouraria` ADD COLUMN `fk_banco` int(11) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna extrato_conta_cliente|pk_extrato_conta_cliente
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `pk_extrato_conta_cliente` bigint(20) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna extrato_conta_cliente|documento
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `documento` varchar(100) DEFAULT NULL COMMENT 'Este campo serve para inserir os documentos:\nFactura\nRecibo\nProforma\nNota de Crédito\nNota de Débito\n…, etc' AFTER `pk_extrato_conta_cliente`;
-- @coluna extrato_conta_cliente|referencia
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `referencia` varchar(100) DEFAULT NULL COMMENT 'Este campo serve para armazenar as referências tais como:\nFT 2021/1\nNC 2021/1\nRE 2021/1' AFTER `documento`;
-- @coluna extrato_conta_cliente|descricao
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `descricao` varchar(300) DEFAULT NULL COMMENT 'Serve para inserir a descrição do movimento. Exemplo:\nPagamento pelo multicaixa(TPA)' AFTER `referencia`;
-- @coluna extrato_conta_cliente|data_hora
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `descricao`;
-- @coluna extrato_conta_cliente|saldo_anterior
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `saldo_anterior` decimal(30,2) DEFAULT '0.00' AFTER `data_hora`;
-- @coluna extrato_conta_cliente|debito
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `debito` decimal(30,2) DEFAULT '0.00' AFTER `saldo_anterior`;
-- @coluna extrato_conta_cliente|credito
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `credito` decimal(30,2) DEFAULT '0.00' AFTER `debito`;
-- @coluna extrato_conta_cliente|saldo_actual
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `saldo_actual` decimal(30,2) DEFAULT NULL AFTER `credito`;
-- @coluna extrato_conta_cliente|tipo_extrato
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `tipo_extrato` enum('DB','CR') DEFAULT NULL COMMENT 'Define o tipo de movimento:\nDebito = DB\nCredito = CR' AFTER `saldo_actual`;
-- @coluna extrato_conta_cliente|cliente_nome
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `cliente_nome` varchar(300) DEFAULT NULL AFTER `tipo_extrato`;
-- @coluna extrato_conta_cliente|cliente_id
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `cliente_id` int(11) DEFAULT NULL AFTER `cliente_nome`;
-- @coluna extrato_conta_cliente|user_name
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `user_name` varchar(100) DEFAULT NULL AFTER `cliente_id`;
-- @coluna extrato_conta_cliente|usuario_id
ALTER TABLE `extrato_conta_cliente` ADD COLUMN `usuario_id` int(11) DEFAULT NULL AFTER `user_name`;
-- @coluna extrato_conta_fornecedor|pk_extrato_conta_fornecedor
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `pk_extrato_conta_fornecedor` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna extrato_conta_fornecedor|documento
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `documento` varchar(45) DEFAULT NULL AFTER `pk_extrato_conta_fornecedor`;
-- @coluna extrato_conta_fornecedor|referencia
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `referencia` varchar(45) DEFAULT NULL AFTER `documento`;
-- @coluna extrato_conta_fornecedor|data_hora
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `referencia`;
-- @coluna extrato_conta_fornecedor|saldo_anterior
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `saldo_anterior` decimal(30,2) DEFAULT NULL AFTER `data_hora`;
-- @coluna extrato_conta_fornecedor|debito
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `debito` decimal(30,2) DEFAULT NULL AFTER `saldo_anterior`;
-- @coluna extrato_conta_fornecedor|credito
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `credito` decimal(30,2) DEFAULT NULL AFTER `debito`;
-- @coluna extrato_conta_fornecedor|saldo_actual
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `saldo_actual` decimal(30,2) DEFAULT NULL AFTER `credito`;
-- @coluna extrato_conta_fornecedor|tipo_extrato
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `tipo_extrato` enum('DB','CR') DEFAULT NULL COMMENT 'Define o tipo de movimento:\nDebito = DB\n Credito = CR' AFTER `saldo_actual`;
-- @coluna extrato_conta_fornecedor|fornecedor_id
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `fornecedor_id` int(10) unsigned DEFAULT NULL AFTER `tipo_extrato`;
-- @coluna extrato_conta_fornecedor|fonecedor_nome
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `fonecedor_nome` varchar(100) DEFAULT NULL AFTER `fornecedor_id`;
-- @coluna extrato_conta_fornecedor|user_id
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `user_id` int(10) unsigned DEFAULT NULL AFTER `fonecedor_nome`;
-- @coluna extrato_conta_fornecedor|user_name
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `user_name` varchar(100) DEFAULT NULL AFTER `user_id`;
-- @coluna extrato_conta_fornecedor|descricao
ALTER TABLE `extrato_conta_fornecedor` ADD COLUMN `descricao` varchar(100) DEFAULT NULL AFTER `user_name`;
-- @coluna familia|pk_familia
ALTER TABLE `familia` ADD COLUMN `pk_familia` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna familia|designacao
ALTER TABLE `familia` ADD COLUMN `designacao` varchar(100) NOT NULL AFTER `pk_familia`;
-- @coluna fecho_contrato|pk_fecho_contrato
ALTER TABLE `fecho_contrato` ADD COLUMN `pk_fecho_contrato` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna fecho_contrato|data_hora
ALTER TABLE `fecho_contrato` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `pk_fecho_contrato`;
-- @coluna fecho_contrato|salario_base
ALTER TABLE `fecho_contrato` ADD COLUMN `salario_base` double DEFAULT NULL AFTER `data_hora`;
-- @coluna fecho_contrato|percentagem_feria
ALTER TABLE `fecho_contrato` ADD COLUMN `percentagem_feria` double DEFAULT NULL AFTER `salario_base`;
-- @coluna fecho_contrato|valor_feria
ALTER TABLE `fecho_contrato` ADD COLUMN `valor_feria` double DEFAULT NULL AFTER `percentagem_feria`;
-- @coluna fecho_contrato|percentagem_natal
ALTER TABLE `fecho_contrato` ADD COLUMN `percentagem_natal` double DEFAULT NULL AFTER `valor_feria`;
-- @coluna fecho_contrato|valor_natal
ALTER TABLE `fecho_contrato` ADD COLUMN `valor_natal` double DEFAULT NULL AFTER `percentagem_natal`;
-- @coluna fecho_contrato|fk_funcionario
ALTER TABLE `fecho_contrato` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `valor_natal`;
-- @coluna fecho_contrato|fk_usuario
ALTER TABLE `fecho_contrato` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `fk_funcionario`;
-- @coluna fecho_periodo|pk_fecho_periodo
ALTER TABLE `fecho_periodo` ADD COLUMN `pk_fecho_periodo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna fecho_periodo|data_abertura
ALTER TABLE `fecho_periodo` ADD COLUMN `data_abertura` datetime DEFAULT NULL AFTER `pk_fecho_periodo`;
-- @coluna fecho_periodo|data_fecho
ALTER TABLE `fecho_periodo` ADD COLUMN `data_fecho` datetime DEFAULT NULL AFTER `data_abertura`;
-- @coluna fecho_periodo|fk_usuario
ALTER TABLE `fecho_periodo` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `data_fecho`;
-- @coluna fecho_periodo|fk_ano
ALTER TABLE `fecho_periodo` ADD COLUMN `fk_ano` int(11) NOT NULL AFTER `fk_usuario`;
-- @coluna fecho_periodo|fk_periodo
ALTER TABLE `fecho_periodo` ADD COLUMN `fk_periodo` int(11) NOT NULL AFTER `fk_ano`;
-- @coluna ficha_tecnica|id
ALTER TABLE `ficha_tecnica` ADD COLUMN `id` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna ficha_tecnica|produto_id
ALTER TABLE `ficha_tecnica` ADD COLUMN `produto_id` int(10) unsigned DEFAULT NULL AFTER `id`;
-- @coluna ficha_tecnica|data_criacao
ALTER TABLE `ficha_tecnica` ADD COLUMN `data_criacao` datetime DEFAULT NULL AFTER `produto_id`;
-- @coluna ficha_tecnica|usuario_id_criacao
ALTER TABLE `ficha_tecnica` ADD COLUMN `usuario_id_criacao` int(10) unsigned DEFAULT NULL AFTER `data_criacao`;
-- @coluna ficha_tecnica|data_actualizacao
ALTER TABLE `ficha_tecnica` ADD COLUMN `data_actualizacao` datetime DEFAULT NULL AFTER `usuario_id_criacao`;
-- @coluna ficha_tecnica|usuario_id_actualizacao
ALTER TABLE `ficha_tecnica` ADD COLUMN `usuario_id_actualizacao` int(10) unsigned DEFAULT NULL AFTER `data_actualizacao`;
-- @coluna ficha_tecnica|custo_produto
ALTER TABLE `ficha_tecnica` ADD COLUMN `custo_produto` decimal(30,2) DEFAULT NULL AFTER `usuario_id_actualizacao`;
-- @coluna ficha_tecnica|percentagem_ganho
ALTER TABLE `ficha_tecnica` ADD COLUMN `percentagem_ganho` decimal(30,2) DEFAULT NULL AFTER `custo_produto`;
-- @coluna ficha_tecnica|custo_venda
ALTER TABLE `ficha_tecnica` ADD COLUMN `custo_venda` decimal(30,2) DEFAULT NULL AFTER `percentagem_ganho`;
-- @coluna ficha_tecnica|photo
ALTER TABLE `ficha_tecnica` ADD COLUMN `photo` blob AFTER `custo_venda`;
-- @coluna ficha_tecnica|qtd_composto
ALTER TABLE `ficha_tecnica` ADD COLUMN `qtd_composto` double DEFAULT NULL AFTER `photo`;
-- @coluna ficha_tecnica|prato
ALTER TABLE `ficha_tecnica` ADD COLUMN `prato` varchar(100) DEFAULT NULL AFTER `qtd_composto`;
-- @coluna forma_pagamento|pk_forma_pagamento
ALTER TABLE `forma_pagamento` ADD COLUMN `pk_forma_pagamento` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna forma_pagamento|designacao
ALTER TABLE `forma_pagamento` ADD COLUMN `designacao` varchar(75) DEFAULT NULL AFTER `pk_forma_pagamento`;
-- @coluna forma_pagamento|fk_conta_associada
ALTER TABLE `forma_pagamento` ADD COLUMN `fk_conta_associada` int(10) unsigned DEFAULT '0' AFTER `designacao`;
-- @coluna forma_pagamento_item|pk_forma_pagamento_item
ALTER TABLE `forma_pagamento_item` ADD COLUMN `pk_forma_pagamento_item` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna forma_pagamento_item|valor
ALTER TABLE `forma_pagamento_item` ADD COLUMN `valor` decimal(10,2) DEFAULT NULL AFTER `pk_forma_pagamento_item`;
-- @coluna forma_pagamento_item|referencia
ALTER TABLE `forma_pagamento_item` ADD COLUMN `referencia` varchar(100) DEFAULT NULL AFTER `valor`;
-- @coluna forma_pagamento_item|fk_forma_pagamento
ALTER TABLE `forma_pagamento_item` ADD COLUMN `fk_forma_pagamento` int(11) NOT NULL AFTER `referencia`;
-- @coluna forma_pagamento_item|fk_venda
ALTER TABLE `forma_pagamento_item` ADD COLUMN `fk_venda` int(11) DEFAULT NULL AFTER `fk_forma_pagamento`;
-- @coluna forma_pagamento_item|troco
ALTER TABLE `forma_pagamento_item` ADD COLUMN `troco` decimal(30,2) DEFAULT NULL AFTER `fk_venda`;
-- @coluna forma_pagamento_item|valor_real
ALTER TABLE `forma_pagamento_item` ADD COLUMN `valor_real` decimal(30,2) DEFAULT NULL AFTER `troco`;
-- @coluna ginasio_pedido|id
ALTER TABLE `ginasio_pedido` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna ginasio_pedido|fk_cliente
ALTER TABLE `ginasio_pedido` ADD COLUMN `fk_cliente` int(11) NOT NULL AFTER `id`;
-- @coluna ginasio_pedido|nome_cliente
ALTER TABLE `ginasio_pedido` ADD COLUMN `nome_cliente` varchar(200) DEFAULT NULL AFTER `fk_cliente`;
-- @coluna ginasio_pedido|fk_produto
ALTER TABLE `ginasio_pedido` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `nome_cliente`;
-- @coluna ginasio_pedido|designacao
ALTER TABLE `ginasio_pedido` ADD COLUMN `designacao` varchar(700) DEFAULT NULL AFTER `fk_produto`;
-- @coluna ginasio_pedido|quantidade
ALTER TABLE `ginasio_pedido` ADD COLUMN `quantidade` double NOT NULL DEFAULT '1' AFTER `designacao`;
-- @coluna ginasio_pedido|preco
ALTER TABLE `ginasio_pedido` ADD COLUMN `preco` decimal(30,6) NOT NULL DEFAULT '0.000000' COMMENT 'preço unitário sem IVA no momento do pedido' AFTER `quantidade`;
-- @coluna ginasio_pedido|taxa_iva
ALTER TABLE `ginasio_pedido` ADD COLUMN `taxa_iva` double NOT NULL DEFAULT '0' AFTER `preco`;
-- @coluna ginasio_pedido|fk_usuario
ALTER TABLE `ginasio_pedido` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `taxa_iva`;
-- @coluna ginasio_pedido|operador
ALTER TABLE `ginasio_pedido` ADD COLUMN `operador` varchar(150) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna ginasio_pedido|data_pedido
ALTER TABLE `ginasio_pedido` ADD COLUMN `data_pedido` datetime NOT NULL AFTER `operador`;
-- @coluna ginasio_pedido|estado
ALTER TABLE `ginasio_pedido` ADD COLUMN `estado` varchar(15) NOT NULL DEFAULT 'ABERTO' COMMENT 'ABERTO, FACTURADO, ANULADO' AFTER `data_pedido`;
-- @coluna ginasio_pedido|fk_venda
ALTER TABLE `ginasio_pedido` ADD COLUMN `fk_venda` int(11) DEFAULT NULL AFTER `estado`;
-- @coluna ginasio_pedido|data_fecho
ALTER TABLE `ginasio_pedido` ADD COLUMN `data_fecho` datetime DEFAULT NULL AFTER `fk_venda`;
-- @coluna grupo|pk_grupo
ALTER TABLE `grupo` ADD COLUMN `pk_grupo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna grupo|designacao
ALTER TABLE `grupo` ADD COLUMN `designacao` varchar(100) DEFAULT NULL AFTER `pk_grupo`;
-- @coluna imposto|pk_imposto
ALTER TABLE `imposto` ADD COLUMN `pk_imposto` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna imposto|descricao
ALTER TABLE `imposto` ADD COLUMN `descricao` varchar(45) DEFAULT NULL AFTER `pk_imposto`;
-- @coluna imposto|taxa
ALTER TABLE `imposto` ADD COLUMN `taxa` double DEFAULT NULL AFTER `descricao`;
-- @coluna imposto|data_hora
ALTER TABLE `imposto` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `taxa`;
-- @coluna item_caixa|pk_item_caixa
ALTER TABLE `item_caixa` ADD COLUMN `pk_item_caixa` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna item_caixa|valor_declarado
ALTER TABLE `item_caixa` ADD COLUMN `valor_declarado` double DEFAULT NULL AFTER `pk_item_caixa`;
-- @coluna item_caixa|valor_real
ALTER TABLE `item_caixa` ADD COLUMN `valor_real` double DEFAULT NULL AFTER `valor_declarado`;
-- @coluna item_caixa|fk_caixa
ALTER TABLE `item_caixa` ADD COLUMN `fk_caixa` int(11) NOT NULL AFTER `valor_real`;
-- @coluna item_caixa|fk_forma_pagamento
ALTER TABLE `item_caixa` ADD COLUMN `fk_forma_pagamento` int(11) DEFAULT NULL AFTER `fk_caixa`;
-- @coluna item_caixa|area
ALTER TABLE `item_caixa` ADD COLUMN `area` varchar(60) DEFAULT NULL AFTER `fk_forma_pagamento`;
-- @coluna item_compras|pk_itm_compras
ALTER TABLE `item_compras` ADD COLUMN `pk_itm_compras` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna item_compras|preco_compra
ALTER TABLE `item_compras` ADD COLUMN `preco_compra` double DEFAULT NULL AFTER `pk_itm_compras`;
-- @coluna item_compras|quantidade
ALTER TABLE `item_compras` ADD COLUMN `quantidade` double DEFAULT NULL AFTER `preco_compra`;
-- @coluna item_compras|valor_iva
ALTER TABLE `item_compras` ADD COLUMN `valor_iva` double DEFAULT NULL AFTER `quantidade`;
-- @coluna item_compras|motivo_isensao
ALTER TABLE `item_compras` ADD COLUMN `motivo_isensao` varchar(150) DEFAULT NULL AFTER `valor_iva`;
-- @coluna item_compras|desconto
ALTER TABLE `item_compras` ADD COLUMN `desconto` double DEFAULT NULL AFTER `motivo_isensao`;
-- @coluna item_compras|total
ALTER TABLE `item_compras` ADD COLUMN `total` double DEFAULT NULL AFTER `desconto`;
-- @coluna item_compras|codigo_isensao
ALTER TABLE `item_compras` ADD COLUMN `codigo_isensao` varchar(45) DEFAULT NULL AFTER `total`;
-- @coluna item_compras|fk_produto
ALTER TABLE `item_compras` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `codigo_isensao`;
-- @coluna item_compras|fk_compra
ALTER TABLE `item_compras` ADD COLUMN `fk_compra` int(11) NOT NULL AFTER `fk_produto`;
-- @coluna item_recibo_rh|pk_item_recibo_rh
ALTER TABLE `item_recibo_rh` ADD COLUMN `pk_item_recibo_rh` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna item_recibo_rh|descricao
ALTER TABLE `item_recibo_rh` ADD COLUMN `descricao` varchar(75) DEFAULT NULL AFTER `pk_item_recibo_rh`;
-- @coluna item_recibo_rh|remuneracao
ALTER TABLE `item_recibo_rh` ADD COLUMN `remuneracao` double DEFAULT NULL AFTER `descricao`;
-- @coluna item_recibo_rh|desconto
ALTER TABLE `item_recibo_rh` ADD COLUMN `desconto` double DEFAULT NULL AFTER `remuneracao`;
-- @coluna item_recibo_rh|fk_recibo_rh
ALTER TABLE `item_recibo_rh` ADD COLUMN `fk_recibo_rh` int(11) NOT NULL AFTER `desconto`;
-- @coluna item_salario_extra|pk_item_salario_extra
ALTER TABLE `item_salario_extra` ADD COLUMN `pk_item_salario_extra` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna item_salario_extra|valor
ALTER TABLE `item_salario_extra` ADD COLUMN `valor` double DEFAULT NULL AFTER `pk_item_salario_extra`;
-- @coluna item_salario_extra|data_hora
ALTER TABLE `item_salario_extra` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `valor`;
-- @coluna item_salario_extra|fk_master_table
ALTER TABLE `item_salario_extra` ADD COLUMN `fk_master_table` int(11) NOT NULL AFTER `data_hora`;
-- @coluna item_salario_extra|fk_tb_funcionario
ALTER TABLE `item_salario_extra` ADD COLUMN `fk_tb_funcionario` int(11) NOT NULL AFTER `fk_master_table`;
-- @coluna item_salario_extra|fk_tb_usuario
ALTER TABLE `item_salario_extra` ADD COLUMN `fk_tb_usuario` int(11) NOT NULL AFTER `fk_tb_funcionario`;
-- @coluna itens_nota|pk_itens_nota
ALTER TABLE `itens_nota` ADD COLUMN `pk_itens_nota` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna itens_nota|descricao
ALTER TABLE `itens_nota` ADD COLUMN `descricao` varchar(200) DEFAULT NULL AFTER `pk_itens_nota`;
-- @coluna itens_nota|valor
ALTER TABLE `itens_nota` ADD COLUMN `valor` varchar(45) DEFAULT NULL AFTER `descricao`;
-- @coluna itens_nota|fk_nota
ALTER TABLE `itens_nota` ADD COLUMN `fk_nota` int(11) NOT NULL AFTER `valor`;
-- @coluna levantamento_bancario|pk_levantamento
ALTER TABLE `levantamento_bancario` ADD COLUMN `pk_levantamento` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna levantamento_bancario|data
ALTER TABLE `levantamento_bancario` ADD COLUMN `data` date DEFAULT NULL AFTER `pk_levantamento`;
-- @coluna levantamento_bancario|hora
ALTER TABLE `levantamento_bancario` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna levantamento_bancario|nborderaux
ALTER TABLE `levantamento_bancario` ADD COLUMN `nborderaux` varchar(45) DEFAULT NULL AFTER `hora`;
-- @coluna levantamento_bancario|valor
ALTER TABLE `levantamento_bancario` ADD COLUMN `valor` double DEFAULT NULL AFTER `nborderaux`;
-- @coluna levantamento_bancario|fk_banco
ALTER TABLE `levantamento_bancario` ADD COLUMN `fk_banco` int(11) DEFAULT NULL AFTER `valor`;
-- @coluna levantamento_bancario|fk_usuario
ALTER TABLE `levantamento_bancario` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `fk_banco`;
-- @coluna levantamento_bancario|obs
ALTER TABLE `levantamento_bancario` ADD COLUMN `obs` varchar(1500) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna linha_ficha_tecnica|id
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `id` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna linha_ficha_tecnica|igrendiente_id
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `igrendiente_id` int(10) unsigned DEFAULT NULL AFTER `id`;
-- @coluna linha_ficha_tecnica|igrendiente_designacao
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `igrendiente_designacao` varchar(115) DEFAULT NULL AFTER `igrendiente_id`;
-- @coluna linha_ficha_tecnica|unidade
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `unidade` varchar(45) DEFAULT NULL AFTER `igrendiente_designacao`;
-- @coluna linha_ficha_tecnica|preco_unitario
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `preco_unitario` decimal(30,2) DEFAULT NULL AFTER `unidade`;
-- @coluna linha_ficha_tecnica|qtd_bruto
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `qtd_bruto` double DEFAULT NULL AFTER `preco_unitario`;
-- @coluna linha_ficha_tecnica|qtd_liquido
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `qtd_liquido` double DEFAULT NULL AFTER `qtd_bruto`;
-- @coluna linha_ficha_tecnica|factor_correcao
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `factor_correcao` double DEFAULT NULL AFTER `qtd_liquido`;
-- @coluna linha_ficha_tecnica|custo_total
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `custo_total` decimal(30,2) DEFAULT NULL AFTER `factor_correcao`;
-- @coluna linha_ficha_tecnica|ficha_tecnica_id
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `ficha_tecnica_id` int(10) unsigned DEFAULT NULL AFTER `custo_total`;
-- @coluna linha_ficha_tecnica|unidade_compra
ALTER TABLE `linha_ficha_tecnica` ADD COLUMN `unidade_compra` double DEFAULT NULL AFTER `ficha_tecnica_id`;
-- @coluna linha_transferencia|pk_linha_transferencia
ALTER TABLE `linha_transferencia` ADD COLUMN `pk_linha_transferencia` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna linha_transferencia|qtd_before
ALTER TABLE `linha_transferencia` ADD COLUMN `qtd_before` double DEFAULT NULL AFTER `pk_linha_transferencia`;
-- @coluna linha_transferencia|qtd
ALTER TABLE `linha_transferencia` ADD COLUMN `qtd` double DEFAULT NULL AFTER `qtd_before`;
-- @coluna linha_transferencia|qtd_after
ALTER TABLE `linha_transferencia` ADD COLUMN `qtd_after` double DEFAULT NULL AFTER `qtd`;
-- @coluna linha_transferencia|fk_armazem_origem
ALTER TABLE `linha_transferencia` ADD COLUMN `fk_armazem_origem` int(11) DEFAULT NULL AFTER `qtd_after`;
-- @coluna linha_transferencia|armazem_origem
ALTER TABLE `linha_transferencia` ADD COLUMN `armazem_origem` varchar(250) DEFAULT NULL AFTER `fk_armazem_origem`;
-- @coluna linha_transferencia|fk_armazem_destino
ALTER TABLE `linha_transferencia` ADD COLUMN `fk_armazem_destino` int(11) DEFAULT NULL AFTER `armazem_origem`;
-- @coluna linha_transferencia|armazem_destino
ALTER TABLE `linha_transferencia` ADD COLUMN `armazem_destino` varchar(250) DEFAULT NULL AFTER `fk_armazem_destino`;
-- @coluna linha_transferencia|fk_transferencia_armazem
ALTER TABLE `linha_transferencia` ADD COLUMN `fk_transferencia_armazem` int(11) NOT NULL AFTER `armazem_destino`;
-- @coluna linha_transferencia|fk_produto
ALTER TABLE `linha_transferencia` ADD COLUMN `fk_produto` int(10) unsigned DEFAULT NULL AFTER `fk_transferencia_armazem`;
-- @coluna linha_transferencia|produto
ALTER TABLE `linha_transferencia` ADD COLUMN `produto` varchar(250) DEFAULT NULL AFTER `fk_produto`;
-- @coluna log|pk_log
ALTER TABLE `log` ADD COLUMN `pk_log` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna log|ip_maquina
ALTER TABLE `log` ADD COLUMN `ip_maquina` varchar(75) NOT NULL AFTER `pk_log`;
-- @coluna log|estado
ALTER TABLE `log` ADD COLUMN `estado` enum('ON','OFF') NOT NULL AFTER `ip_maquina`;
-- @coluna log|nome_maquina
ALTER TABLE `log` ADD COLUMN `nome_maquina` varchar(75) NOT NULL AFTER `estado`;
-- @coluna log_actividade|pk_log_actividade
ALTER TABLE `log_actividade` ADD COLUMN `pk_log_actividade` bigint(20) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna log_actividade|data_hora
ALTER TABLE `log_actividade` ADD COLUMN `data_hora` datetime NOT NULL AFTER `pk_log_actividade`;
-- @coluna log_actividade|cod_usuario
ALTER TABLE `log_actividade` ADD COLUMN `cod_usuario` int(11) DEFAULT NULL AFTER `data_hora`;
-- @coluna log_actividade|nome_usuario
ALTER TABLE `log_actividade` ADD COLUMN `nome_usuario` varchar(100) DEFAULT NULL AFTER `cod_usuario`;
-- @coluna log_actividade|modulo
ALTER TABLE `log_actividade` ADD COLUMN `modulo` varchar(50) DEFAULT NULL AFTER `nome_usuario`;
-- @coluna log_actividade|formulario
ALTER TABLE `log_actividade` ADD COLUMN `formulario` varchar(100) DEFAULT NULL AFTER `modulo`;
-- @coluna log_actividade|accao
ALTER TABLE `log_actividade` ADD COLUMN `accao` varchar(30) DEFAULT NULL AFTER `formulario`;
-- @coluna log_actividade|entidade
ALTER TABLE `log_actividade` ADD COLUMN `entidade` varchar(50) DEFAULT NULL AFTER `accao`;
-- @coluna log_actividade|id_registo
ALTER TABLE `log_actividade` ADD COLUMN `id_registo` varchar(50) DEFAULT NULL AFTER `entidade`;
-- @coluna log_actividade|descricao
ALTER TABLE `log_actividade` ADD COLUMN `descricao` varchar(500) DEFAULT NULL AFTER `id_registo`;
-- @coluna log_actividade|valor_anterior
ALTER TABLE `log_actividade` ADD COLUMN `valor_anterior` text AFTER `descricao`;
-- @coluna log_actividade|valor_novo
ALTER TABLE `log_actividade` ADD COLUMN `valor_novo` text AFTER `valor_anterior`;
-- @coluna log_actividade|nome_maquina
ALTER TABLE `log_actividade` ADD COLUMN `nome_maquina` varchar(75) DEFAULT NULL AFTER `valor_novo`;
-- @coluna log_actividade|ip_maquina
ALTER TABLE `log_actividade` ADD COLUMN `ip_maquina` varchar(75) DEFAULT NULL AFTER `nome_maquina`;
-- @coluna lote|id
ALTER TABLE `lote` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna lote|fk_produto
ALTER TABLE `lote` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `id`;
-- @coluna lote|numero_lote
ALTER TABLE `lote` ADD COLUMN `numero_lote` varchar(50) NOT NULL AFTER `fk_produto`;
-- @coluna lote|data_entrada
ALTER TABLE `lote` ADD COLUMN `data_entrada` date NOT NULL AFTER `numero_lote`;
-- @coluna lote|data_fabrica
ALTER TABLE `lote` ADD COLUMN `data_fabrica` date DEFAULT NULL AFTER `data_entrada`;
-- @coluna lote|data_validade
ALTER TABLE `lote` ADD COLUMN `data_validade` date NOT NULL AFTER `data_fabrica`;
-- @coluna lote|qtd
ALTER TABLE `lote` ADD COLUMN `qtd` double DEFAULT '0' AFTER `data_validade`;
-- @coluna lote|estado
ALTER TABLE `lote` ADD COLUMN `estado` enum('ACTIVO','DESACTIVO','EXPIRADO','ESGOTADO') NOT NULL DEFAULT 'ACTIVO' AFTER `qtd`;
-- @coluna lote|fk_armazem
ALTER TABLE `lote` ADD COLUMN `fk_armazem` int(10) unsigned NOT NULL AFTER `estado`;
-- @coluna lote_movimento|id
ALTER TABLE `lote_movimento` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna lote_movimento|fk_lote
ALTER TABLE `lote_movimento` ADD COLUMN `fk_lote` int(11) NOT NULL AFTER `id`;
-- @coluna lote_movimento|fk_operacao
ALTER TABLE `lote_movimento` ADD COLUMN `fk_operacao` int(11) NOT NULL AFTER `fk_lote`;
-- @coluna lote_movimento|tipo
ALTER TABLE `lote_movimento` ADD COLUMN `tipo` enum('VENDA','DEVOLUCAO','COMPRA','TRANSF_SAIDA','TRANSF_ENTRADA') NOT NULL AFTER `fk_operacao`;
-- @coluna lote_movimento|qtd
ALTER TABLE `lote_movimento` ADD COLUMN `qtd` int(10) unsigned NOT NULL AFTER `tipo`;
-- @coluna lote_movimento|qtd_devolvida
ALTER TABLE `lote_movimento` ADD COLUMN `qtd_devolvida` int(10) unsigned NOT NULL DEFAULT '0' AFTER `qtd`;
-- @coluna lote_movimento|data_mov
ALTER TABLE `lote_movimento` ADD COLUMN `data_mov` datetime NOT NULL AFTER `qtd_devolvida`;
-- @coluna marca|pk_marca
ALTER TABLE `marca` ADD COLUMN `pk_marca` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna marca|designacao
ALTER TABLE `marca` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_marca`;
-- @coluna master_table|pk_master_table
ALTER TABLE `master_table` ADD COLUMN `pk_master_table` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna master_table|designcao
ALTER TABLE `master_table` ADD COLUMN `designcao` varchar(100) DEFAULT NULL AFTER `pk_master_table`;
-- @coluna master_table|fk_master_table
ALTER TABLE `master_table` ADD COLUMN `fk_master_table` int(11) DEFAULT NULL AFTER `designcao`;
-- @coluna mensalidade_cliente_estado|cliente_id
ALTER TABLE `mensalidade_cliente_estado` ADD COLUMN `cliente_id` int(11) NOT NULL FIRST;
-- @coluna mensalidade_cliente_estado|estado
ALTER TABLE `mensalidade_cliente_estado` ADD COLUMN `estado` varchar(20) NOT NULL DEFAULT 'ACTIVO' AFTER `cliente_id`;
-- @coluna mensalidade_cliente_estado|data_estado
ALTER TABLE `mensalidade_cliente_estado` ADD COLUMN `data_estado` datetime DEFAULT NULL AFTER `estado`;
-- @coluna mensalidade_cliente_estado|motivo
ALTER TABLE `mensalidade_cliente_estado` ADD COLUMN `motivo` varchar(255) DEFAULT NULL AFTER `data_estado`;
-- @coluna mensalidade_cliente_estado|usuario_id
ALTER TABLE `mensalidade_cliente_estado` ADD COLUMN `usuario_id` int(11) NOT NULL DEFAULT '0' AFTER `motivo`;
-- @coluna mensalidade_cliente_historico|id
ALTER TABLE `mensalidade_cliente_historico` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna mensalidade_cliente_historico|cliente_id
ALTER TABLE `mensalidade_cliente_historico` ADD COLUMN `cliente_id` int(11) NOT NULL AFTER `id`;
-- @coluna mensalidade_cliente_historico|estado
ALTER TABLE `mensalidade_cliente_historico` ADD COLUMN `estado` varchar(20) NOT NULL AFTER `cliente_id`;
-- @coluna mensalidade_cliente_historico|data
ALTER TABLE `mensalidade_cliente_historico` ADD COLUMN `data` datetime NOT NULL AFTER `estado`;
-- @coluna mensalidade_cliente_historico|motivo
ALTER TABLE `mensalidade_cliente_historico` ADD COLUMN `motivo` varchar(255) DEFAULT NULL AFTER `data`;
-- @coluna mensalidade_cliente_historico|valor
ALTER TABLE `mensalidade_cliente_historico` ADD COLUMN `valor` decimal(14,2) NOT NULL DEFAULT '0.00' AFTER `motivo`;
-- @coluna mensalidade_cliente_historico|usuario_id
ALTER TABLE `mensalidade_cliente_historico` ADD COLUMN `usuario_id` int(11) NOT NULL DEFAULT '0' AFTER `valor`;
-- @coluna mensalidade_config|id
ALTER TABLE `mensalidade_config` ADD COLUMN `id` int(11) NOT NULL FIRST;
-- @coluna mensalidade_config|dias_alerta
ALTER TABLE `mensalidade_config` ADD COLUMN `dias_alerta` int(11) NOT NULL DEFAULT '5' AFTER `id`;
-- @coluna mensalidade_config|intervalo_alerta_min
ALTER TABLE `mensalidade_config` ADD COLUMN `intervalo_alerta_min` int(11) NOT NULL DEFAULT '60' AFTER `dias_alerta`;
-- @coluna mensalidade_config|duracao_alerta_seg
ALTER TABLE `mensalidade_config` ADD COLUMN `duracao_alerta_seg` int(11) NOT NULL DEFAULT '120' AFTER `intervalo_alerta_min`;
-- @coluna mensalidade_config|som_alerta
ALTER TABLE `mensalidade_config` ADD COLUMN `som_alerta` tinyint(1) NOT NULL DEFAULT '1' AFTER `duracao_alerta_seg`;
-- @coluna mensalidade_config|alertas_activos
ALTER TABLE `mensalidade_config` ADD COLUMN `alertas_activos` tinyint(1) NOT NULL DEFAULT '1' AFTER `som_alerta`;
-- @coluna mensalidade_config|produto_reactivacao_id
ALTER TABLE `mensalidade_config` ADD COLUMN `produto_reactivacao_id` int(11) NOT NULL DEFAULT '0' AFTER `alertas_activos`;
-- @coluna mensalidade_config|produto_multa_id
ALTER TABLE `mensalidade_config` ADD COLUMN `produto_multa_id` int(11) NOT NULL DEFAULT '0' AFTER `produto_reactivacao_id`;
-- @coluna mensalidade_config|multa_base
ALTER TABLE `mensalidade_config` ADD COLUMN `multa_base` varchar(12) NOT NULL DEFAULT 'MES' AFTER `produto_multa_id`;
-- @coluna mensalidade_config|alarme_continuo
ALTER TABLE `mensalidade_config` ADD COLUMN `alarme_continuo` tinyint(1) NOT NULL DEFAULT '1' AFTER `multa_base`;
-- @coluna mensalidade_config|alertar_atrasados
ALTER TABLE `mensalidade_config` ADD COLUMN `alertar_atrasados` tinyint(1) NOT NULL DEFAULT '1' AFTER `alarme_continuo`;
-- @coluna mensalidade_multa|id
ALTER TABLE `mensalidade_multa` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna mensalidade_multa|venda_id
ALTER TABLE `mensalidade_multa` ADD COLUMN `venda_id` int(11) NOT NULL AFTER `id`;
-- @coluna mensalidade_multa|cliente_id
ALTER TABLE `mensalidade_multa` ADD COLUMN `cliente_id` int(11) NOT NULL AFTER `venda_id`;
-- @coluna mensalidade_multa|servico_id
ALTER TABLE `mensalidade_multa` ADD COLUMN `servico_id` int(11) NOT NULL AFTER `cliente_id`;
-- @coluna mensalidade_multa|servico
ALTER TABLE `mensalidade_multa` ADD COLUMN `servico` varchar(200) DEFAULT NULL AFTER `servico_id`;
-- @coluna mensalidade_multa|ano
ALTER TABLE `mensalidade_multa` ADD COLUMN `ano` int(11) NOT NULL AFTER `servico`;
-- @coluna mensalidade_multa|mes
ALTER TABLE `mensalidade_multa` ADD COLUMN `mes` int(11) NOT NULL AFTER `ano`;
-- @coluna mensalidade_multa|dias_atraso
ALTER TABLE `mensalidade_multa` ADD COLUMN `dias_atraso` int(11) NOT NULL DEFAULT '0' AFTER `mes`;
-- @coluna mensalidade_multa|regra
ALTER TABLE `mensalidade_multa` ADD COLUMN `regra` varchar(60) DEFAULT NULL AFTER `dias_atraso`;
-- @coluna mensalidade_multa|valor_calculado
ALTER TABLE `mensalidade_multa` ADD COLUMN `valor_calculado` decimal(14,2) NOT NULL DEFAULT '0.00' AFTER `regra`;
-- @coluna mensalidade_multa|valor_cobrado
ALTER TABLE `mensalidade_multa` ADD COLUMN `valor_cobrado` decimal(14,2) NOT NULL DEFAULT '0.00' AFTER `valor_calculado`;
-- @coluna mensalidade_multa|perdoada
ALTER TABLE `mensalidade_multa` ADD COLUMN `perdoada` tinyint(1) NOT NULL DEFAULT '0' AFTER `valor_cobrado`;
-- @coluna mensalidade_multa|motivo
ALTER TABLE `mensalidade_multa` ADD COLUMN `motivo` varchar(255) DEFAULT NULL AFTER `perdoada`;
-- @coluna mensalidade_multa|usuario_id
ALTER TABLE `mensalidade_multa` ADD COLUMN `usuario_id` int(11) NOT NULL DEFAULT '0' AFTER `motivo`;
-- @coluna mensalidade_multa|data
ALTER TABLE `mensalidade_multa` ADD COLUMN `data` datetime NOT NULL AFTER `usuario_id`;
-- @coluna mensalidade_multa|anulada
ALTER TABLE `mensalidade_multa` ADD COLUMN `anulada` tinyint(1) NOT NULL DEFAULT '0' AFTER `data`;
-- @coluna modalidade|pk_modalidade
ALTER TABLE `modalidade` ADD COLUMN `pk_modalidade` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna modalidade|designacao
ALTER TABLE `modalidade` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_modalidade`;
-- @coluna modalidade|dias_uteis_trabalho
ALTER TABLE `modalidade` ADD COLUMN `dias_uteis_trabalho` int(11) DEFAULT NULL AFTER `designacao`;
-- @coluna modelo|pk_modelo
ALTER TABLE `modelo` ADD COLUMN `pk_modelo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna modelo|designacao
ALTER TABLE `modelo` ADD COLUMN `designacao` varchar(100) DEFAULT NULL AFTER `pk_modelo`;
-- @coluna modelo|fk_marca
ALTER TABLE `modelo` ADD COLUMN `fk_marca` int(11) NOT NULL AFTER `designacao`;
-- @coluna moeda|pk_moeda
ALTER TABLE `moeda` ADD COLUMN `pk_moeda` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna moeda|designacao
ALTER TABLE `moeda` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_moeda`;
-- @coluna moeda|abreviacao
ALTER TABLE `moeda` ADD COLUMN `abreviacao` varchar(45) DEFAULT NULL AFTER `designacao`;
-- @coluna movimentacao|id
ALTER TABLE `movimentacao` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna movimentacao|produto_id
ALTER TABLE `movimentacao` ADD COLUMN `produto_id` int(11) NOT NULL AFTER `id`;
-- @coluna movimentacao|data_mov
ALTER TABLE `movimentacao` ADD COLUMN `data_mov` datetime NOT NULL AFTER `produto_id`;
-- @coluna movimentacao|tipo
ALTER TABLE `movimentacao` ADD COLUMN `tipo` enum('ENTRADA','SAIDA') NOT NULL AFTER `data_mov`;
-- @coluna movimentacao|documento
ALTER TABLE `movimentacao` ADD COLUMN `documento` varchar(50) DEFAULT NULL AFTER `tipo`;
-- @coluna movimentacao|quantidade_anterior
ALTER TABLE `movimentacao` ADD COLUMN `quantidade_anterior` decimal(10,2) NOT NULL AFTER `documento`;
-- @coluna movimentacao|quantidade
ALTER TABLE `movimentacao` ADD COLUMN `quantidade` decimal(10,2) NOT NULL AFTER `quantidade_anterior`;
-- @coluna movimentacao|quantidade_actual
ALTER TABLE `movimentacao` ADD COLUMN `quantidade_actual` decimal(10,2) NOT NULL AFTER `quantidade`;
-- @coluna movimentacao|valor_unitario
ALTER TABLE `movimentacao` ADD COLUMN `valor_unitario` decimal(30,6) DEFAULT NULL AFTER `quantidade_actual`;
-- @coluna movimentacao|valor_total
ALTER TABLE `movimentacao` ADD COLUMN `valor_total` decimal(15,2) DEFAULT '0.00' AFTER `valor_unitario`;
-- @coluna movimentacao|custo_medio
ALTER TABLE `movimentacao` ADD COLUMN `custo_medio` decimal(15,2) DEFAULT '0.00' AFTER `valor_total`;
-- @coluna movimentacao|usuario_id
ALTER TABLE `movimentacao` ADD COLUMN `usuario_id` int(11) NOT NULL AFTER `custo_medio`;
-- @coluna movimentacao|armazem_id
ALTER TABLE `movimentacao` ADD COLUMN `armazem_id` int(11) DEFAULT NULL AFTER `usuario_id`;
-- @coluna multa_servico|id
ALTER TABLE `multa_servico` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna multa_servico|day_start
ALTER TABLE `multa_servico` ADD COLUMN `day_start` int(11) DEFAULT NULL AFTER `id`;
-- @coluna multa_servico|day_end
ALTER TABLE `multa_servico` ADD COLUMN `day_end` int(11) DEFAULT NULL AFTER `day_start`;
-- @coluna multa_servico|valor
ALTER TABLE `multa_servico` ADD COLUMN `valor` decimal(10,2) DEFAULT NULL AFTER `day_end`;
-- @coluna multa_servico|data_registro
ALTER TABLE `multa_servico` ADD COLUMN `data_registro` datetime DEFAULT NULL AFTER `valor`;
-- @coluna multa_servico|produto_id
ALTER TABLE `multa_servico` ADD COLUMN `produto_id` int(11) DEFAULT NULL AFTER `data_registro`;
-- @coluna multa_servico|usuario_id
ALTER TABLE `multa_servico` ADD COLUMN `usuario_id` int(11) DEFAULT NULL AFTER `produto_id`;
-- @coluna multa_servico|tipo
ALTER TABLE `multa_servico` ADD COLUMN `tipo` varchar(12) NOT NULL DEFAULT 'PERCENTAGEM' AFTER `usuario_id`;
-- @coluna notas|pk_nota
ALTER TABLE `notas` ADD COLUMN `pk_nota` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna notas|tipo_nota
ALTER TABLE `notas` ADD COLUMN `tipo_nota` enum('C','D') DEFAULT NULL AFTER `pk_nota`;
-- @coluna notas|cod_nota
ALTER TABLE `notas` ADD COLUMN `cod_nota` varchar(45) DEFAULT NULL AFTER `tipo_nota`;
-- @coluna notas|ref_cod_nota
ALTER TABLE `notas` ADD COLUMN `ref_cod_nota` varchar(45) DEFAULT NULL AFTER `cod_nota`;
-- @coluna notas|dataNota
ALTER TABLE `notas` ADD COLUMN `dataNota` datetime DEFAULT NULL AFTER `ref_cod_nota`;
-- @coluna notas|total_venda
ALTER TABLE `notas` ADD COLUMN `total_venda` decimal(30,2) NOT NULL AFTER `dataNota`;
-- @coluna notas|performance
ALTER TABLE `notas` ADD COLUMN `performance` varchar(45) NOT NULL DEFAULT 'false' AFTER `total_venda`;
-- @coluna notas|credito
ALTER TABLE `notas` ADD COLUMN `credito` varchar(45) NOT NULL DEFAULT 'false' AFTER `performance`;
-- @coluna notas|valor_entregue
ALTER TABLE `notas` ADD COLUMN `valor_entregue` double NOT NULL AFTER `credito`;
-- @coluna notas|troco
ALTER TABLE `notas` ADD COLUMN `troco` double NOT NULL AFTER `valor_entregue`;
-- @coluna notas|hora
ALTER TABLE `notas` ADD COLUMN `hora` time NOT NULL AFTER `troco`;
-- @coluna notas|nome_cliente
ALTER TABLE `notas` ADD COLUMN `nome_cliente` varchar(45) NOT NULL AFTER `hora`;
-- @coluna notas|status_eliminado
ALTER TABLE `notas` ADD COLUMN `status_eliminado` varchar(45) NOT NULL DEFAULT 'false' AFTER `nome_cliente`;
-- @coluna notas|desconto_total
ALTER TABLE `notas` ADD COLUMN `desconto_total` double DEFAULT '0' AFTER `status_eliminado`;
-- @coluna notas|total_iva
ALTER TABLE `notas` ADD COLUMN `total_iva` double DEFAULT NULL AFTER `desconto_total`;
-- @coluna notas|total_geral
ALTER TABLE `notas` ADD COLUMN `total_geral` double NOT NULL AFTER `total_iva`;
-- @coluna notas|cod_fact
ALTER TABLE `notas` ADD COLUMN `cod_fact` varchar(100) DEFAULT NULL AFTER `total_geral`;
-- @coluna notas|assinatura
ALTER TABLE `notas` ADD COLUMN `assinatura` varchar(100) DEFAULT NULL AFTER `cod_fact`;
-- @coluna notas|hash_cod
ALTER TABLE `notas` ADD COLUMN `hash_cod` varchar(500) DEFAULT NULL AFTER `assinatura`;
-- @coluna notas|obs
ALTER TABLE `notas` ADD COLUMN `obs` varchar(200) DEFAULT NULL AFTER `hash_cod`;
-- @coluna notas|ref_cod_fact
ALTER TABLE `notas` ADD COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL AFTER `obs`;
-- @coluna notas|total_por_extenso
ALTER TABLE `notas` ADD COLUMN `total_por_extenso` varchar(200) DEFAULT NULL AFTER `ref_cod_fact`;
-- @coluna notas|idBanco
ALTER TABLE `notas` ADD COLUMN `idBanco` int(11) DEFAULT '1' AFTER `total_por_extenso`;
-- @coluna notas|codigo_usuario
ALTER TABLE `notas` ADD COLUMN `codigo_usuario` int(11) NOT NULL AFTER `idBanco`;
-- @coluna notas|codigo_cliente
ALTER TABLE `notas` ADD COLUMN `codigo_cliente` int(11) NOT NULL AFTER `codigo_usuario`;
-- @coluna notas|idArmazemFK
ALTER TABLE `notas` ADD COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1' AFTER `codigo_cliente`;
-- @coluna notas|fk_documento
ALTER TABLE `notas` ADD COLUMN `fk_documento` int(11) NOT NULL AFTER `idArmazemFK`;
-- @coluna notas|fk_ano_economico
ALTER TABLE `notas` ADD COLUMN `fk_ano_economico` int(11) NOT NULL AFTER `fk_documento`;
-- @coluna notas|fk_cambio
ALTER TABLE `notas` ADD COLUMN `fk_cambio` int(11) NOT NULL AFTER `fk_ano_economico`;
-- @coluna notas|ref_fact_data
ALTER TABLE `notas` ADD COLUMN `ref_fact_data` datetime DEFAULT NULL AFTER `fk_cambio`;
-- @coluna notas|estado
ALTER TABLE `notas` ADD COLUMN `estado` varchar(50) DEFAULT NULL AFTER `ref_fact_data`;
-- @coluna notas|desconto_comercial
ALTER TABLE `notas` ADD COLUMN `desconto_comercial` double DEFAULT NULL AFTER `estado`;
-- @coluna notas|desconto_finaceiro
ALTER TABLE `notas` ADD COLUMN `desconto_finaceiro` double DEFAULT NULL AFTER `desconto_comercial`;
-- @coluna notas|local_carga
ALTER TABLE `notas` ADD COLUMN `local_carga` varchar(100) DEFAULT NULL AFTER `desconto_finaceiro`;
-- @coluna notas|local_descarga
ALTER TABLE `notas` ADD COLUMN `local_descarga` varchar(100) DEFAULT NULL AFTER `local_carga`;
-- @coluna notas|motivo
ALTER TABLE `notas` ADD COLUMN `motivo` varchar(100) DEFAULT NULL AFTER `local_descarga`;
-- @coluna notas|total_incidencia
ALTER TABLE `notas` ADD COLUMN `total_incidencia` double DEFAULT NULL AFTER `motivo`;
-- @coluna notas|cliente_nif
ALTER TABLE `notas` ADD COLUMN `cliente_nif` varchar(75) DEFAULT NULL AFTER `total_incidencia`;
-- @coluna notas|total_incidencia_isento
ALTER TABLE `notas` ADD COLUMN `total_incidencia_isento` double DEFAULT '0' AFTER `cliente_nif`;
-- @coluna notas|ref_data_fact
ALTER TABLE `notas` ADD COLUMN `ref_data_fact` varchar(45) DEFAULT NULL AFTER `total_incidencia_isento`;
-- @coluna notas|total_nota
ALTER TABLE `notas` ADD COLUMN `total_nota` decimal(30,2) DEFAULT NULL AFTER `ref_data_fact`;
-- @coluna notas_compras|pk_nota_compras
ALTER TABLE `notas_compras` ADD COLUMN `pk_nota_compras` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna notas_compras|cod_nota
ALTER TABLE `notas_compras` ADD COLUMN `cod_nota` varchar(45) DEFAULT NULL AFTER `pk_nota_compras`;
-- @coluna notas_compras|ref_cod_nota
ALTER TABLE `notas_compras` ADD COLUMN `ref_cod_nota` varchar(45) DEFAULT NULL AFTER `cod_nota`;
-- @coluna notas_compras|dataNota
ALTER TABLE `notas_compras` ADD COLUMN `dataNota` datetime DEFAULT NULL AFTER `ref_cod_nota`;
-- @coluna notas_compras|total_compra
ALTER TABLE `notas_compras` ADD COLUMN `total_compra` float NOT NULL AFTER `dataNota`;
-- @coluna notas_compras|performance
ALTER TABLE `notas_compras` ADD COLUMN `performance` varchar(45) NOT NULL DEFAULT 'false' AFTER `total_compra`;
-- @coluna notas_compras|credito
ALTER TABLE `notas_compras` ADD COLUMN `credito` varchar(45) NOT NULL DEFAULT 'false' AFTER `performance`;
-- @coluna notas_compras|hora
ALTER TABLE `notas_compras` ADD COLUMN `hora` time NOT NULL AFTER `credito`;
-- @coluna notas_compras|status_eliminado
ALTER TABLE `notas_compras` ADD COLUMN `status_eliminado` varchar(45) NOT NULL DEFAULT 'false' AFTER `hora`;
-- @coluna notas_compras|desconto_total
ALTER TABLE `notas_compras` ADD COLUMN `desconto_total` double DEFAULT '0' AFTER `status_eliminado`;
-- @coluna notas_compras|total_iva
ALTER TABLE `notas_compras` ADD COLUMN `total_iva` double DEFAULT NULL AFTER `desconto_total`;
-- @coluna notas_compras|total_geral
ALTER TABLE `notas_compras` ADD COLUMN `total_geral` double DEFAULT NULL AFTER `total_iva`;
-- @coluna notas_compras|cod_fact
ALTER TABLE `notas_compras` ADD COLUMN `cod_fact` varchar(100) DEFAULT NULL AFTER `total_geral`;
-- @coluna notas_compras|assinatura
ALTER TABLE `notas_compras` ADD COLUMN `assinatura` varchar(100) DEFAULT NULL AFTER `cod_fact`;
-- @coluna notas_compras|hash_cod
ALTER TABLE `notas_compras` ADD COLUMN `hash_cod` varchar(500) DEFAULT NULL AFTER `assinatura`;
-- @coluna notas_compras|obs
ALTER TABLE `notas_compras` ADD COLUMN `obs` varchar(200) DEFAULT NULL AFTER `hash_cod`;
-- @coluna notas_compras|ref_cod_fact
ALTER TABLE `notas_compras` ADD COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL AFTER `obs`;
-- @coluna notas_compras|total_por_extenso
ALTER TABLE `notas_compras` ADD COLUMN `total_por_extenso` varchar(200) DEFAULT NULL AFTER `ref_cod_fact`;
-- @coluna notas_compras|idBanco
ALTER TABLE `notas_compras` ADD COLUMN `idBanco` int(10) DEFAULT '1' AFTER `total_por_extenso`;
-- @coluna notas_compras|codigo_usuario
ALTER TABLE `notas_compras` ADD COLUMN `codigo_usuario` int(10) NOT NULL AFTER `idBanco`;
-- @coluna notas_compras|fk_fornecedor
ALTER TABLE `notas_compras` ADD COLUMN `fk_fornecedor` int(11) NOT NULL AFTER `codigo_usuario`;
-- @coluna notas_compras|fk_documento
ALTER TABLE `notas_compras` ADD COLUMN `fk_documento` int(10) DEFAULT NULL AFTER `fk_fornecedor`;
-- @coluna notas_compras|fk_ano_economico
ALTER TABLE `notas_compras` ADD COLUMN `fk_ano_economico` int(10) NOT NULL AFTER `fk_documento`;
-- @coluna notas_compras|ref_fact_data
ALTER TABLE `notas_compras` ADD COLUMN `ref_fact_data` datetime DEFAULT NULL AFTER `fk_ano_economico`;
-- @coluna notas_compras|estado
ALTER TABLE `notas_compras` ADD COLUMN `estado` varchar(45) DEFAULT NULL AFTER `ref_fact_data`;
-- @coluna notas_compras|desconto_comercial
ALTER TABLE `notas_compras` ADD COLUMN `desconto_comercial` double DEFAULT NULL AFTER `estado`;
-- @coluna notas_compras|desconto_financeiro
ALTER TABLE `notas_compras` ADD COLUMN `desconto_financeiro` double DEFAULT NULL AFTER `desconto_comercial`;
-- @coluna notas_compras|motivo
ALTER TABLE `notas_compras` ADD COLUMN `motivo` varchar(100) DEFAULT NULL AFTER `desconto_financeiro`;
-- @coluna notas_compras|total_incidencia
ALTER TABLE `notas_compras` ADD COLUMN `total_incidencia` double DEFAULT NULL AFTER `motivo`;
-- @coluna notas_compras|total_incidencia_isento
ALTER TABLE `notas_compras` ADD COLUMN `total_incidencia_isento` double DEFAULT '0' AFTER `total_incidencia`;
-- @coluna notas_compras|ref_data_fact
ALTER TABLE `notas_compras` ADD COLUMN `ref_data_fact` varchar(45) DEFAULT NULL AFTER `total_incidencia_isento`;
-- @coluna notas_compras|idArmazemFK
ALTER TABLE `notas_compras` ADD COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1' AFTER `ref_data_fact`;
-- @coluna notas_item|pk_notas_item
ALTER TABLE `notas_item` ADD COLUMN `pk_notas_item` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna notas_item|quantidade
ALTER TABLE `notas_item` ADD COLUMN `quantidade` double DEFAULT NULL AFTER `pk_notas_item`;
-- @coluna notas_item|valor_iva
ALTER TABLE `notas_item` ADD COLUMN `valor_iva` double DEFAULT NULL AFTER `quantidade`;
-- @coluna notas_item|motivo_isensao
ALTER TABLE `notas_item` ADD COLUMN `motivo_isensao` varchar(150) DEFAULT NULL AFTER `valor_iva`;
-- @coluna notas_item|desconto
ALTER TABLE `notas_item` ADD COLUMN `desconto` double DEFAULT NULL AFTER `motivo_isensao`;
-- @coluna notas_item|total
ALTER TABLE `notas_item` ADD COLUMN `total` decimal(30,2) DEFAULT NULL AFTER `desconto`;
-- @coluna notas_item|fk_venda
ALTER TABLE `notas_item` ADD COLUMN `fk_venda` int(11) DEFAULT NULL AFTER `total`;
-- @coluna notas_item|fk_produto
ALTER TABLE `notas_item` ADD COLUMN `fk_produto` int(11) DEFAULT NULL AFTER `fk_venda`;
-- @coluna notas_item|fk_preco
ALTER TABLE `notas_item` ADD COLUMN `fk_preco` int(10) unsigned DEFAULT NULL AFTER `fk_produto`;
-- @coluna notas_item|fk_nota
ALTER TABLE `notas_item` ADD COLUMN `fk_nota` int(11) DEFAULT NULL AFTER `fk_preco`;
-- @coluna notas_item|codigo_isencao
ALTER TABLE `notas_item` ADD COLUMN `codigo_isencao` varchar(50) DEFAULT NULL AFTER `fk_nota`;
-- @coluna notas_item|total_imposto
ALTER TABLE `notas_item` ADD COLUMN `total_imposto` decimal(30,2) DEFAULT NULL AFTER `codigo_isencao`;
-- @coluna notas_item_compras|pk_notas_item
ALTER TABLE `notas_item_compras` ADD COLUMN `pk_notas_item` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna notas_item_compras|quantidade
ALTER TABLE `notas_item_compras` ADD COLUMN `quantidade` double DEFAULT NULL AFTER `pk_notas_item`;
-- @coluna notas_item_compras|valor_iva
ALTER TABLE `notas_item_compras` ADD COLUMN `valor_iva` double DEFAULT NULL AFTER `quantidade`;
-- @coluna notas_item_compras|motivo_isensao
ALTER TABLE `notas_item_compras` ADD COLUMN `motivo_isensao` varchar(150) DEFAULT NULL AFTER `valor_iva`;
-- @coluna notas_item_compras|desconto
ALTER TABLE `notas_item_compras` ADD COLUMN `desconto` double DEFAULT NULL AFTER `motivo_isensao`;
-- @coluna notas_item_compras|total
ALTER TABLE `notas_item_compras` ADD COLUMN `total` double DEFAULT NULL AFTER `desconto`;
-- @coluna notas_item_compras|fk_compras
ALTER TABLE `notas_item_compras` ADD COLUMN `fk_compras` int(11) DEFAULT NULL AFTER `total`;
-- @coluna notas_item_compras|fk_produto
ALTER TABLE `notas_item_compras` ADD COLUMN `fk_produto` int(11) DEFAULT NULL AFTER `fk_compras`;
-- @coluna notas_item_compras|fk_preco
ALTER TABLE `notas_item_compras` ADD COLUMN `fk_preco` int(11) DEFAULT NULL AFTER `fk_produto`;
-- @coluna notas_item_compras|fk_nota_compras
ALTER TABLE `notas_item_compras` ADD COLUMN `fk_nota_compras` int(11) DEFAULT NULL AFTER `fk_preco`;
-- @coluna notas_item_compras|codigo_isencao
ALTER TABLE `notas_item_compras` ADD COLUMN `codigo_isencao` varchar(50) DEFAULT NULL AFTER `fk_nota_compras`;
-- @coluna pagamento_mensalidade|id
ALTER TABLE `pagamento_mensalidade` ADD COLUMN `id` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna pagamento_mensalidade|produto_id
ALTER TABLE `pagamento_mensalidade` ADD COLUMN `produto_id` int(11) NOT NULL AFTER `id`;
-- @coluna pagamento_mensalidade|cliente_id
ALTER TABLE `pagamento_mensalidade` ADD COLUMN `cliente_id` int(11) NOT NULL AFTER `produto_id`;
-- @coluna pagamento_mensalidade|mes_id
ALTER TABLE `pagamento_mensalidade` ADD COLUMN `mes_id` int(11) NOT NULL AFTER `cliente_id`;
-- @coluna pagamento_mensalidade|venda_id
ALTER TABLE `pagamento_mensalidade` ADD COLUMN `venda_id` int(11) NOT NULL AFTER `mes_id`;
-- @coluna pagamento_mensalidade|data_cadastro
ALTER TABLE `pagamento_mensalidade` ADD COLUMN `data_cadastro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER `venda_id`;
-- @coluna pagamento_mensalidade|ano
ALTER TABLE `pagamento_mensalidade` ADD COLUMN `ano` int(11) NOT NULL DEFAULT '0' AFTER `data_cadastro`;
-- @coluna pagamento_subsidio_feria_natal|pk_pagamento_subsidio_feria_natal
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `pk_pagamento_subsidio_feria_natal` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna pagamento_subsidio_feria_natal|data_hora
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `pk_pagamento_subsidio_feria_natal`;
-- @coluna pagamento_subsidio_feria_natal|percentagem
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `percentagem` double DEFAULT NULL AFTER `data_hora`;
-- @coluna pagamento_subsidio_feria_natal|valor
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `valor` double DEFAULT NULL AFTER `percentagem`;
-- @coluna pagamento_subsidio_feria_natal|salario_base
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `salario_base` double DEFAULT NULL AFTER `valor`;
-- @coluna pagamento_subsidio_feria_natal|tipo_subsideo
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `tipo_subsideo` enum('Feria','Natal') DEFAULT NULL AFTER `salario_base`;
-- @coluna pagamento_subsidio_feria_natal|fk_funcionario
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `tipo_subsideo`;
-- @coluna pagamento_subsidio_feria_natal|fk_usuario
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `fk_funcionario`;
-- @coluna pagamento_subsidio_feria_natal|forma_pagamento
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `forma_pagamento` varchar(75) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna pagamento_subsidio_feria_natal|desconto_irt
ALTER TABLE `pagamento_subsidio_feria_natal` ADD COLUMN `desconto_irt` double DEFAULT NULL AFTER `forma_pagamento`;
-- @coluna pedido_feria|pk_pedido_feria
ALTER TABLE `pedido_feria` ADD COLUMN `pk_pedido_feria` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna pedido_feria|data_inicio
ALTER TABLE `pedido_feria` ADD COLUMN `data_inicio` date DEFAULT NULL AFTER `pk_pedido_feria`;
-- @coluna pedido_feria|data_fim
ALTER TABLE `pedido_feria` ADD COLUMN `data_fim` date DEFAULT NULL AFTER `data_inicio`;
-- @coluna pedido_feria|dias_ferias
ALTER TABLE `pedido_feria` ADD COLUMN `dias_ferias` int(11) DEFAULT NULL AFTER `data_fim`;
-- @coluna pedido_feria|data_registro
ALTER TABLE `pedido_feria` ADD COLUMN `data_registro` datetime DEFAULT NULL AFTER `dias_ferias`;
-- @coluna pedido_feria|fk_funcionario
ALTER TABLE `pedido_feria` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `data_registro`;
-- @coluna pedido_feria|fk_usuario
ALTER TABLE `pedido_feria` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `fk_funcionario`;
-- @coluna pedido_feria|estado
ALTER TABLE `pedido_feria` ADD COLUMN `estado` varchar(20) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna pedido_feria|ano_referencia
ALTER TABLE `pedido_feria` ADD COLUMN `ano_referencia` int(11) DEFAULT NULL AFTER `estado`;
-- @coluna pedido_feria|observacao
ALTER TABLE `pedido_feria` ADD COLUMN `observacao` varchar(500) DEFAULT NULL AFTER `ano_referencia`;
-- @coluna pedido_feria|fk_aprovador
ALTER TABLE `pedido_feria` ADD COLUMN `fk_aprovador` int(11) DEFAULT NULL AFTER `observacao`;
-- @coluna pedido_feria|data_aprovacao
ALTER TABLE `pedido_feria` ADD COLUMN `data_aprovacao` datetime DEFAULT NULL AFTER `fk_aprovador`;
-- @coluna previo_aviso|pk_previo_aviso
ALTER TABLE `previo_aviso` ADD COLUMN `pk_previo_aviso` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna previo_aviso|data_previo
ALTER TABLE `previo_aviso` ADD COLUMN `data_previo` date DEFAULT NULL AFTER `pk_previo_aviso`;
-- @coluna previo_aviso|descricao
ALTER TABLE `previo_aviso` ADD COLUMN `descricao` varchar(3000) DEFAULT NULL AFTER `data_previo`;
-- @coluna previo_aviso|fk_usuario
ALTER TABLE `previo_aviso` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `descricao`;
-- @coluna previo_aviso|fk_funcionario
ALTER TABLE `previo_aviso` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `fk_usuario`;
-- @coluna previo_aviso|numero_dias_aviso
ALTER TABLE `previo_aviso` ADD COLUMN `numero_dias_aviso` int(11) DEFAULT NULL AFTER `fk_funcionario`;
-- @coluna productos|codigo_produto
ALTER TABLE `productos` ADD COLUMN `codigo_produto` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna productos|consumo
ALTER TABLE `productos` ADD COLUMN `consumo` varchar(45) DEFAULT NULL AFTER `codigo_produto`;
-- @coluna productos|preco
ALTER TABLE `productos` ADD COLUMN `preco` double DEFAULT NULL AFTER `consumo`;
-- @coluna productos|lugar
ALTER TABLE `productos` ADD COLUMN `lugar` varchar(45) DEFAULT NULL AFTER `preco`;
-- @coluna productos|qtd
ALTER TABLE `productos` ADD COLUMN `qtd` double DEFAULT NULL AFTER `lugar`;
-- @coluna productos|mesa
ALTER TABLE `productos` ADD COLUMN `mesa` varchar(45) DEFAULT NULL AFTER `qtd`;
-- @coluna productos|usuario
ALTER TABLE `productos` ADD COLUMN `usuario` varchar(45) DEFAULT NULL AFTER `mesa`;
-- @coluna productos|data_hora
ALTER TABLE `productos` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `usuario`;
-- @coluna produto_imposto|pk_produto_imposto
ALTER TABLE `produto_imposto` ADD COLUMN `pk_produto_imposto` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna produto_imposto|fk_produto
ALTER TABLE `produto_imposto` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `pk_produto_imposto`;
-- @coluna produto_imposto|fk_imposto
ALTER TABLE `produto_imposto` ADD COLUMN `fk_imposto` int(11) NOT NULL AFTER `fk_produto`;
-- @coluna produto_isento|pk_produto_isento
ALTER TABLE `produto_isento` ADD COLUMN `pk_produto_isento` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna produto_isento|fk_produto
ALTER TABLE `produto_isento` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `pk_produto_isento`;
-- @coluna produto_isento|fk_produtos_motivos_isensao
ALTER TABLE `produto_isento` ADD COLUMN `fk_produtos_motivos_isensao` int(11) NOT NULL AFTER `fk_produto`;
-- @coluna produtos_motivos_isensao|pk_produtos_motivos_isensao
ALTER TABLE `produtos_motivos_isensao` ADD COLUMN `pk_produtos_motivos_isensao` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna produtos_motivos_isensao|regime
ALTER TABLE `produtos_motivos_isensao` ADD COLUMN `regime` varchar(100) DEFAULT NULL AFTER `pk_produtos_motivos_isensao`;
-- @coluna produtos_motivos_isensao|descricao
ALTER TABLE `produtos_motivos_isensao` ADD COLUMN `descricao` varchar(250) DEFAULT NULL AFTER `regime`;
-- @coluna produtos_motivos_isensao|codigo_regime
ALTER TABLE `produtos_motivos_isensao` ADD COLUMN `codigo_regime` varchar(45) DEFAULT NULL AFTER `descricao`;
-- @coluna promocao|pk_promocao
ALTER TABLE `promocao` ADD COLUMN `pk_promocao` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna promocao|percentagem
ALTER TABLE `promocao` ADD COLUMN `percentagem` double DEFAULT NULL AFTER `pk_promocao`;
-- @coluna promocao|data
ALTER TABLE `promocao` ADD COLUMN `data` date DEFAULT NULL AFTER `percentagem`;
-- @coluna promocao|hora
ALTER TABLE `promocao` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna promocao|retalho_groso
ALTER TABLE `promocao` ADD COLUMN `retalho_groso` tinyint(1) DEFAULT '1' AFTER `hora`;
-- @coluna promocao|fk_usuario
ALTER TABLE `promocao` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `retalho_groso`;
-- @coluna recibo_rh|pk_recibo_rh
ALTER TABLE `recibo_rh` ADD COLUMN `pk_recibo_rh` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna recibo_rh|data_hora
ALTER TABLE `recibo_rh` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `pk_recibo_rh`;
-- @coluna recibo_rh|total_remuneracao
ALTER TABLE `recibo_rh` ADD COLUMN `total_remuneracao` double DEFAULT NULL AFTER `data_hora`;
-- @coluna recibo_rh|total_desconto
ALTER TABLE `recibo_rh` ADD COLUMN `total_desconto` double DEFAULT NULL AFTER `total_remuneracao`;
-- @coluna recibo_rh|total_pago
ALTER TABLE `recibo_rh` ADD COLUMN `total_pago` double DEFAULT NULL AFTER `total_desconto`;
-- @coluna recibo_rh|fk_forma_pagamento
ALTER TABLE `recibo_rh` ADD COLUMN `fk_forma_pagamento` int(11) NOT NULL AFTER `total_pago`;
-- @coluna recibo_rh|fk_funcionario
ALTER TABLE `recibo_rh` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `fk_forma_pagamento`;
-- @coluna recibo_rh|vencimento
ALTER TABLE `recibo_rh` ADD COLUMN `vencimento` double DEFAULT NULL AFTER `fk_funcionario`;
-- @coluna recibo_rh|dias_trabalhado
ALTER TABLE `recibo_rh` ADD COLUMN `dias_trabalhado` double DEFAULT NULL AFTER `vencimento`;
-- @coluna recibo_rh|fk_fecho_periodo
ALTER TABLE `recibo_rh` ADD COLUMN `fk_fecho_periodo` int(11) DEFAULT NULL AFTER `dias_trabalhado`;
-- @coluna recibo_rh|periodo
ALTER TABLE `recibo_rh` ADD COLUMN `periodo` enum('Janeiro','Fevereiro','Março','Abril','Maio','Junho','Julho','Agosto','Setembro','Outubro','Novembro','Dezembro') DEFAULT NULL AFTER `fk_fecho_periodo`;
-- @coluna referencias|id
ALTER TABLE `referencias` ADD COLUMN `id` bigint(20) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna referencias|cod_barra
ALTER TABLE `referencias` ADD COLUMN `cod_barra` varchar(250) DEFAULT NULL AFTER `id`;
-- @coluna referencias|produto_id
ALTER TABLE `referencias` ADD COLUMN `produto_id` int(11) DEFAULT NULL AFTER `cod_barra`;
-- @coluna referencias|obs
ALTER TABLE `referencias` ADD COLUMN `obs` varchar(250) DEFAULT NULL AFTER `produto_id`;
-- @coluna referencias|data_referencia
ALTER TABLE `referencias` ADD COLUMN `data_referencia` date DEFAULT NULL AFTER `obs`;
-- @coluna referencias|usuario_id
ALTER TABLE `referencias` ADD COLUMN `usuario_id` int(11) DEFAULT NULL AFTER `data_referencia`;
-- @coluna regime|pk_regime
ALTER TABLE `regime` ADD COLUMN `pk_regime` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna regime|designacao
ALTER TABLE `regime` ADD COLUMN `designacao` varchar(100) DEFAULT NULL AFTER `pk_regime`;
-- @coluna regime|valor
ALTER TABLE `regime` ADD COLUMN `valor` double DEFAULT NULL AFTER `designacao`;
-- @coluna relatorio_mensal|pk_relatorio_mensal
ALTER TABLE `relatorio_mensal` ADD COLUMN `pk_relatorio_mensal` bigint(20) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna relatorio_mensal|data_relatorio
ALTER TABLE `relatorio_mensal` ADD COLUMN `data_relatorio` date NOT NULL AFTER `pk_relatorio_mensal`;
-- @coluna relatorio_mensal|carne_bovina
ALTER TABLE `relatorio_mensal` ADD COLUMN `carne_bovina` decimal(30,2) DEFAULT '0.00' AFTER `data_relatorio`;
-- @coluna relatorio_mensal|carne_suina
ALTER TABLE `relatorio_mensal` ADD COLUMN `carne_suina` decimal(30,2) DEFAULT '0.00' AFTER `carne_bovina`;
-- @coluna relatorio_mensal|carne_caprina
ALTER TABLE `relatorio_mensal` ADD COLUMN `carne_caprina` decimal(30,2) DEFAULT '0.00' AFTER `carne_suina`;
-- @coluna relatorio_mensal|carne_ovina
ALTER TABLE `relatorio_mensal` ADD COLUMN `carne_ovina` decimal(30,2) DEFAULT '0.00' AFTER `carne_caprina`;
-- @coluna relatorio_mensal|aves
ALTER TABLE `relatorio_mensal` ADD COLUMN `aves` decimal(30,2) DEFAULT '0.00' AFTER `carne_ovina`;
-- @coluna relatorio_mensal|ovos
ALTER TABLE `relatorio_mensal` ADD COLUMN `ovos` decimal(30,2) DEFAULT '0.00' AFTER `aves`;
-- @coluna relatorio_mensal|enchidos
ALTER TABLE `relatorio_mensal` ADD COLUMN `enchidos` decimal(30,2) DEFAULT '0.00' AFTER `ovos`;
-- @coluna relatorio_mensal|sal
ALTER TABLE `relatorio_mensal` ADD COLUMN `sal` decimal(30,2) DEFAULT '0.00' AFTER `enchidos`;
-- @coluna relatorio_mensal|temperos
ALTER TABLE `relatorio_mensal` ADD COLUMN `temperos` decimal(30,2) DEFAULT '0.00' AFTER `sal`;
-- @coluna relatorio_mensal|peixes
ALTER TABLE `relatorio_mensal` ADD COLUMN `peixes` decimal(30,2) DEFAULT '0.00' AFTER `temperos`;
-- @coluna relatorio_mensal|bebidas
ALTER TABLE `relatorio_mensal` ADD COLUMN `bebidas` decimal(30,2) DEFAULT '0.00' AFTER `peixes`;
-- @coluna relatorio_mensal|bebida
ALTER TABLE `relatorio_mensal` ADD COLUMN `bebida` decimal(30,2) DEFAULT '0.00' AFTER `bebidas`;
-- @coluna retencao|pk_retencao
ALTER TABLE `retencao` ADD COLUMN `pk_retencao` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna retencao|descricao
ALTER TABLE `retencao` ADD COLUMN `descricao` varchar(45) DEFAULT NULL AFTER `pk_retencao`;
-- @coluna retencao|taxa
ALTER TABLE `retencao` ADD COLUMN `taxa` double DEFAULT NULL AFTER `descricao`;
-- @coluna retencao|data_hora
ALTER TABLE `retencao` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `taxa`;
-- @coluna rh_config|chave
ALTER TABLE `rh_config` ADD COLUMN `chave` varchar(60) NOT NULL FIRST;
-- @coluna rh_config|valor
ALTER TABLE `rh_config` ADD COLUMN `valor` varchar(500) DEFAULT NULL AFTER `chave`;
-- @coluna rh_feriado|data
ALTER TABLE `rh_feriado` ADD COLUMN `data` date NOT NULL FIRST;
-- @coluna rh_feriado|designacao
ALTER TABLE `rh_feriado` ADD COLUMN `designacao` varchar(120) NOT NULL AFTER `data`;
-- @coluna rh_ferias_direito|fk_funcionario
ALTER TABLE `rh_ferias_direito` ADD COLUMN `fk_funcionario` int(11) NOT NULL FIRST;
-- @coluna rh_ferias_direito|ano
ALTER TABLE `rh_ferias_direito` ADD COLUMN `ano` int(11) NOT NULL AFTER `fk_funcionario`;
-- @coluna rh_ferias_direito|dias
ALTER TABLE `rh_ferias_direito` ADD COLUMN `dias` int(11) NOT NULL AFTER `ano`;
-- @coluna rh_processo_disciplinar|pk
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `pk` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna rh_processo_disciplinar|numero
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `numero` varchar(20) NOT NULL AFTER `pk`;
-- @coluna rh_processo_disciplinar|fk_funcionario
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `fk_funcionario` int(11) NOT NULL AFTER `numero`;
-- @coluna rh_processo_disciplinar|data_ocorrencia
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `data_ocorrencia` date DEFAULT NULL AFTER `fk_funcionario`;
-- @coluna rh_processo_disciplinar|data_conhecimento
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `data_conhecimento` date DEFAULT NULL AFTER `data_ocorrencia`;
-- @coluna rh_processo_disciplinar|data_abertura
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `data_abertura` datetime NOT NULL AFTER `data_conhecimento`;
-- @coluna rh_processo_disciplinar|factos
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `factos` text AFTER `data_abertura`;
-- @coluna rh_processo_disciplinar|testemunhas
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `testemunhas` varchar(500) DEFAULT NULL AFTER `factos`;
-- @coluna rh_processo_disciplinar|fase
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `fase` varchar(30) NOT NULL AFTER `testemunhas`;
-- @coluna rh_processo_disciplinar|data_nota_culpa
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `data_nota_culpa` date DEFAULT NULL AFTER `fase`;
-- @coluna rh_processo_disciplinar|data_entrevista
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `data_entrevista` datetime DEFAULT NULL AFTER `data_nota_culpa`;
-- @coluna rh_processo_disciplinar|defesa
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `defesa` text AFTER `data_entrevista`;
-- @coluna rh_processo_disciplinar|decisao
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `decisao` text AFTER `defesa`;
-- @coluna rh_processo_disciplinar|sancao
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `sancao` varchar(60) DEFAULT NULL AFTER `decisao`;
-- @coluna rh_processo_disciplinar|dias_sancao
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `dias_sancao` int(11) DEFAULT NULL AFTER `sancao`;
-- @coluna rh_processo_disciplinar|data_decisao
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `data_decisao` date DEFAULT NULL AFTER `dias_sancao`;
-- @coluna rh_processo_disciplinar|estado
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `estado` varchar(20) NOT NULL AFTER `data_decisao`;
-- @coluna rh_processo_disciplinar|fk_usuario
ALTER TABLE `rh_processo_disciplinar` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `estado`;
-- @coluna rh_processo_evento|pk
ALTER TABLE `rh_processo_evento` ADD COLUMN `pk` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna rh_processo_evento|fk_processo
ALTER TABLE `rh_processo_evento` ADD COLUMN `fk_processo` int(11) NOT NULL AFTER `pk`;
-- @coluna rh_processo_evento|data_hora
ALTER TABLE `rh_processo_evento` ADD COLUMN `data_hora` datetime NOT NULL AFTER `fk_processo`;
-- @coluna rh_processo_evento|tipo
ALTER TABLE `rh_processo_evento` ADD COLUMN `tipo` varchar(40) NOT NULL AFTER `data_hora`;
-- @coluna rh_processo_evento|descricao
ALTER TABLE `rh_processo_evento` ADD COLUMN `descricao` text AFTER `tipo`;
-- @coluna rh_processo_evento|fk_usuario
ALTER TABLE `rh_processo_evento` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `descricao`;
-- @coluna rh_tipo_falta|pk
ALTER TABLE `rh_tipo_falta` ADD COLUMN `pk` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna rh_tipo_falta|codigo
ALTER TABLE `rh_tipo_falta` ADD COLUMN `codigo` varchar(10) NOT NULL AFTER `pk`;
-- @coluna rh_tipo_falta|designacao
ALTER TABLE `rh_tipo_falta` ADD COLUMN `designacao` varchar(120) NOT NULL AFTER `codigo`;
-- @coluna rh_tipo_falta|justificada
ALTER TABLE `rh_tipo_falta` ADD COLUMN `justificada` tinyint(1) NOT NULL DEFAULT '0' AFTER `designacao`;
-- @coluna rh_tipo_falta|remunerada
ALTER TABLE `rh_tipo_falta` ADD COLUMN `remunerada` tinyint(1) NOT NULL DEFAULT '0' AFTER `justificada`;
-- @coluna rh_tipo_falta|activo
ALTER TABLE `rh_tipo_falta` ADD COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1' AFTER `remunerada`;
-- @coluna saidas_tesouraria|pk_saidas_tesouraria
ALTER TABLE `saidas_tesouraria` ADD COLUMN `pk_saidas_tesouraria` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna saidas_tesouraria|descricao
ALTER TABLE `saidas_tesouraria` ADD COLUMN `descricao` varchar(900) DEFAULT NULL AFTER `pk_saidas_tesouraria`;
-- @coluna saidas_tesouraria|valor
ALTER TABLE `saidas_tesouraria` ADD COLUMN `valor` double DEFAULT NULL AFTER `descricao`;
-- @coluna saidas_tesouraria|data_saida
ALTER TABLE `saidas_tesouraria` ADD COLUMN `data_saida` date DEFAULT NULL AFTER `valor`;
-- @coluna saidas_tesouraria|hora_saida
ALTER TABLE `saidas_tesouraria` ADD COLUMN `hora_saida` time DEFAULT NULL AFTER `data_saida`;
-- @coluna saidas_tesouraria|fk_usuario
ALTER TABLE `saidas_tesouraria` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `hora_saida`;
-- @coluna saidas_tesouraria|fk_banco
ALTER TABLE `saidas_tesouraria` ADD COLUMN `fk_banco` int(11) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna seccao|pk_seccao
ALTER TABLE `seccao` ADD COLUMN `pk_seccao` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna seccao|descricao
ALTER TABLE `seccao` ADD COLUMN `descricao` varchar(45) DEFAULT NULL AFTER `pk_seccao`;
-- @coluna sequencia_fecho|numero
ALTER TABLE `sequencia_fecho` ADD COLUMN `numero` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna servico_retencao|pk_servico_retencao
ALTER TABLE `servico_retencao` ADD COLUMN `pk_servico_retencao` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna servico_retencao|fk_produto
ALTER TABLE `servico_retencao` ADD COLUMN `fk_produto` int(11) DEFAULT NULL AFTER `pk_servico_retencao`;
-- @coluna servico_retencao|fk_retencao
ALTER TABLE `servico_retencao` ADD COLUMN `fk_retencao` int(11) DEFAULT NULL AFTER `fk_produto`;
-- @coluna stock_diario|id
ALTER TABLE `stock_diario` ADD COLUMN `id` bigint(20) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna stock_diario|produto_id
ALTER TABLE `stock_diario` ADD COLUMN `produto_id` int(11) NOT NULL AFTER `id`;
-- @coluna stock_diario|quantidade
ALTER TABLE `stock_diario` ADD COLUMN `quantidade` int(11) NOT NULL AFTER `produto_id`;
-- @coluna stock_diario|data_registro
ALTER TABLE `stock_diario` ADD COLUMN `data_registro` date NOT NULL AFTER `quantidade`;
-- @coluna stock_diario|armazem_id
ALTER TABLE `stock_diario` ADD COLUMN `armazem_id` int(11) NOT NULL AFTER `data_registro`;
-- @coluna tb_acerto|idAcerto
ALTER TABLE `tb_acerto` ADD COLUMN `idAcerto` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_acerto|data_acerto
ALTER TABLE `tb_acerto` ADD COLUMN `data_acerto` date DEFAULT NULL AFTER `idAcerto`;
-- @coluna tb_acerto|idProduto
ALTER TABLE `tb_acerto` ADD COLUMN `idProduto` int(11) DEFAULT NULL AFTER `data_acerto`;
-- @coluna tb_acerto|idUsuario
ALTER TABLE `tb_acerto` ADD COLUMN `idUsuario` int(11) DEFAULT NULL AFTER `idProduto`;
-- @coluna tb_acerto|idArmazemFK
ALTER TABLE `tb_acerto` ADD COLUMN `idArmazemFK` int(10) unsigned DEFAULT NULL AFTER `idUsuario`;
-- @coluna tb_acerto|quantidade
ALTER TABLE `tb_acerto` ADD COLUMN `quantidade` int(11) DEFAULT NULL AFTER `idArmazemFK`;
-- @coluna tb_adiantamento|idAdiantamentoFK
ALTER TABLE `tb_adiantamento` ADD COLUMN `idAdiantamentoFK` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_adiantamento|valor_adiantado
ALTER TABLE `tb_adiantamento` ADD COLUMN `valor_adiantado` double NOT NULL AFTER `idAdiantamentoFK`;
-- @coluna tb_adiantamento|descricao
ALTER TABLE `tb_adiantamento` ADD COLUMN `descricao` varchar(45) NOT NULL AFTER `valor_adiantado`;
-- @coluna tb_adiantamento|data
ALTER TABLE `tb_adiantamento` ADD COLUMN `data` date NOT NULL AFTER `descricao`;
-- @coluna tb_adiantamento|hora
ALTER TABLE `tb_adiantamento` ADD COLUMN `hora` time NOT NULL AFTER `data`;
-- @coluna tb_adiantamento|idFuncionarioFK
ALTER TABLE `tb_adiantamento` ADD COLUMN `idFuncionarioFK` int(11) DEFAULT NULL AFTER `hora`;
-- @coluna tb_ano|idAno
ALTER TABLE `tb_ano` ADD COLUMN `idAno` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_ano|descrisao
ALTER TABLE `tb_ano` ADD COLUMN `descrisao` varchar(45) DEFAULT NULL AFTER `idAno`;
-- @coluna tb_armazem|codigo
ALTER TABLE `tb_armazem` ADD COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_armazem|designacao
ALTER TABLE `tb_armazem` ADD COLUMN `designacao` varchar(45) NOT NULL AFTER `codigo`;
-- @coluna tb_balanco|pk_balanco
ALTER TABLE `tb_balanco` ADD COLUMN `pk_balanco` bigint(20) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_balanco|data_balanco
ALTER TABLE `tb_balanco` ADD COLUMN `data_balanco` date DEFAULT NULL AFTER `pk_balanco`;
-- @coluna tb_balanco|valor_banco_outros
ALTER TABLE `tb_balanco` ADD COLUMN `valor_banco_outros` double DEFAULT NULL AFTER `data_balanco`;
-- @coluna tb_balanco|valor_banco_caixa
ALTER TABLE `tb_balanco` ADD COLUMN `valor_banco_caixa` double DEFAULT NULL AFTER `valor_banco_outros`;
-- @coluna tb_balanco|valor_banco_stock
ALTER TABLE `tb_balanco` ADD COLUMN `valor_banco_stock` double DEFAULT NULL AFTER `valor_banco_caixa`;
-- @coluna tb_banco|idBanco
ALTER TABLE `tb_banco` ADD COLUMN `idBanco` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_banco|descrisao
ALTER TABLE `tb_banco` ADD COLUMN `descrisao` varchar(45) DEFAULT NULL AFTER `idBanco`;
-- @coluna tb_banco|numero
ALTER TABLE `tb_banco` ADD COLUMN `numero` varchar(45) DEFAULT NULL AFTER `descrisao`;
-- @coluna tb_banco|saldo_banco
ALTER TABLE `tb_banco` ADD COLUMN `saldo_banco` double DEFAULT NULL AFTER `numero`;
-- @coluna tb_cliente|codigo
ALTER TABLE `tb_cliente` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_cliente|nome
ALTER TABLE `tb_cliente` ADD COLUMN `nome` varchar(200) DEFAULT NULL AFTER `codigo`;
-- @coluna tb_cliente|morada
ALTER TABLE `tb_cliente` ADD COLUMN `morada` varchar(300) DEFAULT NULL AFTER `nome`;
-- @coluna tb_cliente|telefone
ALTER TABLE `tb_cliente` ADD COLUMN `telefone` varchar(150) DEFAULT NULL AFTER `morada`;
-- @coluna tb_cliente|nif
ALTER TABLE `tb_cliente` ADD COLUMN `nif` varchar(100) DEFAULT NULL AFTER `telefone`;
-- @coluna tb_cliente|email
ALTER TABLE `tb_cliente` ADD COLUMN `email` varchar(150) DEFAULT NULL AFTER `nif`;
-- @coluna tb_cliente|pais
ALTER TABLE `tb_cliente` ADD COLUMN `pais` varchar(45) DEFAULT NULL AFTER `email`;
-- @coluna tb_cliente|pais_ISO
ALTER TABLE `tb_cliente` ADD COLUMN `pais_ISO` varchar(45) DEFAULT NULL AFTER `pais`;
-- @coluna tb_cliente|percentagem_desconto
ALTER TABLE `tb_cliente` ADD COLUMN `percentagem_desconto` double DEFAULT '0' AFTER `pais_ISO`;
-- @coluna tb_clientes_encomenda|idCliente
ALTER TABLE `tb_clientes_encomenda` ADD COLUMN `idCliente` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_clientes_encomenda|nome_cliente
ALTER TABLE `tb_clientes_encomenda` ADD COLUMN `nome_cliente` varchar(45) NOT NULL AFTER `idCliente`;
-- @coluna tb_clientes_encomenda|telefone
ALTER TABLE `tb_clientes_encomenda` ADD COLUMN `telefone` varchar(45) NOT NULL AFTER `nome_cliente`;
-- @coluna tb_clientes_encomenda|endereco
ALTER TABLE `tb_clientes_encomenda` ADD COLUMN `endereco` varchar(45) NOT NULL AFTER `telefone`;
-- @coluna tb_clientes_encomenda|saldo
ALTER TABLE `tb_clientes_encomenda` ADD COLUMN `saldo` double NOT NULL AFTER `endereco`;
-- @coluna tb_clientes_encomenda|email
ALTER TABLE `tb_clientes_encomenda` ADD COLUMN `email` varchar(45) NOT NULL AFTER `saldo`;
-- @coluna tb_clientes_encomenda|credito
ALTER TABLE `tb_clientes_encomenda` ADD COLUMN `credito` double NOT NULL DEFAULT '0' AFTER `email`;
-- @coluna tb_conta|idContaPK
ALTER TABLE `tb_conta` ADD COLUMN `idContaPK` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_conta|numero_conta
ALTER TABLE `tb_conta` ADD COLUMN `numero_conta` varchar(45) DEFAULT NULL AFTER `idContaPK`;
-- @coluna tb_conta|saldo_conta
ALTER TABLE `tb_conta` ADD COLUMN `saldo_conta` double DEFAULT NULL AFTER `numero_conta`;
-- @coluna tb_conta|idBancoFK
ALTER TABLE `tb_conta` ADD COLUMN `idBancoFK` int(11) DEFAULT '1' AFTER `saldo_conta`;
-- @coluna tb_conta|iban
ALTER TABLE `tb_conta` ADD COLUMN `iban` varchar(100) DEFAULT NULL AFTER `idBancoFK`;
-- @coluna tb_conta|idFuncionarioFK
ALTER TABLE `tb_conta` ADD COLUMN `idFuncionarioFK` int(11) DEFAULT NULL AFTER `iban`;
-- @coluna tb_dados_instituicao|idDadosInsitiuicao
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `idDadosInsitiuicao` int(10) unsigned NOT NULL FIRST;
-- @coluna tb_dados_instituicao|nome
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `nome` varchar(500) NOT NULL AFTER `idDadosInsitiuicao`;
-- @coluna tb_dados_instituicao|telefone
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `telefone` varchar(45) NOT NULL AFTER `nome`;
-- @coluna tb_dados_instituicao|enderecos
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `enderecos` varchar(100) NOT NULL AFTER `telefone`;
-- @coluna tb_dados_instituicao|email
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `email` varchar(500) NOT NULL AFTER `enderecos`;
-- @coluna tb_dados_instituicao|nif
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `nif` varchar(45) NOT NULL AFTER `email`;
-- @coluna tb_dados_instituicao|cont
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `cont` int(11) DEFAULT '0' AFTER `nif`;
-- @coluna tb_dados_instituicao|conta_bancaria1
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria1` varchar(700) DEFAULT NULL AFTER `cont`;
-- @coluna tb_dados_instituicao|conta_bancaria2
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria2` varchar(700) DEFAULT NULL AFTER `conta_bancaria1`;
-- @coluna tb_dados_instituicao|conta_bancaria3
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria3` varchar(700) DEFAULT NULL AFTER `conta_bancaria2`;
-- @coluna tb_dados_instituicao|conta_bancaria4
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria4` varchar(700) DEFAULT NULL AFTER `conta_bancaria3`;
-- @coluna tb_dados_instituicao|conta_bancaria5
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria5` varchar(700) DEFAULT NULL AFTER `conta_bancaria4`;
-- @coluna tb_dados_instituicao|conta_bancaria6
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria6` varchar(700) DEFAULT NULL AFTER `conta_bancaria5`;
-- @coluna tb_dados_instituicao|director_geral
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `director_geral` varchar(150) DEFAULT NULL AFTER `conta_bancaria6`;
-- @coluna tb_dados_instituicao|numero_vias
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `numero_vias` int(11) DEFAULT '2' AFTER `director_geral`;
-- @coluna tb_dados_instituicao|impressora
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `impressora` enum('A6','A6_O','S_A6_O','A4','A7','A5','S_A6','A6V') DEFAULT 'A6' AFTER `numero_vias`;
-- @coluna tb_dados_instituicao|foco
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `foco` enum('Codigo Interno','Codigo de Barra','Codigo Manual') DEFAULT 'Codigo Interno' AFTER `impressora`;
-- @coluna tb_dados_instituicao|docpadrao
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `docpadrao` enum('Factura/Recibo','Factura','Factura-Proforma','Guia de Transporte') DEFAULT 'Factura/Recibo' AFTER `foco`;
-- @coluna tb_dados_instituicao|desactivarvias
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `desactivarvias` enum('Sim','Nao') DEFAULT 'Sim' AFTER `docpadrao`;
-- @coluna tb_dados_instituicao|desconto_financeiro
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `desconto_financeiro` enum('Activar','Desactivar') DEFAULT 'Activar' AFTER `desactivarvias`;
-- @coluna tb_dados_instituicao|ano_economico
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `ano_economico` enum('Mostrar','Ocultar') DEFAULT 'Mostrar' AFTER `desconto_financeiro`;
-- @coluna tb_dados_instituicao|vizualisar_stock
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `vizualisar_stock` enum('Vizualisar Stock','Nao Vizualisar Stock') DEFAULT 'Vizualisar Stock' AFTER `ano_economico`;
-- @coluna tb_dados_instituicao|transtorno
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `transtorno` enum('Activo','Desactivo') DEFAULT 'Activo' AFTER `vizualisar_stock`;
-- @coluna tb_dados_instituicao|correio_caixa
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `correio_caixa` varchar(45) DEFAULT NULL AFTER `transtorno`;
-- @coluna tb_dados_instituicao|negocio
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `negocio` enum('Oficina','Comercial','Transportes','Restaurante','Farmacia','Lavandaria','Prestação de Serviço','Layout','Ginásio','Centro Infantil') DEFAULT 'Comercial' AFTER `correio_caixa`;
-- @coluna tb_dados_instituicao|obs_ft
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `obs_ft` varchar(700) DEFAULT NULL AFTER `negocio`;
-- @coluna tb_dados_instituicao|prazo_ft
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `prazo_ft` varchar(150) DEFAULT NULL AFTER `obs_ft`;
-- @coluna tb_dados_instituicao|local_carregamento
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `local_carregamento` varchar(200) DEFAULT NULL AFTER `prazo_ft`;
-- @coluna tb_dados_instituicao|conta_bancaria7
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria7` varchar(700) DEFAULT NULL AFTER `local_carregamento`;
-- @coluna tb_dados_instituicao|conta_bancaria8
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `conta_bancaria8` varchar(700) DEFAULT NULL AFTER `conta_bancaria7`;
-- @coluna tb_dados_instituicao|slogan
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `slogan` varchar(45) DEFAULT NULL AFTER `conta_bancaria8`;
-- @coluna tb_dados_instituicao|obs_devolucao
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `obs_devolucao` varchar(300) DEFAULT NULL AFTER `slogan`;
-- @coluna tb_dados_instituicao|teclado
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `teclado` enum('Normal','Toutch') DEFAULT 'Normal' AFTER `obs_devolucao`;
-- @coluna tb_dados_instituicao|data_licenca
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `data_licenca` date DEFAULT NULL AFTER `teclado`;
-- @coluna tb_dados_instituicao|regime
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `regime` enum('Regime de Exclusão','Regime Simplificado','Regime Geral') DEFAULT 'Regime de Exclusão' AFTER `data_licenca`;
-- @coluna tb_dados_instituicao|regime_contrato
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `regime_contrato` enum('anual','mensal') DEFAULT 'anual' AFTER `regime`;
-- @coluna tb_dados_instituicao|config_armazens
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `config_armazens` enum('Multi_armazem','Uni_armazem') DEFAULT 'Multi_armazem' AFTER `regime_contrato`;
-- @coluna tb_dados_instituicao|usar_dois_precos
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `usar_dois_precos` enum('sim','nao') DEFAULT 'nao' AFTER `config_armazens`;
-- @coluna tb_dados_instituicao|impressora_cozinha
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `impressora_cozinha` varchar(45) DEFAULT NULL AFTER `usar_dois_precos`;
-- @coluna tb_dados_instituicao|chave_mestre
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `chave_mestre` varchar(45) DEFAULT NULL AFTER `impressora_cozinha`;
-- @coluna tb_dados_instituicao|data_fecho
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `data_fecho` date DEFAULT NULL AFTER `chave_mestre`;
-- @coluna tb_dados_instituicao|tesouraria
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `tesouraria` enum('Mostrar','Ocultar') DEFAULT 'Mostrar' AFTER `data_fecho`;
-- @coluna tb_dados_instituicao|rh
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `rh` enum('Mostrar','Ocultar') DEFAULT 'Mostrar' AFTER `tesouraria`;
-- @coluna tb_dados_instituicao|comercial
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `comercial` enum('Mostrar','Ocultar') DEFAULT 'Mostrar' AFTER `rh`;
-- @coluna tb_dados_instituicao|janela_servico
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `janela_servico` enum('Manter fixa','Não Manter fixa') DEFAULT 'Não Manter fixa' AFTER `comercial`;
-- @coluna tb_dados_instituicao|impressora_sala
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `impressora_sala` varchar(45) DEFAULT NULL AFTER `janela_servico`;
-- @coluna tb_dados_instituicao|prazo_proforma
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `prazo_proforma` int(10) unsigned DEFAULT NULL AFTER `impressora_sala`;
-- @coluna tb_dados_instituicao|desactivar_lugares
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `desactivar_lugares` enum('Sim','Nao') DEFAULT 'Sim' AFTER `prazo_proforma`;
-- @coluna tb_dados_instituicao|hora_comeco_venda
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `hora_comeco_venda` time DEFAULT NULL AFTER `desactivar_lugares`;
-- @coluna tb_dados_instituicao|hora_termino_venda
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `hora_termino_venda` time DEFAULT NULL AFTER `hora_comeco_venda`;
-- @coluna tb_dados_instituicao|tipo_fecho_caixa
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `tipo_fecho_caixa` enum('Normal','Simplificado','Detalhado') DEFAULT 'Detalhado' AFTER `hora_termino_venda`;
-- @coluna tb_dados_instituicao|enviar_email
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `enviar_email` enum('Nao','Sim') DEFAULT 'Sim' AFTER `tipo_fecho_caixa`;
-- @coluna tb_dados_instituicao|stock_consulta
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `stock_consulta` enum('Activo','Desactivo') NOT NULL DEFAULT 'Desactivo' AFTER `enviar_email`;
-- @coluna tb_dados_instituicao|tipo_ficha_tecnica
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `tipo_ficha_tecnica` enum('A','B','Nenhum') NOT NULL AFTER `stock_consulta`;
-- @coluna tb_dados_instituicao|posto
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `posto` varchar(45) DEFAULT NULL AFTER `tipo_ficha_tecnica`;
-- @coluna tb_dados_instituicao|impressora_caixa
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `impressora_caixa` varchar(45) DEFAULT NULL AFTER `posto`;
-- @coluna tb_dados_instituicao|segundo_monitor
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `segundo_monitor` enum('Abrir','Esconder') DEFAULT 'Esconder' AFTER `impressora_caixa`;
-- @coluna tb_dados_instituicao|alterar_preco
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `alterar_preco` enum('Bloquear','Permitir') DEFAULT 'Bloquear' AFTER `segundo_monitor`;
-- @coluna tb_dados_instituicao|tela_venda
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `tela_venda` enum('NORMAL','LATEST','POS') DEFAULT 'NORMAL' AFTER `alterar_preco`;
-- @coluna tb_dados_instituicao|hora_fecho_geral
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `hora_fecho_geral` time DEFAULT '08:00:00' AFTER `tela_venda`;
-- @coluna tb_dados_instituicao|envio_cozinha
ALTER TABLE `tb_dados_instituicao` ADD COLUMN `envio_cozinha` varchar(12) NOT NULL DEFAULT 'Automatico' AFTER `hora_fecho_geral`;
-- @coluna tb_departamento|pk_departamento
ALTER TABLE `tb_departamento` ADD COLUMN `pk_departamento` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_departamento|designacao
ALTER TABLE `tb_departamento` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_departamento`;
-- @coluna tb_desconto|idDesconto
ALTER TABLE `tb_desconto` ADD COLUMN `idDesconto` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_desconto|data
ALTER TABLE `tb_desconto` ADD COLUMN `data` date DEFAULT NULL AFTER `idDesconto`;
-- @coluna tb_desconto|hora
ALTER TABLE `tb_desconto` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna tb_desconto|quantidade
ALTER TABLE `tb_desconto` ADD COLUMN `quantidade` double unsigned NOT NULL AFTER `hora`;
-- @coluna tb_desconto|fk_produto
ALTER TABLE `tb_desconto` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `quantidade`;
-- @coluna tb_desconto|fk_cliente
ALTER TABLE `tb_desconto` ADD COLUMN `fk_cliente` int(11) NOT NULL AFTER `fk_produto`;
-- @coluna tb_desconto|fk_usuario
ALTER TABLE `tb_desconto` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `fk_cliente`;
-- @coluna tb_desconto|valor
ALTER TABLE `tb_desconto` ADD COLUMN `valor` double DEFAULT '0' AFTER `fk_usuario`;
-- @coluna tb_desconto_regra|pk_regra
ALTER TABLE `tb_desconto_regra` ADD COLUMN `pk_regra` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_desconto_regra|designacao
ALTER TABLE `tb_desconto_regra` ADD COLUMN `designacao` varchar(120) NOT NULL DEFAULT '' AFTER `pk_regra`;
-- @coluna tb_desconto_regra|todos_clientes
ALTER TABLE `tb_desconto_regra` ADD COLUMN `todos_clientes` tinyint(1) NOT NULL DEFAULT '1' AFTER `designacao`;
-- @coluna tb_desconto_regra|todos_produtos
ALTER TABLE `tb_desconto_regra` ADD COLUMN `todos_produtos` tinyint(1) NOT NULL DEFAULT '1' AFTER `todos_clientes`;
-- @coluna tb_desconto_regra|quantidade_minima
ALTER TABLE `tb_desconto_regra` ADD COLUMN `quantidade_minima` double NOT NULL DEFAULT '1' AFTER `todos_produtos`;
-- @coluna tb_desconto_regra|percentagem
ALTER TABLE `tb_desconto_regra` ADD COLUMN `percentagem` double NOT NULL DEFAULT '0' AFTER `quantidade_minima`;
-- @coluna tb_desconto_regra|activo
ALTER TABLE `tb_desconto_regra` ADD COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1' AFTER `percentagem`;
-- @coluna tb_desconto_regra|data_registo
ALTER TABLE `tb_desconto_regra` ADD COLUMN `data_registo` datetime DEFAULT NULL AFTER `activo`;
-- @coluna tb_desconto_regra|fk_usuario
ALTER TABLE `tb_desconto_regra` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `data_registo`;
-- @coluna tb_desconto_regra_cliente|fk_regra
ALTER TABLE `tb_desconto_regra_cliente` ADD COLUMN `fk_regra` int(11) NOT NULL FIRST;
-- @coluna tb_desconto_regra_cliente|fk_cliente
ALTER TABLE `tb_desconto_regra_cliente` ADD COLUMN `fk_cliente` int(11) NOT NULL AFTER `fk_regra`;
-- @coluna tb_desconto_regra_produto|fk_regra
ALTER TABLE `tb_desconto_regra_produto` ADD COLUMN `fk_regra` int(11) NOT NULL FIRST;
-- @coluna tb_desconto_regra_produto|fk_produto
ALTER TABLE `tb_desconto_regra_produto` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `fk_regra`;
-- @coluna tb_email_agendamento|pk_agendamento
ALTER TABLE `tb_email_agendamento` ADD COLUMN `pk_agendamento` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_email_agendamento|fk_contacto
ALTER TABLE `tb_email_agendamento` ADD COLUMN `fk_contacto` int(11) NOT NULL AFTER `pk_agendamento`;
-- @coluna tb_email_agendamento|hora
ALTER TABLE `tb_email_agendamento` ADD COLUMN `hora` char(5) NOT NULL AFTER `fk_contacto`;
-- @coluna tb_email_agendamento|dias
ALTER TABLE `tb_email_agendamento` ADD COLUMN `dias` char(7) NOT NULL DEFAULT '1111111' AFTER `hora`;
-- @coluna tb_email_agendamento|relatorios
ALTER TABLE `tb_email_agendamento` ADD COLUMN `relatorios` varchar(255) NOT NULL AFTER `dias`;
-- @coluna tb_email_agendamento|activo
ALTER TABLE `tb_email_agendamento` ADD COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1' AFTER `relatorios`;
-- @coluna tb_email_agendamento|ultimo_envio
ALTER TABLE `tb_email_agendamento` ADD COLUMN `ultimo_envio` datetime DEFAULT NULL AFTER `activo`;
-- @coluna tb_email_config|chave
ALTER TABLE `tb_email_config` ADD COLUMN `chave` varchar(60) NOT NULL FIRST;
-- @coluna tb_email_config|valor
ALTER TABLE `tb_email_config` ADD COLUMN `valor` text AFTER `chave`;
-- @coluna tb_email_contacto|pk_contacto
ALTER TABLE `tb_email_contacto` ADD COLUMN `pk_contacto` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_email_contacto|nome
ALTER TABLE `tb_email_contacto` ADD COLUMN `nome` varchar(120) NOT NULL AFTER `pk_contacto`;
-- @coluna tb_email_contacto|cargo
ALTER TABLE `tb_email_contacto` ADD COLUMN `cargo` varchar(80) DEFAULT NULL AFTER `nome`;
-- @coluna tb_email_contacto|email
ALTER TABLE `tb_email_contacto` ADD COLUMN `email` varchar(150) NOT NULL AFTER `cargo`;
-- @coluna tb_email_contacto|activo
ALTER TABLE `tb_email_contacto` ADD COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1' AFTER `email`;
-- @coluna tb_email_contacto|data_registo
ALTER TABLE `tb_email_contacto` ADD COLUMN `data_registo` datetime DEFAULT NULL AFTER `activo`;
-- @coluna tb_email_contacto|recebe_fecho
ALTER TABLE `tb_email_contacto` ADD COLUMN `recebe_fecho` tinyint(1) NOT NULL DEFAULT '1' AFTER `data_registo`;
-- @coluna tb_email_envio|pk_envio
ALTER TABLE `tb_email_envio` ADD COLUMN `pk_envio` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_email_envio|data_envio
ALTER TABLE `tb_email_envio` ADD COLUMN `data_envio` datetime NOT NULL AFTER `pk_envio`;
-- @coluna tb_email_envio|fk_contacto
ALTER TABLE `tb_email_envio` ADD COLUMN `fk_contacto` int(11) DEFAULT NULL AFTER `data_envio`;
-- @coluna tb_email_envio|nome
ALTER TABLE `tb_email_envio` ADD COLUMN `nome` varchar(120) DEFAULT NULL AFTER `fk_contacto`;
-- @coluna tb_email_envio|email
ALTER TABLE `tb_email_envio` ADD COLUMN `email` varchar(150) DEFAULT NULL AFTER `nome`;
-- @coluna tb_email_envio|relatorio
ALTER TABLE `tb_email_envio` ADD COLUMN `relatorio` varchar(80) DEFAULT NULL AFTER `email`;
-- @coluna tb_email_envio|modo
ALTER TABLE `tb_email_envio` ADD COLUMN `modo` varchar(10) NOT NULL AFTER `relatorio`;
-- @coluna tb_email_envio|estado
ALTER TABLE `tb_email_envio` ADD COLUMN `estado` varchar(10) NOT NULL AFTER `modo`;
-- @coluna tb_email_envio|detalhe
ALTER TABLE `tb_email_envio` ADD COLUMN `detalhe` varchar(500) DEFAULT NULL AFTER `estado`;
-- @coluna tb_email_envio|fk_usuario
ALTER TABLE `tb_email_envio` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `detalhe`;
-- @coluna tb_encomenda|idEncomenda
ALTER TABLE `tb_encomenda` ADD COLUMN `idEncomenda` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_encomenda|data_encomenda
ALTER TABLE `tb_encomenda` ADD COLUMN `data_encomenda` datetime NOT NULL AFTER `idEncomenda`;
-- @coluna tb_encomenda|data_entrega_prevista
ALTER TABLE `tb_encomenda` ADD COLUMN `data_entrega_prevista` date NOT NULL AFTER `data_encomenda`;
-- @coluna tb_encomenda|idCliente
ALTER TABLE `tb_encomenda` ADD COLUMN `idCliente` bigint(20) unsigned NOT NULL AFTER `data_entrega_prevista`;
-- @coluna tb_encomenda|total_encomenda
ALTER TABLE `tb_encomenda` ADD COLUMN `total_encomenda` varchar(45) NOT NULL AFTER `idCliente`;
-- @coluna tb_encomenda|status_entrega
ALTER TABLE `tb_encomenda` ADD COLUMN `status_entrega` tinyint(1) DEFAULT NULL AFTER `total_encomenda`;
-- @coluna tb_encomenda|obs
ALTER TABLE `tb_encomenda` ADD COLUMN `obs` varchar(45) NOT NULL AFTER `status_entrega`;
-- @coluna tb_encomenda|idUsuario
ALTER TABLE `tb_encomenda` ADD COLUMN `idUsuario` int(11) NOT NULL AFTER `obs`;
-- @coluna tb_entrada|idEntrada
ALTER TABLE `tb_entrada` ADD COLUMN `idEntrada` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_entrada|data_entrada
ALTER TABLE `tb_entrada` ADD COLUMN `data_entrada` date NOT NULL AFTER `idEntrada`;
-- @coluna tb_entrada|idProduto
ALTER TABLE `tb_entrada` ADD COLUMN `idProduto` int(11) DEFAULT NULL AFTER `data_entrada`;
-- @coluna tb_entrada|quantidade
ALTER TABLE `tb_entrada` ADD COLUMN `quantidade` double DEFAULT NULL AFTER `idProduto`;
-- @coluna tb_entrada|idUsuario
ALTER TABLE `tb_entrada` ADD COLUMN `idUsuario` int(11) NOT NULL AFTER `quantidade`;
-- @coluna tb_entrada|idArmazemFK
ALTER TABLE `tb_entrada` ADD COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1' AFTER `idUsuario`;
-- @coluna tb_entrada|status_eliminado
ALTER TABLE `tb_entrada` ADD COLUMN `status_eliminado` varchar(45) DEFAULT NULL AFTER `idArmazemFK`;
-- @coluna tb_entrada_vasilhame|pk_entrada_vasilhame
ALTER TABLE `tb_entrada_vasilhame` ADD COLUMN `pk_entrada_vasilhame` int(10) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_entrada_vasilhame|data_entrada
ALTER TABLE `tb_entrada_vasilhame` ADD COLUMN `data_entrada` date DEFAULT NULL AFTER `pk_entrada_vasilhame`;
-- @coluna tb_entrada_vasilhame|hora_entrada
ALTER TABLE `tb_entrada_vasilhame` ADD COLUMN `hora_entrada` time DEFAULT NULL AFTER `data_entrada`;
-- @coluna tb_entrada_vasilhame|fk_usuario
ALTER TABLE `tb_entrada_vasilhame` ADD COLUMN `fk_usuario` int(10) DEFAULT NULL AFTER `hora_entrada`;
-- @coluna tb_entrada_vasilhame|fk_amazem
ALTER TABLE `tb_entrada_vasilhame` ADD COLUMN `fk_amazem` int(10) unsigned DEFAULT '1' AFTER `fk_usuario`;
-- @coluna tb_especialidade|pk_especialidade
ALTER TABLE `tb_especialidade` ADD COLUMN `pk_especialidade` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_especialidade|designacao
ALTER TABLE `tb_especialidade` ADD COLUMN `designacao` varchar(45) NOT NULL AFTER `pk_especialidade`;
-- @coluna tb_estado_civil|pk_estado_civil
ALTER TABLE `tb_estado_civil` ADD COLUMN `pk_estado_civil` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_estado_civil|designacao
ALTER TABLE `tb_estado_civil` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_estado_civil`;
-- @coluna tb_estorno|pk_estorno
ALTER TABLE `tb_estorno` ADD COLUMN `pk_estorno` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_estorno|data_estorno
ALTER TABLE `tb_estorno` ADD COLUMN `data_estorno` date NOT NULL AFTER `pk_estorno`;
-- @coluna tb_estorno|fk_usuario
ALTER TABLE `tb_estorno` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `data_estorno`;
-- @coluna tb_estorno|idArmazemFK
ALTER TABLE `tb_estorno` ADD COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1' AFTER `fk_usuario`;
-- @coluna tb_estorno|hora_estorno
ALTER TABLE `tb_estorno` ADD COLUMN `hora_estorno` time NOT NULL AFTER `idArmazemFK`;
-- @coluna tb_estorno|status_eliminado
ALTER TABLE `tb_estorno` ADD COLUMN `status_eliminado` varchar(45) NOT NULL AFTER `hora_estorno`;
-- @coluna tb_estorno|obs
ALTER TABLE `tb_estorno` ADD COLUMN `obs` varchar(1000) NOT NULL AFTER `status_eliminado`;
-- @coluna tb_falta|idFaltaPK
ALTER TABLE `tb_falta` ADD COLUMN `idFaltaPK` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_falta|n_falta
ALTER TABLE `tb_falta` ADD COLUMN `n_falta` double DEFAULT NULL AFTER `idFaltaPK`;
-- @coluna tb_falta|data
ALTER TABLE `tb_falta` ADD COLUMN `data` date DEFAULT NULL AFTER `n_falta`;
-- @coluna tb_falta|hora
ALTER TABLE `tb_falta` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna tb_falta|descricao_falta
ALTER TABLE `tb_falta` ADD COLUMN `descricao_falta` varchar(200) DEFAULT NULL AFTER `hora`;
-- @coluna tb_falta|idFuncionarioFK
ALTER TABLE `tb_falta` ADD COLUMN `idFuncionarioFK` int(11) DEFAULT NULL AFTER `descricao_falta`;
-- @coluna tb_falta|justificada_injustificada
ALTER TABLE `tb_falta` ADD COLUMN `justificada_injustificada` tinyint(4) DEFAULT NULL AFTER `idFuncionarioFK`;
-- @coluna tb_falta|descricao_justificativa
ALTER TABLE `tb_falta` ADD COLUMN `descricao_justificativa` varchar(200) DEFAULT NULL AFTER `justificada_injustificada`;
-- @coluna tb_falta|data_justificativa
ALTER TABLE `tb_falta` ADD COLUMN `data_justificativa` date DEFAULT NULL AFTER `descricao_justificativa`;
-- @coluna tb_falta|fk_tipo_falta
ALTER TABLE `tb_falta` ADD COLUMN `fk_tipo_falta` int(11) DEFAULT NULL AFTER `data_justificativa`;
-- @coluna tb_fecho_geral|pk_fecho_geral
ALTER TABLE `tb_fecho_geral` ADD COLUMN `pk_fecho_geral` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_fecho_geral|data_referencia
ALTER TABLE `tb_fecho_geral` ADD COLUMN `data_referencia` date NOT NULL AFTER `pk_fecho_geral`;
-- @coluna tb_fecho_geral|inicio
ALTER TABLE `tb_fecho_geral` ADD COLUMN `inicio` datetime NOT NULL AFTER `data_referencia`;
-- @coluna tb_fecho_geral|fim
ALTER TABLE `tb_fecho_geral` ADD COLUMN `fim` datetime NOT NULL AFTER `inicio`;
-- @coluna tb_fecho_geral|gerado_em
ALTER TABLE `tb_fecho_geral` ADD COLUMN `gerado_em` datetime NOT NULL AFTER `fim`;
-- @coluna tb_fecho_geral|modo
ALTER TABLE `tb_fecho_geral` ADD COLUMN `modo` varchar(20) NOT NULL AFTER `gerado_em`;
-- @coluna tb_fecho_geral|origem
ALTER TABLE `tb_fecho_geral` ADD COLUMN `origem` varchar(120) DEFAULT NULL AFTER `modo`;
-- @coluna tb_fecho_geral|fk_usuario
ALTER TABLE `tb_fecho_geral` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `origem`;
-- @coluna tb_fecho_geral|numero_fechos
ALTER TABLE `tb_fecho_geral` ADD COLUMN `numero_fechos` int(11) NOT NULL DEFAULT '0' AFTER `fk_usuario`;
-- @coluna tb_fecho_geral|total
ALTER TABLE `tb_fecho_geral` ADD COLUMN `total` decimal(30,2) NOT NULL DEFAULT '0.00' AFTER `numero_fechos`;
-- @coluna tb_fecho_geral|estado
ALTER TABLE `tb_fecho_geral` ADD COLUMN `estado` varchar(20) NOT NULL AFTER `total`;
-- @coluna tb_fecho_geral|detalhe
ALTER TABLE `tb_fecho_geral` ADD COLUMN `detalhe` varchar(1000) DEFAULT NULL AFTER `estado`;
-- @coluna tb_fecho_geral_config|id
ALTER TABLE `tb_fecho_geral_config` ADD COLUMN `id` int(11) NOT NULL FIRST;
-- @coluna tb_fecho_geral_config|hora
ALTER TABLE `tb_fecho_geral_config` ADD COLUMN `hora` time NOT NULL DEFAULT '08:00:00' AFTER `id`;
-- @coluna tb_fecho_geral_config|activo
ALTER TABLE `tb_fecho_geral_config` ADD COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1' AFTER `hora`;
-- @coluna tb_fecho_geral_config|imprimir
ALTER TABLE `tb_fecho_geral_config` ADD COLUMN `imprimir` tinyint(1) NOT NULL DEFAULT '1' AFTER `activo`;
-- @coluna tb_fecho_geral_config|enviar
ALTER TABLE `tb_fecho_geral_config` ADD COLUMN `enviar` tinyint(1) NOT NULL DEFAULT '1' AFTER `imprimir`;
-- @coluna tb_fecho_geral_config|hora_hoje
ALTER TABLE `tb_fecho_geral_config` ADD COLUMN `hora_hoje` time DEFAULT NULL AFTER `enviar`;
-- @coluna tb_fecho_geral_config|data_hora_hoje
ALTER TABLE `tb_fecho_geral_config` ADD COLUMN `data_hora_hoje` date DEFAULT NULL AFTER `hora_hoje`;
-- @coluna tb_forma_pagamento|pk_forma_pagamento
ALTER TABLE `tb_forma_pagamento` ADD COLUMN `pk_forma_pagamento` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_forma_pagamento|descricao
ALTER TABLE `tb_forma_pagamento` ADD COLUMN `descricao` varchar(50) NOT NULL AFTER `pk_forma_pagamento`;
-- @coluna tb_fornecedor|codigo
ALTER TABLE `tb_fornecedor` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_fornecedor|nome
ALTER TABLE `tb_fornecedor` ADD COLUMN `nome` varchar(200) DEFAULT NULL AFTER `codigo`;
-- @coluna tb_fornecedor|telefone
ALTER TABLE `tb_fornecedor` ADD COLUMN `telefone` varchar(200) DEFAULT NULL AFTER `nome`;
-- @coluna tb_fornecedor|email
ALTER TABLE `tb_fornecedor` ADD COLUMN `email` varchar(150) DEFAULT NULL AFTER `telefone`;
-- @coluna tb_fornecedor|site
ALTER TABLE `tb_fornecedor` ADD COLUMN `site` varchar(45) DEFAULT NULL AFTER `email`;
-- @coluna tb_fornecedor|endereco
ALTER TABLE `tb_fornecedor` ADD COLUMN `endereco` varchar(200) DEFAULT NULL AFTER `site`;
-- @coluna tb_fornecedor|nif
ALTER TABLE `tb_fornecedor` ADD COLUMN `nif` varchar(45) DEFAULT NULL AFTER `endereco`;
-- @coluna tb_fornecedor|fk_regime
ALTER TABLE `tb_fornecedor` ADD COLUMN `fk_regime` int(11) DEFAULT NULL AFTER `nif`;
-- @coluna tb_funcao|pk_funcao
ALTER TABLE `tb_funcao` ADD COLUMN `pk_funcao` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_funcao|designacao
ALTER TABLE `tb_funcao` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_funcao`;
-- @coluna tb_funcionario|idFuncionario
ALTER TABLE `tb_funcionario` ADD COLUMN `idFuncionario` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_funcionario|numero_funcionario
ALTER TABLE `tb_funcionario` ADD COLUMN `numero_funcionario` varchar(100) DEFAULT NULL AFTER `idFuncionario`;
-- @coluna tb_funcionario|nome
ALTER TABLE `tb_funcionario` ADD COLUMN `nome` varchar(45) DEFAULT NULL AFTER `numero_funcionario`;
-- @coluna tb_funcionario|telefone
ALTER TABLE `tb_funcionario` ADD COLUMN `telefone` varchar(45) DEFAULT NULL AFTER `nome`;
-- @coluna tb_funcionario|morada
ALTER TABLE `tb_funcionario` ADD COLUMN `morada` varchar(45) DEFAULT NULL AFTER `telefone`;
-- @coluna tb_funcionario|user_name
ALTER TABLE `tb_funcionario` ADD COLUMN `user_name` varchar(45) DEFAULT NULL AFTER `morada`;
-- @coluna tb_funcionario|password
ALTER TABLE `tb_funcionario` ADD COLUMN `password` varchar(45) DEFAULT NULL AFTER `user_name`;
-- @coluna tb_funcionario|habilitacao_literaria
ALTER TABLE `tb_funcionario` ADD COLUMN `habilitacao_literaria` varchar(100) DEFAULT NULL AFTER `password`;
-- @coluna tb_funcionario|dias_instituicao
ALTER TABLE `tb_funcionario` ADD COLUMN `dias_instituicao` varchar(100) DEFAULT NULL AFTER `habilitacao_literaria`;
-- @coluna tb_funcionario|fk_funcao
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_funcao` int(11) DEFAULT NULL AFTER `dias_instituicao`;
-- @coluna tb_funcionario|fk_departamento
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_departamento` int(11) DEFAULT NULL AFTER `fk_funcao`;
-- @coluna tb_funcionario|fk_grau_academico
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_grau_academico` int(11) DEFAULT NULL AFTER `fk_departamento`;
-- @coluna tb_funcionario|fk_especialidade
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_especialidade` int(11) DEFAULT NULL AFTER `fk_grau_academico`;
-- @coluna tb_funcionario|nif
ALTER TABLE `tb_funcionario` ADD COLUMN `nif` varchar(100) DEFAULT NULL AFTER `fk_especialidade`;
-- @coluna tb_funcionario|data_nascimento
ALTER TABLE `tb_funcionario` ADD COLUMN `data_nascimento` date DEFAULT NULL AFTER `nif`;
-- @coluna tb_funcionario|docID
ALTER TABLE `tb_funcionario` ADD COLUMN `docID` varchar(45) DEFAULT NULL AFTER `data_nascimento`;
-- @coluna tb_funcionario|ndocID
ALTER TABLE `tb_funcionario` ADD COLUMN `ndocID` varchar(100) DEFAULT NULL AFTER `docID`;
-- @coluna tb_funcionario|data_emissao_docID
ALTER TABLE `tb_funcionario` ADD COLUMN `data_emissao_docID` date DEFAULT NULL AFTER `ndocID`;
-- @coluna tb_funcionario|data_validade_docID
ALTER TABLE `tb_funcionario` ADD COLUMN `data_validade_docID` date DEFAULT NULL AFTER `data_emissao_docID`;
-- @coluna tb_funcionario|fk_estado_civil
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_estado_civil` int(11) DEFAULT NULL AFTER `data_validade_docID`;
-- @coluna tb_funcionario|idStatusFK
ALTER TABLE `tb_funcionario` ADD COLUMN `idStatusFK` int(11) DEFAULT '1' AFTER `fk_estado_civil`;
-- @coluna tb_funcionario|fkUsuario
ALTER TABLE `tb_funcionario` ADD COLUMN `fkUsuario` int(11) DEFAULT NULL AFTER `idStatusFK`;
-- @coluna tb_funcionario|fk_modalidade
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_modalidade` int(11) NOT NULL AFTER `fkUsuario`;
-- @coluna tb_funcionario|fk_empresa
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_empresa` int(11) NOT NULL AFTER `fk_modalidade`;
-- @coluna tb_funcionario|sexo
ALTER TABLE `tb_funcionario` ADD COLUMN `sexo` enum('Masculino','Feminino') DEFAULT NULL AFTER `fk_empresa`;
-- @coluna tb_funcionario|n_seguranca_social
ALTER TABLE `tb_funcionario` ADD COLUMN `n_seguranca_social` varchar(100) DEFAULT NULL AFTER `sexo`;
-- @coluna tb_funcionario|desconto_seguranca_social
ALTER TABLE `tb_funcionario` ADD COLUMN `desconto_seguranca_social` enum('Sim','Não') DEFAULT NULL AFTER `n_seguranca_social`;
-- @coluna tb_funcionario|data_inicio_contrato
ALTER TABLE `tb_funcionario` ADD COLUMN `data_inicio_contrato` date DEFAULT NULL AFTER `desconto_seguranca_social`;
-- @coluna tb_funcionario|data_fim_contrato
ALTER TABLE `tb_funcionario` ADD COLUMN `data_fim_contrato` date DEFAULT NULL AFTER `data_inicio_contrato`;
-- @coluna tb_funcionario|telefone_1
ALTER TABLE `tb_funcionario` ADD COLUMN `telefone_1` varchar(50) DEFAULT NULL AFTER `data_fim_contrato`;
-- @coluna tb_funcionario|tipo_contrato
ALTER TABLE `tb_funcionario` ADD COLUMN `tipo_contrato` enum('Determinado','Indeterminado') DEFAULT NULL AFTER `telefone_1`;
-- @coluna tb_funcionario|duracao_contrato
ALTER TABLE `tb_funcionario` ADD COLUMN `duracao_contrato` enum('1 Mes','3 Meses','6 Meses','9 Meses','12 Meses','Indeterminado') DEFAULT NULL AFTER `tipo_contrato`;
-- @coluna tb_funcionario|data_contrato
ALTER TABLE `tb_funcionario` ADD COLUMN `data_contrato` date DEFAULT NULL AFTER `duracao_contrato`;
-- @coluna tb_funcionario|conta_fechada
ALTER TABLE `tb_funcionario` ADD COLUMN `conta_fechada` tinyint(4) DEFAULT '0' AFTER `data_contrato`;
-- @coluna tb_funcionario|motivo_fecho
ALTER TABLE `tb_funcionario` ADD COLUMN `motivo_fecho` enum('Despediu-se','Foi Despedido','Contrato Terminado') DEFAULT NULL AFTER `conta_fechada`;
-- @coluna tb_funcionario|photo
ALTER TABLE `tb_funcionario` ADD COLUMN `photo` longblob AFTER `motivo_fecho`;
-- @coluna tb_funcionario|telefone_2
ALTER TABLE `tb_funcionario` ADD COLUMN `telefone_2` varchar(50) DEFAULT NULL AFTER `photo`;
-- @coluna tb_funcionario|forma_pagamento
ALTER TABLE `tb_funcionario` ADD COLUMN `forma_pagamento` enum('Transferência','Depósito','Cash') DEFAULT NULL AFTER `telefone_2`;
-- @coluna tb_funcionario|activo
ALTER TABLE `tb_funcionario` ADD COLUMN `activo` int(11) DEFAULT NULL AFTER `forma_pagamento`;
-- @coluna tb_funcionario|data_validade_bi
ALTER TABLE `tb_funcionario` ADD COLUMN `data_validade_bi` date DEFAULT NULL AFTER `activo`;
-- @coluna tb_funcionario|nbi
ALTER TABLE `tb_funcionario` ADD COLUMN `nbi` varchar(45) DEFAULT NULL AFTER `data_validade_bi`;
-- @coluna tb_funcionario|fk_forma_pagamento
ALTER TABLE `tb_funcionario` ADD COLUMN `fk_forma_pagamento` int(10) unsigned DEFAULT NULL AFTER `nbi`;
-- @coluna tb_grau_academico|pk_grau_academico
ALTER TABLE `tb_grau_academico` ADD COLUMN `pk_grau_academico` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_grau_academico|designacao
ALTER TABLE `tb_grau_academico` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `pk_grau_academico`;
-- @coluna tb_item_desconto_funcionario|idItemDescontoFuncionarioPK
ALTER TABLE `tb_item_desconto_funcionario` ADD COLUMN `idItemDescontoFuncionarioPK` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_desconto_funcionario|valor_desconto
ALTER TABLE `tb_item_desconto_funcionario` ADD COLUMN `valor_desconto` double DEFAULT NULL AFTER `idItemDescontoFuncionarioPK`;
-- @coluna tb_item_desconto_funcionario|idTipoDescontoFK
ALTER TABLE `tb_item_desconto_funcionario` ADD COLUMN `idTipoDescontoFK` int(11) DEFAULT NULL AFTER `valor_desconto`;
-- @coluna tb_item_desconto_funcionario|idFuncionarioFK
ALTER TABLE `tb_item_desconto_funcionario` ADD COLUMN `idFuncionarioFK` int(11) DEFAULT NULL AFTER `idTipoDescontoFK`;
-- @coluna tb_item_encomenda|idEncomenda
ALTER TABLE `tb_item_encomenda` ADD COLUMN `idEncomenda` bigint(20) unsigned NOT NULL DEFAULT '1' FIRST;
-- @coluna tb_item_encomenda|idProduto
ALTER TABLE `tb_item_encomenda` ADD COLUMN `idProduto` int(11) NOT NULL AFTER `idEncomenda`;
-- @coluna tb_item_encomenda|total
ALTER TABLE `tb_item_encomenda` ADD COLUMN `total` double NOT NULL AFTER `idProduto`;
-- @coluna tb_item_encomenda|quantidade
ALTER TABLE `tb_item_encomenda` ADD COLUMN `quantidade` int(10) unsigned NOT NULL AFTER `total`;
-- @coluna tb_item_encomenda|codigo
ALTER TABLE `tb_item_encomenda` ADD COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT AFTER `quantidade`;
-- @coluna tb_item_entrada_vasilhame|pk_item_entrada_vasilhame
ALTER TABLE `tb_item_entrada_vasilhame` ADD COLUMN `pk_item_entrada_vasilhame` int(10) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_entrada_vasilhame|qtd
ALTER TABLE `tb_item_entrada_vasilhame` ADD COLUMN `qtd` int(10) NOT NULL AFTER `pk_item_entrada_vasilhame`;
-- @coluna tb_item_entrada_vasilhame|fk_vasilhame
ALTER TABLE `tb_item_entrada_vasilhame` ADD COLUMN `fk_vasilhame` int(10) NOT NULL AFTER `qtd`;
-- @coluna tb_item_entrada_vasilhame|fk_entrada_vasilhame
ALTER TABLE `tb_item_entrada_vasilhame` ADD COLUMN `fk_entrada_vasilhame` int(10) NOT NULL AFTER `fk_vasilhame`;
-- @coluna tb_item_entradas|id_item_entradas
ALTER TABLE `tb_item_entradas` ADD COLUMN `id_item_entradas` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_entradas|id_produto
ALTER TABLE `tb_item_entradas` ADD COLUMN `id_produto` int(10) NOT NULL AFTER `id_item_entradas`;
-- @coluna tb_item_entradas|quantidade
ALTER TABLE `tb_item_entradas` ADD COLUMN `quantidade` double NOT NULL AFTER `id_produto`;
-- @coluna tb_item_entradas|fk_entradas
ALTER TABLE `tb_item_entradas` ADD COLUMN `fk_entradas` int(10) unsigned NOT NULL AFTER `quantidade`;
-- @coluna tb_item_estorno|codigo
ALTER TABLE `tb_item_estorno` ADD COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_estorno|fk_estorno
ALTER TABLE `tb_item_estorno` ADD COLUMN `fk_estorno` int(11) NOT NULL AFTER `codigo`;
-- @coluna tb_item_estorno|fk_produtos
ALTER TABLE `tb_item_estorno` ADD COLUMN `fk_produtos` int(11) DEFAULT NULL AFTER `fk_estorno`;
-- @coluna tb_item_estorno|quantidade
ALTER TABLE `tb_item_estorno` ADD COLUMN `quantidade` int(11) NOT NULL AFTER `fk_produtos`;
-- @coluna tb_item_pedidos|pk_item_pedidos
ALTER TABLE `tb_item_pedidos` ADD COLUMN `pk_item_pedidos` int(11) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_pedidos|fk_lugares
ALTER TABLE `tb_item_pedidos` ADD COLUMN `fk_lugares` int(11) unsigned NOT NULL AFTER `pk_item_pedidos`;
-- @coluna tb_item_pedidos|fk_produtos
ALTER TABLE `tb_item_pedidos` ADD COLUMN `fk_produtos` int(11) NOT NULL AFTER `fk_lugares`;
-- @coluna tb_item_pedidos|qtd
ALTER TABLE `tb_item_pedidos` ADD COLUMN `qtd` double unsigned DEFAULT NULL AFTER `fk_produtos`;
-- @coluna tb_item_pedidos|fk_pedidos
ALTER TABLE `tb_item_pedidos` ADD COLUMN `fk_pedidos` int(11) unsigned NOT NULL AFTER `qtd`;
-- @coluna tb_item_pedidos|status_convertido
ALTER TABLE `tb_item_pedidos` ADD COLUMN `status_convertido` tinyint(1) unsigned DEFAULT '0' COMMENT 'verifica se a factura e convertida' AFTER `fk_pedidos`;
-- @coluna tb_item_pedidos|total_item
ALTER TABLE `tb_item_pedidos` ADD COLUMN `total_item` double NOT NULL AFTER `status_convertido`;
-- @coluna tb_item_pedidos|status_enviado
ALTER TABLE `tb_item_pedidos` ADD COLUMN `status_enviado` tinyint(1) DEFAULT '0' AFTER `total_item`;
-- @coluna tb_item_pedidos|status_efectuado
ALTER TABLE `tb_item_pedidos` ADD COLUMN `status_efectuado` tinyint(1) DEFAULT '0' AFTER `status_enviado`;
-- @coluna tb_item_pedidos|data_entrega
ALTER TABLE `tb_item_pedidos` ADD COLUMN `data_entrega` datetime DEFAULT NULL AFTER `status_efectuado`;
-- @coluna tb_item_pedidos|obs
ALTER TABLE `tb_item_pedidos` ADD COLUMN `obs` varchar(500) DEFAULT NULL AFTER `data_entrega`;
-- @coluna tb_item_pedidos|preco
ALTER TABLE `tb_item_pedidos` ADD COLUMN `preco` double DEFAULT NULL AFTER `obs`;
-- @coluna tb_item_permissao|idItemPermissao
ALTER TABLE `tb_item_permissao` ADD COLUMN `idItemPermissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_permissao|idUsuario
ALTER TABLE `tb_item_permissao` ADD COLUMN `idUsuario` int(11) NOT NULL AFTER `idItemPermissao`;
-- @coluna tb_item_permissao|idPermissao
ALTER TABLE `tb_item_permissao` ADD COLUMN `idPermissao` bigint(20) unsigned NOT NULL AFTER `idUsuario`;
-- @coluna tb_item_permissao|status
ALTER TABLE `tb_item_permissao` ADD COLUMN `status` varchar(45) NOT NULL DEFAULT 'false' AFTER `idPermissao`;
-- @coluna tb_item_permissao|modulo
ALTER TABLE `tb_item_permissao` ADD COLUMN `modulo` varchar(45) NOT NULL DEFAULT '1' AFTER `status`;
-- @coluna tb_item_pro_forma|pk_item_pro_forma
ALTER TABLE `tb_item_pro_forma` ADD COLUMN `pk_item_pro_forma` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_pro_forma|qtd
ALTER TABLE `tb_item_pro_forma` ADD COLUMN `qtd` int(11) DEFAULT NULL AFTER `pk_item_pro_forma`;
-- @coluna tb_item_pro_forma|fk_produto
ALTER TABLE `tb_item_pro_forma` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `qtd`;
-- @coluna tb_item_pro_forma|fk_pro_forma
ALTER TABLE `tb_item_pro_forma` ADD COLUMN `fk_pro_forma` int(11) NOT NULL AFTER `fk_produto`;
-- @coluna tb_item_pro_forma|fk_preco
ALTER TABLE `tb_item_pro_forma` ADD COLUMN `fk_preco` int(10) unsigned NOT NULL AFTER `fk_pro_forma`;
-- @coluna tb_item_saida_vasilhame|pk_item_saida_vasilhame
ALTER TABLE `tb_item_saida_vasilhame` ADD COLUMN `pk_item_saida_vasilhame` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_saida_vasilhame|fk_vasihame
ALTER TABLE `tb_item_saida_vasilhame` ADD COLUMN `fk_vasihame` int(10) unsigned DEFAULT NULL AFTER `pk_item_saida_vasilhame`;
-- @coluna tb_item_saida_vasilhame|fk_saida_vazilhame
ALTER TABLE `tb_item_saida_vasilhame` ADD COLUMN `fk_saida_vazilhame` int(10) unsigned DEFAULT NULL AFTER `fk_vasihame`;
-- @coluna tb_item_saida_vasilhame|qtd
ALTER TABLE `tb_item_saida_vasilhame` ADD COLUMN `qtd` int(10) unsigned DEFAULT NULL AFTER `fk_saida_vazilhame`;
-- @coluna tb_item_saidas|codigo
ALTER TABLE `tb_item_saidas` ADD COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_saidas|fk_saidas_produtos
ALTER TABLE `tb_item_saidas` ADD COLUMN `fk_saidas_produtos` int(10) unsigned NOT NULL AFTER `codigo`;
-- @coluna tb_item_saidas|fk_produtos
ALTER TABLE `tb_item_saidas` ADD COLUMN `fk_produtos` int(11) NOT NULL AFTER `fk_saidas_produtos`;
-- @coluna tb_item_saidas|quantidade
ALTER TABLE `tb_item_saidas` ADD COLUMN `quantidade` int(10) unsigned NOT NULL AFTER `fk_produtos`;
-- @coluna tb_item_saidas|preco_compra
ALTER TABLE `tb_item_saidas` ADD COLUMN `preco_compra` decimal(30,6) DEFAULT NULL AFTER `quantidade`;
-- @coluna tb_item_saidas|factor_conversao
ALTER TABLE `tb_item_saidas` ADD COLUMN `factor_conversao` double DEFAULT '1' AFTER `preco_compra`;
-- @coluna tb_item_saidas|quantidade_retalho
ALTER TABLE `tb_item_saidas` ADD COLUMN `quantidade_retalho` double DEFAULT '1' AFTER `factor_conversao`;
-- @coluna tb_item_subsidios_funcionario|idItemSubsidiosFuncionario
ALTER TABLE `tb_item_subsidios_funcionario` ADD COLUMN `idItemSubsidiosFuncionario` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_subsidios_funcionario|valor_subsidio
ALTER TABLE `tb_item_subsidios_funcionario` ADD COLUMN `valor_subsidio` double DEFAULT NULL AFTER `idItemSubsidiosFuncionario`;
-- @coluna tb_item_subsidios_funcionario|idSubsidioFK
ALTER TABLE `tb_item_subsidios_funcionario` ADD COLUMN `idSubsidioFK` int(11) DEFAULT NULL AFTER `valor_subsidio`;
-- @coluna tb_item_subsidios_funcionario|idFuncionarioFK
ALTER TABLE `tb_item_subsidios_funcionario` ADD COLUMN `idFuncionarioFK` int(11) DEFAULT NULL AFTER `idSubsidioFK`;
-- @coluna tb_item_venda|codigo
ALTER TABLE `tb_item_venda` ADD COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_item_venda|quantidade
ALTER TABLE `tb_item_venda` ADD COLUMN `quantidade` double unsigned NOT NULL AFTER `codigo`;
-- @coluna tb_item_venda|valor_iva
ALTER TABLE `tb_item_venda` ADD COLUMN `valor_iva` double DEFAULT NULL AFTER `quantidade`;
-- @coluna tb_item_venda|motivo_isensao
ALTER TABLE `tb_item_venda` ADD COLUMN `motivo_isensao` varchar(150) DEFAULT NULL AFTER `valor_iva`;
-- @coluna tb_item_venda|desconto
ALTER TABLE `tb_item_venda` ADD COLUMN `desconto` double DEFAULT NULL AFTER `motivo_isensao`;
-- @coluna tb_item_venda|total
ALTER TABLE `tb_item_venda` ADD COLUMN `total` decimal(30,2) unsigned NOT NULL AFTER `desconto`;
-- @coluna tb_item_venda|codigo_venda
ALTER TABLE `tb_item_venda` ADD COLUMN `codigo_venda` int(11) NOT NULL AFTER `total`;
-- @coluna tb_item_venda|codigo_produto
ALTER TABLE `tb_item_venda` ADD COLUMN `codigo_produto` int(11) NOT NULL AFTER `codigo_venda`;
-- @coluna tb_item_venda|fk_preco
ALTER TABLE `tb_item_venda` ADD COLUMN `fk_preco` int(10) unsigned NOT NULL DEFAULT '1' AFTER `codigo_produto`;
-- @coluna tb_item_venda|codigo_isensao
ALTER TABLE `tb_item_venda` ADD COLUMN `codigo_isensao` varchar(45) DEFAULT NULL AFTER `fk_preco`;
-- @coluna tb_item_venda|fk_lugares
ALTER TABLE `tb_item_venda` ADD COLUMN `fk_lugares` int(10) unsigned DEFAULT '1' AFTER `codigo_isensao`;
-- @coluna tb_item_venda|fk_mesas
ALTER TABLE `tb_item_venda` ADD COLUMN `fk_mesas` int(10) unsigned DEFAULT '1' AFTER `fk_lugares`;
-- @coluna tb_item_venda|data_servico
ALTER TABLE `tb_item_venda` ADD COLUMN `data_servico` date DEFAULT NULL AFTER `fk_mesas`;
-- @coluna tb_item_venda|valor_retencao
ALTER TABLE `tb_item_venda` ADD COLUMN `valor_retencao` double DEFAULT NULL AFTER `data_servico`;
-- @coluna tb_item_venda|obs
ALTER TABLE `tb_item_venda` ADD COLUMN `obs` varchar(500) DEFAULT NULL AFTER `valor_retencao`;
-- @coluna tb_item_venda|data_entrega
ALTER TABLE `tb_item_venda` ADD COLUMN `data_entrega` datetime DEFAULT NULL AFTER `obs`;
-- @coluna tb_item_venda|status_entrega
ALTER TABLE `tb_item_venda` ADD COLUMN `status_entrega` tinyint(1) DEFAULT '0' AFTER `data_entrega`;
-- @coluna tb_item_venda|posicao
ALTER TABLE `tb_item_venda` ADD COLUMN `posicao` int(10) unsigned DEFAULT '0' AFTER `status_entrega`;
-- @coluna tb_item_venda|designacao_item
ALTER TABLE `tb_item_venda` ADD COLUMN `designacao_item` varchar(500) DEFAULT NULL AFTER `posicao`;
-- @coluna tb_local|codigo
ALTER TABLE `tb_local` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_local|designacao
ALTER TABLE `tb_local` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `codigo`;
-- @coluna tb_lugares|pk_lugares
ALTER TABLE `tb_lugares` ADD COLUMN `pk_lugares` int(11) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_lugares|designacao
ALTER TABLE `tb_lugares` ADD COLUMN `designacao` varchar(45) NOT NULL AFTER `pk_lugares`;
-- @coluna tb_mes_rh|pk_mes_rh
ALTER TABLE `tb_mes_rh` ADD COLUMN `pk_mes_rh` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_mes_rh|descricao
ALTER TABLE `tb_mes_rh` ADD COLUMN `descricao` varchar(45) DEFAULT NULL AFTER `pk_mes_rh`;
-- @coluna tb_mesas|pk_mesas
ALTER TABLE `tb_mesas` ADD COLUMN `pk_mesas` int(11) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_mesas|designacao
ALTER TABLE `tb_mesas` ADD COLUMN `designacao` varchar(45) NOT NULL AFTER `pk_mesas`;
-- @coluna tb_municipio|idMunicipio
ALTER TABLE `tb_municipio` ADD COLUMN `idMunicipio` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_municipio|descrisao
ALTER TABLE `tb_municipio` ADD COLUMN `descrisao` varchar(45) DEFAULT NULL AFTER `idMunicipio`;
-- @coluna tb_municipio|idProvincia
ALTER TABLE `tb_municipio` ADD COLUMN `idProvincia` int(11) DEFAULT NULL AFTER `descrisao`;
-- @coluna tb_operacao_sistema|pk_operacao_sistema
ALTER TABLE `tb_operacao_sistema` ADD COLUMN `pk_operacao_sistema` bigint(20) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_operacao_sistema|data_abertura
ALTER TABLE `tb_operacao_sistema` ADD COLUMN `data_abertura` date DEFAULT NULL AFTER `pk_operacao_sistema`;
-- @coluna tb_operacao_sistema|hora_abertura
ALTER TABLE `tb_operacao_sistema` ADD COLUMN `hora_abertura` time DEFAULT NULL AFTER `data_abertura`;
-- @coluna tb_operacao_sistema|data_feicho
ALTER TABLE `tb_operacao_sistema` ADD COLUMN `data_feicho` date DEFAULT NULL AFTER `hora_abertura`;
-- @coluna tb_operacao_sistema|hora_feicho
ALTER TABLE `tb_operacao_sistema` ADD COLUMN `hora_feicho` time DEFAULT NULL AFTER `data_feicho`;
-- @coluna tb_operacao_sistema|fk_usuario
ALTER TABLE `tb_operacao_sistema` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `hora_feicho`;
-- @coluna tb_pagamento_credito|codigo
ALTER TABLE `tb_pagamento_credito` ADD COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_pagamento_credito|data_pagamento
ALTER TABLE `tb_pagamento_credito` ADD COLUMN `data_pagamento` double NOT NULL AFTER `codigo`;
-- @coluna tb_pagamento_credito|valor
ALTER TABLE `tb_pagamento_credito` ADD COLUMN `valor` double NOT NULL AFTER `data_pagamento`;
-- @coluna tb_pagamento_credito|codigo_venda
ALTER TABLE `tb_pagamento_credito` ADD COLUMN `codigo_venda` int(11) NOT NULL AFTER `valor`;
-- @coluna tb_pais|idPais
ALTER TABLE `tb_pais` ADD COLUMN `idPais` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_pais|descrisao
ALTER TABLE `tb_pais` ADD COLUMN `descrisao` varchar(45) DEFAULT NULL AFTER `idPais`;
-- @coluna tb_parametros|codigo
ALTER TABLE `tb_parametros` ADD COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_parametros|Designacao
ALTER TABLE `tb_parametros` ADD COLUMN `Designacao` varchar(45) NOT NULL AFTER `codigo`;
-- @coluna tb_pedido|pk_pedido
ALTER TABLE `tb_pedido` ADD COLUMN `pk_pedido` int(11) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_pedido|data_pedido
ALTER TABLE `tb_pedido` ADD COLUMN `data_pedido` date NOT NULL AFTER `pk_pedido`;
-- @coluna tb_pedido|hora_pedido
ALTER TABLE `tb_pedido` ADD COLUMN `hora_pedido` time NOT NULL AFTER `data_pedido`;
-- @coluna tb_pedido|fk_mesas
ALTER TABLE `tb_pedido` ADD COLUMN `fk_mesas` int(11) unsigned DEFAULT '1' AFTER `hora_pedido`;
-- @coluna tb_pedido|status_pedido
ALTER TABLE `tb_pedido` ADD COLUMN `status_pedido` tinyint(1) NOT NULL DEFAULT '0' AFTER `fk_mesas`;
-- @coluna tb_pedido|facturado
ALTER TABLE `tb_pedido` ADD COLUMN `facturado` enum('Espera','Processado') DEFAULT 'Espera' AFTER `status_pedido`;
-- @coluna tb_pedido|deposito
ALTER TABLE `tb_pedido` ADD COLUMN `deposito` double DEFAULT '0' AFTER `facturado`;
-- @coluna tb_pedido|valor_em_falta
ALTER TABLE `tb_pedido` ADD COLUMN `valor_em_falta` double DEFAULT '0' AFTER `deposito`;
-- @coluna tb_permissao|idPermissao
ALTER TABLE `tb_permissao` ADD COLUMN `idPermissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_permissao|descricao
ALTER TABLE `tb_permissao` ADD COLUMN `descricao` varchar(100) NOT NULL AFTER `idPermissao`;
-- @coluna tb_preco|pk_preco
ALTER TABLE `tb_preco` ADD COLUMN `pk_preco` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_preco|data
ALTER TABLE `tb_preco` ADD COLUMN `data` date NOT NULL AFTER `pk_preco`;
-- @coluna tb_preco|hora
ALTER TABLE `tb_preco` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna tb_preco|preco_compra
ALTER TABLE `tb_preco` ADD COLUMN `preco_compra` decimal(30,6) DEFAULT NULL AFTER `hora`;
-- @coluna tb_preco|percentagem_ganho
ALTER TABLE `tb_preco` ADD COLUMN `percentagem_ganho` decimal(30,6) DEFAULT NULL AFTER `preco_compra`;
-- @coluna tb_preco|fk_produto
ALTER TABLE `tb_preco` ADD COLUMN `fk_produto` int(11) NOT NULL DEFAULT '1' AFTER `percentagem_ganho`;
-- @coluna tb_preco|fk_usuario
ALTER TABLE `tb_preco` ADD COLUMN `fk_usuario` int(11) NOT NULL DEFAULT '1' AFTER `fk_produto`;
-- @coluna tb_preco|preco_venda
ALTER TABLE `tb_preco` ADD COLUMN `preco_venda` decimal(30,6) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna tb_preco|qtd_baixo
ALTER TABLE `tb_preco` ADD COLUMN `qtd_baixo` int(10) unsigned NOT NULL AFTER `preco_venda`;
-- @coluna tb_preco|qtd_alto
ALTER TABLE `tb_preco` ADD COLUMN `qtd_alto` int(10) unsigned NOT NULL AFTER `qtd_baixo`;
-- @coluna tb_preco|preco_anterior
ALTER TABLE `tb_preco` ADD COLUMN `preco_anterior` double DEFAULT NULL AFTER `qtd_alto`;
-- @coluna tb_preco|retalho
ALTER TABLE `tb_preco` ADD COLUMN `retalho` tinyint(4) DEFAULT NULL AFTER `preco_anterior`;
-- @coluna tb_preco|preco_medio
ALTER TABLE `tb_preco` ADD COLUMN `preco_medio` decimal(30,6) DEFAULT NULL AFTER `retalho`;
-- @coluna tb_pro_forma|pk_pro_forma
ALTER TABLE `tb_pro_forma` ADD COLUMN `pk_pro_forma` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_pro_forma|data
ALTER TABLE `tb_pro_forma` ADD COLUMN `data` date DEFAULT NULL AFTER `pk_pro_forma`;
-- @coluna tb_pro_forma|hora
ALTER TABLE `tb_pro_forma` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna tb_pro_forma|fk_cliente
ALTER TABLE `tb_pro_forma` ADD COLUMN `fk_cliente` int(11) NOT NULL AFTER `hora`;
-- @coluna tb_pro_forma|fk_usuario
ALTER TABLE `tb_pro_forma` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `fk_cliente`;
-- @coluna tb_pro_forma|total
ALTER TABLE `tb_pro_forma` ADD COLUMN `total` double DEFAULT NULL AFTER `fk_usuario`;
-- @coluna tb_produto|codigo
ALTER TABLE `tb_produto` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_produto|designacao
ALTER TABLE `tb_produto` ADD COLUMN `designacao` varchar(700) DEFAULT NULL AFTER `codigo`;
-- @coluna tb_produto|preco
ALTER TABLE `tb_produto` ADD COLUMN `preco` decimal(30,2) DEFAULT NULL AFTER `designacao`;
-- @coluna tb_produto|data_fabrico
ALTER TABLE `tb_produto` ADD COLUMN `data_fabrico` date NOT NULL DEFAULT '2014-01-01' AFTER `preco`;
-- @coluna tb_produto|data_expiracao
ALTER TABLE `tb_produto` ADD COLUMN `data_expiracao` date NOT NULL DEFAULT '2014-01-01' AFTER `data_fabrico`;
-- @coluna tb_produto|codBarra
ALTER TABLE `tb_produto` ADD COLUMN `codBarra` varchar(200) DEFAULT NULL AFTER `data_expiracao`;
-- @coluna tb_produto|status
ALTER TABLE `tb_produto` ADD COLUMN `status` varchar(10) NOT NULL DEFAULT 'false' AFTER `codBarra`;
-- @coluna tb_produto|data_entrada
ALTER TABLE `tb_produto` ADD COLUMN `data_entrada` date NOT NULL DEFAULT '2014-01-01' AFTER `status`;
-- @coluna tb_produto|stocavel
ALTER TABLE `tb_produto` ADD COLUMN `stocavel` varchar(45) NOT NULL DEFAULT 'true' AFTER `data_entrada`;
-- @coluna tb_produto|preco_venda
ALTER TABLE `tb_produto` ADD COLUMN `preco_venda` double DEFAULT '0' AFTER `stocavel`;
-- @coluna tb_produto|percentagem_desconto
ALTER TABLE `tb_produto` ADD COLUMN `percentagem_desconto` double DEFAULT '0' AFTER `preco_venda`;
-- @coluna tb_produto|quantidade_desconto
ALTER TABLE `tb_produto` ADD COLUMN `quantidade_desconto` int(10) unsigned DEFAULT '0' AFTER `percentagem_desconto`;
-- @coluna tb_produto|codigo_manual
ALTER TABLE `tb_produto` ADD COLUMN `codigo_manual` varchar(200) DEFAULT NULL AFTER `quantidade_desconto`;
-- @coluna tb_produto|cod_unidade
ALTER TABLE `tb_produto` ADD COLUMN `cod_unidade` int(11) NOT NULL AFTER `codigo_manual`;
-- @coluna tb_produto|cod_local
ALTER TABLE `tb_produto` ADD COLUMN `cod_local` int(11) NOT NULL AFTER `cod_unidade`;
-- @coluna tb_produto|cod_fornecedores
ALTER TABLE `tb_produto` ADD COLUMN `cod_fornecedores` int(11) NOT NULL AFTER `cod_local`;
-- @coluna tb_produto|cod_Tipo_Produto
ALTER TABLE `tb_produto` ADD COLUMN `cod_Tipo_Produto` int(11) DEFAULT NULL AFTER `cod_fornecedores`;
-- @coluna tb_produto|fk_modelo
ALTER TABLE `tb_produto` ADD COLUMN `fk_modelo` int(11) DEFAULT NULL AFTER `cod_Tipo_Produto`;
-- @coluna tb_produto|fk_grupo
ALTER TABLE `tb_produto` ADD COLUMN `fk_grupo` int(11) DEFAULT NULL AFTER `fk_modelo`;
-- @coluna tb_produto|photo
ALTER TABLE `tb_produto` ADD COLUMN `photo` longblob AFTER `fk_grupo`;
-- @coluna tb_produto|status_iva
ALTER TABLE `tb_produto` ADD COLUMN `status_iva` varchar(45) DEFAULT 'true' AFTER `photo`;
-- @coluna tb_produto|cozinha
ALTER TABLE `tb_produto` ADD COLUMN `cozinha` enum('Enviar Ticket','Nao Enviar Ticket','Enviar Sala') DEFAULT 'Nao Enviar Ticket' AFTER `status_iva`;
-- @coluna tb_produto|cod_pai
ALTER TABLE `tb_produto` ADD COLUMN `cod_pai` int(10) unsigned DEFAULT '0' AFTER `cozinha`;
-- @coluna tb_produto|unidade_compra
ALTER TABLE `tb_produto` ADD COLUMN `unidade_compra` double DEFAULT '1' AFTER `cod_pai`;
-- @coluna tb_produto|factor_conversao
ALTER TABLE `tb_produto` ADD COLUMN `factor_conversao` double DEFAULT '1' AFTER `unidade_compra`;
-- @coluna tb_produto|controla_lote
ALTER TABLE `tb_produto` ADD COLUMN `controla_lote` tinyint(1) DEFAULT '1' AFTER `factor_conversao`;
-- @coluna tb_produto|cod_user_create
ALTER TABLE `tb_produto` ADD COLUMN `cod_user_create` int(10) unsigned DEFAULT NULL AFTER `controla_lote`;
-- @coluna tb_produto|cod_user_update
ALTER TABLE `tb_produto` ADD COLUMN `cod_user_update` int(10) unsigned DEFAULT NULL AFTER `cod_user_create`;
-- @coluna tb_produto|user_create
ALTER TABLE `tb_produto` ADD COLUMN `user_create` varchar(250) DEFAULT NULL AFTER `cod_user_update`;
-- @coluna tb_produto|user_update
ALTER TABLE `tb_produto` ADD COLUMN `user_update` varchar(250) DEFAULT NULL AFTER `user_create`;
-- @coluna tb_produto_pecas|pk_peca
ALTER TABLE `tb_produto_pecas` ADD COLUMN `pk_peca` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_produto_pecas|fk_produto
ALTER TABLE `tb_produto_pecas` ADD COLUMN `fk_produto` int(11) NOT NULL AFTER `pk_peca`;
-- @coluna tb_produto_pecas|designacao
ALTER TABLE `tb_produto_pecas` ADD COLUMN `designacao` varchar(120) NOT NULL AFTER `fk_produto`;
-- @coluna tb_produto_pecas|quantidade
ALTER TABLE `tb_produto_pecas` ADD COLUMN `quantidade` int(11) NOT NULL DEFAULT '1' AFTER `designacao`;
-- @coluna tb_produto_pecas|ordem
ALTER TABLE `tb_produto_pecas` ADD COLUMN `ordem` int(11) NOT NULL DEFAULT '0' AFTER `quantidade`;
-- @coluna tb_profissao|idProfissao
ALTER TABLE `tb_profissao` ADD COLUMN `idProfissao` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_profissao|descricao
ALTER TABLE `tb_profissao` ADD COLUMN `descricao` int(11) DEFAULT NULL AFTER `idProfissao`;
-- @coluna tb_provincia|idProvincia
ALTER TABLE `tb_provincia` ADD COLUMN `idProvincia` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_provincia|descrisao
ALTER TABLE `tb_provincia` ADD COLUMN `descrisao` varchar(45) DEFAULT NULL AFTER `idProvincia`;
-- @coluna tb_provincia|idPais
ALTER TABLE `tb_provincia` ADD COLUMN `idPais` int(11) DEFAULT NULL AFTER `descrisao`;
-- @coluna tb_saida_vasilhame|pk_saida_vasilhame
ALTER TABLE `tb_saida_vasilhame` ADD COLUMN `pk_saida_vasilhame` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_saida_vasilhame|data_saida
ALTER TABLE `tb_saida_vasilhame` ADD COLUMN `data_saida` date NOT NULL AFTER `pk_saida_vasilhame`;
-- @coluna tb_saida_vasilhame|hora_saida
ALTER TABLE `tb_saida_vasilhame` ADD COLUMN `hora_saida` time NOT NULL AFTER `data_saida`;
-- @coluna tb_saida_vasilhame|fk_armazem
ALTER TABLE `tb_saida_vasilhame` ADD COLUMN `fk_armazem` int(10) unsigned NOT NULL DEFAULT '1' AFTER `hora_saida`;
-- @coluna tb_saida_vasilhame|fk_usuario
ALTER TABLE `tb_saida_vasilhame` ADD COLUMN `fk_usuario` int(10) NOT NULL AFTER `fk_armazem`;
-- @coluna tb_saida_vasilhame|nome_funcionario
ALTER TABLE `tb_saida_vasilhame` ADD COLUMN `nome_funcionario` varchar(45) NOT NULL AFTER `fk_usuario`;
-- @coluna tb_saidas_produtos|pk_saidas_produtos
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `pk_saidas_produtos` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_saidas_produtos|data_saida
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `data_saida` date NOT NULL AFTER `pk_saidas_produtos`;
-- @coluna tb_saidas_produtos|fk_usuario
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `data_saida`;
-- @coluna tb_saidas_produtos|idArmazemFK
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1' AFTER `fk_usuario`;
-- @coluna tb_saidas_produtos|hora_saida
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `hora_saida` time NOT NULL AFTER `idArmazemFK`;
-- @coluna tb_saidas_produtos|status_eliminado
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `status_eliminado` varchar(45) NOT NULL AFTER `hora_saida`;
-- @coluna tb_saidas_produtos|obs
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `obs` varchar(700) NOT NULL AFTER `status_eliminado`;
-- @coluna tb_saidas_produtos|nome_funcionario
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `nome_funcionario` varchar(45) NOT NULL AFTER `obs`;
-- @coluna tb_saidas_produtos|documento
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `documento` varchar(45) NOT NULL AFTER `nome_funcionario`;
-- @coluna tb_saidas_produtos|destino_id
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `destino_id` int(10) unsigned DEFAULT NULL AFTER `documento`;
-- @coluna tb_saidas_produtos|armazem_destino
ALTER TABLE `tb_saidas_produtos` ADD COLUMN `armazem_destino` varchar(45) DEFAULT NULL AFTER `destino_id`;
-- @coluna tb_salario|idSalarioFK
ALTER TABLE `tb_salario` ADD COLUMN `idSalarioFK` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_salario|valor_tempo
ALTER TABLE `tb_salario` ADD COLUMN `valor_tempo` double DEFAULT NULL AFTER `idSalarioFK`;
-- @coluna tb_salario|idFuncionarioFK
ALTER TABLE `tb_salario` ADD COLUMN `idFuncionarioFK` int(11) DEFAULT NULL AFTER `valor_tempo`;
-- @coluna tb_sexo|codigo
ALTER TABLE `tb_sexo` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_sexo|descrisao
ALTER TABLE `tb_sexo` ADD COLUMN `descrisao` varchar(45) DEFAULT NULL AFTER `codigo`;
-- @coluna tb_sexo|designacao
ALTER TABLE `tb_sexo` ADD COLUMN `designacao` varchar(45) DEFAULT NULL AFTER `descrisao`;
-- @coluna tb_status|idStatus
ALTER TABLE `tb_status` ADD COLUMN `idStatus` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_status|descrisao
ALTER TABLE `tb_status` ADD COLUMN `descrisao` varchar(45) DEFAULT NULL AFTER `idStatus`;
-- @coluna tb_stock|codigo
ALTER TABLE `tb_stock` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_stock|cod_produto_codigo
ALTER TABLE `tb_stock` ADD COLUMN `cod_produto_codigo` int(11) NOT NULL AFTER `codigo`;
-- @coluna tb_stock|dataEntrada
ALTER TABLE `tb_stock` ADD COLUMN `dataEntrada` datetime DEFAULT NULL AFTER `cod_produto_codigo`;
-- @coluna tb_stock|quantidade_existente
ALTER TABLE `tb_stock` ADD COLUMN `quantidade_existente` double DEFAULT NULL AFTER `dataEntrada`;
-- @coluna tb_stock|status
ALTER TABLE `tb_stock` ADD COLUMN `status` varchar(45) DEFAULT NULL AFTER `quantidade_existente`;
-- @coluna tb_stock|preco_venda
ALTER TABLE `tb_stock` ADD COLUMN `preco_venda` decimal(10,2) NOT NULL COMMENT 'preco venda local' AFTER `status`;
-- @coluna tb_stock|quant_critica
ALTER TABLE `tb_stock` ADD COLUMN `quant_critica` int(10) unsigned NOT NULL AFTER `preco_venda`;
-- @coluna tb_stock|quant_baixa
ALTER TABLE `tb_stock` ADD COLUMN `quant_baixa` int(10) unsigned NOT NULL AFTER `quant_critica`;
-- @coluna tb_stock|quantidade_antiga
ALTER TABLE `tb_stock` ADD COLUMN `quantidade_antiga` int(10) unsigned NOT NULL AFTER `quant_baixa`;
-- @coluna tb_stock|cod_armazem
ALTER TABLE `tb_stock` ADD COLUMN `cod_armazem` int(10) unsigned NOT NULL DEFAULT '1' AFTER `quantidade_antiga`;
-- @coluna tb_stock|preco_venda_grosso
ALTER TABLE `tb_stock` ADD COLUMN `preco_venda_grosso` decimal(10,2) DEFAULT NULL AFTER `cod_armazem`;
-- @coluna tb_stock|qtd_grosso
ALTER TABLE `tb_stock` ADD COLUMN `qtd_grosso` double unsigned NOT NULL AFTER `preco_venda_grosso`;
-- @coluna tb_stock|preco_venda_fabrica
ALTER TABLE `tb_stock` ADD COLUMN `preco_venda_fabrica` decimal(10,2) DEFAULT NULL AFTER `qtd_grosso`;
-- @coluna tb_stock_mirrow|codigo
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_stock_mirrow|cod_produto_codigo
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `cod_produto_codigo` int(11) NOT NULL AFTER `codigo`;
-- @coluna tb_stock_mirrow|dataEntrada
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `dataEntrada` datetime DEFAULT NULL AFTER `cod_produto_codigo`;
-- @coluna tb_stock_mirrow|quantidade_existente
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `quantidade_existente` double DEFAULT NULL AFTER `dataEntrada`;
-- @coluna tb_stock_mirrow|status
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `status` varchar(45) DEFAULT NULL AFTER `quantidade_existente`;
-- @coluna tb_stock_mirrow|preco_venda
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `preco_venda` decimal(10,2) NOT NULL AFTER `status`;
-- @coluna tb_stock_mirrow|quant_critica
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `quant_critica` int(10) unsigned NOT NULL AFTER `preco_venda`;
-- @coluna tb_stock_mirrow|quant_baixa
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `quant_baixa` int(10) unsigned NOT NULL AFTER `quant_critica`;
-- @coluna tb_stock_mirrow|quantidade_antiga
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `quantidade_antiga` int(10) unsigned NOT NULL AFTER `quant_baixa`;
-- @coluna tb_stock_mirrow|cod_armazem
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `cod_armazem` int(10) unsigned NOT NULL DEFAULT '1' AFTER `quantidade_antiga`;
-- @coluna tb_stock_mirrow|preco_venda_grosso
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `preco_venda_grosso` decimal(10,2) NOT NULL DEFAULT '0.00' AFTER `cod_armazem`;
-- @coluna tb_stock_mirrow|qtd_grosso
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `qtd_grosso` int(10) NOT NULL AFTER `preco_venda_grosso`;
-- @coluna tb_stock_mirrow|preco_venda_fabrica
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `preco_venda_fabrica` decimal(10,2) DEFAULT '0.00' AFTER `qtd_grosso`;
-- @coluna tb_stock_mirrow|data_feicho
ALTER TABLE `tb_stock_mirrow` ADD COLUMN `data_feicho` date DEFAULT NULL AFTER `preco_venda_fabrica`;
-- @coluna tb_subsidios|idSubsidios
ALTER TABLE `tb_subsidios` ADD COLUMN `idSubsidios` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_subsidios|descricao
ALTER TABLE `tb_subsidios` ADD COLUMN `descricao` varchar(45) DEFAULT NULL AFTER `idSubsidios`;
-- @coluna tb_subsidios|incidencia
ALTER TABLE `tb_subsidios` ADD COLUMN `incidencia` tinyint(1) DEFAULT '0' AFTER `descricao`;
-- @coluna tb_subsidios|incidencia_inss
ALTER TABLE `tb_subsidios` ADD COLUMN `incidencia_inss` tinyint(4) DEFAULT '1' AFTER `incidencia`;
-- @coluna tb_tempo|idTempoPK
ALTER TABLE `tb_tempo` ADD COLUMN `idTempoPK` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_tempo|tempo_dado
ALTER TABLE `tb_tempo` ADD COLUMN `tempo_dado` int(11) DEFAULT NULL AFTER `idTempoPK`;
-- @coluna tb_tempo|data
ALTER TABLE `tb_tempo` ADD COLUMN `data` date DEFAULT NULL AFTER `tempo_dado`;
-- @coluna tb_tempo|hora
ALTER TABLE `tb_tempo` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna tb_tempo|idFuncionarioFK
ALTER TABLE `tb_tempo` ADD COLUMN `idFuncionarioFK` int(11) DEFAULT NULL AFTER `hora`;
-- @coluna tb_tipo_produto|codigo
ALTER TABLE `tb_tipo_produto` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_tipo_produto|designacao
ALTER TABLE `tb_tipo_produto` ADD COLUMN `designacao` varchar(300) DEFAULT NULL AFTER `codigo`;
-- @coluna tb_tipo_produto|fk_familia
ALTER TABLE `tb_tipo_produto` ADD COLUMN `fk_familia` int(11) NOT NULL AFTER `designacao`;
-- @coluna tb_tipo_usuario|idTipoUsuario
ALTER TABLE `tb_tipo_usuario` ADD COLUMN `idTipoUsuario` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_tipo_usuario|descricao
ALTER TABLE `tb_tipo_usuario` ADD COLUMN `descricao` varchar(45) NOT NULL AFTER `idTipoUsuario`;
-- @coluna tb_usuario|codigo
ALTER TABLE `tb_usuario` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_usuario|nome
ALTER TABLE `tb_usuario` ADD COLUMN `nome` varchar(45) DEFAULT NULL AFTER `codigo`;
-- @coluna tb_usuario|senha
ALTER TABLE `tb_usuario` ADD COLUMN `senha` varchar(45) DEFAULT NULL AFTER `nome`;
-- @coluna tb_usuario|status
ALTER TABLE `tb_usuario` ADD COLUMN `status` varchar(45) DEFAULT NULL AFTER `senha`;
-- @coluna tb_usuario|dataNascimento
ALTER TABLE `tb_usuario` ADD COLUMN `dataNascimento` date DEFAULT NULL AFTER `status`;
-- @coluna tb_usuario|telefone
ALTER TABLE `tb_usuario` ADD COLUMN `telefone` varchar(45) DEFAULT NULL AFTER `dataNascimento`;
-- @coluna tb_usuario|email
ALTER TABLE `tb_usuario` ADD COLUMN `email` varchar(45) DEFAULT NULL AFTER `telefone`;
-- @coluna tb_usuario|endereco
ALTER TABLE `tb_usuario` ADD COLUMN `endereco` varchar(45) NOT NULL AFTER `email`;
-- @coluna tb_usuario|codigo_sexo
ALTER TABLE `tb_usuario` ADD COLUMN `codigo_sexo` int(11) NOT NULL AFTER `endereco`;
-- @coluna tb_usuario|userName
ALTER TABLE `tb_usuario` ADD COLUMN `userName` varchar(45) DEFAULT NULL AFTER `codigo_sexo`;
-- @coluna tb_usuario|idTipoUsuario
ALTER TABLE `tb_usuario` ADD COLUMN `idTipoUsuario` int(10) unsigned NOT NULL DEFAULT '1' AFTER `userName`;
-- @coluna tb_usuario|sobreNome
ALTER TABLE `tb_usuario` ADD COLUMN `sobreNome` varchar(50) DEFAULT NULL AFTER `idTipoUsuario`;
-- @coluna tb_usuario|idStatus
ALTER TABLE `tb_usuario` ADD COLUMN `idStatus` int(11) DEFAULT '1' AFTER `sobreNome`;
-- @coluna tb_usuario|dataUltimoAcesso
ALTER TABLE `tb_usuario` ADD COLUMN `dataUltimoAcesso` datetime DEFAULT NULL AFTER `idStatus`;
-- @coluna tb_validade|pk_validade
ALTER TABLE `tb_validade` ADD COLUMN `pk_validade` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_validade|data_inicio
ALTER TABLE `tb_validade` ADD COLUMN `data_inicio` date NOT NULL AFTER `pk_validade`;
-- @coluna tb_validade|data_fim
ALTER TABLE `tb_validade` ADD COLUMN `data_fim` date NOT NULL AFTER `data_inicio`;
-- @coluna tb_vasilhame|pk_vasilhame
ALTER TABLE `tb_vasilhame` ADD COLUMN `pk_vasilhame` int(10) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_vasilhame|descricao
ALTER TABLE `tb_vasilhame` ADD COLUMN `descricao` varchar(45) DEFAULT NULL AFTER `pk_vasilhame`;
-- @coluna tb_vasilhame|qtd_existente
ALTER TABLE `tb_vasilhame` ADD COLUMN `qtd_existente` double DEFAULT NULL AFTER `descricao`;
-- @coluna tb_vasilhame|fk_produto
ALTER TABLE `tb_vasilhame` ADD COLUMN `fk_produto` int(11) DEFAULT NULL AFTER `qtd_existente`;
-- @coluna tb_vasilhame|fk_armazem
ALTER TABLE `tb_vasilhame` ADD COLUMN `fk_armazem` int(10) unsigned DEFAULT '1' AFTER `fk_produto`;
-- @coluna tb_venda|codigo
ALTER TABLE `tb_venda` ADD COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_venda|dataVenda
ALTER TABLE `tb_venda` ADD COLUMN `dataVenda` datetime DEFAULT NULL AFTER `codigo`;
-- @coluna tb_venda|total_venda
ALTER TABLE `tb_venda` ADD COLUMN `total_venda` decimal(30,2) NOT NULL AFTER `dataVenda`;
-- @coluna tb_venda|performance
ALTER TABLE `tb_venda` ADD COLUMN `performance` varchar(45) NOT NULL DEFAULT 'false' AFTER `total_venda`;
-- @coluna tb_venda|credito
ALTER TABLE `tb_venda` ADD COLUMN `credito` varchar(45) NOT NULL DEFAULT 'false' AFTER `performance`;
-- @coluna tb_venda|valor_entregue
ALTER TABLE `tb_venda` ADD COLUMN `valor_entregue` decimal(30,2) NOT NULL AFTER `credito`;
-- @coluna tb_venda|troco
ALTER TABLE `tb_venda` ADD COLUMN `troco` decimal(30,2) NOT NULL AFTER `valor_entregue`;
-- @coluna tb_venda|hora
ALTER TABLE `tb_venda` ADD COLUMN `hora` time DEFAULT NULL AFTER `troco`;
-- @coluna tb_venda|nome_cliente
ALTER TABLE `tb_venda` ADD COLUMN `nome_cliente` varchar(200) NOT NULL AFTER `hora`;
-- @coluna tb_venda|status_eliminado
ALTER TABLE `tb_venda` ADD COLUMN `status_eliminado` varchar(45) NOT NULL DEFAULT 'false' AFTER `nome_cliente`;
-- @coluna tb_venda|desconto_total
ALTER TABLE `tb_venda` ADD COLUMN `desconto_total` decimal(30,2) DEFAULT '0.00' COMMENT 'Total Geral dos Desconto (desconto comercial + desconto financeiro)' AFTER `status_eliminado`;
-- @coluna tb_venda|total_iva
ALTER TABLE `tb_venda` ADD COLUMN `total_iva` decimal(30,2) DEFAULT NULL COMMENT 'Total dos impostos (IVA)' AFTER `desconto_total`;
-- @coluna tb_venda|total_geral
ALTER TABLE `tb_venda` ADD COLUMN `total_geral` decimal(30,2) NOT NULL AFTER `total_iva`;
-- @coluna tb_venda|cod_fact
ALTER TABLE `tb_venda` ADD COLUMN `cod_fact` varchar(100) DEFAULT NULL AFTER `total_geral`;
-- @coluna tb_venda|assinatura
ALTER TABLE `tb_venda` ADD COLUMN `assinatura` varchar(100) DEFAULT NULL AFTER `cod_fact`;
-- @coluna tb_venda|hash_cod
ALTER TABLE `tb_venda` ADD COLUMN `hash_cod` varchar(1000) DEFAULT NULL AFTER `assinatura`;
-- @coluna tb_venda|obs
ALTER TABLE `tb_venda` ADD COLUMN `obs` varchar(700) DEFAULT NULL AFTER `hash_cod`;
-- @coluna tb_venda|ref_cod_fact
ALTER TABLE `tb_venda` ADD COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL AFTER `obs`;
-- @coluna tb_venda|total_por_extenso
ALTER TABLE `tb_venda` ADD COLUMN `total_por_extenso` varchar(200) DEFAULT NULL AFTER `ref_cod_fact`;
-- @coluna tb_venda|status_recibo
ALTER TABLE `tb_venda` ADD COLUMN `status_recibo` tinyint(4) DEFAULT '0' AFTER `total_por_extenso`;
-- @coluna tb_venda|desconto_comercial
ALTER TABLE `tb_venda` ADD COLUMN `desconto_comercial` decimal(30,2) DEFAULT '0.00' AFTER `status_recibo`;
-- @coluna tb_venda|desconto_financeiro
ALTER TABLE `tb_venda` ADD COLUMN `desconto_financeiro` decimal(30,2) DEFAULT '0.00' AFTER `desconto_comercial`;
-- @coluna tb_venda|total_incidencia
ALTER TABLE `tb_venda` ADD COLUMN `total_incidencia` decimal(30,2) DEFAULT '0.00' AFTER `desconto_financeiro`;
-- @coluna tb_venda|local_carga
ALTER TABLE `tb_venda` ADD COLUMN `local_carga` varchar(75) DEFAULT NULL AFTER `total_incidencia`;
-- @coluna tb_venda|local_descarga
ALTER TABLE `tb_venda` ADD COLUMN `local_descarga` varchar(75) DEFAULT NULL AFTER `local_carga`;
-- @coluna tb_venda|idBanco
ALTER TABLE `tb_venda` ADD COLUMN `idBanco` int(11) DEFAULT '1' AFTER `local_descarga`;
-- @coluna tb_venda|codigo_usuario
ALTER TABLE `tb_venda` ADD COLUMN `codigo_usuario` int(11) NOT NULL AFTER `idBanco`;
-- @coluna tb_venda|codigo_cliente
ALTER TABLE `tb_venda` ADD COLUMN `codigo_cliente` int(11) NOT NULL AFTER `codigo_usuario`;
-- @coluna tb_venda|idArmazemFK
ALTER TABLE `tb_venda` ADD COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1' AFTER `codigo_cliente`;
-- @coluna tb_venda|fk_documento
ALTER TABLE `tb_venda` ADD COLUMN `fk_documento` int(11) NOT NULL AFTER `idArmazemFK`;
-- @coluna tb_venda|fk_ano_economico
ALTER TABLE `tb_venda` ADD COLUMN `fk_ano_economico` int(11) NOT NULL AFTER `fk_documento`;
-- @coluna tb_venda|fk_cambio
ALTER TABLE `tb_venda` ADD COLUMN `fk_cambio` int(11) NOT NULL AFTER `fk_ano_economico`;
-- @coluna tb_venda|dataVencimento
ALTER TABLE `tb_venda` ADD COLUMN `dataVencimento` date DEFAULT NULL AFTER `fk_cambio`;
-- @coluna tb_venda|cliente_nif
ALTER TABLE `tb_venda` ADD COLUMN `cliente_nif` varchar(75) DEFAULT NULL AFTER `dataVencimento`;
-- @coluna tb_venda|total_incidencia_isento
ALTER TABLE `tb_venda` ADD COLUMN `total_incidencia_isento` decimal(30,2) DEFAULT '0.00' AFTER `cliente_nif`;
-- @coluna tb_venda|ref_data_fact
ALTER TABLE `tb_venda` ADD COLUMN `ref_data_fact` datetime DEFAULT NULL AFTER `total_incidencia_isento`;
-- @coluna tb_venda|cont
ALTER TABLE `tb_venda` ADD COLUMN `cont` int(11) DEFAULT '0' AFTER `ref_data_fact`;
-- @coluna tb_venda|nome_consumidor_final
ALTER TABLE `tb_venda` ADD COLUMN `nome_consumidor_final` varchar(100) DEFAULT NULL AFTER `cont`;
-- @coluna tb_venda|referencia
ALTER TABLE `tb_venda` ADD COLUMN `referencia` varchar(1000) DEFAULT NULL AFTER `nome_consumidor_final`;
-- @coluna tb_venda|matricula
ALTER TABLE `tb_venda` ADD COLUMN `matricula` varchar(45) DEFAULT NULL AFTER `referencia`;
-- @coluna tb_venda|modelo
ALTER TABLE `tb_venda` ADD COLUMN `modelo` varchar(45) DEFAULT NULL AFTER `matricula`;
-- @coluna tb_venda|num_chassi
ALTER TABLE `tb_venda` ADD COLUMN `num_chassi` varchar(45) DEFAULT NULL AFTER `modelo`;
-- @coluna tb_venda|num_motor
ALTER TABLE `tb_venda` ADD COLUMN `num_motor` varchar(45) DEFAULT NULL AFTER `num_chassi`;
-- @coluna tb_venda|kilometro
ALTER TABLE `tb_venda` ADD COLUMN `kilometro` varchar(45) DEFAULT NULL AFTER `num_motor`;
-- @coluna tb_venda|nome_motorista
ALTER TABLE `tb_venda` ADD COLUMN `nome_motorista` varchar(100) DEFAULT NULL AFTER `kilometro`;
-- @coluna tb_venda|marca_carro
ALTER TABLE `tb_venda` ADD COLUMN `marca_carro` varchar(75) DEFAULT NULL AFTER `nome_motorista`;
-- @coluna tb_venda|cor_carro
ALTER TABLE `tb_venda` ADD COLUMN `cor_carro` varchar(75) DEFAULT NULL AFTER `marca_carro`;
-- @coluna tb_venda|n_doc_motorista
ALTER TABLE `tb_venda` ADD COLUMN `n_doc_motorista` varchar(700) DEFAULT NULL AFTER `cor_carro`;
-- @coluna tb_venda|total_retencao
ALTER TABLE `tb_venda` ADD COLUMN `total_retencao` decimal(30,2) DEFAULT NULL AFTER `n_doc_motorista`;
-- @coluna tb_venda|gorjeta
ALTER TABLE `tb_venda` ADD COLUMN `gorjeta` decimal(30,2) DEFAULT NULL AFTER `total_retencao`;
-- @coluna tb_venda|requestID
ALTER TABLE `tb_venda` ADD COLUMN `requestID` varchar(45) DEFAULT NULL AFTER `gorjeta`;
-- @coluna tb_venda|estado
ALTER TABLE `tb_venda` ADD COLUMN `estado` enum('V','I','P') DEFAULT NULL AFTER `requestID`;
-- @coluna tb_venda|submissionUUID
ALTER TABLE `tb_venda` ADD COLUMN `submissionUUID` varchar(1000) DEFAULT NULL AFTER `estado`;
-- @coluna tb_venda|status_convertido_consulta
ALTER TABLE `tb_venda` ADD COLUMN `status_convertido_consulta` tinyint(1) DEFAULT '0' AFTER `submissionUUID`;
-- @coluna tb_whatsapp_agendamento|pk_agendamento
ALTER TABLE `tb_whatsapp_agendamento` ADD COLUMN `pk_agendamento` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_whatsapp_agendamento|fk_contacto
ALTER TABLE `tb_whatsapp_agendamento` ADD COLUMN `fk_contacto` int(11) NOT NULL AFTER `pk_agendamento`;
-- @coluna tb_whatsapp_agendamento|hora
ALTER TABLE `tb_whatsapp_agendamento` ADD COLUMN `hora` char(5) NOT NULL AFTER `fk_contacto`;
-- @coluna tb_whatsapp_agendamento|dias
ALTER TABLE `tb_whatsapp_agendamento` ADD COLUMN `dias` char(7) NOT NULL DEFAULT '1111111' AFTER `hora`;
-- @coluna tb_whatsapp_agendamento|relatorios
ALTER TABLE `tb_whatsapp_agendamento` ADD COLUMN `relatorios` varchar(255) NOT NULL AFTER `dias`;
-- @coluna tb_whatsapp_agendamento|activo
ALTER TABLE `tb_whatsapp_agendamento` ADD COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1' AFTER `relatorios`;
-- @coluna tb_whatsapp_agendamento|ultimo_envio
ALTER TABLE `tb_whatsapp_agendamento` ADD COLUMN `ultimo_envio` datetime DEFAULT NULL AFTER `activo`;
-- @coluna tb_whatsapp_config|chave
ALTER TABLE `tb_whatsapp_config` ADD COLUMN `chave` varchar(60) NOT NULL FIRST;
-- @coluna tb_whatsapp_config|valor
ALTER TABLE `tb_whatsapp_config` ADD COLUMN `valor` text AFTER `chave`;
-- @coluna tb_whatsapp_contacto|pk_contacto
ALTER TABLE `tb_whatsapp_contacto` ADD COLUMN `pk_contacto` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_whatsapp_contacto|nome
ALTER TABLE `tb_whatsapp_contacto` ADD COLUMN `nome` varchar(120) NOT NULL AFTER `pk_contacto`;
-- @coluna tb_whatsapp_contacto|cargo
ALTER TABLE `tb_whatsapp_contacto` ADD COLUMN `cargo` varchar(80) DEFAULT NULL AFTER `nome`;
-- @coluna tb_whatsapp_contacto|numero
ALTER TABLE `tb_whatsapp_contacto` ADD COLUMN `numero` varchar(20) NOT NULL AFTER `cargo`;
-- @coluna tb_whatsapp_contacto|activo
ALTER TABLE `tb_whatsapp_contacto` ADD COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1' AFTER `numero`;
-- @coluna tb_whatsapp_contacto|data_registo
ALTER TABLE `tb_whatsapp_contacto` ADD COLUMN `data_registo` datetime DEFAULT NULL AFTER `activo`;
-- @coluna tb_whatsapp_contacto|recebe_fecho
ALTER TABLE `tb_whatsapp_contacto` ADD COLUMN `recebe_fecho` tinyint(1) NOT NULL DEFAULT '1' AFTER `data_registo`;
-- @coluna tb_whatsapp_envio|pk_envio
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `pk_envio` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tb_whatsapp_envio|data_envio
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `data_envio` datetime NOT NULL AFTER `pk_envio`;
-- @coluna tb_whatsapp_envio|fk_contacto
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `fk_contacto` int(11) DEFAULT NULL AFTER `data_envio`;
-- @coluna tb_whatsapp_envio|nome
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `nome` varchar(120) DEFAULT NULL AFTER `fk_contacto`;
-- @coluna tb_whatsapp_envio|numero
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `numero` varchar(20) DEFAULT NULL AFTER `nome`;
-- @coluna tb_whatsapp_envio|relatorio
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `relatorio` varchar(80) DEFAULT NULL AFTER `numero`;
-- @coluna tb_whatsapp_envio|modo
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `modo` varchar(10) NOT NULL AFTER `relatorio`;
-- @coluna tb_whatsapp_envio|estado
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `estado` varchar(10) NOT NULL AFTER `modo`;
-- @coluna tb_whatsapp_envio|detalhe
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `detalhe` varchar(500) DEFAULT NULL AFTER `estado`;
-- @coluna tb_whatsapp_envio|fk_usuario
ALTER TABLE `tb_whatsapp_envio` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `detalhe`;
-- @coluna tipo_conta|pk_tipo_conta
ALTER TABLE `tipo_conta` ADD COLUMN `pk_tipo_conta` int(10) unsigned NOT NULL AUTO_INCREMENT FIRST;
-- @coluna tipo_conta|designacao
ALTER TABLE `tipo_conta` ADD COLUMN `designacao` varchar(75) NOT NULL AFTER `pk_tipo_conta`;
-- @coluna transferencia_armazem|pk_transferencia_armazem
ALTER TABLE `transferencia_armazem` ADD COLUMN `pk_transferencia_armazem` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna transferencia_armazem|data_hora
ALTER TABLE `transferencia_armazem` ADD COLUMN `data_hora` datetime DEFAULT NULL AFTER `pk_transferencia_armazem`;
-- @coluna transferencia_armazem|fk_usuario
ALTER TABLE `transferencia_armazem` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `data_hora`;
-- @coluna transferencia_armazem|nome_usuario
ALTER TABLE `transferencia_armazem` ADD COLUMN `nome_usuario` varchar(200) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna transferencia_bancaria|pk_transferencia
ALTER TABLE `transferencia_bancaria` ADD COLUMN `pk_transferencia` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna transferencia_bancaria|data
ALTER TABLE `transferencia_bancaria` ADD COLUMN `data` date DEFAULT NULL AFTER `pk_transferencia`;
-- @coluna transferencia_bancaria|hora
ALTER TABLE `transferencia_bancaria` ADD COLUMN `hora` time DEFAULT NULL AFTER `data`;
-- @coluna transferencia_bancaria|fk_banco_origem
ALTER TABLE `transferencia_bancaria` ADD COLUMN `fk_banco_origem` int(11) DEFAULT NULL AFTER `hora`;
-- @coluna transferencia_bancaria|fk_banco_destino
ALTER TABLE `transferencia_bancaria` ADD COLUMN `fk_banco_destino` int(11) DEFAULT NULL AFTER `fk_banco_origem`;
-- @coluna transferencia_bancaria|valor
ALTER TABLE `transferencia_bancaria` ADD COLUMN `valor` double DEFAULT NULL AFTER `fk_banco_destino`;
-- @coluna transferencia_bancaria|fk_usuario
ALTER TABLE `transferencia_bancaria` ADD COLUMN `fk_usuario` int(11) DEFAULT NULL AFTER `valor`;
-- @coluna transferencia_bancaria|descricao
ALTER TABLE `transferencia_bancaria` ADD COLUMN `descricao` varchar(900) DEFAULT NULL AFTER `fk_usuario`;
-- @coluna transferencia_bancaria|nborderaux
ALTER TABLE `transferencia_bancaria` ADD COLUMN `nborderaux` varchar(45) DEFAULT NULL AFTER `descricao`;
-- @coluna turno|pk_turno
ALTER TABLE `turno` ADD COLUMN `pk_turno` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna turno|data
ALTER TABLE `turno` ADD COLUMN `data` date DEFAULT NULL AFTER `pk_turno`;
-- @coluna turno|hora_abertura
ALTER TABLE `turno` ADD COLUMN `hora_abertura` time DEFAULT NULL AFTER `data`;
-- @coluna turno|hora_fecho
ALTER TABLE `turno` ADD COLUMN `hora_fecho` time DEFAULT NULL AFTER `hora_abertura`;
-- @coluna turno|turno
ALTER TABLE `turno` ADD COLUMN `turno` varchar(45) DEFAULT NULL AFTER `hora_fecho`;
-- @coluna turno|fk_usuario
ALTER TABLE `turno` ADD COLUMN `fk_usuario` int(11) NOT NULL AFTER `turno`;
-- @coluna unidade|pk_unidade
ALTER TABLE `unidade` ADD COLUMN `pk_unidade` int(11) NOT NULL AUTO_INCREMENT FIRST;
-- @coluna unidade|descricao
ALTER TABLE `unidade` ADD COLUMN `descricao` varchar(45) DEFAULT NULL AFTER `pk_unidade`;
-- @coluna unidade|abreviacao
ALTER TABLE `unidade` ADD COLUMN `abreviacao` varchar(45) DEFAULT NULL AFTER `descricao`;

-- ---------------------------------------------------------------------
-- 2. Tipos e ENUM da última versão (só alargar)
-- ---------------------------------------------------------------------
-- @tipo accesso_armazem|pk_accesso_armazem|int(11)|NO|\N
ALTER TABLE `accesso_armazem` MODIFY COLUMN `pk_accesso_armazem` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo accesso_armazem|fk_usuario|int(11)|NO|\N
ALTER TABLE `accesso_armazem` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo accesso_armazem|fk_armazem|int(10) unsigned|NO|\N
ALTER TABLE `accesso_armazem` MODIFY COLUMN `fk_armazem` int(10) unsigned NOT NULL;
-- @tipo accesso_armazem|data_time|datetime|YES|\N
ALTER TABLE `accesso_armazem` MODIFY COLUMN `data_time` datetime DEFAULT NULL;
-- @tipo acerto_stock|pk_acerto_stock|bigint(20) unsigned|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `pk_acerto_stock` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo acerto_stock|data_hora|datetime|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `data_hora` datetime NOT NULL;
-- @tipo acerto_stock|cod_produto|int(10) unsigned|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `cod_produto` int(10) unsigned NOT NULL;
-- @tipo acerto_stock|designacao_produto|varchar(150)|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `designacao_produto` varchar(150) NOT NULL;
-- @tipo acerto_stock|cod_usuario|int(10) unsigned|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `cod_usuario` int(10) unsigned NOT NULL;
-- @tipo acerto_stock|nome_usuario|varchar(100)|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `nome_usuario` varchar(100) NOT NULL;
-- @tipo acerto_stock|qtd_anterior|double|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `qtd_anterior` double NOT NULL;
-- @tipo acerto_stock|qtd_acerto|double|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `qtd_acerto` double NOT NULL;
-- @tipo acerto_stock|qtd_depois|double|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `qtd_depois` double NOT NULL;
-- @tipo acerto_stock|cod_armazem|int(10) unsigned|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `cod_armazem` int(10) unsigned NOT NULL;
-- @tipo acerto_stock|designcao_armazem|varchar(100)|NO|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `designcao_armazem` varchar(100) NOT NULL;
-- @tipo acerto_stock|motivo_acerto|varchar(500)|YES|\N
ALTER TABLE `acerto_stock` MODIFY COLUMN `motivo_acerto` varchar(500) DEFAULT NULL;
-- @tipo agregado_familiar|pk_agregado_familiar|int(11)|NO|\N
ALTER TABLE `agregado_familiar` MODIFY COLUMN `pk_agregado_familiar` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo agregado_familiar|nome_filho|varchar(100)|YES|\N
ALTER TABLE `agregado_familiar` MODIFY COLUMN `nome_filho` varchar(100) DEFAULT NULL;
-- @tipo agregado_familiar|data_nascimento|date|YES|\N
ALTER TABLE `agregado_familiar` MODIFY COLUMN `data_nascimento` date DEFAULT NULL;
-- @tipo agregado_familiar|valor|double|YES|\N
ALTER TABLE `agregado_familiar` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo agregado_familiar|fk_funcionario|int(11)|NO|\N
ALTER TABLE `agregado_familiar` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo amortizacao|pk_amortizacao|int(11)|NO|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `pk_amortizacao` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo amortizacao|data|date|YES|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo amortizacao|hora|time|YES|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo amortizacao|valor|double|YES|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo amortizacao|fk_venda|int(11)|NO|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `fk_venda` int(11) NOT NULL;
-- @tipo amortizacao|fk_usuario|int(11)|NO|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo amortizacao|cod_fact|varchar(100)|YES|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `cod_fact` varchar(100) DEFAULT NULL;
-- @tipo amortizacao|ref_cod_fact|varchar(100)|YES|\N
ALTER TABLE `amortizacao` MODIFY COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL;
-- @tipo amortizacao_divida|pk_amortizacao_divida|int(11)|NO|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `pk_amortizacao_divida` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo amortizacao_divida|fk_usuario|int(11)|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo amortizacao_divida|data|datetime|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `data` datetime DEFAULT NULL;
-- @tipo amortizacao_divida|valor_pendente|double|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `valor_pendente` double DEFAULT NULL;
-- @tipo amortizacao_divida|valor_entregue|double|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `valor_entregue` double DEFAULT NULL;
-- @tipo amortizacao_divida|troco|double|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `troco` double DEFAULT NULL;
-- @tipo amortizacao_divida|obs|varchar(200)|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `obs` varchar(200) DEFAULT NULL;
-- @tipo amortizacao_divida|desconto|double|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `desconto` double DEFAULT NULL;
-- @tipo amortizacao_divida|fk_venda|int(11)|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `fk_venda` int(11) DEFAULT NULL;
-- @tipo amortizacao_divida|ref_cod_fact|varchar(100)|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL;
-- @tipo amortizacao_divida|total_venda_fact|double|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `total_venda_fact` double DEFAULT NULL;
-- @tipo amortizacao_divida|valor_pago|decimal(30,2)|YES|\N
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `valor_pago` decimal(30,2) DEFAULT NULL;
-- @tipo amortizacao_divida|net_total|decimal(30,2)|YES|0.00
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `net_total` decimal(30,2) DEFAULT '0.00';
-- @tipo amortizacao_divida|tax|decimal(10,2)|YES|0.00
ALTER TABLE `amortizacao_divida` MODIFY COLUMN `tax` decimal(10,2) DEFAULT '0.00';
-- @tipo anexos|pk_anexos|int(11)|NO|\N
ALTER TABLE `anexos` MODIFY COLUMN `pk_anexos` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo anexos|data_hora|datetime|YES|\N
ALTER TABLE `anexos` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo anexos|nome_ficheiro|varchar(100)|YES|\N
ALTER TABLE `anexos` MODIFY COLUMN `nome_ficheiro` varchar(100) DEFAULT NULL;
-- @tipo anexos|descricao|varchar(200)|YES|\N
ALTER TABLE `anexos` MODIFY COLUMN `descricao` varchar(200) DEFAULT NULL;
-- @tipo anexos|fk_funcionario|int(11)|NO|\N
ALTER TABLE `anexos` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo anexos|fk_usuario|int(11)|NO|\N
ALTER TABLE `anexos` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo anexos|caminho|varchar(100)|YES|\N
ALTER TABLE `anexos` MODIFY COLUMN `caminho` varchar(100) DEFAULT NULL;
-- @tipo anexos|caminho_ficheiro|varchar(45)|YES|\N
ALTER TABLE `anexos` MODIFY COLUMN `caminho_ficheiro` varchar(45) DEFAULT NULL;
-- @tipo ano_economico|pk_ano_economico|int(11)|NO|\N
ALTER TABLE `ano_economico` MODIFY COLUMN `pk_ano_economico` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo ano_economico|designacao|varchar(45)|YES|\N
ALTER TABLE `ano_economico` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo ano_economico|serie|varchar(45)|YES|\N
ALTER TABLE `ano_economico` MODIFY COLUMN `serie` varchar(45) DEFAULT NULL;
-- @tipo ano_economico|data_inicio|date|YES|\N
ALTER TABLE `ano_economico` MODIFY COLUMN `data_inicio` date DEFAULT NULL;
-- @tipo ano_economico|data_fim|date|YES|\N
ALTER TABLE `ano_economico` MODIFY COLUMN `data_fim` date DEFAULT NULL;
-- @tipo caixa|pk_caixa|int(11)|NO|\N
ALTER TABLE `caixa` MODIFY COLUMN `pk_caixa` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo caixa|data_abertura|datetime|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `data_abertura` datetime DEFAULT NULL;
-- @tipo caixa|data_fecho|datetime|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `data_fecho` datetime DEFAULT NULL;
-- @tipo caixa|total_vendas|double|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `total_vendas` double DEFAULT NULL;
-- @tipo caixa|numero_vendas|int(11)|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `numero_vendas` int(11) DEFAULT NULL;
-- @tipo caixa|valor_inicial|double|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `valor_inicial` double DEFAULT NULL;
-- @tipo caixa|usuario_fecho|varchar(100)|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `usuario_fecho` varchar(100) DEFAULT NULL;
-- @tipo caixa|usuario_abertura|varchar(100)|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `usuario_abertura` varchar(100) DEFAULT NULL;
-- @tipo caixa|cod_usuario_abertura|int(10) unsigned|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `cod_usuario_abertura` int(10) unsigned DEFAULT NULL;
-- @tipo caixa|cod_usuario_fecho|int(10) unsigned|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `cod_usuario_fecho` int(10) unsigned DEFAULT NULL;
-- @tipo caixa|total_desconto|decimal(30,2)|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `total_desconto` decimal(30,2) DEFAULT NULL;
-- @tipo caixa|total_iva|decimal(30,2)|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `total_iva` decimal(30,2) DEFAULT NULL;
-- @tipo caixa|total_iliquido|decimal(30,2)|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `total_iliquido` decimal(30,2) DEFAULT NULL;
-- @tipo caixa|numero_fecho|int(11)|YES|\N
ALTER TABLE `caixa` MODIFY COLUMN `numero_fecho` int(11) DEFAULT NULL;
-- @tipo cambio|pk_cambio|int(11)|NO|\N
ALTER TABLE `cambio` MODIFY COLUMN `pk_cambio` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo cambio|valor|double|YES|\N
ALTER TABLE `cambio` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo cambio|data_hora|datetime|YES|\N
ALTER TABLE `cambio` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo cambio|fk_moeda|int(11)|NO|\N
ALTER TABLE `cambio` MODIFY COLUMN `fk_moeda` int(11) NOT NULL;
-- @tipo compras|pk_compra|int(11)|NO|\N
ALTER TABLE `compras` MODIFY COLUMN `pk_compra` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo compras|data_compra|datetime|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `data_compra` datetime DEFAULT NULL;
-- @tipo compras|total_compra|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `total_compra` double DEFAULT NULL;
-- @tipo compras|nome_fornecedor|varchar(100)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `nome_fornecedor` varchar(100) DEFAULT NULL;
-- @tipo compras|hash_cod|varchar(1000)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `hash_cod` varchar(1000) DEFAULT NULL;
-- @tipo compras|cod_fact|varchar(100)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `cod_fact` varchar(100) DEFAULT NULL;
-- @tipo compras|ref_cod_fact|varchar(100)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL;
-- @tipo compras|total_iva|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `total_iva` double DEFAULT NULL;
-- @tipo compras|assinatura|varchar(50)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `assinatura` varchar(50) DEFAULT NULL;
-- @tipo compras|total_por_extenso|varchar(200)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `total_por_extenso` varchar(200) DEFAULT NULL;
-- @tipo compras|codigo_usuario|int(11)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `codigo_usuario` int(11) DEFAULT NULL;
-- @tipo compras|desconto_comercial|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `desconto_comercial` double DEFAULT NULL;
-- @tipo compras|desconto_financeiro|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `desconto_financeiro` double DEFAULT NULL;
-- @tipo compras|desconto_total|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `desconto_total` double DEFAULT NULL;
-- @tipo compras|total_incidencia|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `total_incidencia` double DEFAULT NULL;
-- @tipo compras|obs|varchar(200)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `obs` varchar(200) DEFAULT NULL;
-- @tipo compras|total_geral|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `total_geral` double DEFAULT NULL;
-- @tipo compras|valor_entregue|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `valor_entregue` double DEFAULT NULL;
-- @tipo compras|troco|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `troco` double DEFAULT NULL;
-- @tipo compras|total_incidencia_isento|double|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `total_incidencia_isento` double DEFAULT NULL;
-- @tipo compras|data_limite_levantamento|date|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `data_limite_levantamento` date DEFAULT NULL;
-- @tipo compras|fk_documento|int(11)|NO|\N
ALTER TABLE `compras` MODIFY COLUMN `fk_documento` int(11) NOT NULL;
-- @tipo compras|fk_fornecedor|int(11)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `fk_fornecedor` int(11) DEFAULT NULL;
-- @tipo compras|idArmazemFK|int(10) unsigned|YES|1
ALTER TABLE `compras` MODIFY COLUMN `idArmazemFK` int(10) unsigned DEFAULT '1';
-- @tipo compras|fornecedor_nif|varchar(75)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `fornecedor_nif` varchar(75) DEFAULT NULL;
-- @tipo compras|fk_ano_economico|int(11)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `fk_ano_economico` int(11) DEFAULT NULL;
-- @tipo compras|autorizado|tinyint(1)|YES|0
ALTER TABLE `compras` MODIFY COLUMN `autorizado` tinyint(1) DEFAULT '0';
-- @tipo compras|despacho_encomenda|tinyint(1)|YES|0
ALTER TABLE `compras` MODIFY COLUMN `despacho_encomenda` tinyint(1) DEFAULT '0';
-- @tipo compras|encomendado|tinyint(1)|YES|0
ALTER TABLE `compras` MODIFY COLUMN `encomendado` tinyint(1) DEFAULT '0';
-- @tipo compras|status_eliminado|varchar(45)|YES|false
ALTER TABLE `compras` MODIFY COLUMN `status_eliminado` varchar(45) DEFAULT 'false';
-- @tipo compras|status_recibo|tinyint(4)|YES|0
ALTER TABLE `compras` MODIFY COLUMN `status_recibo` tinyint(4) DEFAULT '0';
-- @tipo compras|valor_por_pagar|decimal(30,2)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `valor_por_pagar` decimal(30,2) DEFAULT NULL;
-- @tipo compras|valor_pago|decimal(30,2)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `valor_pago` decimal(30,2) DEFAULT NULL;
-- @tipo compras|doc_vosso|varchar(45)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `doc_vosso` varchar(45) DEFAULT NULL;
-- @tipo compras|doc_vosso_numero|varchar(45)|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `doc_vosso_numero` varchar(45) DEFAULT NULL;
-- @tipo compras|doc_vosso_data|date|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `doc_vosso_data` date DEFAULT NULL;
-- @tipo compras|doc_vosso_data_vencimento|date|YES|\N
ALTER TABLE `compras` MODIFY COLUMN `doc_vosso_data_vencimento` date DEFAULT NULL;
-- @tipo configuracao_mes_comeco|id|int(11)|NO|\N
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo configuracao_mes_comeco|data_cadastro|timestamp|NO|CURRENT_TIMESTAMP
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `data_cadastro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
-- @tipo configuracao_mes_comeco|mes_id|int(11)|NO|\N
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `mes_id` int(11) NOT NULL;
-- @tipo configuracao_mes_comeco|produto_id|int(11)|NO|\N
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `produto_id` int(11) NOT NULL;
-- @tipo configuracao_mes_comeco|usuario_id|int(11)|NO|\N
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `usuario_id` int(11) NOT NULL;
-- @tipo configuracao_mes_comeco|duracao|int(11)|NO|\N
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `duracao` int(11) NOT NULL;
-- @tipo configuracao_mes_comeco|cliente_id|int(11)|NO|\N
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `cliente_id` int(11) NOT NULL;
-- @tipo configuracao_mes_comeco|ano_inicio|int(11)|NO|0
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `ano_inicio` int(11) NOT NULL DEFAULT '0';
-- @tipo configuracao_mes_comeco|dia_pagamento|int(11)|NO|0
ALTER TABLE `configuracao_mes_comeco` MODIFY COLUMN `dia_pagamento` int(11) NOT NULL DEFAULT '0';
-- @tipo conta_movimentos|pk_conta_movimento|bigint(20) unsigned|NO|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `pk_conta_movimento` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo conta_movimentos|data_hora|datetime|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo conta_movimentos|conta_id|int(10) unsigned|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `conta_id` int(10) unsigned DEFAULT NULL;
-- @tipo conta_movimentos|conta_designacao|varchar(100)|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `conta_designacao` varchar(100) DEFAULT NULL;
-- @tipo conta_movimentos|saldo_anterior|decimal(30,2)|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `saldo_anterior` decimal(30,2) DEFAULT NULL;
-- @tipo conta_movimentos|valor_entrada|decimal(30,2)|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `valor_entrada` decimal(30,2) DEFAULT NULL;
-- @tipo conta_movimentos|valor_saida|decimal(30,2)|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `valor_saida` decimal(30,2) DEFAULT NULL;
-- @tipo conta_movimentos|saldo_final|decimal(30,2)|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `saldo_final` decimal(30,2) DEFAULT NULL;
-- @tipo conta_movimentos|tipo|enum('Entrada','Saida')|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `tipo` enum('Entrada','Saida') DEFAULT NULL;
-- @tipo conta_movimentos|descricao|varchar(500)|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `descricao` varchar(500) DEFAULT NULL;
-- @tipo conta_movimentos|documento|varchar(75)|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `documento` varchar(75) DEFAULT NULL;
-- @tipo conta_movimentos|cod_operacao|bigint(20) unsigned|YES|\N
ALTER TABLE `conta_movimentos` MODIFY COLUMN `cod_operacao` bigint(20) unsigned DEFAULT NULL;
-- @tipo conta_operacoes|pk_conta_operacao|bigint(20) unsigned|NO|\N
ALTER TABLE `conta_operacoes` MODIFY COLUMN `pk_conta_operacao` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo conta_operacoes|data_hora|datetime|YES|\N
ALTER TABLE `conta_operacoes` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo conta_operacoes|tipo|enum('Entrada','Saida','Transferencia','Anulacao')|NO|\N
ALTER TABLE `conta_operacoes` MODIFY COLUMN `tipo` enum('Entrada','Saida','Transferencia','Anulacao') NOT NULL;
-- @tipo conta_operacoes|valor|decimal(30,2)|NO|\N
ALTER TABLE `conta_operacoes` MODIFY COLUMN `valor` decimal(30,2) NOT NULL;
-- @tipo conta_operacoes|user_id|int(11)|YES|\N
ALTER TABLE `conta_operacoes` MODIFY COLUMN `user_id` int(11) DEFAULT NULL;
-- @tipo conta_operacoes|user_name|varchar(75)|YES|\N
ALTER TABLE `conta_operacoes` MODIFY COLUMN `user_name` varchar(75) DEFAULT NULL;
-- @tipo conta_operacoes|beneficiario|varchar(150)|YES|\N
ALTER TABLE `conta_operacoes` MODIFY COLUMN `beneficiario` varchar(150) DEFAULT NULL;
-- @tipo conta_permissoes|pk_conta_permissao|bigint(20) unsigned|NO|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `pk_conta_permissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo conta_permissoes|cod_usuario|int(10) unsigned|YES|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `cod_usuario` int(10) unsigned DEFAULT NULL;
-- @tipo conta_permissoes|cod_conta|int(10) unsigned|YES|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `cod_conta` int(10) unsigned DEFAULT NULL;
-- @tipo conta_permissoes|entrada|tinyint(1)|YES|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `entrada` tinyint(1) DEFAULT NULL;
-- @tipo conta_permissoes|saida|tinyint(1)|YES|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `saida` tinyint(1) DEFAULT NULL;
-- @tipo conta_permissoes|transferencia|tinyint(1)|YES|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `transferencia` tinyint(1) DEFAULT NULL;
-- @tipo conta_permissoes|vis_entrato|tinyint(1)|YES|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `vis_entrato` tinyint(1) DEFAULT NULL;
-- @tipo conta_permissoes|anulacao|tinyint(1)|YES|\N
ALTER TABLE `conta_permissoes` MODIFY COLUMN `anulacao` tinyint(1) DEFAULT NULL;
-- @tipo contas|pk_contas|int(10) unsigned|NO|\N
ALTER TABLE `contas` MODIFY COLUMN `pk_contas` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo contas|designacao|varchar(75)|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `designacao` varchar(75) DEFAULT NULL;
-- @tipo contas|numero|varchar(75)|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `numero` varchar(75) DEFAULT NULL;
-- @tipo contas|iban|varchar(100)|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `iban` varchar(100) DEFAULT NULL;
-- @tipo contas|titular_1|varchar(45)|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `titular_1` varchar(45) DEFAULT NULL;
-- @tipo contas|titular_2|varchar(45)|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `titular_2` varchar(45) DEFAULT NULL;
-- @tipo contas|saldo|decimal(30,2)|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `saldo` decimal(30,2) DEFAULT NULL;
-- @tipo contas|objecto|enum('Pessoal','Profissional')|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `objecto` enum('Pessoal','Profissional') DEFAULT NULL;
-- @tipo contas|data_criacao|datetime|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `data_criacao` datetime DEFAULT NULL;
-- @tipo contas|user_id|int(10) unsigned|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `user_id` int(10) unsigned DEFAULT NULL;
-- @tipo contas|tipo_conta_id|int(10) unsigned|YES|\N
ALTER TABLE `contas` MODIFY COLUMN `tipo_conta_id` int(10) unsigned DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|id|int(11)|NO|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo correcao_fecho_caixa_log|pk_caixa|int(11)|NO|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `pk_caixa` int(11) NOT NULL;
-- @tipo correcao_fecho_caixa_log|operador|int(11)|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `operador` int(11) DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|data_abertura_antiga|datetime|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `data_abertura_antiga` datetime DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|data_abertura_nova|datetime|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `data_abertura_nova` datetime DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|data_fecho_antiga|datetime|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `data_fecho_antiga` datetime DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|data_fecho_nova|datetime|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `data_fecho_nova` datetime DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|total_vendas_antigo|double|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `total_vendas_antigo` double DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|numero_vendas_antigo|int(11)|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `numero_vendas_antigo` int(11) DEFAULT NULL;
-- @tipo correcao_fecho_caixa_log|corrigido_em|datetime|YES|\N
ALTER TABLE `correcao_fecho_caixa_log` MODIFY COLUMN `corrigido_em` datetime DEFAULT NULL;
-- @tipo db_backup_schedule|pk_db_backup_schedule|int(10) unsigned|NO|\N
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `pk_db_backup_schedule` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo db_backup_schedule|ano|int(10) unsigned|YES|0
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `ano` int(10) unsigned DEFAULT '0';
-- @tipo db_backup_schedule|mes|int(10) unsigned|YES|0
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `mes` int(10) unsigned DEFAULT '0';
-- @tipo db_backup_schedule|dia|int(10) unsigned|YES|0
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `dia` int(10) unsigned DEFAULT '0';
-- @tipo db_backup_schedule|hora|int(10) unsigned|YES|0
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `hora` int(10) unsigned DEFAULT '0';
-- @tipo db_backup_schedule|minuto|int(10) unsigned|YES|0
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `minuto` int(10) unsigned DEFAULT '0';
-- @tipo db_backup_schedule|segundo|int(10) unsigned|YES|0
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `segundo` int(10) unsigned DEFAULT '0';
-- @tipo db_backup_schedule|dataUltimoBackup|timestamp|NO|CURRENT_TIMESTAMP
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `dataUltimoBackup` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
-- @tipo db_backup_schedule|dataProximoBackup|timestamp|NO|0000-00-00 00:00:00
ALTER TABLE `db_backup_schedule` MODIFY COLUMN `dataProximoBackup` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00';
-- @tipo deposito_bancario|pk_deposito|int(11)|NO|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `pk_deposito` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo deposito_bancario|data|date|YES|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo deposito_bancario|hora|time|YES|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo deposito_bancario|nborderaux|varchar(45)|YES|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `nborderaux` varchar(45) DEFAULT NULL;
-- @tipo deposito_bancario|valor|double|YES|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo deposito_bancario|fk_banco|int(11)|YES|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `fk_banco` int(11) DEFAULT NULL;
-- @tipo deposito_bancario|fk_usuario|int(11)|YES|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo deposito_bancario|descricao|varchar(900)|YES|\N
ALTER TABLE `deposito_bancario` MODIFY COLUMN `descricao` varchar(900) DEFAULT NULL;
-- @tipo destino|id|int(10) unsigned|NO|\N
ALTER TABLE `destino` MODIFY COLUMN `id` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo destino|designacao|varchar(75)|YES|\N
ALTER TABLE `destino` MODIFY COLUMN `designacao` varchar(75) DEFAULT NULL;
-- @tipo detalhes_documento|pk_detalhes_documento|int(10) unsigned|NO|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `pk_detalhes_documento` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo detalhes_documento|ar_condicionado|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `ar_condicionado` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|bateria|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `bateria` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|camara|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `camara` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|canicos|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `canicos` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|chave_roda|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `chave_roda` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|cinto_seguranca|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `cinto_seguranca` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|colete|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `colete` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|elevador|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `elevador` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|extintor|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `extintor` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|farois|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `farois` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|guincho|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `guincho` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|isqueiro|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `isqueiro` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|limpa_parabrisa|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `limpa_parabrisa` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|livrete|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `livrete` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|titulo|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `titulo` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|longos|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `longos` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|macaco|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `macaco` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|manipulo_ext|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `manipulo_ext` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|manipulo_int|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `manipulo_int` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|painel|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `painel` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|piscas|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `piscas` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|porcas_jantes|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `porcas_jantes` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|presenca|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `presenca` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|radio|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `radio` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|reflectores|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `reflectores` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|retrovisores|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `retrovisores` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|sensor|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `sensor` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|sobresalente|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `sobresalente` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|stop|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `stop` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|tampas_jantes|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `tampas_jantes` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|tampoes|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `tampoes` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|tapetes|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `tapetes` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|tejadilho|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `tejadilho` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|triangulo|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `triangulo` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|vidros|varchar(45)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `vidros` varchar(45) DEFAULT NULL;
-- @tipo detalhes_documento|cod_venda|int(10) unsigned|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `cod_venda` int(10) unsigned DEFAULT NULL;
-- @tipo detalhes_documento|data_entrada|datetime|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `data_entrada` datetime DEFAULT NULL;
-- @tipo detalhes_documento|notas|varchar(2500)|YES|\N
ALTER TABLE `detalhes_documento` MODIFY COLUMN `notas` varchar(2500) DEFAULT NULL;
-- @tipo detalhes_documento_seccao|pk_detalhes_documento_seccao|int(10) unsigned|NO|\N
ALTER TABLE `detalhes_documento_seccao` MODIFY COLUMN `pk_detalhes_documento_seccao` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo detalhes_documento_seccao|fk_detalhes_documento|int(10) unsigned|YES|\N
ALTER TABLE `detalhes_documento_seccao` MODIFY COLUMN `fk_detalhes_documento` int(10) unsigned DEFAULT NULL;
-- @tipo detalhes_documento_seccao|fk_seccao|int(10) unsigned|YES|\N
ALTER TABLE `detalhes_documento_seccao` MODIFY COLUMN `fk_seccao` int(10) unsigned DEFAULT NULL;
-- @tipo documento|pk_documento|int(11)|NO|\N
ALTER TABLE `documento` MODIFY COLUMN `pk_documento` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo documento|designacao|varchar(50)|YES|\N
ALTER TABLE `documento` MODIFY COLUMN `designacao` varchar(50) DEFAULT NULL;
-- @tipo documento|abreviacao|varchar(45)|YES|\N
ALTER TABLE `documento` MODIFY COLUMN `abreviacao` varchar(45) DEFAULT NULL;
-- @tipo documento|cod_ultimo_doc|int(11)|YES|\N
ALTER TABLE `documento` MODIFY COLUMN `cod_ultimo_doc` int(11) DEFAULT NULL;
-- @tipo documento|descricao_ultimo_doc|varchar(45)|YES|\N
ALTER TABLE `documento` MODIFY COLUMN `descricao_ultimo_doc` varchar(45) DEFAULT NULL;
-- @tipo documento|ultima_data|datetime|YES|\N
ALTER TABLE `documento` MODIFY COLUMN `ultima_data` datetime DEFAULT NULL;
-- @tipo empresa|pk_empresa|int(11)|NO|\N
ALTER TABLE `empresa` MODIFY COLUMN `pk_empresa` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo empresa|nome|varchar(100)|YES|\N
ALTER TABLE `empresa` MODIFY COLUMN `nome` varchar(100) DEFAULT NULL;
-- @tipo empresa|telefone|varchar(100)|YES|\N
ALTER TABLE `empresa` MODIFY COLUMN `telefone` varchar(100) DEFAULT NULL;
-- @tipo empresa|endereco|varchar(100)|YES|\N
ALTER TABLE `empresa` MODIFY COLUMN `endereco` varchar(100) DEFAULT NULL;
-- @tipo empresa|NIF|varchar(75)|YES|\N
ALTER TABLE `empresa` MODIFY COLUMN `NIF` varchar(75) DEFAULT NULL;
-- @tipo empresa|email|varchar(75)|YES|\N
ALTER TABLE `empresa` MODIFY COLUMN `email` varchar(75) DEFAULT NULL;
-- @tipo empresa|logo_tipo|longblob|YES|\N
ALTER TABLE `empresa` MODIFY COLUMN `logo_tipo` longblob;
-- @tipo entrada_tesouraria|pk_entrada_tesouraria|int(11)|NO|\N
ALTER TABLE `entrada_tesouraria` MODIFY COLUMN `pk_entrada_tesouraria` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo entrada_tesouraria|descricao|varchar(900)|YES|\N
ALTER TABLE `entrada_tesouraria` MODIFY COLUMN `descricao` varchar(900) DEFAULT NULL;
-- @tipo entrada_tesouraria|valor|double|YES|\N
ALTER TABLE `entrada_tesouraria` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo entrada_tesouraria|data_entrada|date|YES|\N
ALTER TABLE `entrada_tesouraria` MODIFY COLUMN `data_entrada` date DEFAULT NULL;
-- @tipo entrada_tesouraria|hora_entrada|time|YES|\N
ALTER TABLE `entrada_tesouraria` MODIFY COLUMN `hora_entrada` time DEFAULT NULL;
-- @tipo entrada_tesouraria|fk_usuario|int(11)|YES|\N
ALTER TABLE `entrada_tesouraria` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo entrada_tesouraria|fk_banco|int(11)|YES|\N
ALTER TABLE `entrada_tesouraria` MODIFY COLUMN `fk_banco` int(11) DEFAULT NULL;
-- @tipo extrato_conta_cliente|pk_extrato_conta_cliente|bigint(20)|NO|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `pk_extrato_conta_cliente` bigint(20) NOT NULL AUTO_INCREMENT;
-- @tipo extrato_conta_cliente|documento|varchar(100)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `documento` varchar(100) DEFAULT NULL COMMENT 'Este campo serve para inserir os documentos:\nFactura\nRecibo\nProforma\nNota de Crédito\nNota de Débito\n…, etc';
-- @tipo extrato_conta_cliente|referencia|varchar(100)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `referencia` varchar(100) DEFAULT NULL COMMENT 'Este campo serve para armazenar as referências tais como:\nFT 2021/1\nNC 2021/1\nRE 2021/1';
-- @tipo extrato_conta_cliente|descricao|varchar(300)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `descricao` varchar(300) DEFAULT NULL COMMENT 'Serve para inserir a descrição do movimento. Exemplo:\nPagamento pelo multicaixa(TPA)';
-- @tipo extrato_conta_cliente|data_hora|datetime|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo extrato_conta_cliente|saldo_anterior|decimal(30,2)|YES|0.00
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `saldo_anterior` decimal(30,2) DEFAULT '0.00';
-- @tipo extrato_conta_cliente|debito|decimal(30,2)|YES|0.00
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `debito` decimal(30,2) DEFAULT '0.00';
-- @tipo extrato_conta_cliente|credito|decimal(30,2)|YES|0.00
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `credito` decimal(30,2) DEFAULT '0.00';
-- @tipo extrato_conta_cliente|saldo_actual|decimal(30,2)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `saldo_actual` decimal(30,2) DEFAULT NULL;
-- @tipo extrato_conta_cliente|tipo_extrato|enum('DB','CR')|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `tipo_extrato` enum('DB','CR') DEFAULT NULL COMMENT 'Define o tipo de movimento:\nDebito = DB\nCredito = CR';
-- @tipo extrato_conta_cliente|cliente_nome|varchar(300)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `cliente_nome` varchar(300) DEFAULT NULL;
-- @tipo extrato_conta_cliente|cliente_id|int(11)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `cliente_id` int(11) DEFAULT NULL;
-- @tipo extrato_conta_cliente|user_name|varchar(100)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `user_name` varchar(100) DEFAULT NULL;
-- @tipo extrato_conta_cliente|usuario_id|int(11)|YES|\N
ALTER TABLE `extrato_conta_cliente` MODIFY COLUMN `usuario_id` int(11) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|pk_extrato_conta_fornecedor|bigint(20) unsigned|NO|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `pk_extrato_conta_fornecedor` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo extrato_conta_fornecedor|documento|varchar(45)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `documento` varchar(45) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|referencia|varchar(45)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `referencia` varchar(45) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|data_hora|datetime|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|saldo_anterior|decimal(30,2)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `saldo_anterior` decimal(30,2) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|debito|decimal(30,2)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `debito` decimal(30,2) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|credito|decimal(30,2)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `credito` decimal(30,2) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|saldo_actual|decimal(30,2)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `saldo_actual` decimal(30,2) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|tipo_extrato|enum('DB','CR')|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `tipo_extrato` enum('DB','CR') DEFAULT NULL COMMENT 'Define o tipo de movimento:\nDebito = DB\n Credito = CR';
-- @tipo extrato_conta_fornecedor|fornecedor_id|int(10) unsigned|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `fornecedor_id` int(10) unsigned DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|fonecedor_nome|varchar(100)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `fonecedor_nome` varchar(100) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|user_id|int(10) unsigned|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `user_id` int(10) unsigned DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|user_name|varchar(100)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `user_name` varchar(100) DEFAULT NULL;
-- @tipo extrato_conta_fornecedor|descricao|varchar(100)|YES|\N
ALTER TABLE `extrato_conta_fornecedor` MODIFY COLUMN `descricao` varchar(100) DEFAULT NULL;
-- @tipo familia|pk_familia|int(11)|NO|\N
ALTER TABLE `familia` MODIFY COLUMN `pk_familia` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo familia|designacao|varchar(100)|NO|\N
ALTER TABLE `familia` MODIFY COLUMN `designacao` varchar(100) NOT NULL;
-- @tipo fecho_contrato|pk_fecho_contrato|int(11)|NO|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `pk_fecho_contrato` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo fecho_contrato|data_hora|datetime|YES|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo fecho_contrato|salario_base|double|YES|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `salario_base` double DEFAULT NULL;
-- @tipo fecho_contrato|percentagem_feria|double|YES|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `percentagem_feria` double DEFAULT NULL;
-- @tipo fecho_contrato|valor_feria|double|YES|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `valor_feria` double DEFAULT NULL;
-- @tipo fecho_contrato|percentagem_natal|double|YES|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `percentagem_natal` double DEFAULT NULL;
-- @tipo fecho_contrato|valor_natal|double|YES|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `valor_natal` double DEFAULT NULL;
-- @tipo fecho_contrato|fk_funcionario|int(11)|NO|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo fecho_contrato|fk_usuario|int(11)|NO|\N
ALTER TABLE `fecho_contrato` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo fecho_periodo|pk_fecho_periodo|int(11)|NO|\N
ALTER TABLE `fecho_periodo` MODIFY COLUMN `pk_fecho_periodo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo fecho_periodo|data_abertura|datetime|YES|\N
ALTER TABLE `fecho_periodo` MODIFY COLUMN `data_abertura` datetime DEFAULT NULL;
-- @tipo fecho_periodo|data_fecho|datetime|YES|\N
ALTER TABLE `fecho_periodo` MODIFY COLUMN `data_fecho` datetime DEFAULT NULL;
-- @tipo fecho_periodo|fk_usuario|int(11)|NO|\N
ALTER TABLE `fecho_periodo` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo fecho_periodo|fk_ano|int(11)|NO|\N
ALTER TABLE `fecho_periodo` MODIFY COLUMN `fk_ano` int(11) NOT NULL;
-- @tipo fecho_periodo|fk_periodo|int(11)|NO|\N
ALTER TABLE `fecho_periodo` MODIFY COLUMN `fk_periodo` int(11) NOT NULL;
-- @tipo ficha_tecnica|id|int(10) unsigned|NO|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `id` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo ficha_tecnica|produto_id|int(10) unsigned|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `produto_id` int(10) unsigned DEFAULT NULL;
-- @tipo ficha_tecnica|data_criacao|datetime|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `data_criacao` datetime DEFAULT NULL;
-- @tipo ficha_tecnica|usuario_id_criacao|int(10) unsigned|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `usuario_id_criacao` int(10) unsigned DEFAULT NULL;
-- @tipo ficha_tecnica|data_actualizacao|datetime|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `data_actualizacao` datetime DEFAULT NULL;
-- @tipo ficha_tecnica|usuario_id_actualizacao|int(10) unsigned|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `usuario_id_actualizacao` int(10) unsigned DEFAULT NULL;
-- @tipo ficha_tecnica|custo_produto|decimal(30,2)|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `custo_produto` decimal(30,2) DEFAULT NULL;
-- @tipo ficha_tecnica|percentagem_ganho|decimal(30,2)|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `percentagem_ganho` decimal(30,2) DEFAULT NULL;
-- @tipo ficha_tecnica|custo_venda|decimal(30,2)|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `custo_venda` decimal(30,2) DEFAULT NULL;
-- @tipo ficha_tecnica|photo|blob|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `photo` blob;
-- @tipo ficha_tecnica|qtd_composto|double|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `qtd_composto` double DEFAULT NULL;
-- @tipo ficha_tecnica|prato|varchar(100)|YES|\N
ALTER TABLE `ficha_tecnica` MODIFY COLUMN `prato` varchar(100) DEFAULT NULL;
-- @tipo forma_pagamento|pk_forma_pagamento|int(11)|NO|\N
ALTER TABLE `forma_pagamento` MODIFY COLUMN `pk_forma_pagamento` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo forma_pagamento|designacao|varchar(75)|YES|\N
ALTER TABLE `forma_pagamento` MODIFY COLUMN `designacao` varchar(75) DEFAULT NULL;
-- @tipo forma_pagamento|fk_conta_associada|int(10) unsigned|YES|0
ALTER TABLE `forma_pagamento` MODIFY COLUMN `fk_conta_associada` int(10) unsigned DEFAULT '0';
-- @tipo forma_pagamento_item|pk_forma_pagamento_item|int(11)|NO|\N
ALTER TABLE `forma_pagamento_item` MODIFY COLUMN `pk_forma_pagamento_item` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo forma_pagamento_item|valor|decimal(10,2)|YES|\N
ALTER TABLE `forma_pagamento_item` MODIFY COLUMN `valor` decimal(10,2) DEFAULT NULL;
-- @tipo forma_pagamento_item|referencia|varchar(100)|YES|\N
ALTER TABLE `forma_pagamento_item` MODIFY COLUMN `referencia` varchar(100) DEFAULT NULL;
-- @tipo forma_pagamento_item|fk_forma_pagamento|int(11)|NO|\N
ALTER TABLE `forma_pagamento_item` MODIFY COLUMN `fk_forma_pagamento` int(11) NOT NULL;
-- @tipo forma_pagamento_item|fk_venda|int(11)|YES|\N
ALTER TABLE `forma_pagamento_item` MODIFY COLUMN `fk_venda` int(11) DEFAULT NULL;
-- @tipo forma_pagamento_item|troco|decimal(30,2)|YES|\N
ALTER TABLE `forma_pagamento_item` MODIFY COLUMN `troco` decimal(30,2) DEFAULT NULL;
-- @tipo forma_pagamento_item|valor_real|decimal(30,2)|YES|\N
ALTER TABLE `forma_pagamento_item` MODIFY COLUMN `valor_real` decimal(30,2) DEFAULT NULL;
-- @tipo ginasio_pedido|id|int(11)|NO|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo ginasio_pedido|fk_cliente|int(11)|NO|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `fk_cliente` int(11) NOT NULL;
-- @tipo ginasio_pedido|nome_cliente|varchar(200)|YES|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `nome_cliente` varchar(200) DEFAULT NULL;
-- @tipo ginasio_pedido|fk_produto|int(11)|NO|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo ginasio_pedido|designacao|varchar(700)|YES|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `designacao` varchar(700) DEFAULT NULL;
-- @tipo ginasio_pedido|quantidade|double|NO|1
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `quantidade` double NOT NULL DEFAULT '1';
-- @tipo ginasio_pedido|preco|decimal(30,6)|NO|0.000000
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `preco` decimal(30,6) NOT NULL DEFAULT '0.000000' COMMENT 'preço unitário sem IVA no momento do pedido';
-- @tipo ginasio_pedido|taxa_iva|double|NO|0
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `taxa_iva` double NOT NULL DEFAULT '0';
-- @tipo ginasio_pedido|fk_usuario|int(11)|YES|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo ginasio_pedido|operador|varchar(150)|YES|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `operador` varchar(150) DEFAULT NULL;
-- @tipo ginasio_pedido|data_pedido|datetime|NO|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `data_pedido` datetime NOT NULL;
-- @tipo ginasio_pedido|estado|varchar(15)|NO|ABERTO
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `estado` varchar(15) NOT NULL DEFAULT 'ABERTO' COMMENT 'ABERTO, FACTURADO, ANULADO';
-- @tipo ginasio_pedido|fk_venda|int(11)|YES|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `fk_venda` int(11) DEFAULT NULL;
-- @tipo ginasio_pedido|data_fecho|datetime|YES|\N
ALTER TABLE `ginasio_pedido` MODIFY COLUMN `data_fecho` datetime DEFAULT NULL;
-- @tipo grupo|pk_grupo|int(11)|NO|\N
ALTER TABLE `grupo` MODIFY COLUMN `pk_grupo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo grupo|designacao|varchar(100)|YES|\N
ALTER TABLE `grupo` MODIFY COLUMN `designacao` varchar(100) DEFAULT NULL;
-- @tipo imposto|pk_imposto|int(11)|NO|\N
ALTER TABLE `imposto` MODIFY COLUMN `pk_imposto` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo imposto|descricao|varchar(45)|YES|\N
ALTER TABLE `imposto` MODIFY COLUMN `descricao` varchar(45) DEFAULT NULL;
-- @tipo imposto|taxa|double|YES|\N
ALTER TABLE `imposto` MODIFY COLUMN `taxa` double DEFAULT NULL;
-- @tipo imposto|data_hora|datetime|YES|\N
ALTER TABLE `imposto` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo item_caixa|pk_item_caixa|int(11)|NO|\N
ALTER TABLE `item_caixa` MODIFY COLUMN `pk_item_caixa` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo item_caixa|valor_declarado|double|YES|\N
ALTER TABLE `item_caixa` MODIFY COLUMN `valor_declarado` double DEFAULT NULL;
-- @tipo item_caixa|valor_real|double|YES|\N
ALTER TABLE `item_caixa` MODIFY COLUMN `valor_real` double DEFAULT NULL;
-- @tipo item_caixa|fk_caixa|int(11)|NO|\N
ALTER TABLE `item_caixa` MODIFY COLUMN `fk_caixa` int(11) NOT NULL;
-- @tipo item_caixa|fk_forma_pagamento|int(11)|YES|\N
ALTER TABLE `item_caixa` MODIFY COLUMN `fk_forma_pagamento` int(11) DEFAULT NULL;
-- @tipo item_caixa|area|varchar(60)|YES|\N
ALTER TABLE `item_caixa` MODIFY COLUMN `area` varchar(60) DEFAULT NULL;
-- @tipo item_compras|pk_itm_compras|int(11)|NO|\N
ALTER TABLE `item_compras` MODIFY COLUMN `pk_itm_compras` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo item_compras|preco_compra|double|YES|\N
ALTER TABLE `item_compras` MODIFY COLUMN `preco_compra` double DEFAULT NULL;
-- @tipo item_compras|quantidade|double|YES|\N
ALTER TABLE `item_compras` MODIFY COLUMN `quantidade` double DEFAULT NULL;
-- @tipo item_compras|valor_iva|double|YES|\N
ALTER TABLE `item_compras` MODIFY COLUMN `valor_iva` double DEFAULT NULL;
-- @tipo item_compras|motivo_isensao|varchar(150)|YES|\N
ALTER TABLE `item_compras` MODIFY COLUMN `motivo_isensao` varchar(150) DEFAULT NULL;
-- @tipo item_compras|desconto|double|YES|\N
ALTER TABLE `item_compras` MODIFY COLUMN `desconto` double DEFAULT NULL;
-- @tipo item_compras|total|double|YES|\N
ALTER TABLE `item_compras` MODIFY COLUMN `total` double DEFAULT NULL;
-- @tipo item_compras|codigo_isensao|varchar(45)|YES|\N
ALTER TABLE `item_compras` MODIFY COLUMN `codigo_isensao` varchar(45) DEFAULT NULL;
-- @tipo item_compras|fk_produto|int(11)|NO|\N
ALTER TABLE `item_compras` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo item_compras|fk_compra|int(11)|NO|\N
ALTER TABLE `item_compras` MODIFY COLUMN `fk_compra` int(11) NOT NULL;
-- @tipo item_recibo_rh|pk_item_recibo_rh|int(11)|NO|\N
ALTER TABLE `item_recibo_rh` MODIFY COLUMN `pk_item_recibo_rh` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo item_recibo_rh|descricao|varchar(75)|YES|\N
ALTER TABLE `item_recibo_rh` MODIFY COLUMN `descricao` varchar(75) DEFAULT NULL;
-- @tipo item_recibo_rh|remuneracao|double|YES|\N
ALTER TABLE `item_recibo_rh` MODIFY COLUMN `remuneracao` double DEFAULT NULL;
-- @tipo item_recibo_rh|desconto|double|YES|\N
ALTER TABLE `item_recibo_rh` MODIFY COLUMN `desconto` double DEFAULT NULL;
-- @tipo item_recibo_rh|fk_recibo_rh|int(11)|NO|\N
ALTER TABLE `item_recibo_rh` MODIFY COLUMN `fk_recibo_rh` int(11) NOT NULL;
-- @tipo item_salario_extra|pk_item_salario_extra|int(11)|NO|\N
ALTER TABLE `item_salario_extra` MODIFY COLUMN `pk_item_salario_extra` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo item_salario_extra|valor|double|YES|\N
ALTER TABLE `item_salario_extra` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo item_salario_extra|data_hora|datetime|YES|\N
ALTER TABLE `item_salario_extra` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo item_salario_extra|fk_master_table|int(11)|NO|\N
ALTER TABLE `item_salario_extra` MODIFY COLUMN `fk_master_table` int(11) NOT NULL;
-- @tipo item_salario_extra|fk_tb_funcionario|int(11)|NO|\N
ALTER TABLE `item_salario_extra` MODIFY COLUMN `fk_tb_funcionario` int(11) NOT NULL;
-- @tipo item_salario_extra|fk_tb_usuario|int(11)|NO|\N
ALTER TABLE `item_salario_extra` MODIFY COLUMN `fk_tb_usuario` int(11) NOT NULL;
-- @tipo itens_nota|pk_itens_nota|int(11)|NO|\N
ALTER TABLE `itens_nota` MODIFY COLUMN `pk_itens_nota` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo itens_nota|descricao|varchar(200)|YES|\N
ALTER TABLE `itens_nota` MODIFY COLUMN `descricao` varchar(200) DEFAULT NULL;
-- @tipo itens_nota|valor|varchar(45)|YES|\N
ALTER TABLE `itens_nota` MODIFY COLUMN `valor` varchar(45) DEFAULT NULL;
-- @tipo itens_nota|fk_nota|int(11)|NO|\N
ALTER TABLE `itens_nota` MODIFY COLUMN `fk_nota` int(11) NOT NULL;
-- @tipo levantamento_bancario|pk_levantamento|int(11)|NO|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `pk_levantamento` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo levantamento_bancario|data|date|YES|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo levantamento_bancario|hora|time|YES|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo levantamento_bancario|nborderaux|varchar(45)|YES|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `nborderaux` varchar(45) DEFAULT NULL;
-- @tipo levantamento_bancario|valor|double|YES|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo levantamento_bancario|fk_banco|int(11)|YES|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `fk_banco` int(11) DEFAULT NULL;
-- @tipo levantamento_bancario|fk_usuario|int(11)|YES|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo levantamento_bancario|obs|varchar(1500)|YES|\N
ALTER TABLE `levantamento_bancario` MODIFY COLUMN `obs` varchar(1500) DEFAULT NULL;
-- @tipo linha_ficha_tecnica|id|int(10) unsigned|NO|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `id` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo linha_ficha_tecnica|igrendiente_id|int(10) unsigned|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `igrendiente_id` int(10) unsigned DEFAULT NULL;
-- @tipo linha_ficha_tecnica|igrendiente_designacao|varchar(115)|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `igrendiente_designacao` varchar(115) DEFAULT NULL;
-- @tipo linha_ficha_tecnica|unidade|varchar(45)|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `unidade` varchar(45) DEFAULT NULL;
-- @tipo linha_ficha_tecnica|preco_unitario|decimal(30,2)|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `preco_unitario` decimal(30,2) DEFAULT NULL;
-- @tipo linha_ficha_tecnica|qtd_bruto|double|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `qtd_bruto` double DEFAULT NULL;
-- @tipo linha_ficha_tecnica|qtd_liquido|double|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `qtd_liquido` double DEFAULT NULL;
-- @tipo linha_ficha_tecnica|factor_correcao|double|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `factor_correcao` double DEFAULT NULL;
-- @tipo linha_ficha_tecnica|custo_total|decimal(30,2)|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `custo_total` decimal(30,2) DEFAULT NULL;
-- @tipo linha_ficha_tecnica|ficha_tecnica_id|int(10) unsigned|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `ficha_tecnica_id` int(10) unsigned DEFAULT NULL;
-- @tipo linha_ficha_tecnica|unidade_compra|double|YES|\N
ALTER TABLE `linha_ficha_tecnica` MODIFY COLUMN `unidade_compra` double DEFAULT NULL;
-- @tipo linha_transferencia|pk_linha_transferencia|int(11)|NO|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `pk_linha_transferencia` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo linha_transferencia|qtd_before|double|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `qtd_before` double DEFAULT NULL;
-- @tipo linha_transferencia|qtd|double|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `qtd` double DEFAULT NULL;
-- @tipo linha_transferencia|qtd_after|double|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `qtd_after` double DEFAULT NULL;
-- @tipo linha_transferencia|fk_armazem_origem|int(11)|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `fk_armazem_origem` int(11) DEFAULT NULL;
-- @tipo linha_transferencia|armazem_origem|varchar(250)|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `armazem_origem` varchar(250) DEFAULT NULL;
-- @tipo linha_transferencia|fk_armazem_destino|int(11)|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `fk_armazem_destino` int(11) DEFAULT NULL;
-- @tipo linha_transferencia|armazem_destino|varchar(250)|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `armazem_destino` varchar(250) DEFAULT NULL;
-- @tipo linha_transferencia|fk_transferencia_armazem|int(11)|NO|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `fk_transferencia_armazem` int(11) NOT NULL;
-- @tipo linha_transferencia|fk_produto|int(10) unsigned|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `fk_produto` int(10) unsigned DEFAULT NULL;
-- @tipo linha_transferencia|produto|varchar(250)|YES|\N
ALTER TABLE `linha_transferencia` MODIFY COLUMN `produto` varchar(250) DEFAULT NULL;
-- @tipo log|pk_log|int(10) unsigned|NO|\N
ALTER TABLE `log` MODIFY COLUMN `pk_log` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo log|ip_maquina|varchar(75)|NO|\N
ALTER TABLE `log` MODIFY COLUMN `ip_maquina` varchar(75) NOT NULL;
-- @tipo log|estado|enum('ON','OFF')|NO|\N
ALTER TABLE `log` MODIFY COLUMN `estado` enum('ON','OFF') NOT NULL;
-- @tipo log|nome_maquina|varchar(75)|NO|\N
ALTER TABLE `log` MODIFY COLUMN `nome_maquina` varchar(75) NOT NULL;
-- @tipo log_actividade|pk_log_actividade|bigint(20)|NO|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `pk_log_actividade` bigint(20) NOT NULL AUTO_INCREMENT;
-- @tipo log_actividade|data_hora|datetime|NO|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `data_hora` datetime NOT NULL;
-- @tipo log_actividade|cod_usuario|int(11)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `cod_usuario` int(11) DEFAULT NULL;
-- @tipo log_actividade|nome_usuario|varchar(100)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `nome_usuario` varchar(100) DEFAULT NULL;
-- @tipo log_actividade|modulo|varchar(50)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `modulo` varchar(50) DEFAULT NULL;
-- @tipo log_actividade|formulario|varchar(100)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `formulario` varchar(100) DEFAULT NULL;
-- @tipo log_actividade|accao|varchar(30)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `accao` varchar(30) DEFAULT NULL;
-- @tipo log_actividade|entidade|varchar(50)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `entidade` varchar(50) DEFAULT NULL;
-- @tipo log_actividade|id_registo|varchar(50)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `id_registo` varchar(50) DEFAULT NULL;
-- @tipo log_actividade|descricao|varchar(500)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `descricao` varchar(500) DEFAULT NULL;
-- @tipo log_actividade|valor_anterior|text|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `valor_anterior` text;
-- @tipo log_actividade|valor_novo|text|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `valor_novo` text;
-- @tipo log_actividade|nome_maquina|varchar(75)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `nome_maquina` varchar(75) DEFAULT NULL;
-- @tipo log_actividade|ip_maquina|varchar(75)|YES|\N
ALTER TABLE `log_actividade` MODIFY COLUMN `ip_maquina` varchar(75) DEFAULT NULL;
-- @tipo lote|id|int(11)|NO|\N
ALTER TABLE `lote` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo lote|fk_produto|int(11)|NO|\N
ALTER TABLE `lote` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo lote|numero_lote|varchar(50)|NO|\N
ALTER TABLE `lote` MODIFY COLUMN `numero_lote` varchar(50) NOT NULL;
-- @tipo lote|data_entrada|date|NO|\N
ALTER TABLE `lote` MODIFY COLUMN `data_entrada` date NOT NULL;
-- @tipo lote|data_fabrica|date|YES|\N
ALTER TABLE `lote` MODIFY COLUMN `data_fabrica` date DEFAULT NULL;
-- @tipo lote|data_validade|date|NO|\N
ALTER TABLE `lote` MODIFY COLUMN `data_validade` date NOT NULL;
-- @tipo lote|qtd|double|YES|0
ALTER TABLE `lote` MODIFY COLUMN `qtd` double DEFAULT '0';
-- @tipo lote|estado|enum('ACTIVO','DESACTIVO','EXPIRADO','ESGOTADO')|NO|ACTIVO
ALTER TABLE `lote` MODIFY COLUMN `estado` enum('ACTIVO','DESACTIVO','EXPIRADO','ESGOTADO') NOT NULL DEFAULT 'ACTIVO';
-- @tipo lote|fk_armazem|int(10) unsigned|NO|\N
ALTER TABLE `lote` MODIFY COLUMN `fk_armazem` int(10) unsigned NOT NULL;
-- @tipo lote_movimento|id|int(11)|NO|\N
ALTER TABLE `lote_movimento` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo lote_movimento|fk_lote|int(11)|NO|\N
ALTER TABLE `lote_movimento` MODIFY COLUMN `fk_lote` int(11) NOT NULL;
-- @tipo lote_movimento|fk_operacao|int(11)|NO|\N
ALTER TABLE `lote_movimento` MODIFY COLUMN `fk_operacao` int(11) NOT NULL;
-- @tipo lote_movimento|tipo|enum('VENDA','DEVOLUCAO','COMPRA','TRANSF_SAIDA','TRANSF_ENTRADA')|NO|\N
ALTER TABLE `lote_movimento` MODIFY COLUMN `tipo` enum('VENDA','DEVOLUCAO','COMPRA','TRANSF_SAIDA','TRANSF_ENTRADA') NOT NULL;
-- @tipo lote_movimento|qtd|int(10) unsigned|NO|\N
ALTER TABLE `lote_movimento` MODIFY COLUMN `qtd` int(10) unsigned NOT NULL;
-- @tipo lote_movimento|qtd_devolvida|int(10) unsigned|NO|0
ALTER TABLE `lote_movimento` MODIFY COLUMN `qtd_devolvida` int(10) unsigned NOT NULL DEFAULT '0';
-- @tipo lote_movimento|data_mov|datetime|NO|\N
ALTER TABLE `lote_movimento` MODIFY COLUMN `data_mov` datetime NOT NULL;
-- @tipo marca|pk_marca|int(11)|NO|\N
ALTER TABLE `marca` MODIFY COLUMN `pk_marca` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo marca|designacao|varchar(45)|YES|\N
ALTER TABLE `marca` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo master_table|pk_master_table|int(11)|NO|\N
ALTER TABLE `master_table` MODIFY COLUMN `pk_master_table` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo master_table|designcao|varchar(100)|YES|\N
ALTER TABLE `master_table` MODIFY COLUMN `designcao` varchar(100) DEFAULT NULL;
-- @tipo master_table|fk_master_table|int(11)|YES|\N
ALTER TABLE `master_table` MODIFY COLUMN `fk_master_table` int(11) DEFAULT NULL;
-- @tipo mensalidade_cliente_estado|cliente_id|int(11)|NO|\N
ALTER TABLE `mensalidade_cliente_estado` MODIFY COLUMN `cliente_id` int(11) NOT NULL;
-- @tipo mensalidade_cliente_estado|estado|varchar(20)|NO|ACTIVO
ALTER TABLE `mensalidade_cliente_estado` MODIFY COLUMN `estado` varchar(20) NOT NULL DEFAULT 'ACTIVO';
-- @tipo mensalidade_cliente_estado|data_estado|datetime|YES|\N
ALTER TABLE `mensalidade_cliente_estado` MODIFY COLUMN `data_estado` datetime DEFAULT NULL;
-- @tipo mensalidade_cliente_estado|motivo|varchar(255)|YES|\N
ALTER TABLE `mensalidade_cliente_estado` MODIFY COLUMN `motivo` varchar(255) DEFAULT NULL;
-- @tipo mensalidade_cliente_estado|usuario_id|int(11)|NO|0
ALTER TABLE `mensalidade_cliente_estado` MODIFY COLUMN `usuario_id` int(11) NOT NULL DEFAULT '0';
-- @tipo mensalidade_cliente_historico|id|int(11)|NO|\N
ALTER TABLE `mensalidade_cliente_historico` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo mensalidade_cliente_historico|cliente_id|int(11)|NO|\N
ALTER TABLE `mensalidade_cliente_historico` MODIFY COLUMN `cliente_id` int(11) NOT NULL;
-- @tipo mensalidade_cliente_historico|estado|varchar(20)|NO|\N
ALTER TABLE `mensalidade_cliente_historico` MODIFY COLUMN `estado` varchar(20) NOT NULL;
-- @tipo mensalidade_cliente_historico|data|datetime|NO|\N
ALTER TABLE `mensalidade_cliente_historico` MODIFY COLUMN `data` datetime NOT NULL;
-- @tipo mensalidade_cliente_historico|motivo|varchar(255)|YES|\N
ALTER TABLE `mensalidade_cliente_historico` MODIFY COLUMN `motivo` varchar(255) DEFAULT NULL;
-- @tipo mensalidade_cliente_historico|valor|decimal(14,2)|NO|0.00
ALTER TABLE `mensalidade_cliente_historico` MODIFY COLUMN `valor` decimal(14,2) NOT NULL DEFAULT '0.00';
-- @tipo mensalidade_cliente_historico|usuario_id|int(11)|NO|0
ALTER TABLE `mensalidade_cliente_historico` MODIFY COLUMN `usuario_id` int(11) NOT NULL DEFAULT '0';
-- @tipo mensalidade_config|id|int(11)|NO|\N
ALTER TABLE `mensalidade_config` MODIFY COLUMN `id` int(11) NOT NULL;
-- @tipo mensalidade_config|dias_alerta|int(11)|NO|5
ALTER TABLE `mensalidade_config` MODIFY COLUMN `dias_alerta` int(11) NOT NULL DEFAULT '5';
-- @tipo mensalidade_config|intervalo_alerta_min|int(11)|NO|60
ALTER TABLE `mensalidade_config` MODIFY COLUMN `intervalo_alerta_min` int(11) NOT NULL DEFAULT '60';
-- @tipo mensalidade_config|duracao_alerta_seg|int(11)|NO|120
ALTER TABLE `mensalidade_config` MODIFY COLUMN `duracao_alerta_seg` int(11) NOT NULL DEFAULT '120';
-- @tipo mensalidade_config|som_alerta|tinyint(1)|NO|1
ALTER TABLE `mensalidade_config` MODIFY COLUMN `som_alerta` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo mensalidade_config|alertas_activos|tinyint(1)|NO|1
ALTER TABLE `mensalidade_config` MODIFY COLUMN `alertas_activos` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo mensalidade_config|produto_reactivacao_id|int(11)|NO|0
ALTER TABLE `mensalidade_config` MODIFY COLUMN `produto_reactivacao_id` int(11) NOT NULL DEFAULT '0';
-- @tipo mensalidade_config|produto_multa_id|int(11)|NO|0
ALTER TABLE `mensalidade_config` MODIFY COLUMN `produto_multa_id` int(11) NOT NULL DEFAULT '0';
-- @tipo mensalidade_config|multa_base|varchar(12)|NO|MES
ALTER TABLE `mensalidade_config` MODIFY COLUMN `multa_base` varchar(12) NOT NULL DEFAULT 'MES';
-- @tipo mensalidade_config|alarme_continuo|tinyint(1)|NO|1
ALTER TABLE `mensalidade_config` MODIFY COLUMN `alarme_continuo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo mensalidade_config|alertar_atrasados|tinyint(1)|NO|1
ALTER TABLE `mensalidade_config` MODIFY COLUMN `alertar_atrasados` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo mensalidade_multa|id|int(11)|NO|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo mensalidade_multa|venda_id|int(11)|NO|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `venda_id` int(11) NOT NULL;
-- @tipo mensalidade_multa|cliente_id|int(11)|NO|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `cliente_id` int(11) NOT NULL;
-- @tipo mensalidade_multa|servico_id|int(11)|NO|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `servico_id` int(11) NOT NULL;
-- @tipo mensalidade_multa|servico|varchar(200)|YES|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `servico` varchar(200) DEFAULT NULL;
-- @tipo mensalidade_multa|ano|int(11)|NO|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `ano` int(11) NOT NULL;
-- @tipo mensalidade_multa|mes|int(11)|NO|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `mes` int(11) NOT NULL;
-- @tipo mensalidade_multa|dias_atraso|int(11)|NO|0
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `dias_atraso` int(11) NOT NULL DEFAULT '0';
-- @tipo mensalidade_multa|regra|varchar(60)|YES|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `regra` varchar(60) DEFAULT NULL;
-- @tipo mensalidade_multa|valor_calculado|decimal(14,2)|NO|0.00
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `valor_calculado` decimal(14,2) NOT NULL DEFAULT '0.00';
-- @tipo mensalidade_multa|valor_cobrado|decimal(14,2)|NO|0.00
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `valor_cobrado` decimal(14,2) NOT NULL DEFAULT '0.00';
-- @tipo mensalidade_multa|perdoada|tinyint(1)|NO|0
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `perdoada` tinyint(1) NOT NULL DEFAULT '0';
-- @tipo mensalidade_multa|motivo|varchar(255)|YES|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `motivo` varchar(255) DEFAULT NULL;
-- @tipo mensalidade_multa|usuario_id|int(11)|NO|0
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `usuario_id` int(11) NOT NULL DEFAULT '0';
-- @tipo mensalidade_multa|data|datetime|NO|\N
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `data` datetime NOT NULL;
-- @tipo mensalidade_multa|anulada|tinyint(1)|NO|0
ALTER TABLE `mensalidade_multa` MODIFY COLUMN `anulada` tinyint(1) NOT NULL DEFAULT '0';
-- @tipo modalidade|pk_modalidade|int(11)|NO|\N
ALTER TABLE `modalidade` MODIFY COLUMN `pk_modalidade` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo modalidade|designacao|varchar(45)|YES|\N
ALTER TABLE `modalidade` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo modalidade|dias_uteis_trabalho|int(11)|YES|\N
ALTER TABLE `modalidade` MODIFY COLUMN `dias_uteis_trabalho` int(11) DEFAULT NULL;
-- @tipo modelo|pk_modelo|int(11)|NO|\N
ALTER TABLE `modelo` MODIFY COLUMN `pk_modelo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo modelo|designacao|varchar(100)|YES|\N
ALTER TABLE `modelo` MODIFY COLUMN `designacao` varchar(100) DEFAULT NULL;
-- @tipo modelo|fk_marca|int(11)|NO|\N
ALTER TABLE `modelo` MODIFY COLUMN `fk_marca` int(11) NOT NULL;
-- @tipo moeda|pk_moeda|int(11)|NO|\N
ALTER TABLE `moeda` MODIFY COLUMN `pk_moeda` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo moeda|designacao|varchar(45)|YES|\N
ALTER TABLE `moeda` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo moeda|abreviacao|varchar(45)|YES|\N
ALTER TABLE `moeda` MODIFY COLUMN `abreviacao` varchar(45) DEFAULT NULL;
-- @tipo movimentacao|id|int(11)|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo movimentacao|produto_id|int(11)|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `produto_id` int(11) NOT NULL;
-- @tipo movimentacao|data_mov|datetime|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `data_mov` datetime NOT NULL;
-- @tipo movimentacao|tipo|enum('ENTRADA','SAIDA')|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `tipo` enum('ENTRADA','SAIDA') NOT NULL;
-- @tipo movimentacao|documento|varchar(50)|YES|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `documento` varchar(50) DEFAULT NULL;
-- @tipo movimentacao|quantidade_anterior|decimal(10,2)|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `quantidade_anterior` decimal(10,2) NOT NULL;
-- @tipo movimentacao|quantidade|decimal(10,2)|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `quantidade` decimal(10,2) NOT NULL;
-- @tipo movimentacao|quantidade_actual|decimal(10,2)|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `quantidade_actual` decimal(10,2) NOT NULL;
-- @tipo movimentacao|valor_unitario|decimal(30,6)|YES|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `valor_unitario` decimal(30,6) DEFAULT NULL;
-- @tipo movimentacao|valor_total|decimal(15,2)|YES|0.00
ALTER TABLE `movimentacao` MODIFY COLUMN `valor_total` decimal(15,2) DEFAULT '0.00';
-- @tipo movimentacao|custo_medio|decimal(15,2)|YES|0.00
ALTER TABLE `movimentacao` MODIFY COLUMN `custo_medio` decimal(15,2) DEFAULT '0.00';
-- @tipo movimentacao|usuario_id|int(11)|NO|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `usuario_id` int(11) NOT NULL;
-- @tipo movimentacao|armazem_id|int(11)|YES|\N
ALTER TABLE `movimentacao` MODIFY COLUMN `armazem_id` int(11) DEFAULT NULL;
-- @tipo multa_servico|id|int(11)|NO|\N
ALTER TABLE `multa_servico` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo multa_servico|day_start|int(11)|YES|\N
ALTER TABLE `multa_servico` MODIFY COLUMN `day_start` int(11) DEFAULT NULL;
-- @tipo multa_servico|day_end|int(11)|YES|\N
ALTER TABLE `multa_servico` MODIFY COLUMN `day_end` int(11) DEFAULT NULL;
-- @tipo multa_servico|valor|decimal(10,2)|YES|\N
ALTER TABLE `multa_servico` MODIFY COLUMN `valor` decimal(10,2) DEFAULT NULL;
-- @tipo multa_servico|data_registro|datetime|YES|\N
ALTER TABLE `multa_servico` MODIFY COLUMN `data_registro` datetime DEFAULT NULL;
-- @tipo multa_servico|produto_id|int(11)|YES|\N
ALTER TABLE `multa_servico` MODIFY COLUMN `produto_id` int(11) DEFAULT NULL;
-- @tipo multa_servico|usuario_id|int(11)|YES|\N
ALTER TABLE `multa_servico` MODIFY COLUMN `usuario_id` int(11) DEFAULT NULL;
-- @tipo multa_servico|tipo|varchar(12)|NO|PERCENTAGEM
ALTER TABLE `multa_servico` MODIFY COLUMN `tipo` varchar(12) NOT NULL DEFAULT 'PERCENTAGEM';
-- @tipo notas|pk_nota|int(11)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `pk_nota` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo notas|tipo_nota|enum('C','D')|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `tipo_nota` enum('C','D') DEFAULT NULL;
-- @tipo notas|cod_nota|varchar(45)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `cod_nota` varchar(45) DEFAULT NULL;
-- @tipo notas|ref_cod_nota|varchar(45)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `ref_cod_nota` varchar(45) DEFAULT NULL;
-- @tipo notas|dataNota|datetime|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `dataNota` datetime DEFAULT NULL;
-- @tipo notas|total_venda|decimal(30,2)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `total_venda` decimal(30,2) NOT NULL;
-- @tipo notas|performance|varchar(45)|NO|false
ALTER TABLE `notas` MODIFY COLUMN `performance` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo notas|credito|varchar(45)|NO|false
ALTER TABLE `notas` MODIFY COLUMN `credito` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo notas|valor_entregue|double|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `valor_entregue` double NOT NULL;
-- @tipo notas|troco|double|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `troco` double NOT NULL;
-- @tipo notas|hora|time|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `hora` time NOT NULL;
-- @tipo notas|nome_cliente|varchar(45)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `nome_cliente` varchar(45) NOT NULL;
-- @tipo notas|status_eliminado|varchar(45)|NO|false
ALTER TABLE `notas` MODIFY COLUMN `status_eliminado` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo notas|desconto_total|double|YES|0
ALTER TABLE `notas` MODIFY COLUMN `desconto_total` double DEFAULT '0';
-- @tipo notas|total_iva|double|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `total_iva` double DEFAULT NULL;
-- @tipo notas|total_geral|double|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `total_geral` double NOT NULL;
-- @tipo notas|cod_fact|varchar(100)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `cod_fact` varchar(100) DEFAULT NULL;
-- @tipo notas|assinatura|varchar(100)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `assinatura` varchar(100) DEFAULT NULL;
-- @tipo notas|hash_cod|varchar(500)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `hash_cod` varchar(500) DEFAULT NULL;
-- @tipo notas|obs|varchar(200)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `obs` varchar(200) DEFAULT NULL;
-- @tipo notas|ref_cod_fact|varchar(100)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL;
-- @tipo notas|total_por_extenso|varchar(200)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `total_por_extenso` varchar(200) DEFAULT NULL;
-- @tipo notas|idBanco|int(11)|YES|1
ALTER TABLE `notas` MODIFY COLUMN `idBanco` int(11) DEFAULT '1';
-- @tipo notas|codigo_usuario|int(11)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `codigo_usuario` int(11) NOT NULL;
-- @tipo notas|codigo_cliente|int(11)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `codigo_cliente` int(11) NOT NULL;
-- @tipo notas|idArmazemFK|int(10) unsigned|NO|1
ALTER TABLE `notas` MODIFY COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo notas|fk_documento|int(11)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `fk_documento` int(11) NOT NULL;
-- @tipo notas|fk_ano_economico|int(11)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `fk_ano_economico` int(11) NOT NULL;
-- @tipo notas|fk_cambio|int(11)|NO|\N
ALTER TABLE `notas` MODIFY COLUMN `fk_cambio` int(11) NOT NULL;
-- @tipo notas|ref_fact_data|datetime|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `ref_fact_data` datetime DEFAULT NULL;
-- @tipo notas|estado|varchar(50)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `estado` varchar(50) DEFAULT NULL;
-- @tipo notas|desconto_comercial|double|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `desconto_comercial` double DEFAULT NULL;
-- @tipo notas|desconto_finaceiro|double|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `desconto_finaceiro` double DEFAULT NULL;
-- @tipo notas|local_carga|varchar(100)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `local_carga` varchar(100) DEFAULT NULL;
-- @tipo notas|local_descarga|varchar(100)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `local_descarga` varchar(100) DEFAULT NULL;
-- @tipo notas|motivo|varchar(100)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `motivo` varchar(100) DEFAULT NULL;
-- @tipo notas|total_incidencia|double|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `total_incidencia` double DEFAULT NULL;
-- @tipo notas|cliente_nif|varchar(75)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `cliente_nif` varchar(75) DEFAULT NULL;
-- @tipo notas|total_incidencia_isento|double|YES|0
ALTER TABLE `notas` MODIFY COLUMN `total_incidencia_isento` double DEFAULT '0';
-- @tipo notas|ref_data_fact|varchar(45)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `ref_data_fact` varchar(45) DEFAULT NULL;
-- @tipo notas|total_nota|decimal(30,2)|YES|\N
ALTER TABLE `notas` MODIFY COLUMN `total_nota` decimal(30,2) DEFAULT NULL;
-- @tipo notas_compras|pk_nota_compras|int(11)|NO|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `pk_nota_compras` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo notas_compras|cod_nota|varchar(45)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `cod_nota` varchar(45) DEFAULT NULL;
-- @tipo notas_compras|ref_cod_nota|varchar(45)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `ref_cod_nota` varchar(45) DEFAULT NULL;
-- @tipo notas_compras|dataNota|datetime|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `dataNota` datetime DEFAULT NULL;
-- @tipo notas_compras|total_compra|float|NO|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `total_compra` float NOT NULL;
-- @tipo notas_compras|performance|varchar(45)|NO|false
ALTER TABLE `notas_compras` MODIFY COLUMN `performance` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo notas_compras|credito|varchar(45)|NO|false
ALTER TABLE `notas_compras` MODIFY COLUMN `credito` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo notas_compras|hora|time|NO|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `hora` time NOT NULL;
-- @tipo notas_compras|status_eliminado|varchar(45)|NO|false
ALTER TABLE `notas_compras` MODIFY COLUMN `status_eliminado` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo notas_compras|desconto_total|double|YES|0
ALTER TABLE `notas_compras` MODIFY COLUMN `desconto_total` double DEFAULT '0';
-- @tipo notas_compras|total_iva|double|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `total_iva` double DEFAULT NULL;
-- @tipo notas_compras|total_geral|double|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `total_geral` double DEFAULT NULL;
-- @tipo notas_compras|cod_fact|varchar(100)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `cod_fact` varchar(100) DEFAULT NULL;
-- @tipo notas_compras|assinatura|varchar(100)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `assinatura` varchar(100) DEFAULT NULL;
-- @tipo notas_compras|hash_cod|varchar(500)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `hash_cod` varchar(500) DEFAULT NULL;
-- @tipo notas_compras|obs|varchar(200)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `obs` varchar(200) DEFAULT NULL;
-- @tipo notas_compras|ref_cod_fact|varchar(100)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL;
-- @tipo notas_compras|total_por_extenso|varchar(200)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `total_por_extenso` varchar(200) DEFAULT NULL;
-- @tipo notas_compras|idBanco|int(10)|YES|1
ALTER TABLE `notas_compras` MODIFY COLUMN `idBanco` int(10) DEFAULT '1';
-- @tipo notas_compras|codigo_usuario|int(10)|NO|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `codigo_usuario` int(10) NOT NULL;
-- @tipo notas_compras|fk_fornecedor|int(11)|NO|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `fk_fornecedor` int(11) NOT NULL;
-- @tipo notas_compras|fk_documento|int(10)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `fk_documento` int(10) DEFAULT NULL;
-- @tipo notas_compras|fk_ano_economico|int(10)|NO|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `fk_ano_economico` int(10) NOT NULL;
-- @tipo notas_compras|ref_fact_data|datetime|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `ref_fact_data` datetime DEFAULT NULL;
-- @tipo notas_compras|estado|varchar(45)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `estado` varchar(45) DEFAULT NULL;
-- @tipo notas_compras|desconto_comercial|double|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `desconto_comercial` double DEFAULT NULL;
-- @tipo notas_compras|desconto_financeiro|double|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `desconto_financeiro` double DEFAULT NULL;
-- @tipo notas_compras|motivo|varchar(100)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `motivo` varchar(100) DEFAULT NULL;
-- @tipo notas_compras|total_incidencia|double|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `total_incidencia` double DEFAULT NULL;
-- @tipo notas_compras|total_incidencia_isento|double|YES|0
ALTER TABLE `notas_compras` MODIFY COLUMN `total_incidencia_isento` double DEFAULT '0';
-- @tipo notas_compras|ref_data_fact|varchar(45)|YES|\N
ALTER TABLE `notas_compras` MODIFY COLUMN `ref_data_fact` varchar(45) DEFAULT NULL;
-- @tipo notas_compras|idArmazemFK|int(10) unsigned|NO|1
ALTER TABLE `notas_compras` MODIFY COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo notas_item|pk_notas_item|int(11)|NO|\N
ALTER TABLE `notas_item` MODIFY COLUMN `pk_notas_item` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo notas_item|quantidade|double|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `quantidade` double DEFAULT NULL;
-- @tipo notas_item|valor_iva|double|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `valor_iva` double DEFAULT NULL;
-- @tipo notas_item|motivo_isensao|varchar(150)|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `motivo_isensao` varchar(150) DEFAULT NULL;
-- @tipo notas_item|desconto|double|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `desconto` double DEFAULT NULL;
-- @tipo notas_item|total|decimal(30,2)|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `total` decimal(30,2) DEFAULT NULL;
-- @tipo notas_item|fk_venda|int(11)|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `fk_venda` int(11) DEFAULT NULL;
-- @tipo notas_item|fk_produto|int(11)|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `fk_produto` int(11) DEFAULT NULL;
-- @tipo notas_item|fk_preco|int(10) unsigned|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `fk_preco` int(10) unsigned DEFAULT NULL;
-- @tipo notas_item|fk_nota|int(11)|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `fk_nota` int(11) DEFAULT NULL;
-- @tipo notas_item|codigo_isencao|varchar(50)|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `codigo_isencao` varchar(50) DEFAULT NULL;
-- @tipo notas_item|total_imposto|decimal(30,2)|YES|\N
ALTER TABLE `notas_item` MODIFY COLUMN `total_imposto` decimal(30,2) DEFAULT NULL;
-- @tipo notas_item_compras|pk_notas_item|int(11)|NO|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `pk_notas_item` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo notas_item_compras|quantidade|double|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `quantidade` double DEFAULT NULL;
-- @tipo notas_item_compras|valor_iva|double|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `valor_iva` double DEFAULT NULL;
-- @tipo notas_item_compras|motivo_isensao|varchar(150)|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `motivo_isensao` varchar(150) DEFAULT NULL;
-- @tipo notas_item_compras|desconto|double|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `desconto` double DEFAULT NULL;
-- @tipo notas_item_compras|total|double|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `total` double DEFAULT NULL;
-- @tipo notas_item_compras|fk_compras|int(11)|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `fk_compras` int(11) DEFAULT NULL;
-- @tipo notas_item_compras|fk_produto|int(11)|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `fk_produto` int(11) DEFAULT NULL;
-- @tipo notas_item_compras|fk_preco|int(11)|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `fk_preco` int(11) DEFAULT NULL;
-- @tipo notas_item_compras|fk_nota_compras|int(11)|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `fk_nota_compras` int(11) DEFAULT NULL;
-- @tipo notas_item_compras|codigo_isencao|varchar(50)|YES|\N
ALTER TABLE `notas_item_compras` MODIFY COLUMN `codigo_isencao` varchar(50) DEFAULT NULL;
-- @tipo pagamento_mensalidade|id|int(11)|NO|\N
ALTER TABLE `pagamento_mensalidade` MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo pagamento_mensalidade|produto_id|int(11)|NO|\N
ALTER TABLE `pagamento_mensalidade` MODIFY COLUMN `produto_id` int(11) NOT NULL;
-- @tipo pagamento_mensalidade|cliente_id|int(11)|NO|\N
ALTER TABLE `pagamento_mensalidade` MODIFY COLUMN `cliente_id` int(11) NOT NULL;
-- @tipo pagamento_mensalidade|mes_id|int(11)|NO|\N
ALTER TABLE `pagamento_mensalidade` MODIFY COLUMN `mes_id` int(11) NOT NULL;
-- @tipo pagamento_mensalidade|venda_id|int(11)|NO|\N
ALTER TABLE `pagamento_mensalidade` MODIFY COLUMN `venda_id` int(11) NOT NULL;
-- @tipo pagamento_mensalidade|data_cadastro|timestamp|NO|CURRENT_TIMESTAMP
ALTER TABLE `pagamento_mensalidade` MODIFY COLUMN `data_cadastro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
-- @tipo pagamento_mensalidade|ano|int(11)|NO|0
ALTER TABLE `pagamento_mensalidade` MODIFY COLUMN `ano` int(11) NOT NULL DEFAULT '0';
-- @tipo pagamento_subsidio_feria_natal|pk_pagamento_subsidio_feria_natal|int(11)|NO|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `pk_pagamento_subsidio_feria_natal` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo pagamento_subsidio_feria_natal|data_hora|datetime|YES|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo pagamento_subsidio_feria_natal|percentagem|double|YES|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `percentagem` double DEFAULT NULL;
-- @tipo pagamento_subsidio_feria_natal|valor|double|YES|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo pagamento_subsidio_feria_natal|salario_base|double|YES|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `salario_base` double DEFAULT NULL;
-- @tipo pagamento_subsidio_feria_natal|tipo_subsideo|enum('Feria','Natal')|YES|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `tipo_subsideo` enum('Feria','Natal') DEFAULT NULL;
-- @tipo pagamento_subsidio_feria_natal|fk_funcionario|int(11)|NO|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo pagamento_subsidio_feria_natal|fk_usuario|int(11)|NO|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo pagamento_subsidio_feria_natal|forma_pagamento|varchar(75)|YES|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `forma_pagamento` varchar(75) DEFAULT NULL;
-- @tipo pagamento_subsidio_feria_natal|desconto_irt|double|YES|\N
ALTER TABLE `pagamento_subsidio_feria_natal` MODIFY COLUMN `desconto_irt` double DEFAULT NULL;
-- @tipo pedido_feria|pk_pedido_feria|int(11)|NO|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `pk_pedido_feria` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo pedido_feria|data_inicio|date|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `data_inicio` date DEFAULT NULL;
-- @tipo pedido_feria|data_fim|date|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `data_fim` date DEFAULT NULL;
-- @tipo pedido_feria|dias_ferias|int(11)|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `dias_ferias` int(11) DEFAULT NULL;
-- @tipo pedido_feria|data_registro|datetime|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `data_registro` datetime DEFAULT NULL;
-- @tipo pedido_feria|fk_funcionario|int(11)|NO|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo pedido_feria|fk_usuario|int(11)|NO|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo pedido_feria|estado|varchar(20)|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `estado` varchar(20) DEFAULT NULL;
-- @tipo pedido_feria|ano_referencia|int(11)|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `ano_referencia` int(11) DEFAULT NULL;
-- @tipo pedido_feria|observacao|varchar(500)|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `observacao` varchar(500) DEFAULT NULL;
-- @tipo pedido_feria|fk_aprovador|int(11)|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `fk_aprovador` int(11) DEFAULT NULL;
-- @tipo pedido_feria|data_aprovacao|datetime|YES|\N
ALTER TABLE `pedido_feria` MODIFY COLUMN `data_aprovacao` datetime DEFAULT NULL;
-- @tipo previo_aviso|pk_previo_aviso|int(11)|NO|\N
ALTER TABLE `previo_aviso` MODIFY COLUMN `pk_previo_aviso` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo previo_aviso|data_previo|date|YES|\N
ALTER TABLE `previo_aviso` MODIFY COLUMN `data_previo` date DEFAULT NULL;
-- @tipo previo_aviso|descricao|varchar(3000)|YES|\N
ALTER TABLE `previo_aviso` MODIFY COLUMN `descricao` varchar(3000) DEFAULT NULL;
-- @tipo previo_aviso|fk_usuario|int(11)|NO|\N
ALTER TABLE `previo_aviso` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo previo_aviso|fk_funcionario|int(11)|NO|\N
ALTER TABLE `previo_aviso` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo previo_aviso|numero_dias_aviso|int(11)|YES|\N
ALTER TABLE `previo_aviso` MODIFY COLUMN `numero_dias_aviso` int(11) DEFAULT NULL;
-- @tipo productos|codigo_produto|int(11)|NO|\N
ALTER TABLE `productos` MODIFY COLUMN `codigo_produto` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo productos|consumo|varchar(45)|YES|\N
ALTER TABLE `productos` MODIFY COLUMN `consumo` varchar(45) DEFAULT NULL;
-- @tipo productos|preco|double|YES|\N
ALTER TABLE `productos` MODIFY COLUMN `preco` double DEFAULT NULL;
-- @tipo productos|lugar|varchar(45)|YES|\N
ALTER TABLE `productos` MODIFY COLUMN `lugar` varchar(45) DEFAULT NULL;
-- @tipo productos|qtd|double|YES|\N
ALTER TABLE `productos` MODIFY COLUMN `qtd` double DEFAULT NULL;
-- @tipo productos|mesa|varchar(45)|YES|\N
ALTER TABLE `productos` MODIFY COLUMN `mesa` varchar(45) DEFAULT NULL;
-- @tipo productos|usuario|varchar(45)|YES|\N
ALTER TABLE `productos` MODIFY COLUMN `usuario` varchar(45) DEFAULT NULL;
-- @tipo productos|data_hora|datetime|YES|\N
ALTER TABLE `productos` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo produto_imposto|pk_produto_imposto|int(11)|NO|\N
ALTER TABLE `produto_imposto` MODIFY COLUMN `pk_produto_imposto` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo produto_imposto|fk_produto|int(11)|NO|\N
ALTER TABLE `produto_imposto` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo produto_imposto|fk_imposto|int(11)|NO|\N
ALTER TABLE `produto_imposto` MODIFY COLUMN `fk_imposto` int(11) NOT NULL;
-- @tipo produto_isento|pk_produto_isento|int(11)|NO|\N
ALTER TABLE `produto_isento` MODIFY COLUMN `pk_produto_isento` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo produto_isento|fk_produto|int(11)|NO|\N
ALTER TABLE `produto_isento` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo produto_isento|fk_produtos_motivos_isensao|int(11)|NO|\N
ALTER TABLE `produto_isento` MODIFY COLUMN `fk_produtos_motivos_isensao` int(11) NOT NULL;
-- @tipo produtos_motivos_isensao|pk_produtos_motivos_isensao|int(11)|NO|\N
ALTER TABLE `produtos_motivos_isensao` MODIFY COLUMN `pk_produtos_motivos_isensao` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo produtos_motivos_isensao|regime|varchar(100)|YES|\N
ALTER TABLE `produtos_motivos_isensao` MODIFY COLUMN `regime` varchar(100) DEFAULT NULL;
-- @tipo produtos_motivos_isensao|descricao|varchar(250)|YES|\N
ALTER TABLE `produtos_motivos_isensao` MODIFY COLUMN `descricao` varchar(250) DEFAULT NULL;
-- @tipo produtos_motivos_isensao|codigo_regime|varchar(45)|YES|\N
ALTER TABLE `produtos_motivos_isensao` MODIFY COLUMN `codigo_regime` varchar(45) DEFAULT NULL;
-- @tipo promocao|pk_promocao|int(11)|NO|\N
ALTER TABLE `promocao` MODIFY COLUMN `pk_promocao` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo promocao|percentagem|double|YES|\N
ALTER TABLE `promocao` MODIFY COLUMN `percentagem` double DEFAULT NULL;
-- @tipo promocao|data|date|YES|\N
ALTER TABLE `promocao` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo promocao|hora|time|YES|\N
ALTER TABLE `promocao` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo promocao|retalho_groso|tinyint(1)|YES|1
ALTER TABLE `promocao` MODIFY COLUMN `retalho_groso` tinyint(1) DEFAULT '1';
-- @tipo promocao|fk_usuario|int(11)|NO|\N
ALTER TABLE `promocao` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo recibo_rh|pk_recibo_rh|int(11)|NO|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `pk_recibo_rh` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo recibo_rh|data_hora|datetime|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo recibo_rh|total_remuneracao|double|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `total_remuneracao` double DEFAULT NULL;
-- @tipo recibo_rh|total_desconto|double|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `total_desconto` double DEFAULT NULL;
-- @tipo recibo_rh|total_pago|double|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `total_pago` double DEFAULT NULL;
-- @tipo recibo_rh|fk_forma_pagamento|int(11)|NO|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `fk_forma_pagamento` int(11) NOT NULL;
-- @tipo recibo_rh|fk_funcionario|int(11)|NO|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo recibo_rh|vencimento|double|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `vencimento` double DEFAULT NULL;
-- @tipo recibo_rh|dias_trabalhado|double|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `dias_trabalhado` double DEFAULT NULL;
-- @tipo recibo_rh|fk_fecho_periodo|int(11)|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `fk_fecho_periodo` int(11) DEFAULT NULL;
-- @tipo recibo_rh|periodo|enum('Janeiro','Fevereiro','Março','Abril','Maio','Junho','Julho','Agosto','Setembro','Outubro','Novembro','Dezembro')|YES|\N
ALTER TABLE `recibo_rh` MODIFY COLUMN `periodo` enum('Janeiro','Fevereiro','Março','Abril','Maio','Junho','Julho','Agosto','Setembro','Outubro','Novembro','Dezembro') DEFAULT NULL;
-- @tipo referencias|id|bigint(20)|NO|\N
ALTER TABLE `referencias` MODIFY COLUMN `id` bigint(20) NOT NULL AUTO_INCREMENT;
-- @tipo referencias|cod_barra|varchar(250)|YES|\N
ALTER TABLE `referencias` MODIFY COLUMN `cod_barra` varchar(250) DEFAULT NULL;
-- @tipo referencias|produto_id|int(11)|YES|\N
ALTER TABLE `referencias` MODIFY COLUMN `produto_id` int(11) DEFAULT NULL;
-- @tipo referencias|obs|varchar(250)|YES|\N
ALTER TABLE `referencias` MODIFY COLUMN `obs` varchar(250) DEFAULT NULL;
-- @tipo referencias|data_referencia|date|YES|\N
ALTER TABLE `referencias` MODIFY COLUMN `data_referencia` date DEFAULT NULL;
-- @tipo referencias|usuario_id|int(11)|YES|\N
ALTER TABLE `referencias` MODIFY COLUMN `usuario_id` int(11) DEFAULT NULL;
-- @tipo regime|pk_regime|int(11)|NO|\N
ALTER TABLE `regime` MODIFY COLUMN `pk_regime` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo regime|designacao|varchar(100)|YES|\N
ALTER TABLE `regime` MODIFY COLUMN `designacao` varchar(100) DEFAULT NULL;
-- @tipo regime|valor|double|YES|\N
ALTER TABLE `regime` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo relatorio_mensal|pk_relatorio_mensal|bigint(20)|NO|\N
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `pk_relatorio_mensal` bigint(20) NOT NULL AUTO_INCREMENT;
-- @tipo relatorio_mensal|data_relatorio|date|NO|\N
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `data_relatorio` date NOT NULL;
-- @tipo relatorio_mensal|carne_bovina|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `carne_bovina` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|carne_suina|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `carne_suina` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|carne_caprina|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `carne_caprina` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|carne_ovina|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `carne_ovina` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|aves|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `aves` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|ovos|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `ovos` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|enchidos|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `enchidos` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|sal|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `sal` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|temperos|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `temperos` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|peixes|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `peixes` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|bebidas|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `bebidas` decimal(30,2) DEFAULT '0.00';
-- @tipo relatorio_mensal|bebida|decimal(30,2)|YES|0.00
ALTER TABLE `relatorio_mensal` MODIFY COLUMN `bebida` decimal(30,2) DEFAULT '0.00';
-- @tipo retencao|pk_retencao|int(11)|NO|\N
ALTER TABLE `retencao` MODIFY COLUMN `pk_retencao` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo retencao|descricao|varchar(45)|YES|\N
ALTER TABLE `retencao` MODIFY COLUMN `descricao` varchar(45) DEFAULT NULL;
-- @tipo retencao|taxa|double|YES|\N
ALTER TABLE `retencao` MODIFY COLUMN `taxa` double DEFAULT NULL;
-- @tipo retencao|data_hora|datetime|YES|\N
ALTER TABLE `retencao` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo rh_config|chave|varchar(60)|NO|\N
ALTER TABLE `rh_config` MODIFY COLUMN `chave` varchar(60) NOT NULL;
-- @tipo rh_config|valor|varchar(500)|YES|\N
ALTER TABLE `rh_config` MODIFY COLUMN `valor` varchar(500) DEFAULT NULL;
-- @tipo rh_feriado|data|date|NO|\N
ALTER TABLE `rh_feriado` MODIFY COLUMN `data` date NOT NULL;
-- @tipo rh_feriado|designacao|varchar(120)|NO|\N
ALTER TABLE `rh_feriado` MODIFY COLUMN `designacao` varchar(120) NOT NULL;
-- @tipo rh_ferias_direito|fk_funcionario|int(11)|NO|\N
ALTER TABLE `rh_ferias_direito` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo rh_ferias_direito|ano|int(11)|NO|\N
ALTER TABLE `rh_ferias_direito` MODIFY COLUMN `ano` int(11) NOT NULL;
-- @tipo rh_ferias_direito|dias|int(11)|NO|\N
ALTER TABLE `rh_ferias_direito` MODIFY COLUMN `dias` int(11) NOT NULL;
-- @tipo rh_processo_disciplinar|pk|int(11)|NO|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `pk` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo rh_processo_disciplinar|numero|varchar(20)|NO|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `numero` varchar(20) NOT NULL;
-- @tipo rh_processo_disciplinar|fk_funcionario|int(11)|NO|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `fk_funcionario` int(11) NOT NULL;
-- @tipo rh_processo_disciplinar|data_ocorrencia|date|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `data_ocorrencia` date DEFAULT NULL;
-- @tipo rh_processo_disciplinar|data_conhecimento|date|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `data_conhecimento` date DEFAULT NULL;
-- @tipo rh_processo_disciplinar|data_abertura|datetime|NO|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `data_abertura` datetime NOT NULL;
-- @tipo rh_processo_disciplinar|factos|text|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `factos` text;
-- @tipo rh_processo_disciplinar|testemunhas|varchar(500)|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `testemunhas` varchar(500) DEFAULT NULL;
-- @tipo rh_processo_disciplinar|fase|varchar(30)|NO|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `fase` varchar(30) NOT NULL;
-- @tipo rh_processo_disciplinar|data_nota_culpa|date|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `data_nota_culpa` date DEFAULT NULL;
-- @tipo rh_processo_disciplinar|data_entrevista|datetime|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `data_entrevista` datetime DEFAULT NULL;
-- @tipo rh_processo_disciplinar|defesa|text|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `defesa` text;
-- @tipo rh_processo_disciplinar|decisao|text|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `decisao` text;
-- @tipo rh_processo_disciplinar|sancao|varchar(60)|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `sancao` varchar(60) DEFAULT NULL;
-- @tipo rh_processo_disciplinar|dias_sancao|int(11)|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `dias_sancao` int(11) DEFAULT NULL;
-- @tipo rh_processo_disciplinar|data_decisao|date|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `data_decisao` date DEFAULT NULL;
-- @tipo rh_processo_disciplinar|estado|varchar(20)|NO|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `estado` varchar(20) NOT NULL;
-- @tipo rh_processo_disciplinar|fk_usuario|int(11)|YES|\N
ALTER TABLE `rh_processo_disciplinar` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo rh_processo_evento|pk|int(11)|NO|\N
ALTER TABLE `rh_processo_evento` MODIFY COLUMN `pk` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo rh_processo_evento|fk_processo|int(11)|NO|\N
ALTER TABLE `rh_processo_evento` MODIFY COLUMN `fk_processo` int(11) NOT NULL;
-- @tipo rh_processo_evento|data_hora|datetime|NO|\N
ALTER TABLE `rh_processo_evento` MODIFY COLUMN `data_hora` datetime NOT NULL;
-- @tipo rh_processo_evento|tipo|varchar(40)|NO|\N
ALTER TABLE `rh_processo_evento` MODIFY COLUMN `tipo` varchar(40) NOT NULL;
-- @tipo rh_processo_evento|descricao|text|YES|\N
ALTER TABLE `rh_processo_evento` MODIFY COLUMN `descricao` text;
-- @tipo rh_processo_evento|fk_usuario|int(11)|YES|\N
ALTER TABLE `rh_processo_evento` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo rh_tipo_falta|pk|int(11)|NO|\N
ALTER TABLE `rh_tipo_falta` MODIFY COLUMN `pk` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo rh_tipo_falta|codigo|varchar(10)|NO|\N
ALTER TABLE `rh_tipo_falta` MODIFY COLUMN `codigo` varchar(10) NOT NULL;
-- @tipo rh_tipo_falta|designacao|varchar(120)|NO|\N
ALTER TABLE `rh_tipo_falta` MODIFY COLUMN `designacao` varchar(120) NOT NULL;
-- @tipo rh_tipo_falta|justificada|tinyint(1)|NO|0
ALTER TABLE `rh_tipo_falta` MODIFY COLUMN `justificada` tinyint(1) NOT NULL DEFAULT '0';
-- @tipo rh_tipo_falta|remunerada|tinyint(1)|NO|0
ALTER TABLE `rh_tipo_falta` MODIFY COLUMN `remunerada` tinyint(1) NOT NULL DEFAULT '0';
-- @tipo rh_tipo_falta|activo|tinyint(1)|NO|1
ALTER TABLE `rh_tipo_falta` MODIFY COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo saidas_tesouraria|pk_saidas_tesouraria|int(11)|NO|\N
ALTER TABLE `saidas_tesouraria` MODIFY COLUMN `pk_saidas_tesouraria` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo saidas_tesouraria|descricao|varchar(900)|YES|\N
ALTER TABLE `saidas_tesouraria` MODIFY COLUMN `descricao` varchar(900) DEFAULT NULL;
-- @tipo saidas_tesouraria|valor|double|YES|\N
ALTER TABLE `saidas_tesouraria` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo saidas_tesouraria|data_saida|date|YES|\N
ALTER TABLE `saidas_tesouraria` MODIFY COLUMN `data_saida` date DEFAULT NULL;
-- @tipo saidas_tesouraria|hora_saida|time|YES|\N
ALTER TABLE `saidas_tesouraria` MODIFY COLUMN `hora_saida` time DEFAULT NULL;
-- @tipo saidas_tesouraria|fk_usuario|int(11)|YES|\N
ALTER TABLE `saidas_tesouraria` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo saidas_tesouraria|fk_banco|int(11)|YES|\N
ALTER TABLE `saidas_tesouraria` MODIFY COLUMN `fk_banco` int(11) DEFAULT NULL;
-- @tipo seccao|pk_seccao|int(10) unsigned|NO|\N
ALTER TABLE `seccao` MODIFY COLUMN `pk_seccao` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo seccao|descricao|varchar(45)|YES|\N
ALTER TABLE `seccao` MODIFY COLUMN `descricao` varchar(45) DEFAULT NULL;
-- @tipo sequencia_fecho|numero|int(11)|NO|\N
ALTER TABLE `sequencia_fecho` MODIFY COLUMN `numero` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo servico_retencao|pk_servico_retencao|int(11)|NO|\N
ALTER TABLE `servico_retencao` MODIFY COLUMN `pk_servico_retencao` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo servico_retencao|fk_produto|int(11)|YES|\N
ALTER TABLE `servico_retencao` MODIFY COLUMN `fk_produto` int(11) DEFAULT NULL;
-- @tipo servico_retencao|fk_retencao|int(11)|YES|\N
ALTER TABLE `servico_retencao` MODIFY COLUMN `fk_retencao` int(11) DEFAULT NULL;
-- @tipo stock_diario|id|bigint(20)|NO|\N
ALTER TABLE `stock_diario` MODIFY COLUMN `id` bigint(20) NOT NULL AUTO_INCREMENT;
-- @tipo stock_diario|produto_id|int(11)|NO|\N
ALTER TABLE `stock_diario` MODIFY COLUMN `produto_id` int(11) NOT NULL;
-- @tipo stock_diario|quantidade|int(11)|NO|\N
ALTER TABLE `stock_diario` MODIFY COLUMN `quantidade` int(11) NOT NULL;
-- @tipo stock_diario|data_registro|date|NO|\N
ALTER TABLE `stock_diario` MODIFY COLUMN `data_registro` date NOT NULL;
-- @tipo stock_diario|armazem_id|int(11)|NO|\N
ALTER TABLE `stock_diario` MODIFY COLUMN `armazem_id` int(11) NOT NULL;
-- @tipo tb_acerto|idAcerto|int(11)|NO|\N
ALTER TABLE `tb_acerto` MODIFY COLUMN `idAcerto` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_acerto|data_acerto|date|YES|\N
ALTER TABLE `tb_acerto` MODIFY COLUMN `data_acerto` date DEFAULT NULL;
-- @tipo tb_acerto|idProduto|int(11)|YES|\N
ALTER TABLE `tb_acerto` MODIFY COLUMN `idProduto` int(11) DEFAULT NULL;
-- @tipo tb_acerto|idUsuario|int(11)|YES|\N
ALTER TABLE `tb_acerto` MODIFY COLUMN `idUsuario` int(11) DEFAULT NULL;
-- @tipo tb_acerto|idArmazemFK|int(10) unsigned|YES|\N
ALTER TABLE `tb_acerto` MODIFY COLUMN `idArmazemFK` int(10) unsigned DEFAULT NULL;
-- @tipo tb_acerto|quantidade|int(11)|YES|\N
ALTER TABLE `tb_acerto` MODIFY COLUMN `quantidade` int(11) DEFAULT NULL;
-- @tipo tb_adiantamento|idAdiantamentoFK|int(10) unsigned|NO|\N
ALTER TABLE `tb_adiantamento` MODIFY COLUMN `idAdiantamentoFK` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_adiantamento|valor_adiantado|double|NO|\N
ALTER TABLE `tb_adiantamento` MODIFY COLUMN `valor_adiantado` double NOT NULL;
-- @tipo tb_adiantamento|descricao|varchar(45)|NO|\N
ALTER TABLE `tb_adiantamento` MODIFY COLUMN `descricao` varchar(45) NOT NULL;
-- @tipo tb_adiantamento|data|date|NO|\N
ALTER TABLE `tb_adiantamento` MODIFY COLUMN `data` date NOT NULL;
-- @tipo tb_adiantamento|hora|time|NO|\N
ALTER TABLE `tb_adiantamento` MODIFY COLUMN `hora` time NOT NULL;
-- @tipo tb_adiantamento|idFuncionarioFK|int(11)|YES|\N
ALTER TABLE `tb_adiantamento` MODIFY COLUMN `idFuncionarioFK` int(11) DEFAULT NULL;
-- @tipo tb_ano|idAno|int(11)|NO|\N
ALTER TABLE `tb_ano` MODIFY COLUMN `idAno` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_ano|descrisao|varchar(45)|YES|\N
ALTER TABLE `tb_ano` MODIFY COLUMN `descrisao` varchar(45) DEFAULT NULL;
-- @tipo tb_armazem|codigo|int(10) unsigned|NO|\N
ALTER TABLE `tb_armazem` MODIFY COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_armazem|designacao|varchar(45)|NO|\N
ALTER TABLE `tb_armazem` MODIFY COLUMN `designacao` varchar(45) NOT NULL;
-- @tipo tb_balanco|pk_balanco|bigint(20)|NO|\N
ALTER TABLE `tb_balanco` MODIFY COLUMN `pk_balanco` bigint(20) NOT NULL AUTO_INCREMENT;
-- @tipo tb_balanco|data_balanco|date|YES|\N
ALTER TABLE `tb_balanco` MODIFY COLUMN `data_balanco` date DEFAULT NULL;
-- @tipo tb_balanco|valor_banco_outros|double|YES|\N
ALTER TABLE `tb_balanco` MODIFY COLUMN `valor_banco_outros` double DEFAULT NULL;
-- @tipo tb_balanco|valor_banco_caixa|double|YES|\N
ALTER TABLE `tb_balanco` MODIFY COLUMN `valor_banco_caixa` double DEFAULT NULL;
-- @tipo tb_balanco|valor_banco_stock|double|YES|\N
ALTER TABLE `tb_balanco` MODIFY COLUMN `valor_banco_stock` double DEFAULT NULL;
-- @tipo tb_banco|idBanco|int(11)|NO|\N
ALTER TABLE `tb_banco` MODIFY COLUMN `idBanco` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_banco|descrisao|varchar(45)|YES|\N
ALTER TABLE `tb_banco` MODIFY COLUMN `descrisao` varchar(45) DEFAULT NULL;
-- @tipo tb_banco|numero|varchar(45)|YES|\N
ALTER TABLE `tb_banco` MODIFY COLUMN `numero` varchar(45) DEFAULT NULL;
-- @tipo tb_banco|saldo_banco|double|YES|\N
ALTER TABLE `tb_banco` MODIFY COLUMN `saldo_banco` double DEFAULT NULL;
-- @tipo tb_cliente|codigo|int(11)|NO|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_cliente|nome|varchar(200)|YES|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `nome` varchar(200) DEFAULT NULL;
-- @tipo tb_cliente|morada|varchar(300)|YES|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `morada` varchar(300) DEFAULT NULL;
-- @tipo tb_cliente|telefone|varchar(150)|YES|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `telefone` varchar(150) DEFAULT NULL;
-- @tipo tb_cliente|nif|varchar(100)|YES|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `nif` varchar(100) DEFAULT NULL;
-- @tipo tb_cliente|email|varchar(150)|YES|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `email` varchar(150) DEFAULT NULL;
-- @tipo tb_cliente|pais|varchar(45)|YES|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `pais` varchar(45) DEFAULT NULL;
-- @tipo tb_cliente|pais_ISO|varchar(45)|YES|\N
ALTER TABLE `tb_cliente` MODIFY COLUMN `pais_ISO` varchar(45) DEFAULT NULL;
-- @tipo tb_cliente|percentagem_desconto|double|YES|0
ALTER TABLE `tb_cliente` MODIFY COLUMN `percentagem_desconto` double DEFAULT '0';
-- @tipo tb_clientes_encomenda|idCliente|bigint(20) unsigned|NO|\N
ALTER TABLE `tb_clientes_encomenda` MODIFY COLUMN `idCliente` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_clientes_encomenda|nome_cliente|varchar(45)|NO|\N
ALTER TABLE `tb_clientes_encomenda` MODIFY COLUMN `nome_cliente` varchar(45) NOT NULL;
-- @tipo tb_clientes_encomenda|telefone|varchar(45)|NO|\N
ALTER TABLE `tb_clientes_encomenda` MODIFY COLUMN `telefone` varchar(45) NOT NULL;
-- @tipo tb_clientes_encomenda|endereco|varchar(45)|NO|\N
ALTER TABLE `tb_clientes_encomenda` MODIFY COLUMN `endereco` varchar(45) NOT NULL;
-- @tipo tb_clientes_encomenda|saldo|double|NO|\N
ALTER TABLE `tb_clientes_encomenda` MODIFY COLUMN `saldo` double NOT NULL;
-- @tipo tb_clientes_encomenda|email|varchar(45)|NO|\N
ALTER TABLE `tb_clientes_encomenda` MODIFY COLUMN `email` varchar(45) NOT NULL;
-- @tipo tb_clientes_encomenda|credito|double|NO|0
ALTER TABLE `tb_clientes_encomenda` MODIFY COLUMN `credito` double NOT NULL DEFAULT '0';
-- @tipo tb_conta|idContaPK|int(11)|NO|\N
ALTER TABLE `tb_conta` MODIFY COLUMN `idContaPK` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_conta|numero_conta|varchar(45)|YES|\N
ALTER TABLE `tb_conta` MODIFY COLUMN `numero_conta` varchar(45) DEFAULT NULL;
-- @tipo tb_conta|saldo_conta|double|YES|\N
ALTER TABLE `tb_conta` MODIFY COLUMN `saldo_conta` double DEFAULT NULL;
-- @tipo tb_conta|idBancoFK|int(11)|YES|1
ALTER TABLE `tb_conta` MODIFY COLUMN `idBancoFK` int(11) DEFAULT '1';
-- @tipo tb_conta|iban|varchar(100)|YES|\N
ALTER TABLE `tb_conta` MODIFY COLUMN `iban` varchar(100) DEFAULT NULL;
-- @tipo tb_conta|idFuncionarioFK|int(11)|YES|\N
ALTER TABLE `tb_conta` MODIFY COLUMN `idFuncionarioFK` int(11) DEFAULT NULL;
-- @tipo tb_dados_instituicao|idDadosInsitiuicao|int(10) unsigned|NO|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `idDadosInsitiuicao` int(10) unsigned NOT NULL;
-- @tipo tb_dados_instituicao|nome|varchar(500)|NO|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `nome` varchar(500) NOT NULL;
-- @tipo tb_dados_instituicao|telefone|varchar(45)|NO|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `telefone` varchar(45) NOT NULL;
-- @tipo tb_dados_instituicao|enderecos|varchar(100)|NO|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `enderecos` varchar(100) NOT NULL;
-- @tipo tb_dados_instituicao|email|varchar(500)|NO|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `email` varchar(500) NOT NULL;
-- @tipo tb_dados_instituicao|nif|varchar(45)|NO|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `nif` varchar(45) NOT NULL;
-- @tipo tb_dados_instituicao|cont|int(11)|YES|0
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `cont` int(11) DEFAULT '0';
-- @tipo tb_dados_instituicao|conta_bancaria1|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria1` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|conta_bancaria2|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria2` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|conta_bancaria3|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria3` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|conta_bancaria4|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria4` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|conta_bancaria5|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria5` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|conta_bancaria6|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria6` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|director_geral|varchar(150)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `director_geral` varchar(150) DEFAULT NULL;
-- @tipo tb_dados_instituicao|numero_vias|int(11)|YES|2
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `numero_vias` int(11) DEFAULT '2';
-- @tipo tb_dados_instituicao|impressora|enum('A6','A6_O','S_A6_O','A4','A7','A5','S_A6','A6V')|YES|A6
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `impressora` enum('A6','A6_O','S_A6_O','A4','A7','A5','S_A6','A6V') DEFAULT 'A6';
-- @tipo tb_dados_instituicao|foco|enum('Codigo Interno','Codigo de Barra','Codigo Manual')|YES|Codigo Interno
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `foco` enum('Codigo Interno','Codigo de Barra','Codigo Manual') DEFAULT 'Codigo Interno';
-- @tipo tb_dados_instituicao|docpadrao|enum('Factura/Recibo','Factura','Factura-Proforma','Guia de Transporte')|YES|Factura/Recibo
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `docpadrao` enum('Factura/Recibo','Factura','Factura-Proforma','Guia de Transporte') DEFAULT 'Factura/Recibo';
-- @tipo tb_dados_instituicao|desactivarvias|enum('Sim','Nao')|YES|Sim
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `desactivarvias` enum('Sim','Nao') DEFAULT 'Sim';
-- @tipo tb_dados_instituicao|desconto_financeiro|enum('Activar','Desactivar')|YES|Activar
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `desconto_financeiro` enum('Activar','Desactivar') DEFAULT 'Activar';
-- @tipo tb_dados_instituicao|ano_economico|enum('Mostrar','Ocultar')|YES|Mostrar
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `ano_economico` enum('Mostrar','Ocultar') DEFAULT 'Mostrar';
-- @tipo tb_dados_instituicao|vizualisar_stock|enum('Vizualisar Stock','Nao Vizualisar Stock')|YES|Vizualisar Stock
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `vizualisar_stock` enum('Vizualisar Stock','Nao Vizualisar Stock') DEFAULT 'Vizualisar Stock';
-- @tipo tb_dados_instituicao|transtorno|enum('Activo','Desactivo')|YES|Activo
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `transtorno` enum('Activo','Desactivo') DEFAULT 'Activo';
-- @tipo tb_dados_instituicao|correio_caixa|varchar(45)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `correio_caixa` varchar(45) DEFAULT NULL;
-- @tipo tb_dados_instituicao|negocio|enum('Oficina','Comercial','Transportes','Restaurante','Farmacia','Lavandaria','Prestação de Serviço','Layout','Ginásio','Centro Infantil')|YES|Comercial
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `negocio` enum('Oficina','Comercial','Transportes','Restaurante','Farmacia','Lavandaria','Prestação de Serviço','Layout','Ginásio','Centro Infantil') DEFAULT 'Comercial';
-- @tipo tb_dados_instituicao|obs_ft|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `obs_ft` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|prazo_ft|varchar(150)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `prazo_ft` varchar(150) DEFAULT NULL;
-- @tipo tb_dados_instituicao|local_carregamento|varchar(200)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `local_carregamento` varchar(200) DEFAULT NULL;
-- @tipo tb_dados_instituicao|conta_bancaria7|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria7` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|conta_bancaria8|varchar(700)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `conta_bancaria8` varchar(700) DEFAULT NULL;
-- @tipo tb_dados_instituicao|slogan|varchar(45)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `slogan` varchar(45) DEFAULT NULL;
-- @tipo tb_dados_instituicao|obs_devolucao|varchar(300)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `obs_devolucao` varchar(300) DEFAULT NULL;
-- @tipo tb_dados_instituicao|teclado|enum('Normal','Toutch')|YES|Normal
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `teclado` enum('Normal','Toutch') DEFAULT 'Normal';
-- @tipo tb_dados_instituicao|data_licenca|date|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `data_licenca` date DEFAULT NULL;
-- @tipo tb_dados_instituicao|regime|enum('Regime de Exclusão','Regime Simplificado','Regime Geral')|YES|Regime de Exclusão
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `regime` enum('Regime de Exclusão','Regime Simplificado','Regime Geral') DEFAULT 'Regime de Exclusão';
-- @tipo tb_dados_instituicao|regime_contrato|enum('anual','mensal')|YES|anual
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `regime_contrato` enum('anual','mensal') DEFAULT 'anual';
-- @tipo tb_dados_instituicao|config_armazens|enum('Multi_armazem','Uni_armazem')|YES|Multi_armazem
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `config_armazens` enum('Multi_armazem','Uni_armazem') DEFAULT 'Multi_armazem';
-- @tipo tb_dados_instituicao|usar_dois_precos|enum('sim','nao')|YES|nao
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `usar_dois_precos` enum('sim','nao') DEFAULT 'nao';
-- @tipo tb_dados_instituicao|impressora_cozinha|varchar(45)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `impressora_cozinha` varchar(45) DEFAULT NULL;
-- @tipo tb_dados_instituicao|chave_mestre|varchar(45)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `chave_mestre` varchar(45) DEFAULT NULL;
-- @tipo tb_dados_instituicao|data_fecho|date|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `data_fecho` date DEFAULT NULL;
-- @tipo tb_dados_instituicao|tesouraria|enum('Mostrar','Ocultar')|YES|Mostrar
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `tesouraria` enum('Mostrar','Ocultar') DEFAULT 'Mostrar';
-- @tipo tb_dados_instituicao|rh|enum('Mostrar','Ocultar')|YES|Mostrar
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `rh` enum('Mostrar','Ocultar') DEFAULT 'Mostrar';
-- @tipo tb_dados_instituicao|comercial|enum('Mostrar','Ocultar')|YES|Mostrar
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `comercial` enum('Mostrar','Ocultar') DEFAULT 'Mostrar';
-- @tipo tb_dados_instituicao|janela_servico|enum('Manter fixa','Não Manter fixa')|YES|Não Manter fixa
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `janela_servico` enum('Manter fixa','Não Manter fixa') DEFAULT 'Não Manter fixa';
-- @tipo tb_dados_instituicao|impressora_sala|varchar(45)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `impressora_sala` varchar(45) DEFAULT NULL;
-- @tipo tb_dados_instituicao|prazo_proforma|int(10) unsigned|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `prazo_proforma` int(10) unsigned DEFAULT NULL;
-- @tipo tb_dados_instituicao|desactivar_lugares|enum('Sim','Nao')|YES|Sim
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `desactivar_lugares` enum('Sim','Nao') DEFAULT 'Sim';
-- @tipo tb_dados_instituicao|hora_comeco_venda|time|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `hora_comeco_venda` time DEFAULT NULL;
-- @tipo tb_dados_instituicao|hora_termino_venda|time|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `hora_termino_venda` time DEFAULT NULL;
-- @tipo tb_dados_instituicao|tipo_fecho_caixa|enum('Normal','Simplificado','Detalhado')|YES|Detalhado
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `tipo_fecho_caixa` enum('Normal','Simplificado','Detalhado') DEFAULT 'Detalhado';
-- @tipo tb_dados_instituicao|enviar_email|enum('Nao','Sim')|YES|Sim
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `enviar_email` enum('Nao','Sim') DEFAULT 'Sim';
-- @tipo tb_dados_instituicao|stock_consulta|enum('Activo','Desactivo')|NO|Desactivo
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `stock_consulta` enum('Activo','Desactivo') NOT NULL DEFAULT 'Desactivo';
-- @tipo tb_dados_instituicao|tipo_ficha_tecnica|enum('A','B','Nenhum')|NO|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `tipo_ficha_tecnica` enum('A','B','Nenhum') NOT NULL;
-- @tipo tb_dados_instituicao|posto|varchar(45)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `posto` varchar(45) DEFAULT NULL;
-- @tipo tb_dados_instituicao|impressora_caixa|varchar(45)|YES|\N
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `impressora_caixa` varchar(45) DEFAULT NULL;
-- @tipo tb_dados_instituicao|segundo_monitor|enum('Abrir','Esconder')|YES|Esconder
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `segundo_monitor` enum('Abrir','Esconder') DEFAULT 'Esconder';
-- @tipo tb_dados_instituicao|alterar_preco|enum('Bloquear','Permitir')|YES|Bloquear
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `alterar_preco` enum('Bloquear','Permitir') DEFAULT 'Bloquear';
-- @tipo tb_dados_instituicao|tela_venda|enum('NORMAL','LATEST','POS')|YES|NORMAL
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `tela_venda` enum('NORMAL','LATEST','POS') DEFAULT 'NORMAL';
-- @tipo tb_dados_instituicao|hora_fecho_geral|time|YES|08:00:00
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `hora_fecho_geral` time DEFAULT '08:00:00';
-- @tipo tb_dados_instituicao|envio_cozinha|varchar(12)|NO|Automatico
ALTER TABLE `tb_dados_instituicao` MODIFY COLUMN `envio_cozinha` varchar(12) NOT NULL DEFAULT 'Automatico';
-- @tipo tb_departamento|pk_departamento|int(11)|NO|\N
ALTER TABLE `tb_departamento` MODIFY COLUMN `pk_departamento` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_departamento|designacao|varchar(45)|YES|\N
ALTER TABLE `tb_departamento` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo tb_desconto|idDesconto|int(10) unsigned|NO|\N
ALTER TABLE `tb_desconto` MODIFY COLUMN `idDesconto` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_desconto|data|date|YES|\N
ALTER TABLE `tb_desconto` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo tb_desconto|hora|time|YES|\N
ALTER TABLE `tb_desconto` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo tb_desconto|quantidade|double unsigned|NO|\N
ALTER TABLE `tb_desconto` MODIFY COLUMN `quantidade` double unsigned NOT NULL;
-- @tipo tb_desconto|fk_produto|int(11)|NO|\N
ALTER TABLE `tb_desconto` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo tb_desconto|fk_cliente|int(11)|NO|\N
ALTER TABLE `tb_desconto` MODIFY COLUMN `fk_cliente` int(11) NOT NULL;
-- @tipo tb_desconto|fk_usuario|int(11)|NO|\N
ALTER TABLE `tb_desconto` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo tb_desconto|valor|double|YES|0
ALTER TABLE `tb_desconto` MODIFY COLUMN `valor` double DEFAULT '0';
-- @tipo tb_desconto_regra|pk_regra|int(11)|NO|\N
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `pk_regra` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_desconto_regra|designacao|varchar(120)|NO|
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `designacao` varchar(120) NOT NULL DEFAULT '';
-- @tipo tb_desconto_regra|todos_clientes|tinyint(1)|NO|1
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `todos_clientes` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_desconto_regra|todos_produtos|tinyint(1)|NO|1
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `todos_produtos` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_desconto_regra|quantidade_minima|double|NO|1
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `quantidade_minima` double NOT NULL DEFAULT '1';
-- @tipo tb_desconto_regra|percentagem|double|NO|0
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `percentagem` double NOT NULL DEFAULT '0';
-- @tipo tb_desconto_regra|activo|tinyint(1)|NO|1
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_desconto_regra|data_registo|datetime|YES|\N
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `data_registo` datetime DEFAULT NULL;
-- @tipo tb_desconto_regra|fk_usuario|int(11)|YES|\N
ALTER TABLE `tb_desconto_regra` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo tb_desconto_regra_cliente|fk_regra|int(11)|NO|\N
ALTER TABLE `tb_desconto_regra_cliente` MODIFY COLUMN `fk_regra` int(11) NOT NULL;
-- @tipo tb_desconto_regra_cliente|fk_cliente|int(11)|NO|\N
ALTER TABLE `tb_desconto_regra_cliente` MODIFY COLUMN `fk_cliente` int(11) NOT NULL;
-- @tipo tb_desconto_regra_produto|fk_regra|int(11)|NO|\N
ALTER TABLE `tb_desconto_regra_produto` MODIFY COLUMN `fk_regra` int(11) NOT NULL;
-- @tipo tb_desconto_regra_produto|fk_produto|int(11)|NO|\N
ALTER TABLE `tb_desconto_regra_produto` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo tb_email_agendamento|pk_agendamento|int(11)|NO|\N
ALTER TABLE `tb_email_agendamento` MODIFY COLUMN `pk_agendamento` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_email_agendamento|fk_contacto|int(11)|NO|\N
ALTER TABLE `tb_email_agendamento` MODIFY COLUMN `fk_contacto` int(11) NOT NULL;
-- @tipo tb_email_agendamento|hora|char(5)|NO|\N
ALTER TABLE `tb_email_agendamento` MODIFY COLUMN `hora` char(5) NOT NULL;
-- @tipo tb_email_agendamento|dias|char(7)|NO|1111111
ALTER TABLE `tb_email_agendamento` MODIFY COLUMN `dias` char(7) NOT NULL DEFAULT '1111111';
-- @tipo tb_email_agendamento|relatorios|varchar(255)|NO|\N
ALTER TABLE `tb_email_agendamento` MODIFY COLUMN `relatorios` varchar(255) NOT NULL;
-- @tipo tb_email_agendamento|activo|tinyint(1)|NO|1
ALTER TABLE `tb_email_agendamento` MODIFY COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_email_agendamento|ultimo_envio|datetime|YES|\N
ALTER TABLE `tb_email_agendamento` MODIFY COLUMN `ultimo_envio` datetime DEFAULT NULL;
-- @tipo tb_email_config|chave|varchar(60)|NO|\N
ALTER TABLE `tb_email_config` MODIFY COLUMN `chave` varchar(60) NOT NULL;
-- @tipo tb_email_config|valor|text|YES|\N
ALTER TABLE `tb_email_config` MODIFY COLUMN `valor` text;
-- @tipo tb_email_contacto|pk_contacto|int(11)|NO|\N
ALTER TABLE `tb_email_contacto` MODIFY COLUMN `pk_contacto` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_email_contacto|nome|varchar(120)|NO|\N
ALTER TABLE `tb_email_contacto` MODIFY COLUMN `nome` varchar(120) NOT NULL;
-- @tipo tb_email_contacto|cargo|varchar(80)|YES|\N
ALTER TABLE `tb_email_contacto` MODIFY COLUMN `cargo` varchar(80) DEFAULT NULL;
-- @tipo tb_email_contacto|email|varchar(150)|NO|\N
ALTER TABLE `tb_email_contacto` MODIFY COLUMN `email` varchar(150) NOT NULL;
-- @tipo tb_email_contacto|activo|tinyint(1)|NO|1
ALTER TABLE `tb_email_contacto` MODIFY COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_email_contacto|data_registo|datetime|YES|\N
ALTER TABLE `tb_email_contacto` MODIFY COLUMN `data_registo` datetime DEFAULT NULL;
-- @tipo tb_email_contacto|recebe_fecho|tinyint(1)|NO|1
ALTER TABLE `tb_email_contacto` MODIFY COLUMN `recebe_fecho` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_email_envio|pk_envio|int(11)|NO|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `pk_envio` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_email_envio|data_envio|datetime|NO|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `data_envio` datetime NOT NULL;
-- @tipo tb_email_envio|fk_contacto|int(11)|YES|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `fk_contacto` int(11) DEFAULT NULL;
-- @tipo tb_email_envio|nome|varchar(120)|YES|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `nome` varchar(120) DEFAULT NULL;
-- @tipo tb_email_envio|email|varchar(150)|YES|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `email` varchar(150) DEFAULT NULL;
-- @tipo tb_email_envio|relatorio|varchar(80)|YES|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `relatorio` varchar(80) DEFAULT NULL;
-- @tipo tb_email_envio|modo|varchar(10)|NO|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `modo` varchar(10) NOT NULL;
-- @tipo tb_email_envio|estado|varchar(10)|NO|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `estado` varchar(10) NOT NULL;
-- @tipo tb_email_envio|detalhe|varchar(500)|YES|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `detalhe` varchar(500) DEFAULT NULL;
-- @tipo tb_email_envio|fk_usuario|int(11)|YES|\N
ALTER TABLE `tb_email_envio` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo tb_encomenda|idEncomenda|bigint(20) unsigned|NO|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `idEncomenda` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_encomenda|data_encomenda|datetime|NO|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `data_encomenda` datetime NOT NULL;
-- @tipo tb_encomenda|data_entrega_prevista|date|NO|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `data_entrega_prevista` date NOT NULL;
-- @tipo tb_encomenda|idCliente|bigint(20) unsigned|NO|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `idCliente` bigint(20) unsigned NOT NULL;
-- @tipo tb_encomenda|total_encomenda|varchar(45)|NO|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `total_encomenda` varchar(45) NOT NULL;
-- @tipo tb_encomenda|status_entrega|tinyint(1)|YES|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `status_entrega` tinyint(1) DEFAULT NULL;
-- @tipo tb_encomenda|obs|varchar(45)|NO|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `obs` varchar(45) NOT NULL;
-- @tipo tb_encomenda|idUsuario|int(11)|NO|\N
ALTER TABLE `tb_encomenda` MODIFY COLUMN `idUsuario` int(11) NOT NULL;
-- @tipo tb_entrada|idEntrada|int(10) unsigned|NO|\N
ALTER TABLE `tb_entrada` MODIFY COLUMN `idEntrada` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_entrada|data_entrada|date|NO|\N
ALTER TABLE `tb_entrada` MODIFY COLUMN `data_entrada` date NOT NULL;
-- @tipo tb_entrada|idProduto|int(11)|YES|\N
ALTER TABLE `tb_entrada` MODIFY COLUMN `idProduto` int(11) DEFAULT NULL;
-- @tipo tb_entrada|quantidade|double|YES|\N
ALTER TABLE `tb_entrada` MODIFY COLUMN `quantidade` double DEFAULT NULL;
-- @tipo tb_entrada|idUsuario|int(11)|NO|\N
ALTER TABLE `tb_entrada` MODIFY COLUMN `idUsuario` int(11) NOT NULL;
-- @tipo tb_entrada|idArmazemFK|int(10) unsigned|NO|1
ALTER TABLE `tb_entrada` MODIFY COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_entrada|status_eliminado|varchar(45)|YES|\N
ALTER TABLE `tb_entrada` MODIFY COLUMN `status_eliminado` varchar(45) DEFAULT NULL;
-- @tipo tb_entrada_vasilhame|pk_entrada_vasilhame|int(10)|NO|\N
ALTER TABLE `tb_entrada_vasilhame` MODIFY COLUMN `pk_entrada_vasilhame` int(10) NOT NULL AUTO_INCREMENT;
-- @tipo tb_entrada_vasilhame|data_entrada|date|YES|\N
ALTER TABLE `tb_entrada_vasilhame` MODIFY COLUMN `data_entrada` date DEFAULT NULL;
-- @tipo tb_entrada_vasilhame|hora_entrada|time|YES|\N
ALTER TABLE `tb_entrada_vasilhame` MODIFY COLUMN `hora_entrada` time DEFAULT NULL;
-- @tipo tb_entrada_vasilhame|fk_usuario|int(10)|YES|\N
ALTER TABLE `tb_entrada_vasilhame` MODIFY COLUMN `fk_usuario` int(10) DEFAULT NULL;
-- @tipo tb_entrada_vasilhame|fk_amazem|int(10) unsigned|YES|1
ALTER TABLE `tb_entrada_vasilhame` MODIFY COLUMN `fk_amazem` int(10) unsigned DEFAULT '1';
-- @tipo tb_especialidade|pk_especialidade|int(11)|NO|\N
ALTER TABLE `tb_especialidade` MODIFY COLUMN `pk_especialidade` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_especialidade|designacao|varchar(45)|NO|\N
ALTER TABLE `tb_especialidade` MODIFY COLUMN `designacao` varchar(45) NOT NULL;
-- @tipo tb_estado_civil|pk_estado_civil|int(11)|NO|\N
ALTER TABLE `tb_estado_civil` MODIFY COLUMN `pk_estado_civil` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_estado_civil|designacao|varchar(45)|YES|\N
ALTER TABLE `tb_estado_civil` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo tb_estorno|pk_estorno|int(11)|NO|\N
ALTER TABLE `tb_estorno` MODIFY COLUMN `pk_estorno` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_estorno|data_estorno|date|NO|\N
ALTER TABLE `tb_estorno` MODIFY COLUMN `data_estorno` date NOT NULL;
-- @tipo tb_estorno|fk_usuario|int(11)|NO|\N
ALTER TABLE `tb_estorno` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo tb_estorno|idArmazemFK|int(10) unsigned|NO|1
ALTER TABLE `tb_estorno` MODIFY COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_estorno|hora_estorno|time|NO|\N
ALTER TABLE `tb_estorno` MODIFY COLUMN `hora_estorno` time NOT NULL;
-- @tipo tb_estorno|status_eliminado|varchar(45)|NO|\N
ALTER TABLE `tb_estorno` MODIFY COLUMN `status_eliminado` varchar(45) NOT NULL;
-- @tipo tb_estorno|obs|varchar(1000)|NO|\N
ALTER TABLE `tb_estorno` MODIFY COLUMN `obs` varchar(1000) NOT NULL;
-- @tipo tb_falta|idFaltaPK|int(11)|NO|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `idFaltaPK` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_falta|n_falta|double|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `n_falta` double DEFAULT NULL;
-- @tipo tb_falta|data|date|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo tb_falta|hora|time|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo tb_falta|descricao_falta|varchar(200)|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `descricao_falta` varchar(200) DEFAULT NULL;
-- @tipo tb_falta|idFuncionarioFK|int(11)|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `idFuncionarioFK` int(11) DEFAULT NULL;
-- @tipo tb_falta|justificada_injustificada|tinyint(4)|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `justificada_injustificada` tinyint(4) DEFAULT NULL;
-- @tipo tb_falta|descricao_justificativa|varchar(200)|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `descricao_justificativa` varchar(200) DEFAULT NULL;
-- @tipo tb_falta|data_justificativa|date|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `data_justificativa` date DEFAULT NULL;
-- @tipo tb_falta|fk_tipo_falta|int(11)|YES|\N
ALTER TABLE `tb_falta` MODIFY COLUMN `fk_tipo_falta` int(11) DEFAULT NULL;
-- @tipo tb_fecho_geral|pk_fecho_geral|int(11)|NO|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `pk_fecho_geral` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_fecho_geral|data_referencia|date|NO|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `data_referencia` date NOT NULL;
-- @tipo tb_fecho_geral|inicio|datetime|NO|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `inicio` datetime NOT NULL;
-- @tipo tb_fecho_geral|fim|datetime|NO|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `fim` datetime NOT NULL;
-- @tipo tb_fecho_geral|gerado_em|datetime|NO|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `gerado_em` datetime NOT NULL;
-- @tipo tb_fecho_geral|modo|varchar(20)|NO|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `modo` varchar(20) NOT NULL;
-- @tipo tb_fecho_geral|origem|varchar(120)|YES|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `origem` varchar(120) DEFAULT NULL;
-- @tipo tb_fecho_geral|fk_usuario|int(11)|YES|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo tb_fecho_geral|numero_fechos|int(11)|NO|0
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `numero_fechos` int(11) NOT NULL DEFAULT '0';
-- @tipo tb_fecho_geral|total|decimal(30,2)|NO|0.00
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `total` decimal(30,2) NOT NULL DEFAULT '0.00';
-- @tipo tb_fecho_geral|estado|varchar(20)|NO|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `estado` varchar(20) NOT NULL;
-- @tipo tb_fecho_geral|detalhe|varchar(1000)|YES|\N
ALTER TABLE `tb_fecho_geral` MODIFY COLUMN `detalhe` varchar(1000) DEFAULT NULL;
-- @tipo tb_fecho_geral_config|id|int(11)|NO|\N
ALTER TABLE `tb_fecho_geral_config` MODIFY COLUMN `id` int(11) NOT NULL;
-- @tipo tb_fecho_geral_config|hora|time|NO|08:00:00
ALTER TABLE `tb_fecho_geral_config` MODIFY COLUMN `hora` time NOT NULL DEFAULT '08:00:00';
-- @tipo tb_fecho_geral_config|activo|tinyint(1)|NO|1
ALTER TABLE `tb_fecho_geral_config` MODIFY COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_fecho_geral_config|imprimir|tinyint(1)|NO|1
ALTER TABLE `tb_fecho_geral_config` MODIFY COLUMN `imprimir` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_fecho_geral_config|enviar|tinyint(1)|NO|1
ALTER TABLE `tb_fecho_geral_config` MODIFY COLUMN `enviar` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_fecho_geral_config|hora_hoje|time|YES|\N
ALTER TABLE `tb_fecho_geral_config` MODIFY COLUMN `hora_hoje` time DEFAULT NULL;
-- @tipo tb_fecho_geral_config|data_hora_hoje|date|YES|\N
ALTER TABLE `tb_fecho_geral_config` MODIFY COLUMN `data_hora_hoje` date DEFAULT NULL;
-- @tipo tb_forma_pagamento|pk_forma_pagamento|int(10) unsigned|NO|\N
ALTER TABLE `tb_forma_pagamento` MODIFY COLUMN `pk_forma_pagamento` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_forma_pagamento|descricao|varchar(50)|NO|\N
ALTER TABLE `tb_forma_pagamento` MODIFY COLUMN `descricao` varchar(50) NOT NULL;
-- @tipo tb_fornecedor|codigo|int(11)|NO|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_fornecedor|nome|varchar(200)|YES|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `nome` varchar(200) DEFAULT NULL;
-- @tipo tb_fornecedor|telefone|varchar(200)|YES|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `telefone` varchar(200) DEFAULT NULL;
-- @tipo tb_fornecedor|email|varchar(150)|YES|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `email` varchar(150) DEFAULT NULL;
-- @tipo tb_fornecedor|site|varchar(45)|YES|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `site` varchar(45) DEFAULT NULL;
-- @tipo tb_fornecedor|endereco|varchar(200)|YES|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `endereco` varchar(200) DEFAULT NULL;
-- @tipo tb_fornecedor|nif|varchar(45)|YES|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `nif` varchar(45) DEFAULT NULL;
-- @tipo tb_fornecedor|fk_regime|int(11)|YES|\N
ALTER TABLE `tb_fornecedor` MODIFY COLUMN `fk_regime` int(11) DEFAULT NULL;
-- @tipo tb_funcao|pk_funcao|int(11)|NO|\N
ALTER TABLE `tb_funcao` MODIFY COLUMN `pk_funcao` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_funcao|designacao|varchar(45)|YES|\N
ALTER TABLE `tb_funcao` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|idFuncionario|int(11)|NO|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `idFuncionario` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_funcionario|numero_funcionario|varchar(100)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `numero_funcionario` varchar(100) DEFAULT NULL;
-- @tipo tb_funcionario|nome|varchar(45)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `nome` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|telefone|varchar(45)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `telefone` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|morada|varchar(45)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `morada` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|user_name|varchar(45)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `user_name` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|password|varchar(45)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `password` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|habilitacao_literaria|varchar(100)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `habilitacao_literaria` varchar(100) DEFAULT NULL;
-- @tipo tb_funcionario|dias_instituicao|varchar(100)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `dias_instituicao` varchar(100) DEFAULT NULL;
-- @tipo tb_funcionario|fk_funcao|int(11)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_funcao` int(11) DEFAULT NULL;
-- @tipo tb_funcionario|fk_departamento|int(11)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_departamento` int(11) DEFAULT NULL;
-- @tipo tb_funcionario|fk_grau_academico|int(11)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_grau_academico` int(11) DEFAULT NULL;
-- @tipo tb_funcionario|fk_especialidade|int(11)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_especialidade` int(11) DEFAULT NULL;
-- @tipo tb_funcionario|nif|varchar(100)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `nif` varchar(100) DEFAULT NULL;
-- @tipo tb_funcionario|data_nascimento|date|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `data_nascimento` date DEFAULT NULL;
-- @tipo tb_funcionario|docID|varchar(45)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `docID` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|ndocID|varchar(100)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `ndocID` varchar(100) DEFAULT NULL;
-- @tipo tb_funcionario|data_emissao_docID|date|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `data_emissao_docID` date DEFAULT NULL;
-- @tipo tb_funcionario|data_validade_docID|date|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `data_validade_docID` date DEFAULT NULL;
-- @tipo tb_funcionario|fk_estado_civil|int(11)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_estado_civil` int(11) DEFAULT NULL;
-- @tipo tb_funcionario|idStatusFK|int(11)|YES|1
ALTER TABLE `tb_funcionario` MODIFY COLUMN `idStatusFK` int(11) DEFAULT '1';
-- @tipo tb_funcionario|fkUsuario|int(11)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fkUsuario` int(11) DEFAULT NULL;
-- @tipo tb_funcionario|fk_modalidade|int(11)|NO|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_modalidade` int(11) NOT NULL;
-- @tipo tb_funcionario|fk_empresa|int(11)|NO|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_empresa` int(11) NOT NULL;
-- @tipo tb_funcionario|sexo|enum('Masculino','Feminino')|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `sexo` enum('Masculino','Feminino') DEFAULT NULL;
-- @tipo tb_funcionario|n_seguranca_social|varchar(100)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `n_seguranca_social` varchar(100) DEFAULT NULL;
-- @tipo tb_funcionario|desconto_seguranca_social|enum('Sim','Não')|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `desconto_seguranca_social` enum('Sim','Não') DEFAULT NULL;
-- @tipo tb_funcionario|data_inicio_contrato|date|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `data_inicio_contrato` date DEFAULT NULL;
-- @tipo tb_funcionario|data_fim_contrato|date|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `data_fim_contrato` date DEFAULT NULL;
-- @tipo tb_funcionario|telefone_1|varchar(50)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `telefone_1` varchar(50) DEFAULT NULL;
-- @tipo tb_funcionario|tipo_contrato|enum('Determinado','Indeterminado')|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `tipo_contrato` enum('Determinado','Indeterminado') DEFAULT NULL;
-- @tipo tb_funcionario|duracao_contrato|enum('1 Mes','3 Meses','6 Meses','9 Meses','12 Meses','Indeterminado')|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `duracao_contrato` enum('1 Mes','3 Meses','6 Meses','9 Meses','12 Meses','Indeterminado') DEFAULT NULL;
-- @tipo tb_funcionario|data_contrato|date|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `data_contrato` date DEFAULT NULL;
-- @tipo tb_funcionario|conta_fechada|tinyint(4)|YES|0
ALTER TABLE `tb_funcionario` MODIFY COLUMN `conta_fechada` tinyint(4) DEFAULT '0';
-- @tipo tb_funcionario|motivo_fecho|enum('Despediu-se','Foi Despedido','Contrato Terminado')|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `motivo_fecho` enum('Despediu-se','Foi Despedido','Contrato Terminado') DEFAULT NULL;
-- @tipo tb_funcionario|photo|longblob|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `photo` longblob;
-- @tipo tb_funcionario|telefone_2|varchar(50)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `telefone_2` varchar(50) DEFAULT NULL;
-- @tipo tb_funcionario|forma_pagamento|enum('Transferência','Depósito','Cash')|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `forma_pagamento` enum('Transferência','Depósito','Cash') DEFAULT NULL;
-- @tipo tb_funcionario|activo|int(11)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `activo` int(11) DEFAULT NULL;
-- @tipo tb_funcionario|data_validade_bi|date|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `data_validade_bi` date DEFAULT NULL;
-- @tipo tb_funcionario|nbi|varchar(45)|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `nbi` varchar(45) DEFAULT NULL;
-- @tipo tb_funcionario|fk_forma_pagamento|int(10) unsigned|YES|\N
ALTER TABLE `tb_funcionario` MODIFY COLUMN `fk_forma_pagamento` int(10) unsigned DEFAULT NULL;
-- @tipo tb_grau_academico|pk_grau_academico|int(11)|NO|\N
ALTER TABLE `tb_grau_academico` MODIFY COLUMN `pk_grau_academico` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_grau_academico|designacao|varchar(45)|YES|\N
ALTER TABLE `tb_grau_academico` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo tb_item_desconto_funcionario|idItemDescontoFuncionarioPK|int(11)|NO|\N
ALTER TABLE `tb_item_desconto_funcionario` MODIFY COLUMN `idItemDescontoFuncionarioPK` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_desconto_funcionario|valor_desconto|double|YES|\N
ALTER TABLE `tb_item_desconto_funcionario` MODIFY COLUMN `valor_desconto` double DEFAULT NULL;
-- @tipo tb_item_desconto_funcionario|idTipoDescontoFK|int(11)|YES|\N
ALTER TABLE `tb_item_desconto_funcionario` MODIFY COLUMN `idTipoDescontoFK` int(11) DEFAULT NULL;
-- @tipo tb_item_desconto_funcionario|idFuncionarioFK|int(11)|YES|\N
ALTER TABLE `tb_item_desconto_funcionario` MODIFY COLUMN `idFuncionarioFK` int(11) DEFAULT NULL;
-- @tipo tb_item_encomenda|idEncomenda|bigint(20) unsigned|NO|1
ALTER TABLE `tb_item_encomenda` MODIFY COLUMN `idEncomenda` bigint(20) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_item_encomenda|idProduto|int(11)|NO|\N
ALTER TABLE `tb_item_encomenda` MODIFY COLUMN `idProduto` int(11) NOT NULL;
-- @tipo tb_item_encomenda|total|double|NO|\N
ALTER TABLE `tb_item_encomenda` MODIFY COLUMN `total` double NOT NULL;
-- @tipo tb_item_encomenda|quantidade|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_encomenda` MODIFY COLUMN `quantidade` int(10) unsigned NOT NULL;
-- @tipo tb_item_encomenda|codigo|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_encomenda` MODIFY COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_entrada_vasilhame|pk_item_entrada_vasilhame|int(10)|NO|\N
ALTER TABLE `tb_item_entrada_vasilhame` MODIFY COLUMN `pk_item_entrada_vasilhame` int(10) NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_entrada_vasilhame|qtd|int(10)|NO|\N
ALTER TABLE `tb_item_entrada_vasilhame` MODIFY COLUMN `qtd` int(10) NOT NULL;
-- @tipo tb_item_entrada_vasilhame|fk_vasilhame|int(10)|NO|\N
ALTER TABLE `tb_item_entrada_vasilhame` MODIFY COLUMN `fk_vasilhame` int(10) NOT NULL;
-- @tipo tb_item_entrada_vasilhame|fk_entrada_vasilhame|int(10)|NO|\N
ALTER TABLE `tb_item_entrada_vasilhame` MODIFY COLUMN `fk_entrada_vasilhame` int(10) NOT NULL;
-- @tipo tb_item_entradas|id_item_entradas|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_entradas` MODIFY COLUMN `id_item_entradas` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_entradas|id_produto|int(10)|NO|\N
ALTER TABLE `tb_item_entradas` MODIFY COLUMN `id_produto` int(10) NOT NULL;
-- @tipo tb_item_entradas|quantidade|double|NO|\N
ALTER TABLE `tb_item_entradas` MODIFY COLUMN `quantidade` double NOT NULL;
-- @tipo tb_item_entradas|fk_entradas|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_entradas` MODIFY COLUMN `fk_entradas` int(10) unsigned NOT NULL;
-- @tipo tb_item_estorno|codigo|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_estorno` MODIFY COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_estorno|fk_estorno|int(11)|NO|\N
ALTER TABLE `tb_item_estorno` MODIFY COLUMN `fk_estorno` int(11) NOT NULL;
-- @tipo tb_item_estorno|fk_produtos|int(11)|YES|\N
ALTER TABLE `tb_item_estorno` MODIFY COLUMN `fk_produtos` int(11) DEFAULT NULL;
-- @tipo tb_item_estorno|quantidade|int(11)|NO|\N
ALTER TABLE `tb_item_estorno` MODIFY COLUMN `quantidade` int(11) NOT NULL;
-- @tipo tb_item_pedidos|pk_item_pedidos|int(11) unsigned|NO|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `pk_item_pedidos` int(11) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_pedidos|fk_lugares|int(11) unsigned|NO|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `fk_lugares` int(11) unsigned NOT NULL;
-- @tipo tb_item_pedidos|fk_produtos|int(11)|NO|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `fk_produtos` int(11) NOT NULL;
-- @tipo tb_item_pedidos|qtd|double unsigned|YES|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `qtd` double unsigned DEFAULT NULL;
-- @tipo tb_item_pedidos|fk_pedidos|int(11) unsigned|NO|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `fk_pedidos` int(11) unsigned NOT NULL;
-- @tipo tb_item_pedidos|status_convertido|tinyint(1) unsigned|YES|0
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `status_convertido` tinyint(1) unsigned DEFAULT '0' COMMENT 'verifica se a factura e convertida';
-- @tipo tb_item_pedidos|total_item|double|NO|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `total_item` double NOT NULL;
-- @tipo tb_item_pedidos|status_enviado|tinyint(1)|YES|0
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `status_enviado` tinyint(1) DEFAULT '0';
-- @tipo tb_item_pedidos|status_efectuado|tinyint(1)|YES|0
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `status_efectuado` tinyint(1) DEFAULT '0';
-- @tipo tb_item_pedidos|data_entrega|datetime|YES|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `data_entrega` datetime DEFAULT NULL;
-- @tipo tb_item_pedidos|obs|varchar(500)|YES|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `obs` varchar(500) DEFAULT NULL;
-- @tipo tb_item_pedidos|preco|double|YES|\N
ALTER TABLE `tb_item_pedidos` MODIFY COLUMN `preco` double DEFAULT NULL;
-- @tipo tb_item_permissao|idItemPermissao|bigint(20) unsigned|NO|\N
ALTER TABLE `tb_item_permissao` MODIFY COLUMN `idItemPermissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_permissao|idUsuario|int(11)|NO|\N
ALTER TABLE `tb_item_permissao` MODIFY COLUMN `idUsuario` int(11) NOT NULL;
-- @tipo tb_item_permissao|idPermissao|bigint(20) unsigned|NO|\N
ALTER TABLE `tb_item_permissao` MODIFY COLUMN `idPermissao` bigint(20) unsigned NOT NULL;
-- @tipo tb_item_permissao|status|varchar(45)|NO|false
ALTER TABLE `tb_item_permissao` MODIFY COLUMN `status` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo tb_item_permissao|modulo|varchar(45)|NO|1
ALTER TABLE `tb_item_permissao` MODIFY COLUMN `modulo` varchar(45) NOT NULL DEFAULT '1';
-- @tipo tb_item_pro_forma|pk_item_pro_forma|int(11)|NO|\N
ALTER TABLE `tb_item_pro_forma` MODIFY COLUMN `pk_item_pro_forma` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_pro_forma|qtd|int(11)|YES|\N
ALTER TABLE `tb_item_pro_forma` MODIFY COLUMN `qtd` int(11) DEFAULT NULL;
-- @tipo tb_item_pro_forma|fk_produto|int(11)|NO|\N
ALTER TABLE `tb_item_pro_forma` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo tb_item_pro_forma|fk_pro_forma|int(11)|NO|\N
ALTER TABLE `tb_item_pro_forma` MODIFY COLUMN `fk_pro_forma` int(11) NOT NULL;
-- @tipo tb_item_pro_forma|fk_preco|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_pro_forma` MODIFY COLUMN `fk_preco` int(10) unsigned NOT NULL;
-- @tipo tb_item_saida_vasilhame|pk_item_saida_vasilhame|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_saida_vasilhame` MODIFY COLUMN `pk_item_saida_vasilhame` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_saida_vasilhame|fk_vasihame|int(10) unsigned|YES|\N
ALTER TABLE `tb_item_saida_vasilhame` MODIFY COLUMN `fk_vasihame` int(10) unsigned DEFAULT NULL;
-- @tipo tb_item_saida_vasilhame|fk_saida_vazilhame|int(10) unsigned|YES|\N
ALTER TABLE `tb_item_saida_vasilhame` MODIFY COLUMN `fk_saida_vazilhame` int(10) unsigned DEFAULT NULL;
-- @tipo tb_item_saida_vasilhame|qtd|int(10) unsigned|YES|\N
ALTER TABLE `tb_item_saida_vasilhame` MODIFY COLUMN `qtd` int(10) unsigned DEFAULT NULL;
-- @tipo tb_item_saidas|codigo|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_saidas` MODIFY COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_saidas|fk_saidas_produtos|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_saidas` MODIFY COLUMN `fk_saidas_produtos` int(10) unsigned NOT NULL;
-- @tipo tb_item_saidas|fk_produtos|int(11)|NO|\N
ALTER TABLE `tb_item_saidas` MODIFY COLUMN `fk_produtos` int(11) NOT NULL;
-- @tipo tb_item_saidas|quantidade|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_saidas` MODIFY COLUMN `quantidade` int(10) unsigned NOT NULL;
-- @tipo tb_item_saidas|preco_compra|decimal(30,6)|YES|\N
ALTER TABLE `tb_item_saidas` MODIFY COLUMN `preco_compra` decimal(30,6) DEFAULT NULL;
-- @tipo tb_item_saidas|factor_conversao|double|YES|1
ALTER TABLE `tb_item_saidas` MODIFY COLUMN `factor_conversao` double DEFAULT '1';
-- @tipo tb_item_saidas|quantidade_retalho|double|YES|1
ALTER TABLE `tb_item_saidas` MODIFY COLUMN `quantidade_retalho` double DEFAULT '1';
-- @tipo tb_item_subsidios_funcionario|idItemSubsidiosFuncionario|int(11)|NO|\N
ALTER TABLE `tb_item_subsidios_funcionario` MODIFY COLUMN `idItemSubsidiosFuncionario` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_subsidios_funcionario|valor_subsidio|double|YES|\N
ALTER TABLE `tb_item_subsidios_funcionario` MODIFY COLUMN `valor_subsidio` double DEFAULT NULL;
-- @tipo tb_item_subsidios_funcionario|idSubsidioFK|int(11)|YES|\N
ALTER TABLE `tb_item_subsidios_funcionario` MODIFY COLUMN `idSubsidioFK` int(11) DEFAULT NULL;
-- @tipo tb_item_subsidios_funcionario|idFuncionarioFK|int(11)|YES|\N
ALTER TABLE `tb_item_subsidios_funcionario` MODIFY COLUMN `idFuncionarioFK` int(11) DEFAULT NULL;
-- @tipo tb_item_venda|codigo|int(10) unsigned|NO|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_item_venda|quantidade|double unsigned|NO|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `quantidade` double unsigned NOT NULL;
-- @tipo tb_item_venda|valor_iva|double|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `valor_iva` double DEFAULT NULL;
-- @tipo tb_item_venda|motivo_isensao|varchar(150)|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `motivo_isensao` varchar(150) DEFAULT NULL;
-- @tipo tb_item_venda|desconto|double|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `desconto` double DEFAULT NULL;
-- @tipo tb_item_venda|total|decimal(30,2) unsigned|NO|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `total` decimal(30,2) unsigned NOT NULL;
-- @tipo tb_item_venda|codigo_venda|int(11)|NO|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `codigo_venda` int(11) NOT NULL;
-- @tipo tb_item_venda|codigo_produto|int(11)|NO|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `codigo_produto` int(11) NOT NULL;
-- @tipo tb_item_venda|fk_preco|int(10) unsigned|NO|1
ALTER TABLE `tb_item_venda` MODIFY COLUMN `fk_preco` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_item_venda|codigo_isensao|varchar(45)|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `codigo_isensao` varchar(45) DEFAULT NULL;
-- @tipo tb_item_venda|fk_lugares|int(10) unsigned|YES|1
ALTER TABLE `tb_item_venda` MODIFY COLUMN `fk_lugares` int(10) unsigned DEFAULT '1';
-- @tipo tb_item_venda|fk_mesas|int(10) unsigned|YES|1
ALTER TABLE `tb_item_venda` MODIFY COLUMN `fk_mesas` int(10) unsigned DEFAULT '1';
-- @tipo tb_item_venda|data_servico|date|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `data_servico` date DEFAULT NULL;
-- @tipo tb_item_venda|valor_retencao|double|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `valor_retencao` double DEFAULT NULL;
-- @tipo tb_item_venda|obs|varchar(500)|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `obs` varchar(500) DEFAULT NULL;
-- @tipo tb_item_venda|data_entrega|datetime|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `data_entrega` datetime DEFAULT NULL;
-- @tipo tb_item_venda|status_entrega|tinyint(1)|YES|0
ALTER TABLE `tb_item_venda` MODIFY COLUMN `status_entrega` tinyint(1) DEFAULT '0';
-- @tipo tb_item_venda|posicao|int(10) unsigned|YES|0
ALTER TABLE `tb_item_venda` MODIFY COLUMN `posicao` int(10) unsigned DEFAULT '0';
-- @tipo tb_item_venda|designacao_item|varchar(500)|YES|\N
ALTER TABLE `tb_item_venda` MODIFY COLUMN `designacao_item` varchar(500) DEFAULT NULL;
-- @tipo tb_local|codigo|int(11)|NO|\N
ALTER TABLE `tb_local` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_local|designacao|varchar(45)|YES|\N
ALTER TABLE `tb_local` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo tb_lugares|pk_lugares|int(11) unsigned|NO|\N
ALTER TABLE `tb_lugares` MODIFY COLUMN `pk_lugares` int(11) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_lugares|designacao|varchar(45)|NO|\N
ALTER TABLE `tb_lugares` MODIFY COLUMN `designacao` varchar(45) NOT NULL;
-- @tipo tb_mes_rh|pk_mes_rh|int(11)|NO|\N
ALTER TABLE `tb_mes_rh` MODIFY COLUMN `pk_mes_rh` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_mes_rh|descricao|varchar(45)|YES|\N
ALTER TABLE `tb_mes_rh` MODIFY COLUMN `descricao` varchar(45) DEFAULT NULL;
-- @tipo tb_mesas|pk_mesas|int(11) unsigned|NO|\N
ALTER TABLE `tb_mesas` MODIFY COLUMN `pk_mesas` int(11) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_mesas|designacao|varchar(45)|NO|\N
ALTER TABLE `tb_mesas` MODIFY COLUMN `designacao` varchar(45) NOT NULL;
-- @tipo tb_municipio|idMunicipio|int(11)|NO|\N
ALTER TABLE `tb_municipio` MODIFY COLUMN `idMunicipio` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_municipio|descrisao|varchar(45)|YES|\N
ALTER TABLE `tb_municipio` MODIFY COLUMN `descrisao` varchar(45) DEFAULT NULL;
-- @tipo tb_municipio|idProvincia|int(11)|YES|\N
ALTER TABLE `tb_municipio` MODIFY COLUMN `idProvincia` int(11) DEFAULT NULL;
-- @tipo tb_operacao_sistema|pk_operacao_sistema|bigint(20)|NO|\N
ALTER TABLE `tb_operacao_sistema` MODIFY COLUMN `pk_operacao_sistema` bigint(20) NOT NULL AUTO_INCREMENT;
-- @tipo tb_operacao_sistema|data_abertura|date|YES|\N
ALTER TABLE `tb_operacao_sistema` MODIFY COLUMN `data_abertura` date DEFAULT NULL;
-- @tipo tb_operacao_sistema|hora_abertura|time|YES|\N
ALTER TABLE `tb_operacao_sistema` MODIFY COLUMN `hora_abertura` time DEFAULT NULL;
-- @tipo tb_operacao_sistema|data_feicho|date|YES|\N
ALTER TABLE `tb_operacao_sistema` MODIFY COLUMN `data_feicho` date DEFAULT NULL;
-- @tipo tb_operacao_sistema|hora_feicho|time|YES|\N
ALTER TABLE `tb_operacao_sistema` MODIFY COLUMN `hora_feicho` time DEFAULT NULL;
-- @tipo tb_operacao_sistema|fk_usuario|int(11)|YES|\N
ALTER TABLE `tb_operacao_sistema` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo tb_pagamento_credito|codigo|int(10) unsigned|NO|\N
ALTER TABLE `tb_pagamento_credito` MODIFY COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_pagamento_credito|data_pagamento|double|NO|\N
ALTER TABLE `tb_pagamento_credito` MODIFY COLUMN `data_pagamento` double NOT NULL;
-- @tipo tb_pagamento_credito|valor|double|NO|\N
ALTER TABLE `tb_pagamento_credito` MODIFY COLUMN `valor` double NOT NULL;
-- @tipo tb_pagamento_credito|codigo_venda|int(11)|NO|\N
ALTER TABLE `tb_pagamento_credito` MODIFY COLUMN `codigo_venda` int(11) NOT NULL;
-- @tipo tb_pais|idPais|int(11)|NO|\N
ALTER TABLE `tb_pais` MODIFY COLUMN `idPais` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_pais|descrisao|varchar(45)|YES|\N
ALTER TABLE `tb_pais` MODIFY COLUMN `descrisao` varchar(45) DEFAULT NULL;
-- @tipo tb_parametros|codigo|int(10) unsigned|NO|\N
ALTER TABLE `tb_parametros` MODIFY COLUMN `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_parametros|Designacao|varchar(45)|NO|\N
ALTER TABLE `tb_parametros` MODIFY COLUMN `Designacao` varchar(45) NOT NULL;
-- @tipo tb_pedido|pk_pedido|int(11) unsigned|NO|\N
ALTER TABLE `tb_pedido` MODIFY COLUMN `pk_pedido` int(11) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_pedido|data_pedido|date|NO|\N
ALTER TABLE `tb_pedido` MODIFY COLUMN `data_pedido` date NOT NULL;
-- @tipo tb_pedido|hora_pedido|time|NO|\N
ALTER TABLE `tb_pedido` MODIFY COLUMN `hora_pedido` time NOT NULL;
-- @tipo tb_pedido|fk_mesas|int(11) unsigned|YES|1
ALTER TABLE `tb_pedido` MODIFY COLUMN `fk_mesas` int(11) unsigned DEFAULT '1';
-- @tipo tb_pedido|status_pedido|tinyint(1)|NO|0
ALTER TABLE `tb_pedido` MODIFY COLUMN `status_pedido` tinyint(1) NOT NULL DEFAULT '0';
-- @tipo tb_pedido|facturado|enum('Espera','Processado')|YES|Espera
ALTER TABLE `tb_pedido` MODIFY COLUMN `facturado` enum('Espera','Processado') DEFAULT 'Espera';
-- @tipo tb_pedido|deposito|double|YES|0
ALTER TABLE `tb_pedido` MODIFY COLUMN `deposito` double DEFAULT '0';
-- @tipo tb_pedido|valor_em_falta|double|YES|0
ALTER TABLE `tb_pedido` MODIFY COLUMN `valor_em_falta` double DEFAULT '0';
-- @tipo tb_permissao|idPermissao|bigint(20) unsigned|NO|\N
ALTER TABLE `tb_permissao` MODIFY COLUMN `idPermissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_permissao|descricao|varchar(100)|NO|\N
ALTER TABLE `tb_permissao` MODIFY COLUMN `descricao` varchar(100) NOT NULL;
-- @tipo tb_preco|pk_preco|int(10) unsigned|NO|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `pk_preco` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_preco|data|date|NO|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `data` date NOT NULL;
-- @tipo tb_preco|hora|time|YES|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo tb_preco|preco_compra|decimal(30,6)|YES|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `preco_compra` decimal(30,6) DEFAULT NULL;
-- @tipo tb_preco|percentagem_ganho|decimal(30,6)|YES|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `percentagem_ganho` decimal(30,6) DEFAULT NULL;
-- @tipo tb_preco|fk_produto|int(11)|NO|1
ALTER TABLE `tb_preco` MODIFY COLUMN `fk_produto` int(11) NOT NULL DEFAULT '1';
-- @tipo tb_preco|fk_usuario|int(11)|NO|1
ALTER TABLE `tb_preco` MODIFY COLUMN `fk_usuario` int(11) NOT NULL DEFAULT '1';
-- @tipo tb_preco|preco_venda|decimal(30,6)|YES|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `preco_venda` decimal(30,6) DEFAULT NULL;
-- @tipo tb_preco|qtd_baixo|int(10) unsigned|NO|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `qtd_baixo` int(10) unsigned NOT NULL;
-- @tipo tb_preco|qtd_alto|int(10) unsigned|NO|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `qtd_alto` int(10) unsigned NOT NULL;
-- @tipo tb_preco|preco_anterior|double|YES|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `preco_anterior` double DEFAULT NULL;
-- @tipo tb_preco|retalho|tinyint(4)|YES|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `retalho` tinyint(4) DEFAULT NULL;
-- @tipo tb_preco|preco_medio|decimal(30,6)|YES|\N
ALTER TABLE `tb_preco` MODIFY COLUMN `preco_medio` decimal(30,6) DEFAULT NULL;
-- @tipo tb_pro_forma|pk_pro_forma|int(11)|NO|\N
ALTER TABLE `tb_pro_forma` MODIFY COLUMN `pk_pro_forma` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_pro_forma|data|date|YES|\N
ALTER TABLE `tb_pro_forma` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo tb_pro_forma|hora|time|YES|\N
ALTER TABLE `tb_pro_forma` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo tb_pro_forma|fk_cliente|int(11)|NO|\N
ALTER TABLE `tb_pro_forma` MODIFY COLUMN `fk_cliente` int(11) NOT NULL;
-- @tipo tb_pro_forma|fk_usuario|int(11)|NO|\N
ALTER TABLE `tb_pro_forma` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo tb_pro_forma|total|double|YES|\N
ALTER TABLE `tb_pro_forma` MODIFY COLUMN `total` double DEFAULT NULL;
-- @tipo tb_produto|codigo|int(11)|NO|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_produto|designacao|varchar(700)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `designacao` varchar(700) DEFAULT NULL;
-- @tipo tb_produto|preco|decimal(30,2)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `preco` decimal(30,2) DEFAULT NULL;
-- @tipo tb_produto|data_fabrico|date|NO|2014-01-01
ALTER TABLE `tb_produto` MODIFY COLUMN `data_fabrico` date NOT NULL DEFAULT '2014-01-01';
-- @tipo tb_produto|data_expiracao|date|NO|2014-01-01
ALTER TABLE `tb_produto` MODIFY COLUMN `data_expiracao` date NOT NULL DEFAULT '2014-01-01';
-- @tipo tb_produto|codBarra|varchar(200)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `codBarra` varchar(200) DEFAULT NULL;
-- @tipo tb_produto|status|varchar(10)|NO|false
ALTER TABLE `tb_produto` MODIFY COLUMN `status` varchar(10) NOT NULL DEFAULT 'false';
-- @tipo tb_produto|data_entrada|date|NO|2014-01-01
ALTER TABLE `tb_produto` MODIFY COLUMN `data_entrada` date NOT NULL DEFAULT '2014-01-01';
-- @tipo tb_produto|stocavel|varchar(45)|NO|true
ALTER TABLE `tb_produto` MODIFY COLUMN `stocavel` varchar(45) NOT NULL DEFAULT 'true';
-- @tipo tb_produto|preco_venda|double|YES|0
ALTER TABLE `tb_produto` MODIFY COLUMN `preco_venda` double DEFAULT '0';
-- @tipo tb_produto|percentagem_desconto|double|YES|0
ALTER TABLE `tb_produto` MODIFY COLUMN `percentagem_desconto` double DEFAULT '0';
-- @tipo tb_produto|quantidade_desconto|int(10) unsigned|YES|0
ALTER TABLE `tb_produto` MODIFY COLUMN `quantidade_desconto` int(10) unsigned DEFAULT '0';
-- @tipo tb_produto|codigo_manual|varchar(200)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `codigo_manual` varchar(200) DEFAULT NULL;
-- @tipo tb_produto|cod_unidade|int(11)|NO|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `cod_unidade` int(11) NOT NULL;
-- @tipo tb_produto|cod_local|int(11)|NO|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `cod_local` int(11) NOT NULL;
-- @tipo tb_produto|cod_fornecedores|int(11)|NO|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `cod_fornecedores` int(11) NOT NULL;
-- @tipo tb_produto|cod_Tipo_Produto|int(11)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `cod_Tipo_Produto` int(11) DEFAULT NULL;
-- @tipo tb_produto|fk_modelo|int(11)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `fk_modelo` int(11) DEFAULT NULL;
-- @tipo tb_produto|fk_grupo|int(11)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `fk_grupo` int(11) DEFAULT NULL;
-- @tipo tb_produto|photo|longblob|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `photo` longblob;
-- @tipo tb_produto|status_iva|varchar(45)|YES|true
ALTER TABLE `tb_produto` MODIFY COLUMN `status_iva` varchar(45) DEFAULT 'true';
-- @tipo tb_produto|cozinha|enum('Enviar Ticket','Nao Enviar Ticket','Enviar Sala')|YES|Nao Enviar Ticket
ALTER TABLE `tb_produto` MODIFY COLUMN `cozinha` enum('Enviar Ticket','Nao Enviar Ticket','Enviar Sala') DEFAULT 'Nao Enviar Ticket';
-- @tipo tb_produto|cod_pai|int(10) unsigned|YES|0
ALTER TABLE `tb_produto` MODIFY COLUMN `cod_pai` int(10) unsigned DEFAULT '0';
-- @tipo tb_produto|unidade_compra|double|YES|1
ALTER TABLE `tb_produto` MODIFY COLUMN `unidade_compra` double DEFAULT '1';
-- @tipo tb_produto|factor_conversao|double|YES|1
ALTER TABLE `tb_produto` MODIFY COLUMN `factor_conversao` double DEFAULT '1';
-- @tipo tb_produto|controla_lote|tinyint(1)|YES|1
ALTER TABLE `tb_produto` MODIFY COLUMN `controla_lote` tinyint(1) DEFAULT '1';
-- @tipo tb_produto|cod_user_create|int(10) unsigned|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `cod_user_create` int(10) unsigned DEFAULT NULL;
-- @tipo tb_produto|cod_user_update|int(10) unsigned|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `cod_user_update` int(10) unsigned DEFAULT NULL;
-- @tipo tb_produto|user_create|varchar(250)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `user_create` varchar(250) DEFAULT NULL;
-- @tipo tb_produto|user_update|varchar(250)|YES|\N
ALTER TABLE `tb_produto` MODIFY COLUMN `user_update` varchar(250) DEFAULT NULL;
-- @tipo tb_produto_pecas|pk_peca|int(11)|NO|\N
ALTER TABLE `tb_produto_pecas` MODIFY COLUMN `pk_peca` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_produto_pecas|fk_produto|int(11)|NO|\N
ALTER TABLE `tb_produto_pecas` MODIFY COLUMN `fk_produto` int(11) NOT NULL;
-- @tipo tb_produto_pecas|designacao|varchar(120)|NO|\N
ALTER TABLE `tb_produto_pecas` MODIFY COLUMN `designacao` varchar(120) NOT NULL;
-- @tipo tb_produto_pecas|quantidade|int(11)|NO|1
ALTER TABLE `tb_produto_pecas` MODIFY COLUMN `quantidade` int(11) NOT NULL DEFAULT '1';
-- @tipo tb_produto_pecas|ordem|int(11)|NO|0
ALTER TABLE `tb_produto_pecas` MODIFY COLUMN `ordem` int(11) NOT NULL DEFAULT '0';
-- @tipo tb_profissao|idProfissao|int(11)|NO|\N
ALTER TABLE `tb_profissao` MODIFY COLUMN `idProfissao` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_profissao|descricao|int(11)|YES|\N
ALTER TABLE `tb_profissao` MODIFY COLUMN `descricao` int(11) DEFAULT NULL;
-- @tipo tb_provincia|idProvincia|int(11)|NO|\N
ALTER TABLE `tb_provincia` MODIFY COLUMN `idProvincia` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_provincia|descrisao|varchar(45)|YES|\N
ALTER TABLE `tb_provincia` MODIFY COLUMN `descrisao` varchar(45) DEFAULT NULL;
-- @tipo tb_provincia|idPais|int(11)|YES|\N
ALTER TABLE `tb_provincia` MODIFY COLUMN `idPais` int(11) DEFAULT NULL;
-- @tipo tb_saida_vasilhame|pk_saida_vasilhame|int(10) unsigned|NO|\N
ALTER TABLE `tb_saida_vasilhame` MODIFY COLUMN `pk_saida_vasilhame` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_saida_vasilhame|data_saida|date|NO|\N
ALTER TABLE `tb_saida_vasilhame` MODIFY COLUMN `data_saida` date NOT NULL;
-- @tipo tb_saida_vasilhame|hora_saida|time|NO|\N
ALTER TABLE `tb_saida_vasilhame` MODIFY COLUMN `hora_saida` time NOT NULL;
-- @tipo tb_saida_vasilhame|fk_armazem|int(10) unsigned|NO|1
ALTER TABLE `tb_saida_vasilhame` MODIFY COLUMN `fk_armazem` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_saida_vasilhame|fk_usuario|int(10)|NO|\N
ALTER TABLE `tb_saida_vasilhame` MODIFY COLUMN `fk_usuario` int(10) NOT NULL;
-- @tipo tb_saida_vasilhame|nome_funcionario|varchar(45)|NO|\N
ALTER TABLE `tb_saida_vasilhame` MODIFY COLUMN `nome_funcionario` varchar(45) NOT NULL;
-- @tipo tb_saidas_produtos|pk_saidas_produtos|int(10) unsigned|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `pk_saidas_produtos` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_saidas_produtos|data_saida|date|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `data_saida` date NOT NULL;
-- @tipo tb_saidas_produtos|fk_usuario|int(11)|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo tb_saidas_produtos|idArmazemFK|int(10) unsigned|NO|1
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_saidas_produtos|hora_saida|time|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `hora_saida` time NOT NULL;
-- @tipo tb_saidas_produtos|status_eliminado|varchar(45)|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `status_eliminado` varchar(45) NOT NULL;
-- @tipo tb_saidas_produtos|obs|varchar(700)|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `obs` varchar(700) NOT NULL;
-- @tipo tb_saidas_produtos|nome_funcionario|varchar(45)|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `nome_funcionario` varchar(45) NOT NULL;
-- @tipo tb_saidas_produtos|documento|varchar(45)|NO|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `documento` varchar(45) NOT NULL;
-- @tipo tb_saidas_produtos|destino_id|int(10) unsigned|YES|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `destino_id` int(10) unsigned DEFAULT NULL;
-- @tipo tb_saidas_produtos|armazem_destino|varchar(45)|YES|\N
ALTER TABLE `tb_saidas_produtos` MODIFY COLUMN `armazem_destino` varchar(45) DEFAULT NULL;
-- @tipo tb_salario|idSalarioFK|int(11)|NO|\N
ALTER TABLE `tb_salario` MODIFY COLUMN `idSalarioFK` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_salario|valor_tempo|double|YES|\N
ALTER TABLE `tb_salario` MODIFY COLUMN `valor_tempo` double DEFAULT NULL;
-- @tipo tb_salario|idFuncionarioFK|int(11)|YES|\N
ALTER TABLE `tb_salario` MODIFY COLUMN `idFuncionarioFK` int(11) DEFAULT NULL;
-- @tipo tb_sexo|codigo|int(11)|NO|\N
ALTER TABLE `tb_sexo` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_sexo|descrisao|varchar(45)|YES|\N
ALTER TABLE `tb_sexo` MODIFY COLUMN `descrisao` varchar(45) DEFAULT NULL;
-- @tipo tb_sexo|designacao|varchar(45)|YES|\N
ALTER TABLE `tb_sexo` MODIFY COLUMN `designacao` varchar(45) DEFAULT NULL;
-- @tipo tb_status|idStatus|int(11)|NO|\N
ALTER TABLE `tb_status` MODIFY COLUMN `idStatus` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_status|descrisao|varchar(45)|YES|\N
ALTER TABLE `tb_status` MODIFY COLUMN `descrisao` varchar(45) DEFAULT NULL;
-- @tipo tb_stock|codigo|int(11)|NO|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_stock|cod_produto_codigo|int(11)|NO|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `cod_produto_codigo` int(11) NOT NULL;
-- @tipo tb_stock|dataEntrada|datetime|YES|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `dataEntrada` datetime DEFAULT NULL;
-- @tipo tb_stock|quantidade_existente|double|YES|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `quantidade_existente` double DEFAULT NULL;
-- @tipo tb_stock|status|varchar(45)|YES|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `status` varchar(45) DEFAULT NULL;
-- @tipo tb_stock|preco_venda|decimal(10,2)|NO|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `preco_venda` decimal(10,2) NOT NULL COMMENT 'preco venda local';
-- @tipo tb_stock|quant_critica|int(10) unsigned|NO|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `quant_critica` int(10) unsigned NOT NULL;
-- @tipo tb_stock|quant_baixa|int(10) unsigned|NO|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `quant_baixa` int(10) unsigned NOT NULL;
-- @tipo tb_stock|quantidade_antiga|int(10) unsigned|NO|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `quantidade_antiga` int(10) unsigned NOT NULL;
-- @tipo tb_stock|cod_armazem|int(10) unsigned|NO|1
ALTER TABLE `tb_stock` MODIFY COLUMN `cod_armazem` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_stock|preco_venda_grosso|decimal(10,2)|YES|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `preco_venda_grosso` decimal(10,2) DEFAULT NULL;
-- @tipo tb_stock|qtd_grosso|double unsigned|NO|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `qtd_grosso` double unsigned NOT NULL;
-- @tipo tb_stock|preco_venda_fabrica|decimal(10,2)|YES|\N
ALTER TABLE `tb_stock` MODIFY COLUMN `preco_venda_fabrica` decimal(10,2) DEFAULT NULL;
-- @tipo tb_stock_mirrow|codigo|int(11)|NO|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_stock_mirrow|cod_produto_codigo|int(11)|NO|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `cod_produto_codigo` int(11) NOT NULL;
-- @tipo tb_stock_mirrow|dataEntrada|datetime|YES|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `dataEntrada` datetime DEFAULT NULL;
-- @tipo tb_stock_mirrow|quantidade_existente|double|YES|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `quantidade_existente` double DEFAULT NULL;
-- @tipo tb_stock_mirrow|status|varchar(45)|YES|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `status` varchar(45) DEFAULT NULL;
-- @tipo tb_stock_mirrow|preco_venda|decimal(10,2)|NO|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `preco_venda` decimal(10,2) NOT NULL;
-- @tipo tb_stock_mirrow|quant_critica|int(10) unsigned|NO|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `quant_critica` int(10) unsigned NOT NULL;
-- @tipo tb_stock_mirrow|quant_baixa|int(10) unsigned|NO|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `quant_baixa` int(10) unsigned NOT NULL;
-- @tipo tb_stock_mirrow|quantidade_antiga|int(10) unsigned|NO|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `quantidade_antiga` int(10) unsigned NOT NULL;
-- @tipo tb_stock_mirrow|cod_armazem|int(10) unsigned|NO|1
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `cod_armazem` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_stock_mirrow|preco_venda_grosso|decimal(10,2)|NO|0.00
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `preco_venda_grosso` decimal(10,2) NOT NULL DEFAULT '0.00';
-- @tipo tb_stock_mirrow|qtd_grosso|int(10)|NO|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `qtd_grosso` int(10) NOT NULL;
-- @tipo tb_stock_mirrow|preco_venda_fabrica|decimal(10,2)|YES|0.00
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `preco_venda_fabrica` decimal(10,2) DEFAULT '0.00';
-- @tipo tb_stock_mirrow|data_feicho|date|YES|\N
ALTER TABLE `tb_stock_mirrow` MODIFY COLUMN `data_feicho` date DEFAULT NULL;
-- @tipo tb_subsidios|idSubsidios|int(11)|NO|\N
ALTER TABLE `tb_subsidios` MODIFY COLUMN `idSubsidios` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_subsidios|descricao|varchar(45)|YES|\N
ALTER TABLE `tb_subsidios` MODIFY COLUMN `descricao` varchar(45) DEFAULT NULL;
-- @tipo tb_subsidios|incidencia|tinyint(1)|YES|0
ALTER TABLE `tb_subsidios` MODIFY COLUMN `incidencia` tinyint(1) DEFAULT '0';
-- @tipo tb_subsidios|incidencia_inss|tinyint(4)|YES|1
ALTER TABLE `tb_subsidios` MODIFY COLUMN `incidencia_inss` tinyint(4) DEFAULT '1';
-- @tipo tb_tempo|idTempoPK|int(11)|NO|\N
ALTER TABLE `tb_tempo` MODIFY COLUMN `idTempoPK` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_tempo|tempo_dado|int(11)|YES|\N
ALTER TABLE `tb_tempo` MODIFY COLUMN `tempo_dado` int(11) DEFAULT NULL;
-- @tipo tb_tempo|data|date|YES|\N
ALTER TABLE `tb_tempo` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo tb_tempo|hora|time|YES|\N
ALTER TABLE `tb_tempo` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo tb_tempo|idFuncionarioFK|int(11)|YES|\N
ALTER TABLE `tb_tempo` MODIFY COLUMN `idFuncionarioFK` int(11) DEFAULT NULL;
-- @tipo tb_tipo_produto|codigo|int(11)|NO|\N
ALTER TABLE `tb_tipo_produto` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_tipo_produto|designacao|varchar(300)|YES|\N
ALTER TABLE `tb_tipo_produto` MODIFY COLUMN `designacao` varchar(300) DEFAULT NULL;
-- @tipo tb_tipo_produto|fk_familia|int(11)|NO|\N
ALTER TABLE `tb_tipo_produto` MODIFY COLUMN `fk_familia` int(11) NOT NULL;
-- @tipo tb_tipo_usuario|idTipoUsuario|int(10) unsigned|NO|\N
ALTER TABLE `tb_tipo_usuario` MODIFY COLUMN `idTipoUsuario` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_tipo_usuario|descricao|varchar(45)|NO|\N
ALTER TABLE `tb_tipo_usuario` MODIFY COLUMN `descricao` varchar(45) NOT NULL;
-- @tipo tb_usuario|codigo|int(11)|NO|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_usuario|nome|varchar(45)|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `nome` varchar(45) DEFAULT NULL;
-- @tipo tb_usuario|senha|varchar(45)|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `senha` varchar(45) DEFAULT NULL;
-- @tipo tb_usuario|status|varchar(45)|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `status` varchar(45) DEFAULT NULL;
-- @tipo tb_usuario|dataNascimento|date|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `dataNascimento` date DEFAULT NULL;
-- @tipo tb_usuario|telefone|varchar(45)|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `telefone` varchar(45) DEFAULT NULL;
-- @tipo tb_usuario|email|varchar(45)|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `email` varchar(45) DEFAULT NULL;
-- @tipo tb_usuario|endereco|varchar(45)|NO|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `endereco` varchar(45) NOT NULL;
-- @tipo tb_usuario|codigo_sexo|int(11)|NO|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `codigo_sexo` int(11) NOT NULL;
-- @tipo tb_usuario|userName|varchar(45)|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `userName` varchar(45) DEFAULT NULL;
-- @tipo tb_usuario|idTipoUsuario|int(10) unsigned|NO|1
ALTER TABLE `tb_usuario` MODIFY COLUMN `idTipoUsuario` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_usuario|sobreNome|varchar(50)|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `sobreNome` varchar(50) DEFAULT NULL;
-- @tipo tb_usuario|idStatus|int(11)|YES|1
ALTER TABLE `tb_usuario` MODIFY COLUMN `idStatus` int(11) DEFAULT '1';
-- @tipo tb_usuario|dataUltimoAcesso|datetime|YES|\N
ALTER TABLE `tb_usuario` MODIFY COLUMN `dataUltimoAcesso` datetime DEFAULT NULL;
-- @tipo tb_validade|pk_validade|int(10) unsigned|NO|\N
ALTER TABLE `tb_validade` MODIFY COLUMN `pk_validade` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tb_validade|data_inicio|date|NO|\N
ALTER TABLE `tb_validade` MODIFY COLUMN `data_inicio` date NOT NULL;
-- @tipo tb_validade|data_fim|date|NO|\N
ALTER TABLE `tb_validade` MODIFY COLUMN `data_fim` date NOT NULL;
-- @tipo tb_vasilhame|pk_vasilhame|int(10)|NO|\N
ALTER TABLE `tb_vasilhame` MODIFY COLUMN `pk_vasilhame` int(10) NOT NULL AUTO_INCREMENT;
-- @tipo tb_vasilhame|descricao|varchar(45)|YES|\N
ALTER TABLE `tb_vasilhame` MODIFY COLUMN `descricao` varchar(45) DEFAULT NULL;
-- @tipo tb_vasilhame|qtd_existente|double|YES|\N
ALTER TABLE `tb_vasilhame` MODIFY COLUMN `qtd_existente` double DEFAULT NULL;
-- @tipo tb_vasilhame|fk_produto|int(11)|YES|\N
ALTER TABLE `tb_vasilhame` MODIFY COLUMN `fk_produto` int(11) DEFAULT NULL;
-- @tipo tb_vasilhame|fk_armazem|int(10) unsigned|YES|1
ALTER TABLE `tb_vasilhame` MODIFY COLUMN `fk_armazem` int(10) unsigned DEFAULT '1';
-- @tipo tb_venda|codigo|int(11)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `codigo` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_venda|dataVenda|datetime|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `dataVenda` datetime DEFAULT NULL;
-- @tipo tb_venda|total_venda|decimal(30,2)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `total_venda` decimal(30,2) NOT NULL;
-- @tipo tb_venda|performance|varchar(45)|NO|false
ALTER TABLE `tb_venda` MODIFY COLUMN `performance` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo tb_venda|credito|varchar(45)|NO|false
ALTER TABLE `tb_venda` MODIFY COLUMN `credito` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo tb_venda|valor_entregue|decimal(30,2)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `valor_entregue` decimal(30,2) NOT NULL;
-- @tipo tb_venda|troco|decimal(30,2)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `troco` decimal(30,2) NOT NULL;
-- @tipo tb_venda|hora|time|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo tb_venda|nome_cliente|varchar(200)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `nome_cliente` varchar(200) NOT NULL;
-- @tipo tb_venda|status_eliminado|varchar(45)|NO|false
ALTER TABLE `tb_venda` MODIFY COLUMN `status_eliminado` varchar(45) NOT NULL DEFAULT 'false';
-- @tipo tb_venda|desconto_total|decimal(30,2)|YES|0.00
ALTER TABLE `tb_venda` MODIFY COLUMN `desconto_total` decimal(30,2) DEFAULT '0.00' COMMENT 'Total Geral dos Desconto (desconto comercial + desconto financeiro)';
-- @tipo tb_venda|total_iva|decimal(30,2)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `total_iva` decimal(30,2) DEFAULT NULL COMMENT 'Total dos impostos (IVA)';
-- @tipo tb_venda|total_geral|decimal(30,2)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `total_geral` decimal(30,2) NOT NULL;
-- @tipo tb_venda|cod_fact|varchar(100)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `cod_fact` varchar(100) DEFAULT NULL;
-- @tipo tb_venda|assinatura|varchar(100)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `assinatura` varchar(100) DEFAULT NULL;
-- @tipo tb_venda|hash_cod|varchar(1000)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `hash_cod` varchar(1000) DEFAULT NULL;
-- @tipo tb_venda|obs|varchar(700)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `obs` varchar(700) DEFAULT NULL;
-- @tipo tb_venda|ref_cod_fact|varchar(100)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `ref_cod_fact` varchar(100) DEFAULT NULL;
-- @tipo tb_venda|total_por_extenso|varchar(200)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `total_por_extenso` varchar(200) DEFAULT NULL;
-- @tipo tb_venda|status_recibo|tinyint(4)|YES|0
ALTER TABLE `tb_venda` MODIFY COLUMN `status_recibo` tinyint(4) DEFAULT '0';
-- @tipo tb_venda|desconto_comercial|decimal(30,2)|YES|0.00
ALTER TABLE `tb_venda` MODIFY COLUMN `desconto_comercial` decimal(30,2) DEFAULT '0.00';
-- @tipo tb_venda|desconto_financeiro|decimal(30,2)|YES|0.00
ALTER TABLE `tb_venda` MODIFY COLUMN `desconto_financeiro` decimal(30,2) DEFAULT '0.00';
-- @tipo tb_venda|total_incidencia|decimal(30,2)|YES|0.00
ALTER TABLE `tb_venda` MODIFY COLUMN `total_incidencia` decimal(30,2) DEFAULT '0.00';
-- @tipo tb_venda|local_carga|varchar(75)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `local_carga` varchar(75) DEFAULT NULL;
-- @tipo tb_venda|local_descarga|varchar(75)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `local_descarga` varchar(75) DEFAULT NULL;
-- @tipo tb_venda|idBanco|int(11)|YES|1
ALTER TABLE `tb_venda` MODIFY COLUMN `idBanco` int(11) DEFAULT '1';
-- @tipo tb_venda|codigo_usuario|int(11)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `codigo_usuario` int(11) NOT NULL;
-- @tipo tb_venda|codigo_cliente|int(11)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `codigo_cliente` int(11) NOT NULL;
-- @tipo tb_venda|idArmazemFK|int(10) unsigned|NO|1
ALTER TABLE `tb_venda` MODIFY COLUMN `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1';
-- @tipo tb_venda|fk_documento|int(11)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `fk_documento` int(11) NOT NULL;
-- @tipo tb_venda|fk_ano_economico|int(11)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `fk_ano_economico` int(11) NOT NULL;
-- @tipo tb_venda|fk_cambio|int(11)|NO|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `fk_cambio` int(11) NOT NULL;
-- @tipo tb_venda|dataVencimento|date|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `dataVencimento` date DEFAULT NULL;
-- @tipo tb_venda|cliente_nif|varchar(75)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `cliente_nif` varchar(75) DEFAULT NULL;
-- @tipo tb_venda|total_incidencia_isento|decimal(30,2)|YES|0.00
ALTER TABLE `tb_venda` MODIFY COLUMN `total_incidencia_isento` decimal(30,2) DEFAULT '0.00';
-- @tipo tb_venda|ref_data_fact|datetime|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `ref_data_fact` datetime DEFAULT NULL;
-- @tipo tb_venda|cont|int(11)|YES|0
ALTER TABLE `tb_venda` MODIFY COLUMN `cont` int(11) DEFAULT '0';
-- @tipo tb_venda|nome_consumidor_final|varchar(100)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `nome_consumidor_final` varchar(100) DEFAULT NULL;
-- @tipo tb_venda|referencia|varchar(1000)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `referencia` varchar(1000) DEFAULT NULL;
-- @tipo tb_venda|matricula|varchar(45)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `matricula` varchar(45) DEFAULT NULL;
-- @tipo tb_venda|modelo|varchar(45)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `modelo` varchar(45) DEFAULT NULL;
-- @tipo tb_venda|num_chassi|varchar(45)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `num_chassi` varchar(45) DEFAULT NULL;
-- @tipo tb_venda|num_motor|varchar(45)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `num_motor` varchar(45) DEFAULT NULL;
-- @tipo tb_venda|kilometro|varchar(45)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `kilometro` varchar(45) DEFAULT NULL;
-- @tipo tb_venda|nome_motorista|varchar(100)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `nome_motorista` varchar(100) DEFAULT NULL;
-- @tipo tb_venda|marca_carro|varchar(75)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `marca_carro` varchar(75) DEFAULT NULL;
-- @tipo tb_venda|cor_carro|varchar(75)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `cor_carro` varchar(75) DEFAULT NULL;
-- @tipo tb_venda|n_doc_motorista|varchar(700)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `n_doc_motorista` varchar(700) DEFAULT NULL;
-- @tipo tb_venda|total_retencao|decimal(30,2)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `total_retencao` decimal(30,2) DEFAULT NULL;
-- @tipo tb_venda|gorjeta|decimal(30,2)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `gorjeta` decimal(30,2) DEFAULT NULL;
-- @tipo tb_venda|requestID|varchar(45)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `requestID` varchar(45) DEFAULT NULL;
-- @tipo tb_venda|estado|enum('V','I','P')|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `estado` enum('V','I','P') DEFAULT NULL;
-- @tipo tb_venda|submissionUUID|varchar(1000)|YES|\N
ALTER TABLE `tb_venda` MODIFY COLUMN `submissionUUID` varchar(1000) DEFAULT NULL;
-- @tipo tb_venda|status_convertido_consulta|tinyint(1)|YES|0
ALTER TABLE `tb_venda` MODIFY COLUMN `status_convertido_consulta` tinyint(1) DEFAULT '0';
-- @tipo tb_whatsapp_agendamento|pk_agendamento|int(11)|NO|\N
ALTER TABLE `tb_whatsapp_agendamento` MODIFY COLUMN `pk_agendamento` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_whatsapp_agendamento|fk_contacto|int(11)|NO|\N
ALTER TABLE `tb_whatsapp_agendamento` MODIFY COLUMN `fk_contacto` int(11) NOT NULL;
-- @tipo tb_whatsapp_agendamento|hora|char(5)|NO|\N
ALTER TABLE `tb_whatsapp_agendamento` MODIFY COLUMN `hora` char(5) NOT NULL;
-- @tipo tb_whatsapp_agendamento|dias|char(7)|NO|1111111
ALTER TABLE `tb_whatsapp_agendamento` MODIFY COLUMN `dias` char(7) NOT NULL DEFAULT '1111111';
-- @tipo tb_whatsapp_agendamento|relatorios|varchar(255)|NO|\N
ALTER TABLE `tb_whatsapp_agendamento` MODIFY COLUMN `relatorios` varchar(255) NOT NULL;
-- @tipo tb_whatsapp_agendamento|activo|tinyint(1)|NO|1
ALTER TABLE `tb_whatsapp_agendamento` MODIFY COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_whatsapp_agendamento|ultimo_envio|datetime|YES|\N
ALTER TABLE `tb_whatsapp_agendamento` MODIFY COLUMN `ultimo_envio` datetime DEFAULT NULL;
-- @tipo tb_whatsapp_config|chave|varchar(60)|NO|\N
ALTER TABLE `tb_whatsapp_config` MODIFY COLUMN `chave` varchar(60) NOT NULL;
-- @tipo tb_whatsapp_config|valor|text|YES|\N
ALTER TABLE `tb_whatsapp_config` MODIFY COLUMN `valor` text;
-- @tipo tb_whatsapp_contacto|pk_contacto|int(11)|NO|\N
ALTER TABLE `tb_whatsapp_contacto` MODIFY COLUMN `pk_contacto` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_whatsapp_contacto|nome|varchar(120)|NO|\N
ALTER TABLE `tb_whatsapp_contacto` MODIFY COLUMN `nome` varchar(120) NOT NULL;
-- @tipo tb_whatsapp_contacto|cargo|varchar(80)|YES|\N
ALTER TABLE `tb_whatsapp_contacto` MODIFY COLUMN `cargo` varchar(80) DEFAULT NULL;
-- @tipo tb_whatsapp_contacto|numero|varchar(20)|NO|\N
ALTER TABLE `tb_whatsapp_contacto` MODIFY COLUMN `numero` varchar(20) NOT NULL;
-- @tipo tb_whatsapp_contacto|activo|tinyint(1)|NO|1
ALTER TABLE `tb_whatsapp_contacto` MODIFY COLUMN `activo` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_whatsapp_contacto|data_registo|datetime|YES|\N
ALTER TABLE `tb_whatsapp_contacto` MODIFY COLUMN `data_registo` datetime DEFAULT NULL;
-- @tipo tb_whatsapp_contacto|recebe_fecho|tinyint(1)|NO|1
ALTER TABLE `tb_whatsapp_contacto` MODIFY COLUMN `recebe_fecho` tinyint(1) NOT NULL DEFAULT '1';
-- @tipo tb_whatsapp_envio|pk_envio|int(11)|NO|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `pk_envio` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo tb_whatsapp_envio|data_envio|datetime|NO|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `data_envio` datetime NOT NULL;
-- @tipo tb_whatsapp_envio|fk_contacto|int(11)|YES|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `fk_contacto` int(11) DEFAULT NULL;
-- @tipo tb_whatsapp_envio|nome|varchar(120)|YES|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `nome` varchar(120) DEFAULT NULL;
-- @tipo tb_whatsapp_envio|numero|varchar(20)|YES|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `numero` varchar(20) DEFAULT NULL;
-- @tipo tb_whatsapp_envio|relatorio|varchar(80)|YES|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `relatorio` varchar(80) DEFAULT NULL;
-- @tipo tb_whatsapp_envio|modo|varchar(10)|NO|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `modo` varchar(10) NOT NULL;
-- @tipo tb_whatsapp_envio|estado|varchar(10)|NO|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `estado` varchar(10) NOT NULL;
-- @tipo tb_whatsapp_envio|detalhe|varchar(500)|YES|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `detalhe` varchar(500) DEFAULT NULL;
-- @tipo tb_whatsapp_envio|fk_usuario|int(11)|YES|\N
ALTER TABLE `tb_whatsapp_envio` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo tipo_conta|pk_tipo_conta|int(10) unsigned|NO|\N
ALTER TABLE `tipo_conta` MODIFY COLUMN `pk_tipo_conta` int(10) unsigned NOT NULL AUTO_INCREMENT;
-- @tipo tipo_conta|designacao|varchar(75)|NO|\N
ALTER TABLE `tipo_conta` MODIFY COLUMN `designacao` varchar(75) NOT NULL;
-- @tipo transferencia_armazem|pk_transferencia_armazem|int(11)|NO|\N
ALTER TABLE `transferencia_armazem` MODIFY COLUMN `pk_transferencia_armazem` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo transferencia_armazem|data_hora|datetime|YES|\N
ALTER TABLE `transferencia_armazem` MODIFY COLUMN `data_hora` datetime DEFAULT NULL;
-- @tipo transferencia_armazem|fk_usuario|int(11)|YES|\N
ALTER TABLE `transferencia_armazem` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo transferencia_armazem|nome_usuario|varchar(200)|YES|\N
ALTER TABLE `transferencia_armazem` MODIFY COLUMN `nome_usuario` varchar(200) DEFAULT NULL;
-- @tipo transferencia_bancaria|pk_transferencia|int(11)|NO|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `pk_transferencia` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo transferencia_bancaria|data|date|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo transferencia_bancaria|hora|time|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `hora` time DEFAULT NULL;
-- @tipo transferencia_bancaria|fk_banco_origem|int(11)|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `fk_banco_origem` int(11) DEFAULT NULL;
-- @tipo transferencia_bancaria|fk_banco_destino|int(11)|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `fk_banco_destino` int(11) DEFAULT NULL;
-- @tipo transferencia_bancaria|valor|double|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `valor` double DEFAULT NULL;
-- @tipo transferencia_bancaria|fk_usuario|int(11)|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `fk_usuario` int(11) DEFAULT NULL;
-- @tipo transferencia_bancaria|descricao|varchar(900)|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `descricao` varchar(900) DEFAULT NULL;
-- @tipo transferencia_bancaria|nborderaux|varchar(45)|YES|\N
ALTER TABLE `transferencia_bancaria` MODIFY COLUMN `nborderaux` varchar(45) DEFAULT NULL;
-- @tipo turno|pk_turno|int(11)|NO|\N
ALTER TABLE `turno` MODIFY COLUMN `pk_turno` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo turno|data|date|YES|\N
ALTER TABLE `turno` MODIFY COLUMN `data` date DEFAULT NULL;
-- @tipo turno|hora_abertura|time|YES|\N
ALTER TABLE `turno` MODIFY COLUMN `hora_abertura` time DEFAULT NULL;
-- @tipo turno|hora_fecho|time|YES|\N
ALTER TABLE `turno` MODIFY COLUMN `hora_fecho` time DEFAULT NULL;
-- @tipo turno|turno|varchar(45)|YES|\N
ALTER TABLE `turno` MODIFY COLUMN `turno` varchar(45) DEFAULT NULL;
-- @tipo turno|fk_usuario|int(11)|NO|\N
ALTER TABLE `turno` MODIFY COLUMN `fk_usuario` int(11) NOT NULL;
-- @tipo unidade|pk_unidade|int(11)|NO|\N
ALTER TABLE `unidade` MODIFY COLUMN `pk_unidade` int(11) NOT NULL AUTO_INCREMENT;
-- @tipo unidade|descricao|varchar(45)|YES|\N
ALTER TABLE `unidade` MODIFY COLUMN `descricao` varchar(45) DEFAULT NULL;
-- @tipo unidade|abreviacao|varchar(45)|YES|\N
ALTER TABLE `unidade` MODIFY COLUMN `abreviacao` varchar(45) DEFAULT NULL;

-- ---------------------------------------------------------------------
-- 3. Tabelas novas
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `accesso_armazem` (
  `pk_accesso_armazem` int(11) NOT NULL AUTO_INCREMENT,
  `fk_usuario` int(11) NOT NULL,
  `fk_armazem` int(10) unsigned NOT NULL,
  `data_time` datetime DEFAULT NULL,
  PRIMARY KEY (`pk_accesso_armazem`),
  KEY `fk_accesso_armazem_tb_usuario1_idx` (`fk_usuario`),
  KEY `fk_accesso_armazem_tb_armazem1_idx` (`fk_armazem`),
  CONSTRAINT `fk_accesso_armazem_tb_armazem1` FOREIGN KEY (`fk_armazem`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_accesso_armazem_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `acerto_stock` (
  `pk_acerto_stock` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `data_hora` datetime NOT NULL,
  `cod_produto` int(10) unsigned NOT NULL,
  `designacao_produto` varchar(150) NOT NULL,
  `cod_usuario` int(10) unsigned NOT NULL,
  `nome_usuario` varchar(100) NOT NULL,
  `qtd_anterior` double NOT NULL,
  `qtd_acerto` double NOT NULL,
  `qtd_depois` double NOT NULL,
  `cod_armazem` int(10) unsigned NOT NULL,
  `designcao_armazem` varchar(100) NOT NULL,
  `motivo_acerto` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`pk_acerto_stock`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `agregado_familiar` (
  `pk_agregado_familiar` int(11) NOT NULL AUTO_INCREMENT,
  `nome_filho` varchar(100) DEFAULT NULL,
  `data_nascimento` date DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `fk_funcionario` int(11) NOT NULL,
  PRIMARY KEY (`pk_agregado_familiar`),
  KEY `fk_agregado_familiar_tb_funcionario1_idx` (`fk_funcionario`),
  CONSTRAINT `fk_agregado_familiar_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `amortizacao` (
  `pk_amortizacao` int(11) NOT NULL AUTO_INCREMENT,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `fk_venda` int(11) NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `cod_fact` varchar(100) DEFAULT NULL,
  `ref_cod_fact` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`pk_amortizacao`),
  KEY `fk_vendas_idx` (`fk_venda`),
  KEY `fk_usuarios_idx` (`fk_usuario`),
  CONSTRAINT `fk_usuarios` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vendas` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `amortizacao_divida` (
  `pk_amortizacao_divida` int(11) NOT NULL AUTO_INCREMENT,
  `fk_usuario` int(11) DEFAULT NULL,
  `data` datetime DEFAULT NULL,
  `valor_pendente` double DEFAULT NULL,
  `valor_entregue` double DEFAULT NULL,
  `troco` double DEFAULT NULL,
  `obs` varchar(200) DEFAULT NULL,
  `desconto` double DEFAULT NULL,
  `fk_venda` int(11) DEFAULT NULL,
  `ref_cod_fact` varchar(100) DEFAULT NULL,
  `total_venda_fact` double DEFAULT NULL,
  `valor_pago` decimal(30,2) DEFAULT NULL,
  `net_total` decimal(30,2) DEFAULT '0.00',
  `tax` decimal(10,2) DEFAULT '0.00',
  PRIMARY KEY (`pk_amortizacao_divida`),
  KEY `fk_usuario_armotizacoes_idx` (`fk_usuario`),
  KEY `fk_venda_amortizacoes_idx` (`fk_venda`),
  CONSTRAINT `fk_usuario_armotizacoes` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`),
  CONSTRAINT `fk_venda_amortizacoes` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `anexos` (
  `pk_anexos` int(11) NOT NULL AUTO_INCREMENT,
  `data_hora` datetime DEFAULT NULL,
  `nome_ficheiro` varchar(100) DEFAULT NULL,
  `descricao` varchar(200) DEFAULT NULL,
  `fk_funcionario` int(11) NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `caminho` varchar(100) DEFAULT NULL,
  `caminho_ficheiro` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_anexos`),
  KEY `fk_anexos_tb_funcionario1_idx` (`fk_funcionario`),
  KEY `fk_anexos_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_anexos_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_anexos_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `ano_economico` (
  `pk_ano_economico` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  `serie` varchar(45) DEFAULT NULL,
  `data_inicio` date DEFAULT NULL,
  `data_fim` date DEFAULT NULL,
  PRIMARY KEY (`pk_ano_economico`),
  UNIQUE KEY `serie_UNIQUE` (`serie`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `caixa` (
  `pk_caixa` int(11) NOT NULL AUTO_INCREMENT,
  `data_abertura` datetime DEFAULT NULL,
  `data_fecho` datetime DEFAULT NULL,
  `total_vendas` double DEFAULT NULL,
  `numero_vendas` int(11) DEFAULT NULL,
  `valor_inicial` double DEFAULT NULL,
  `usuario_fecho` varchar(100) DEFAULT NULL,
  `usuario_abertura` varchar(100) DEFAULT NULL,
  `cod_usuario_abertura` int(10) unsigned DEFAULT NULL,
  `cod_usuario_fecho` int(10) unsigned DEFAULT NULL,
  `total_desconto` decimal(30,2) DEFAULT NULL,
  `total_iva` decimal(30,2) DEFAULT NULL,
  `total_iliquido` decimal(30,2) DEFAULT NULL,
  `numero_fecho` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_caixa`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `cambio` (
  `pk_cambio` int(11) NOT NULL AUTO_INCREMENT,
  `valor` double DEFAULT NULL,
  `data_hora` datetime DEFAULT NULL,
  `fk_moeda` int(11) NOT NULL,
  PRIMARY KEY (`pk_cambio`),
  KEY `fk_cambio_moeda1_idx` (`fk_moeda`),
  CONSTRAINT `fk_cambio_moeda1` FOREIGN KEY (`fk_moeda`) REFERENCES `moeda` (`pk_moeda`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `compras` (
  `pk_compra` int(11) NOT NULL AUTO_INCREMENT,
  `data_compra` datetime DEFAULT NULL,
  `total_compra` double DEFAULT NULL,
  `nome_fornecedor` varchar(100) DEFAULT NULL,
  `hash_cod` varchar(1000) DEFAULT NULL,
  `cod_fact` varchar(100) DEFAULT NULL,
  `ref_cod_fact` varchar(100) DEFAULT NULL,
  `total_iva` double DEFAULT NULL,
  `assinatura` varchar(50) DEFAULT NULL,
  `total_por_extenso` varchar(200) DEFAULT NULL,
  `codigo_usuario` int(11) DEFAULT NULL,
  `desconto_comercial` double DEFAULT NULL,
  `desconto_financeiro` double DEFAULT NULL,
  `desconto_total` double DEFAULT NULL,
  `total_incidencia` double DEFAULT NULL,
  `obs` varchar(200) DEFAULT NULL,
  `total_geral` double DEFAULT NULL,
  `valor_entregue` double DEFAULT NULL,
  `troco` double DEFAULT NULL,
  `total_incidencia_isento` double DEFAULT NULL,
  `data_limite_levantamento` date DEFAULT NULL,
  `fk_documento` int(11) NOT NULL,
  `fk_fornecedor` int(11) DEFAULT NULL,
  `idArmazemFK` int(10) unsigned DEFAULT '1',
  `fornecedor_nif` varchar(75) DEFAULT NULL,
  `fk_ano_economico` int(11) DEFAULT NULL,
  `autorizado` tinyint(1) DEFAULT '0',
  `despacho_encomenda` tinyint(1) DEFAULT '0',
  `encomendado` tinyint(1) DEFAULT '0',
  `status_eliminado` varchar(45) DEFAULT 'false',
  `status_recibo` tinyint(4) DEFAULT '0',
  `valor_por_pagar` decimal(30,2) DEFAULT NULL,
  `valor_pago` decimal(30,2) DEFAULT NULL,
  `doc_vosso` varchar(45) DEFAULT NULL,
  `doc_vosso_numero` varchar(45) DEFAULT NULL,
  `doc_vosso_data` date DEFAULT NULL,
  `doc_vosso_data_vencimento` date DEFAULT NULL,
  PRIMARY KEY (`pk_compra`) USING BTREE,
  KEY `fk_compras_documento1_idx` (`fk_documento`),
  KEY `fk_compras_tb_fornecedor1_idx` (`fk_fornecedor`),
  KEY `newfk_codigo_usuario` (`codigo_usuario`),
  KEY `newfk_fk_armazem` (`idArmazemFK`),
  KEY `newfk_ano_economicos` (`fk_ano_economico`),
  CONSTRAINT `fk_compras_documento1` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_compras_tb_fornecedor1` FOREIGN KEY (`fk_fornecedor`) REFERENCES `tb_fornecedor` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `newfk_ano_economicos` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`),
  CONSTRAINT `newfk_codigo_usuario` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`),
  CONSTRAINT `newfk_fk_armazem` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `configuracao_mes_comeco` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `data_cadastro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `mes_id` int(11) NOT NULL,
  `produto_id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `duracao` int(11) NOT NULL,
  `cliente_id` int(11) NOT NULL,
  `ano_inicio` int(11) NOT NULL DEFAULT '0',
  `dia_pagamento` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `conta_movimentos` (
  `pk_conta_movimento` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `data_hora` datetime DEFAULT NULL,
  `conta_id` int(10) unsigned DEFAULT NULL,
  `conta_designacao` varchar(100) DEFAULT NULL,
  `saldo_anterior` decimal(30,2) DEFAULT NULL,
  `valor_entrada` decimal(30,2) DEFAULT NULL,
  `valor_saida` decimal(30,2) DEFAULT NULL,
  `saldo_final` decimal(30,2) DEFAULT NULL,
  `tipo` enum('Entrada','Saida') DEFAULT NULL,
  `descricao` varchar(500) DEFAULT NULL,
  `documento` varchar(75) DEFAULT NULL,
  `cod_operacao` bigint(20) unsigned DEFAULT NULL,
  PRIMARY KEY (`pk_conta_movimento`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `conta_operacoes` (
  `pk_conta_operacao` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `data_hora` datetime DEFAULT NULL,
  `tipo` enum('Entrada','Saida','Transferencia','Anulacao') NOT NULL,
  `valor` decimal(30,2) NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `user_name` varchar(75) DEFAULT NULL,
  `beneficiario` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`pk_conta_operacao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `conta_permissoes` (
  `pk_conta_permissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `cod_usuario` int(10) unsigned DEFAULT NULL,
  `cod_conta` int(10) unsigned DEFAULT NULL,
  `entrada` tinyint(1) DEFAULT NULL,
  `saida` tinyint(1) DEFAULT NULL,
  `transferencia` tinyint(1) DEFAULT NULL,
  `vis_entrato` tinyint(1) DEFAULT NULL,
  `anulacao` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`pk_conta_permissao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `contas` (
  `pk_contas` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `designacao` varchar(75) DEFAULT NULL,
  `numero` varchar(75) DEFAULT NULL,
  `iban` varchar(100) DEFAULT NULL,
  `titular_1` varchar(45) DEFAULT NULL,
  `titular_2` varchar(45) DEFAULT NULL,
  `saldo` decimal(30,2) DEFAULT NULL,
  `objecto` enum('Pessoal','Profissional') DEFAULT NULL,
  `data_criacao` datetime DEFAULT NULL,
  `user_id` int(10) unsigned DEFAULT NULL,
  `tipo_conta_id` int(10) unsigned DEFAULT NULL,
  PRIMARY KEY (`pk_contas`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `correcao_fecho_caixa_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `pk_caixa` int(11) NOT NULL,
  `operador` int(11) DEFAULT NULL,
  `data_abertura_antiga` datetime DEFAULT NULL,
  `data_abertura_nova` datetime DEFAULT NULL,
  `data_fecho_antiga` datetime DEFAULT NULL,
  `data_fecho_nova` datetime DEFAULT NULL,
  `total_vendas_antigo` double DEFAULT NULL,
  `numero_vendas_antigo` int(11) DEFAULT NULL,
  `corrigido_em` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `db_backup_schedule` (
  `pk_db_backup_schedule` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `ano` int(10) unsigned DEFAULT '0',
  `mes` int(10) unsigned DEFAULT '0',
  `dia` int(10) unsigned DEFAULT '0',
  `hora` int(10) unsigned DEFAULT '0',
  `minuto` int(10) unsigned DEFAULT '0',
  `segundo` int(10) unsigned DEFAULT '0',
  `dataUltimoBackup` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `dataProximoBackup` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`pk_db_backup_schedule`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `deposito_bancario` (
  `pk_deposito` int(11) NOT NULL AUTO_INCREMENT,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `nborderaux` varchar(45) DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `fk_banco` int(11) DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  `descricao` varchar(900) DEFAULT NULL,
  PRIMARY KEY (`pk_deposito`),
  KEY `newfkBanc` (`fk_banco`),
  KEY `newfkUsuari` (`fk_usuario`),
  CONSTRAINT `newfkBanc` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `newfkUsuari` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `destino` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `designacao` varchar(75) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `detalhes_documento` (
  `pk_detalhes_documento` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `ar_condicionado` varchar(45) DEFAULT NULL,
  `bateria` varchar(45) DEFAULT NULL,
  `camara` varchar(45) DEFAULT NULL,
  `canicos` varchar(45) DEFAULT NULL,
  `chave_roda` varchar(45) DEFAULT NULL,
  `cinto_seguranca` varchar(45) DEFAULT NULL,
  `colete` varchar(45) DEFAULT NULL,
  `elevador` varchar(45) DEFAULT NULL,
  `extintor` varchar(45) DEFAULT NULL,
  `farois` varchar(45) DEFAULT NULL,
  `guincho` varchar(45) DEFAULT NULL,
  `isqueiro` varchar(45) DEFAULT NULL,
  `limpa_parabrisa` varchar(45) DEFAULT NULL,
  `livrete` varchar(45) DEFAULT NULL,
  `titulo` varchar(45) DEFAULT NULL,
  `longos` varchar(45) DEFAULT NULL,
  `macaco` varchar(45) DEFAULT NULL,
  `manipulo_ext` varchar(45) DEFAULT NULL,
  `manipulo_int` varchar(45) DEFAULT NULL,
  `painel` varchar(45) DEFAULT NULL,
  `piscas` varchar(45) DEFAULT NULL,
  `porcas_jantes` varchar(45) DEFAULT NULL,
  `presenca` varchar(45) DEFAULT NULL,
  `radio` varchar(45) DEFAULT NULL,
  `reflectores` varchar(45) DEFAULT NULL,
  `retrovisores` varchar(45) DEFAULT NULL,
  `sensor` varchar(45) DEFAULT NULL,
  `sobresalente` varchar(45) DEFAULT NULL,
  `stop` varchar(45) DEFAULT NULL,
  `tampas_jantes` varchar(45) DEFAULT NULL,
  `tampoes` varchar(45) DEFAULT NULL,
  `tapetes` varchar(45) DEFAULT NULL,
  `tejadilho` varchar(45) DEFAULT NULL,
  `triangulo` varchar(45) DEFAULT NULL,
  `vidros` varchar(45) DEFAULT NULL,
  `cod_venda` int(10) unsigned DEFAULT NULL,
  `data_entrada` datetime DEFAULT NULL,
  `notas` varchar(2500) DEFAULT NULL,
  PRIMARY KEY (`pk_detalhes_documento`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `detalhes_documento_seccao` (
  `pk_detalhes_documento_seccao` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `fk_detalhes_documento` int(10) unsigned DEFAULT NULL,
  `fk_seccao` int(10) unsigned DEFAULT NULL,
  PRIMARY KEY (`pk_detalhes_documento_seccao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `documento` (
  `pk_documento` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(50) DEFAULT NULL,
  `abreviacao` varchar(45) DEFAULT NULL,
  `cod_ultimo_doc` int(11) DEFAULT NULL,
  `descricao_ultimo_doc` varchar(45) DEFAULT NULL,
  `ultima_data` datetime DEFAULT NULL,
  PRIMARY KEY (`pk_documento`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `empresa` (
  `pk_empresa` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(100) DEFAULT NULL,
  `telefone` varchar(100) DEFAULT NULL,
  `endereco` varchar(100) DEFAULT NULL,
  `NIF` varchar(75) DEFAULT NULL,
  `email` varchar(75) DEFAULT NULL,
  `logo_tipo` longblob,
  PRIMARY KEY (`pk_empresa`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `entrada_tesouraria` (
  `pk_entrada_tesouraria` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(900) DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `data_entrada` date DEFAULT NULL,
  `hora_entrada` time DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  `fk_banco` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_entrada_tesouraria`),
  KEY `newfkUserss` (`fk_usuario`),
  KEY `newfk_bank` (`fk_banco`),
  CONSTRAINT `newfkUserss` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`),
  CONSTRAINT `newfk_bank` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `extrato_conta_cliente` (
  `pk_extrato_conta_cliente` bigint(20) NOT NULL AUTO_INCREMENT,
  `documento` varchar(100) DEFAULT NULL COMMENT 'Este campo serve para inserir os documentos:\nFactura\nRecibo\nProforma\nNota de Crédito\nNota de Débito\n…, etc',
  `referencia` varchar(100) DEFAULT NULL COMMENT 'Este campo serve para armazenar as referências tais como:\nFT 2021/1\nNC 2021/1\nRE 2021/1',
  `descricao` varchar(300) DEFAULT NULL COMMENT 'Serve para inserir a descrição do movimento. Exemplo:\nPagamento pelo multicaixa(TPA)',
  `data_hora` datetime DEFAULT NULL,
  `saldo_anterior` decimal(30,2) DEFAULT '0.00',
  `debito` decimal(30,2) DEFAULT '0.00',
  `credito` decimal(30,2) DEFAULT '0.00',
  `saldo_actual` decimal(30,2) DEFAULT NULL,
  `tipo_extrato` enum('DB','CR') DEFAULT NULL COMMENT 'Define o tipo de movimento:\nDebito = DB\nCredito = CR',
  `cliente_nome` varchar(300) DEFAULT NULL,
  `cliente_id` int(11) DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL,
  `usuario_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_extrato_conta_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `extrato_conta_fornecedor` (
  `pk_extrato_conta_fornecedor` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `documento` varchar(45) DEFAULT NULL,
  `referencia` varchar(45) DEFAULT NULL,
  `data_hora` datetime DEFAULT NULL,
  `saldo_anterior` decimal(30,2) DEFAULT NULL,
  `debito` decimal(30,2) DEFAULT NULL,
  `credito` decimal(30,2) DEFAULT NULL,
  `saldo_actual` decimal(30,2) DEFAULT NULL,
  `tipo_extrato` enum('DB','CR') DEFAULT NULL COMMENT 'Define o tipo de movimento:\nDebito = DB\n Credito = CR',
  `fornecedor_id` int(10) unsigned DEFAULT NULL,
  `fonecedor_nome` varchar(100) DEFAULT NULL,
  `user_id` int(10) unsigned DEFAULT NULL,
  `user_name` varchar(100) DEFAULT NULL,
  `descricao` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`pk_extrato_conta_fornecedor`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `familia` (
  `pk_familia` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(100) NOT NULL,
  PRIMARY KEY (`pk_familia`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `fecho_contrato` (
  `pk_fecho_contrato` int(11) NOT NULL AUTO_INCREMENT,
  `data_hora` datetime DEFAULT NULL,
  `salario_base` double DEFAULT NULL,
  `percentagem_feria` double DEFAULT NULL,
  `valor_feria` double DEFAULT NULL,
  `percentagem_natal` double DEFAULT NULL,
  `valor_natal` double DEFAULT NULL,
  `fk_funcionario` int(11) NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  PRIMARY KEY (`pk_fecho_contrato`),
  KEY `fk_fecho_contrato_tb_funcionario1_idx` (`fk_funcionario`),
  KEY `fk_fecho_contrato_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_fecho_contrato_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fecho_contrato_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `fecho_periodo` (
  `pk_fecho_periodo` int(11) NOT NULL AUTO_INCREMENT,
  `data_abertura` datetime DEFAULT NULL,
  `data_fecho` datetime DEFAULT NULL,
  `fk_usuario` int(11) NOT NULL,
  `fk_ano` int(11) NOT NULL,
  `fk_periodo` int(11) NOT NULL,
  PRIMARY KEY (`pk_fecho_periodo`),
  KEY `fk_fecho_periodo_tb_usuario1_idx` (`fk_usuario`),
  KEY `fk_fecho_periodo_tb_ano1_idx` (`fk_ano`),
  KEY `fk_fecho_periodo_tb_mes_rh1_idx` (`fk_periodo`),
  CONSTRAINT `fk_fecho_periodo_tb_ano1` FOREIGN KEY (`fk_ano`) REFERENCES `tb_ano` (`idAno`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fecho_periodo_tb_mes_rh1` FOREIGN KEY (`fk_periodo`) REFERENCES `tb_mes_rh` (`pk_mes_rh`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fecho_periodo_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `ficha_tecnica` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `produto_id` int(10) unsigned DEFAULT NULL,
  `data_criacao` datetime DEFAULT NULL,
  `usuario_id_criacao` int(10) unsigned DEFAULT NULL,
  `data_actualizacao` datetime DEFAULT NULL,
  `usuario_id_actualizacao` int(10) unsigned DEFAULT NULL,
  `custo_produto` decimal(30,2) DEFAULT NULL,
  `percentagem_ganho` decimal(30,2) DEFAULT NULL,
  `custo_venda` decimal(30,2) DEFAULT NULL,
  `photo` blob,
  `qtd_composto` double DEFAULT NULL,
  `prato` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `forma_pagamento` (
  `pk_forma_pagamento` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(75) DEFAULT NULL,
  `fk_conta_associada` int(10) unsigned DEFAULT '0',
  PRIMARY KEY (`pk_forma_pagamento`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `forma_pagamento_item` (
  `pk_forma_pagamento_item` int(11) NOT NULL AUTO_INCREMENT,
  `valor` decimal(10,2) DEFAULT NULL,
  `referencia` varchar(100) DEFAULT NULL,
  `fk_forma_pagamento` int(11) NOT NULL,
  `fk_venda` int(11) DEFAULT NULL,
  `troco` decimal(30,2) DEFAULT NULL,
  `valor_real` decimal(30,2) DEFAULT NULL,
  PRIMARY KEY (`pk_forma_pagamento_item`),
  KEY `fk_vend_idx` (`fk_venda`),
  KEY `fk_forma_pagamento_idx` (`fk_forma_pagamento`),
  CONSTRAINT `fk_forma_pagamento` FOREIGN KEY (`fk_forma_pagamento`) REFERENCES `forma_pagamento` (`pk_forma_pagamento`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vend` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `ginasio_pedido` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `fk_cliente` int(11) NOT NULL,
  `nome_cliente` varchar(200) DEFAULT NULL,
  `fk_produto` int(11) NOT NULL,
  `designacao` varchar(700) DEFAULT NULL,
  `quantidade` double NOT NULL DEFAULT '1',
  `preco` decimal(30,6) NOT NULL DEFAULT '0.000000' COMMENT 'preço unitário sem IVA no momento do pedido',
  `taxa_iva` double NOT NULL DEFAULT '0',
  `fk_usuario` int(11) DEFAULT NULL,
  `operador` varchar(150) DEFAULT NULL,
  `data_pedido` datetime NOT NULL,
  `estado` varchar(15) NOT NULL DEFAULT 'ABERTO' COMMENT 'ABERTO, FACTURADO, ANULADO',
  `fk_venda` int(11) DEFAULT NULL,
  `data_fecho` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_ginasio_pedido_estado` (`estado`,`fk_cliente`),
  KEY `idx_ginasio_pedido_venda` (`fk_venda`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `grupo` (
  `pk_grupo` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`pk_grupo`),
  UNIQUE KEY `designacao_UNIQUE` (`designacao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `imposto` (
  `pk_imposto` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) DEFAULT NULL,
  `taxa` double DEFAULT NULL,
  `data_hora` datetime DEFAULT NULL,
  PRIMARY KEY (`pk_imposto`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `item_caixa` (
  `pk_item_caixa` int(11) NOT NULL AUTO_INCREMENT,
  `valor_declarado` double DEFAULT NULL,
  `valor_real` double DEFAULT NULL,
  `fk_caixa` int(11) NOT NULL,
  `fk_forma_pagamento` int(11) DEFAULT NULL,
  `area` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`pk_item_caixa`),
  KEY `fk_item_caixa_caixa1_idx` (`fk_caixa`),
  KEY `fk_item_caixa_forma_pagamento1_idx` (`fk_forma_pagamento`),
  CONSTRAINT `fk_item_caixa_caixa1` FOREIGN KEY (`fk_caixa`) REFERENCES `caixa` (`pk_caixa`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_item_caixa_forma_pagamento1` FOREIGN KEY (`fk_forma_pagamento`) REFERENCES `forma_pagamento` (`pk_forma_pagamento`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `item_compras` (
  `pk_itm_compras` int(11) NOT NULL AUTO_INCREMENT,
  `preco_compra` double DEFAULT NULL,
  `quantidade` double DEFAULT NULL,
  `valor_iva` double DEFAULT NULL,
  `motivo_isensao` varchar(150) DEFAULT NULL,
  `desconto` double DEFAULT NULL,
  `total` double DEFAULT NULL,
  `codigo_isensao` varchar(45) DEFAULT NULL,
  `fk_produto` int(11) NOT NULL,
  `fk_compra` int(11) NOT NULL,
  PRIMARY KEY (`pk_itm_compras`),
  KEY `fk_item_compras_tb_produto1_idx` (`fk_produto`),
  KEY `fk_item_compras_compras1_idx` (`fk_compra`),
  CONSTRAINT `fk_item_compras_compras1` FOREIGN KEY (`fk_compra`) REFERENCES `compras` (`pk_compra`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_item_compras_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `item_recibo_rh` (
  `pk_item_recibo_rh` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(75) DEFAULT NULL,
  `remuneracao` double DEFAULT NULL,
  `desconto` double DEFAULT NULL,
  `fk_recibo_rh` int(11) NOT NULL,
  PRIMARY KEY (`pk_item_recibo_rh`),
  KEY `fk_item_recibo_rh_recibo_rh1_idx` (`fk_recibo_rh`),
  CONSTRAINT `fk_item_recibo_rh_recibo_rh1` FOREIGN KEY (`fk_recibo_rh`) REFERENCES `recibo_rh` (`pk_recibo_rh`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `item_salario_extra` (
  `pk_item_salario_extra` int(11) NOT NULL AUTO_INCREMENT,
  `valor` double DEFAULT NULL,
  `data_hora` datetime DEFAULT NULL,
  `fk_master_table` int(11) NOT NULL,
  `fk_tb_funcionario` int(11) NOT NULL,
  `fk_tb_usuario` int(11) NOT NULL,
  PRIMARY KEY (`pk_item_salario_extra`),
  KEY `fk_item_salario_extra_master_table1_idx` (`fk_master_table`),
  KEY `fk_item_salario_extra_tb_funcionario1_idx` (`fk_tb_funcionario`),
  KEY `fk_item_salario_extra_tb_usuario1_idx` (`fk_tb_usuario`),
  CONSTRAINT `fk_item_salario_extra_master_table1` FOREIGN KEY (`fk_master_table`) REFERENCES `master_table` (`pk_master_table`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_item_salario_extra_tb_funcionario1` FOREIGN KEY (`fk_tb_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_item_salario_extra_tb_usuario1` FOREIGN KEY (`fk_tb_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `itens_nota` (
  `pk_itens_nota` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(200) DEFAULT NULL,
  `valor` varchar(45) DEFAULT NULL,
  `fk_nota` int(11) NOT NULL,
  PRIMARY KEY (`pk_itens_nota`),
  KEY `fk_itens_nota_notas1_idx` (`fk_nota`),
  CONSTRAINT `fk_itens_nota_notas1` FOREIGN KEY (`fk_nota`) REFERENCES `notas` (`pk_nota`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `levantamento_bancario` (
  `pk_levantamento` int(11) NOT NULL AUTO_INCREMENT,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `nborderaux` varchar(45) DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `fk_banco` int(11) DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  `obs` varchar(1500) DEFAULT NULL,
  PRIMARY KEY (`pk_levantamento`),
  KEY `newfkBancs` (`fk_banco`),
  KEY `newfkUsuar` (`fk_usuario`),
  CONSTRAINT `newfkBancs` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `newfkUsuar` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `linha_ficha_tecnica` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `igrendiente_id` int(10) unsigned DEFAULT NULL,
  `igrendiente_designacao` varchar(115) DEFAULT NULL,
  `unidade` varchar(45) DEFAULT NULL,
  `preco_unitario` decimal(30,2) DEFAULT NULL,
  `qtd_bruto` double DEFAULT NULL,
  `qtd_liquido` double DEFAULT NULL,
  `factor_correcao` double DEFAULT NULL,
  `custo_total` decimal(30,2) DEFAULT NULL,
  `ficha_tecnica_id` int(10) unsigned DEFAULT NULL,
  `unidade_compra` double DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `linha_transferencia` (
  `pk_linha_transferencia` int(11) NOT NULL AUTO_INCREMENT,
  `qtd_before` double DEFAULT NULL,
  `qtd` double DEFAULT NULL,
  `qtd_after` double DEFAULT NULL,
  `fk_armazem_origem` int(11) DEFAULT NULL,
  `armazem_origem` varchar(250) DEFAULT NULL,
  `fk_armazem_destino` int(11) DEFAULT NULL,
  `armazem_destino` varchar(250) DEFAULT NULL,
  `fk_transferencia_armazem` int(11) NOT NULL,
  `fk_produto` int(10) unsigned DEFAULT NULL,
  `produto` varchar(250) DEFAULT NULL,
  PRIMARY KEY (`pk_linha_transferencia`),
  KEY `fk_linha_transferencia_transferencia_armazem1_idx` (`fk_transferencia_armazem`),
  CONSTRAINT `fk_linha_transferencia_transferencia_armazem1` FOREIGN KEY (`fk_transferencia_armazem`) REFERENCES `transferencia_armazem` (`pk_transferencia_armazem`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `log` (
  `pk_log` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `ip_maquina` varchar(75) NOT NULL,
  `estado` enum('ON','OFF') NOT NULL,
  `nome_maquina` varchar(75) NOT NULL,
  PRIMARY KEY (`pk_log`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `log_actividade` (
  `pk_log_actividade` bigint(20) NOT NULL AUTO_INCREMENT,
  `data_hora` datetime NOT NULL,
  `cod_usuario` int(11) DEFAULT NULL,
  `nome_usuario` varchar(100) DEFAULT NULL,
  `modulo` varchar(50) DEFAULT NULL,
  `formulario` varchar(100) DEFAULT NULL,
  `accao` varchar(30) DEFAULT NULL,
  `entidade` varchar(50) DEFAULT NULL,
  `id_registo` varchar(50) DEFAULT NULL,
  `descricao` varchar(500) DEFAULT NULL,
  `valor_anterior` text,
  `valor_novo` text,
  `nome_maquina` varchar(75) DEFAULT NULL,
  `ip_maquina` varchar(75) DEFAULT NULL,
  PRIMARY KEY (`pk_log_actividade`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `lote` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `fk_produto` int(11) NOT NULL,
  `numero_lote` varchar(50) NOT NULL,
  `data_entrada` date NOT NULL,
  `data_fabrica` date DEFAULT NULL,
  `data_validade` date NOT NULL,
  `qtd` double DEFAULT '0',
  `estado` enum('ACTIVO','DESACTIVO','EXPIRADO','ESGOTADO') NOT NULL DEFAULT 'ACTIVO',
  `fk_armazem` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `lote_movimento` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `fk_lote` int(11) NOT NULL,
  `fk_operacao` int(11) NOT NULL,
  `tipo` enum('VENDA','DEVOLUCAO','COMPRA','TRANSF_SAIDA','TRANSF_ENTRADA') NOT NULL,
  `qtd` int(10) unsigned NOT NULL,
  `qtd_devolvida` int(10) unsigned NOT NULL DEFAULT '0',
  `data_mov` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `marca` (
  `pk_marca` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_marca`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `master_table` (
  `pk_master_table` int(11) NOT NULL AUTO_INCREMENT,
  `designcao` varchar(100) DEFAULT NULL,
  `fk_master_table` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_master_table`),
  KEY `fk_master_table_master_table1_idx` (`fk_master_table`),
  CONSTRAINT `fk_master_table_master_table1` FOREIGN KEY (`fk_master_table`) REFERENCES `master_table` (`pk_master_table`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `mensalidade_cliente_estado` (
  `cliente_id` int(11) NOT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'ACTIVO',
  `data_estado` datetime DEFAULT NULL,
  `motivo` varchar(255) DEFAULT NULL,
  `usuario_id` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`cliente_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `mensalidade_cliente_historico` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `cliente_id` int(11) NOT NULL,
  `estado` varchar(20) NOT NULL,
  `data` datetime NOT NULL,
  `motivo` varchar(255) DEFAULT NULL,
  `valor` decimal(14,2) NOT NULL DEFAULT '0.00',
  `usuario_id` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_cliente` (`cliente_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `mensalidade_config` (
  `id` int(11) NOT NULL,
  `dias_alerta` int(11) NOT NULL DEFAULT '5',
  `intervalo_alerta_min` int(11) NOT NULL DEFAULT '60',
  `duracao_alerta_seg` int(11) NOT NULL DEFAULT '120',
  `som_alerta` tinyint(1) NOT NULL DEFAULT '1',
  `alertas_activos` tinyint(1) NOT NULL DEFAULT '1',
  `produto_reactivacao_id` int(11) NOT NULL DEFAULT '0',
  `produto_multa_id` int(11) NOT NULL DEFAULT '0',
  `multa_base` varchar(12) NOT NULL DEFAULT 'MES',
  `alarme_continuo` tinyint(1) NOT NULL DEFAULT '1',
  `alertar_atrasados` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `mensalidade_multa` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `venda_id` int(11) NOT NULL,
  `cliente_id` int(11) NOT NULL,
  `servico_id` int(11) NOT NULL,
  `servico` varchar(200) DEFAULT NULL,
  `ano` int(11) NOT NULL,
  `mes` int(11) NOT NULL,
  `dias_atraso` int(11) NOT NULL DEFAULT '0',
  `regra` varchar(60) DEFAULT NULL,
  `valor_calculado` decimal(14,2) NOT NULL DEFAULT '0.00',
  `valor_cobrado` decimal(14,2) NOT NULL DEFAULT '0.00',
  `perdoada` tinyint(1) NOT NULL DEFAULT '0',
  `motivo` varchar(255) DEFAULT NULL,
  `usuario_id` int(11) NOT NULL DEFAULT '0',
  `data` datetime NOT NULL,
  `anulada` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_venda` (`venda_id`),
  KEY `idx_cliente` (`cliente_id`),
  KEY `idx_data` (`data`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `modalidade` (
  `pk_modalidade` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  `dias_uteis_trabalho` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_modalidade`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `modelo` (
  `pk_modelo` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(100) DEFAULT NULL,
  `fk_marca` int(11) NOT NULL,
  PRIMARY KEY (`pk_modelo`),
  KEY `fk_modelo_marca1_idx` (`fk_marca`),
  CONSTRAINT `fk_modelo_marca1` FOREIGN KEY (`fk_marca`) REFERENCES `marca` (`pk_marca`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `moeda` (
  `pk_moeda` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  `abreviacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_moeda`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `movimentacao` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `produto_id` int(11) NOT NULL,
  `data_mov` datetime NOT NULL,
  `tipo` enum('ENTRADA','SAIDA') NOT NULL,
  `documento` varchar(50) DEFAULT NULL,
  `quantidade_anterior` decimal(10,2) NOT NULL,
  `quantidade` decimal(10,2) NOT NULL,
  `quantidade_actual` decimal(10,2) NOT NULL,
  `valor_unitario` decimal(30,6) DEFAULT NULL,
  `valor_total` decimal(15,2) DEFAULT '0.00',
  `custo_medio` decimal(15,2) DEFAULT '0.00',
  `usuario_id` int(11) NOT NULL,
  `armazem_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_movimentacao_produto_data` (`produto_id`,`data_mov`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `multa_servico` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `day_start` int(11) DEFAULT NULL,
  `day_end` int(11) DEFAULT NULL,
  `valor` decimal(10,2) DEFAULT NULL,
  `data_registro` datetime DEFAULT NULL,
  `produto_id` int(11) DEFAULT NULL,
  `usuario_id` int(11) DEFAULT NULL,
  `tipo` varchar(12) NOT NULL DEFAULT 'PERCENTAGEM',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `notas` (
  `pk_nota` int(11) NOT NULL AUTO_INCREMENT,
  `tipo_nota` enum('C','D') DEFAULT NULL,
  `cod_nota` varchar(45) DEFAULT NULL,
  `ref_cod_nota` varchar(45) DEFAULT NULL,
  `dataNota` datetime DEFAULT NULL,
  `total_venda` decimal(30,2) NOT NULL,
  `performance` varchar(45) NOT NULL DEFAULT 'false',
  `credito` varchar(45) NOT NULL DEFAULT 'false',
  `valor_entregue` double NOT NULL,
  `troco` double NOT NULL,
  `hora` time NOT NULL,
  `nome_cliente` varchar(45) NOT NULL,
  `status_eliminado` varchar(45) NOT NULL DEFAULT 'false',
  `desconto_total` double DEFAULT '0',
  `total_iva` double DEFAULT NULL,
  `total_geral` double NOT NULL,
  `cod_fact` varchar(100) DEFAULT NULL,
  `assinatura` varchar(100) DEFAULT NULL,
  `hash_cod` varchar(500) DEFAULT NULL,
  `obs` varchar(200) DEFAULT NULL,
  `ref_cod_fact` varchar(100) DEFAULT NULL,
  `total_por_extenso` varchar(200) DEFAULT NULL,
  `idBanco` int(11) DEFAULT '1',
  `codigo_usuario` int(11) NOT NULL,
  `codigo_cliente` int(11) NOT NULL,
  `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1',
  `fk_documento` int(11) NOT NULL,
  `fk_ano_economico` int(11) NOT NULL,
  `fk_cambio` int(11) NOT NULL,
  `ref_fact_data` datetime DEFAULT NULL,
  `estado` varchar(50) DEFAULT NULL,
  `desconto_comercial` double DEFAULT NULL,
  `desconto_finaceiro` double DEFAULT NULL,
  `local_carga` varchar(100) DEFAULT NULL,
  `local_descarga` varchar(100) DEFAULT NULL,
  `motivo` varchar(100) DEFAULT NULL,
  `total_incidencia` double DEFAULT NULL,
  `cliente_nif` varchar(75) DEFAULT NULL,
  `total_incidencia_isento` double DEFAULT '0',
  `ref_data_fact` varchar(45) DEFAULT NULL,
  `total_nota` decimal(30,2) DEFAULT NULL,
  PRIMARY KEY (`pk_nota`),
  UNIQUE KEY `assinatura_UNIQUE` (`assinatura`),
  KEY `fk_tb_venda_tb_usuario1` (`codigo_usuario`),
  KEY `fk_tb_venda_tb_cliente1` (`codigo_cliente`),
  KEY `FK_tb_venda_3` (`idArmazemFK`),
  KEY `fk_tb_usuario_banco` (`idBanco`),
  KEY `fk_tb_venda_documento1_idx` (`fk_documento`),
  KEY `fk_tb_venda_ano_economico1_idx` (`fk_ano_economico`),
  KEY `fk_tb_venda_cambio1_idx` (`fk_cambio`),
  CONSTRAINT `fk_tb_usuario_banco_1` FOREIGN KEY (`idBanco`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `FK_tb_venda_31` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`),
  CONSTRAINT `fk_tb_venda_ano_economico11` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_venda_cambio11` FOREIGN KEY (`fk_cambio`) REFERENCES `cambio` (`pk_cambio`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_venda_documento11` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_venda_tb_cliente11` FOREIGN KEY (`codigo_cliente`) REFERENCES `tb_cliente` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_venda_tb_usuario11` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `notas_compras` (
  `pk_nota_compras` int(11) NOT NULL AUTO_INCREMENT,
  `cod_nota` varchar(45) DEFAULT NULL,
  `ref_cod_nota` varchar(45) DEFAULT NULL,
  `dataNota` datetime DEFAULT NULL,
  `total_compra` float NOT NULL,
  `performance` varchar(45) NOT NULL DEFAULT 'false',
  `credito` varchar(45) NOT NULL DEFAULT 'false',
  `hora` time NOT NULL,
  `status_eliminado` varchar(45) NOT NULL DEFAULT 'false',
  `desconto_total` double DEFAULT '0',
  `total_iva` double DEFAULT NULL,
  `total_geral` double DEFAULT NULL,
  `cod_fact` varchar(100) DEFAULT NULL,
  `assinatura` varchar(100) DEFAULT NULL,
  `hash_cod` varchar(500) DEFAULT NULL,
  `obs` varchar(200) DEFAULT NULL,
  `ref_cod_fact` varchar(100) DEFAULT NULL,
  `total_por_extenso` varchar(200) DEFAULT NULL,
  `idBanco` int(10) DEFAULT '1',
  `codigo_usuario` int(10) NOT NULL,
  `fk_fornecedor` int(11) NOT NULL,
  `fk_documento` int(10) DEFAULT NULL,
  `fk_ano_economico` int(10) NOT NULL,
  `ref_fact_data` datetime DEFAULT NULL,
  `estado` varchar(45) DEFAULT NULL,
  `desconto_comercial` double DEFAULT NULL,
  `desconto_financeiro` double DEFAULT NULL,
  `motivo` varchar(100) DEFAULT NULL,
  `total_incidencia` double DEFAULT NULL,
  `total_incidencia_isento` double DEFAULT '0',
  `ref_data_fact` varchar(45) DEFAULT NULL,
  `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1',
  PRIMARY KEY (`pk_nota_compras`),
  KEY `fk_bancos_idx` (`idBanco`),
  KEY `fkUsers_idx` (`codigo_usuario`),
  KEY `fk_forn_idx` (`fk_fornecedor`),
  KEY `codigo_armaze_idx` (`idArmazemFK`),
  KEY `fk_docs_idx` (`fk_documento`),
  KEY `ano_econ_idx` (`fk_ano_economico`),
  CONSTRAINT `ano_econ` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `codigo_armaze` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `documentos_fk` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fkUsers` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_bancos` FOREIGN KEY (`idBanco`) REFERENCES `tb_banco` (`idBanco`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_forn` FOREIGN KEY (`fk_fornecedor`) REFERENCES `tb_fornecedor` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `notas_item` (
  `pk_notas_item` int(11) NOT NULL AUTO_INCREMENT,
  `quantidade` double DEFAULT NULL,
  `valor_iva` double DEFAULT NULL,
  `motivo_isensao` varchar(150) DEFAULT NULL,
  `desconto` double DEFAULT NULL,
  `total` decimal(30,2) DEFAULT NULL,
  `fk_venda` int(11) DEFAULT NULL,
  `fk_produto` int(11) DEFAULT NULL,
  `fk_preco` int(10) unsigned DEFAULT NULL,
  `fk_nota` int(11) DEFAULT NULL,
  `codigo_isencao` varchar(50) DEFAULT NULL,
  `total_imposto` decimal(30,2) DEFAULT NULL,
  PRIMARY KEY (`pk_notas_item`),
  KEY `fk_venda_idx_1` (`fk_venda`),
  KEY `fk_produto_idx` (`fk_produto`),
  KEY `fk_preco_12_idx` (`fk_preco`),
  KEY `fk_nota_12_idx` (`fk_nota`),
  CONSTRAINT `fk_nota_12` FOREIGN KEY (`fk_nota`) REFERENCES `notas` (`pk_nota`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_preco` FOREIGN KEY (`fk_preco`) REFERENCES `tb_preco` (`pk_preco`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_produto_12` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_venda_12` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `notas_item_compras` (
  `pk_notas_item` int(11) NOT NULL AUTO_INCREMENT,
  `quantidade` double DEFAULT NULL,
  `valor_iva` double DEFAULT NULL,
  `motivo_isensao` varchar(150) DEFAULT NULL,
  `desconto` double DEFAULT NULL,
  `total` double DEFAULT NULL,
  `fk_compras` int(11) DEFAULT NULL,
  `fk_produto` int(11) DEFAULT NULL,
  `fk_preco` int(11) DEFAULT NULL,
  `fk_nota_compras` int(11) DEFAULT NULL,
  `codigo_isencao` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`pk_notas_item`),
  KEY `codig_compra_idx` (`fk_compras`),
  KEY `cod_prods_idx` (`fk_produto`),
  KEY `cod_not_idx` (`fk_nota_compras`),
  CONSTRAINT `codig_compra` FOREIGN KEY (`fk_compras`) REFERENCES `compras` (`pk_compra`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `cod_not` FOREIGN KEY (`fk_nota_compras`) REFERENCES `notas_compras` (`pk_nota_compras`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `cod_prods` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `pagamento_mensalidade` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `produto_id` int(11) NOT NULL,
  `cliente_id` int(11) NOT NULL,
  `mes_id` int(11) NOT NULL,
  `venda_id` int(11) NOT NULL,
  `data_cadastro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `ano` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `pagamento_subsidio_feria_natal` (
  `pk_pagamento_subsidio_feria_natal` int(11) NOT NULL AUTO_INCREMENT,
  `data_hora` datetime DEFAULT NULL,
  `percentagem` double DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `salario_base` double DEFAULT NULL,
  `tipo_subsideo` enum('Feria','Natal') DEFAULT NULL,
  `fk_funcionario` int(11) NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `forma_pagamento` varchar(75) DEFAULT NULL,
  `desconto_irt` double DEFAULT NULL,
  PRIMARY KEY (`pk_pagamento_subsidio_feria_natal`),
  KEY `fk_pagamento_subsidio_feria_natal_tb_funcionario1_idx` (`fk_funcionario`),
  KEY `fk_pagamento_subsidio_feria_natal_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_pagamento_subsidio_feria_natal_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_pagamento_subsidio_feria_natal_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `pedido_feria` (
  `pk_pedido_feria` int(11) NOT NULL AUTO_INCREMENT,
  `data_inicio` date DEFAULT NULL,
  `data_fim` date DEFAULT NULL,
  `dias_ferias` int(11) DEFAULT NULL,
  `data_registro` datetime DEFAULT NULL,
  `fk_funcionario` int(11) NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `estado` varchar(20) DEFAULT NULL,
  `ano_referencia` int(11) DEFAULT NULL,
  `observacao` varchar(500) DEFAULT NULL,
  `fk_aprovador` int(11) DEFAULT NULL,
  `data_aprovacao` datetime DEFAULT NULL,
  PRIMARY KEY (`pk_pedido_feria`),
  KEY `fk_pedido_feria_tb_funcionario1_idx` (`fk_funcionario`),
  KEY `fk_pedido_feria_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_pedido_feria_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_pedido_feria_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `previo_aviso` (
  `pk_previo_aviso` int(11) NOT NULL AUTO_INCREMENT,
  `data_previo` date DEFAULT NULL,
  `descricao` varchar(3000) DEFAULT NULL,
  `fk_usuario` int(11) NOT NULL,
  `fk_funcionario` int(11) NOT NULL,
  `numero_dias_aviso` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_previo_aviso`),
  KEY `fk_previo_aviso_tb_usuario1_idx` (`fk_usuario`),
  KEY `fk_previo_aviso_tb_funcionario1_idx` (`fk_funcionario`),
  CONSTRAINT `fk_previo_aviso_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_previo_aviso_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `productos` (
  `codigo_produto` int(11) NOT NULL AUTO_INCREMENT,
  `consumo` varchar(45) DEFAULT NULL,
  `preco` double DEFAULT NULL,
  `lugar` varchar(45) DEFAULT NULL,
  `qtd` double DEFAULT NULL,
  `mesa` varchar(45) DEFAULT NULL,
  `usuario` varchar(45) DEFAULT NULL,
  `data_hora` datetime DEFAULT NULL,
  PRIMARY KEY (`codigo_produto`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `produto_imposto` (
  `pk_produto_imposto` int(11) NOT NULL AUTO_INCREMENT,
  `fk_produto` int(11) NOT NULL,
  `fk_imposto` int(11) NOT NULL,
  PRIMARY KEY (`pk_produto_imposto`),
  KEY `fk_produto_imposto_tb_produto1_idx` (`fk_produto`),
  KEY `fk_produto_imposto_imposto1_idx` (`fk_imposto`),
  CONSTRAINT `fk_produto_imposto_imposto1` FOREIGN KEY (`fk_imposto`) REFERENCES `imposto` (`pk_imposto`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_produto_imposto_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `produto_isento` (
  `pk_produto_isento` int(11) NOT NULL AUTO_INCREMENT,
  `fk_produto` int(11) NOT NULL,
  `fk_produtos_motivos_isensao` int(11) NOT NULL,
  PRIMARY KEY (`pk_produto_isento`),
  KEY `fk_produto_isento_produtos_motivos_isensao1_idx` (`fk_produtos_motivos_isensao`),
  KEY `fk_produto_isento_tb_produto1` (`fk_produto`),
  CONSTRAINT `fk_produto_isento_produtos_motivos_isensao1` FOREIGN KEY (`fk_produtos_motivos_isensao`) REFERENCES `produtos_motivos_isensao` (`pk_produtos_motivos_isensao`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_produto_isento_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `produtos_motivos_isensao` (
  `pk_produtos_motivos_isensao` int(11) NOT NULL AUTO_INCREMENT,
  `regime` varchar(100) DEFAULT NULL,
  `descricao` varchar(250) DEFAULT NULL,
  `codigo_regime` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_produtos_motivos_isensao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `promocao` (
  `pk_promocao` int(11) NOT NULL AUTO_INCREMENT,
  `percentagem` double DEFAULT NULL,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `retalho_groso` tinyint(1) DEFAULT '1',
  `fk_usuario` int(11) NOT NULL,
  PRIMARY KEY (`pk_promocao`),
  KEY `fk_promocao_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_promocao_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `recibo_rh` (
  `pk_recibo_rh` int(11) NOT NULL AUTO_INCREMENT,
  `data_hora` datetime DEFAULT NULL,
  `total_remuneracao` double DEFAULT NULL,
  `total_desconto` double DEFAULT NULL,
  `total_pago` double DEFAULT NULL,
  `fk_forma_pagamento` int(11) NOT NULL,
  `fk_funcionario` int(11) NOT NULL,
  `vencimento` double DEFAULT NULL,
  `dias_trabalhado` double DEFAULT NULL,
  `fk_fecho_periodo` int(11) DEFAULT NULL,
  `periodo` enum('Janeiro','Fevereiro','Março','Abril','Maio','Junho','Julho','Agosto','Setembro','Outubro','Novembro','Dezembro') DEFAULT NULL,
  PRIMARY KEY (`pk_recibo_rh`),
  KEY `fk_recibo_rh_forma_pagamento1_idx` (`fk_forma_pagamento`),
  KEY `fk_recibo_rh_tb_funcionario1_idx` (`fk_funcionario`),
  KEY `fk_fecho_periodo_idx` (`fk_fecho_periodo`),
  CONSTRAINT `fk_fecho_periodo` FOREIGN KEY (`fk_fecho_periodo`) REFERENCES `fecho_periodo` (`pk_fecho_periodo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_recibo_rh_forma_pagamento1` FOREIGN KEY (`fk_forma_pagamento`) REFERENCES `forma_pagamento` (`pk_forma_pagamento`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_recibo_rh_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `referencias` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `cod_barra` varchar(250) DEFAULT NULL,
  `produto_id` int(11) DEFAULT NULL,
  `obs` varchar(250) DEFAULT NULL,
  `data_referencia` date DEFAULT NULL,
  `usuario_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `regime` (
  `pk_regime` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(100) DEFAULT NULL,
  `valor` double DEFAULT NULL,
  PRIMARY KEY (`pk_regime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `relatorio_mensal` (
  `pk_relatorio_mensal` bigint(20) NOT NULL AUTO_INCREMENT,
  `data_relatorio` date NOT NULL,
  `carne_bovina` decimal(30,2) DEFAULT '0.00',
  `carne_suina` decimal(30,2) DEFAULT '0.00',
  `carne_caprina` decimal(30,2) DEFAULT '0.00',
  `carne_ovina` decimal(30,2) DEFAULT '0.00',
  `aves` decimal(30,2) DEFAULT '0.00',
  `ovos` decimal(30,2) DEFAULT '0.00',
  `enchidos` decimal(30,2) DEFAULT '0.00',
  `sal` decimal(30,2) DEFAULT '0.00',
  `temperos` decimal(30,2) DEFAULT '0.00',
  `peixes` decimal(30,2) DEFAULT '0.00',
  `bebidas` decimal(30,2) DEFAULT '0.00',
  `bebida` decimal(30,2) DEFAULT '0.00',
  PRIMARY KEY (`pk_relatorio_mensal`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `retencao` (
  `pk_retencao` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) DEFAULT NULL,
  `taxa` double DEFAULT NULL,
  `data_hora` datetime DEFAULT NULL,
  PRIMARY KEY (`pk_retencao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `rh_config` (
  `chave` varchar(60) NOT NULL,
  `valor` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`chave`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `rh_feriado` (
  `data` date NOT NULL,
  `designacao` varchar(120) NOT NULL,
  PRIMARY KEY (`data`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `rh_ferias_direito` (
  `fk_funcionario` int(11) NOT NULL,
  `ano` int(11) NOT NULL,
  `dias` int(11) NOT NULL,
  PRIMARY KEY (`fk_funcionario`,`ano`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `rh_processo_disciplinar` (
  `pk` int(11) NOT NULL AUTO_INCREMENT,
  `numero` varchar(20) NOT NULL,
  `fk_funcionario` int(11) NOT NULL,
  `data_ocorrencia` date DEFAULT NULL,
  `data_conhecimento` date DEFAULT NULL,
  `data_abertura` datetime NOT NULL,
  `factos` text,
  `testemunhas` varchar(500) DEFAULT NULL,
  `fase` varchar(30) NOT NULL,
  `data_nota_culpa` date DEFAULT NULL,
  `data_entrevista` datetime DEFAULT NULL,
  `defesa` text,
  `decisao` text,
  `sancao` varchar(60) DEFAULT NULL,
  `dias_sancao` int(11) DEFAULT NULL,
  `data_decisao` date DEFAULT NULL,
  `estado` varchar(20) NOT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk`),
  KEY `fk_funcionario` (`fk_funcionario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `rh_processo_evento` (
  `pk` int(11) NOT NULL AUTO_INCREMENT,
  `fk_processo` int(11) NOT NULL,
  `data_hora` datetime NOT NULL,
  `tipo` varchar(40) NOT NULL,
  `descricao` text,
  `fk_usuario` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk`),
  KEY `fk_processo` (`fk_processo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `rh_tipo_falta` (
  `pk` int(11) NOT NULL AUTO_INCREMENT,
  `codigo` varchar(10) NOT NULL,
  `designacao` varchar(120) NOT NULL,
  `justificada` tinyint(1) NOT NULL DEFAULT '0',
  `remunerada` tinyint(1) NOT NULL DEFAULT '0',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`pk`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `saidas_tesouraria` (
  `pk_saidas_tesouraria` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(900) DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `data_saida` date DEFAULT NULL,
  `hora_saida` time DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  `fk_banco` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_saidas_tesouraria`),
  KEY `newfkUsers` (`fk_usuario`),
  KEY `newfkBanks` (`fk_banco`),
  CONSTRAINT `newfkBanks` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `newfkUsers` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `seccao` (
  `pk_seccao` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_seccao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `sequencia_fecho` (
  `numero` int(11) NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`numero`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `servico_retencao` (
  `pk_servico_retencao` int(11) NOT NULL AUTO_INCREMENT,
  `fk_produto` int(11) DEFAULT NULL,
  `fk_retencao` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_servico_retencao`),
  KEY `fk_prods_idx` (`fk_produto`),
  KEY `fk_retencao_idx` (`fk_retencao`),
  CONSTRAINT `fk_prods` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_retencao` FOREIGN KEY (`fk_retencao`) REFERENCES `retencao` (`pk_retencao`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `stock_diario` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `produto_id` int(11) NOT NULL,
  `quantidade` int(11) NOT NULL,
  `data_registro` date NOT NULL,
  `armazem_id` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_stock_diario_produto_armazem_data` (`produto_id`,`armazem_id`,`data_registro`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_acerto` (
  `idAcerto` int(11) NOT NULL AUTO_INCREMENT,
  `data_acerto` date DEFAULT NULL,
  `idProduto` int(11) DEFAULT NULL,
  `idUsuario` int(11) DEFAULT NULL,
  `idArmazemFK` int(10) unsigned DEFAULT NULL,
  `quantidade` int(11) DEFAULT NULL,
  PRIMARY KEY (`idAcerto`),
  KEY `Fk_produto` (`idProduto`),
  KEY `Fk_user` (`idUsuario`),
  KEY `Fk_armazem` (`idArmazemFK`),
  CONSTRAINT `Fk_armazem` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`),
  CONSTRAINT `Fk_produto` FOREIGN KEY (`idProduto`) REFERENCES `tb_produto` (`codigo`),
  CONSTRAINT `Fk_user` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_adiantamento` (
  `idAdiantamentoFK` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `valor_adiantado` double NOT NULL,
  `descricao` varchar(45) NOT NULL,
  `data` date NOT NULL,
  `hora` time NOT NULL,
  `idFuncionarioFK` int(11) DEFAULT NULL,
  PRIMARY KEY (`idAdiantamentoFK`),
  KEY `Fkfuncionar` (`idFuncionarioFK`),
  CONSTRAINT `Fkfuncionar` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_ano` (
  `idAno` int(11) NOT NULL AUTO_INCREMENT,
  `descrisao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idAno`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_armazem` (
  `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) NOT NULL,
  PRIMARY KEY (`codigo`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_balanco` (
  `pk_balanco` bigint(20) NOT NULL AUTO_INCREMENT,
  `data_balanco` date DEFAULT NULL,
  `valor_banco_outros` double DEFAULT NULL,
  `valor_banco_caixa` double DEFAULT NULL,
  `valor_banco_stock` double DEFAULT NULL,
  PRIMARY KEY (`pk_balanco`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_banco` (
  `idBanco` int(11) NOT NULL AUTO_INCREMENT,
  `descrisao` varchar(45) DEFAULT NULL,
  `numero` varchar(45) DEFAULT NULL,
  `saldo_banco` double DEFAULT NULL,
  PRIMARY KEY (`idBanco`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_cliente` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(200) DEFAULT NULL,
  `morada` varchar(300) DEFAULT NULL,
  `telefone` varchar(150) DEFAULT NULL,
  `nif` varchar(100) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `pais` varchar(45) DEFAULT NULL,
  `pais_ISO` varchar(45) DEFAULT NULL,
  `percentagem_desconto` double DEFAULT '0',
  PRIMARY KEY (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_clientes_encomenda` (
  `idCliente` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `nome_cliente` varchar(45) NOT NULL,
  `telefone` varchar(45) NOT NULL,
  `endereco` varchar(45) NOT NULL,
  `saldo` double NOT NULL,
  `email` varchar(45) NOT NULL,
  `credito` double NOT NULL DEFAULT '0',
  PRIMARY KEY (`idCliente`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_conta` (
  `idContaPK` int(11) NOT NULL AUTO_INCREMENT,
  `numero_conta` varchar(45) DEFAULT NULL,
  `saldo_conta` double DEFAULT NULL,
  `idBancoFK` int(11) DEFAULT '1',
  `iban` varchar(100) DEFAULT NULL,
  `idFuncionarioFK` int(11) DEFAULT NULL,
  PRIMARY KEY (`idContaPK`),
  KEY `FkBanco` (`idBancoFK`),
  KEY `FkFunciona` (`idFuncionarioFK`),
  CONSTRAINT `FkBanco` FOREIGN KEY (`idBancoFK`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `FkFunciona` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_dados_instituicao` (
  `idDadosInsitiuicao` int(10) unsigned NOT NULL,
  `nome` varchar(500) NOT NULL,
  `telefone` varchar(45) NOT NULL,
  `enderecos` varchar(100) NOT NULL,
  `email` varchar(500) NOT NULL,
  `nif` varchar(45) NOT NULL,
  `cont` int(11) DEFAULT '0',
  `conta_bancaria1` varchar(700) DEFAULT NULL,
  `conta_bancaria2` varchar(700) DEFAULT NULL,
  `conta_bancaria3` varchar(700) DEFAULT NULL,
  `conta_bancaria4` varchar(700) DEFAULT NULL,
  `conta_bancaria5` varchar(700) DEFAULT NULL,
  `conta_bancaria6` varchar(700) DEFAULT NULL,
  `director_geral` varchar(150) DEFAULT NULL,
  `numero_vias` int(11) DEFAULT '2',
  `impressora` enum('A6','A6_O','S_A6_O','A4','A7','A5','S_A6','A6V') DEFAULT 'A6',
  `foco` enum('Codigo Interno','Codigo de Barra','Codigo Manual') DEFAULT 'Codigo Interno',
  `docpadrao` enum('Factura/Recibo','Factura','Factura-Proforma','Guia de Transporte') DEFAULT 'Factura/Recibo',
  `desactivarvias` enum('Sim','Nao') DEFAULT 'Sim',
  `desconto_financeiro` enum('Activar','Desactivar') DEFAULT 'Activar',
  `ano_economico` enum('Mostrar','Ocultar') DEFAULT 'Mostrar',
  `vizualisar_stock` enum('Vizualisar Stock','Nao Vizualisar Stock') DEFAULT 'Vizualisar Stock',
  `transtorno` enum('Activo','Desactivo') DEFAULT 'Activo',
  `correio_caixa` varchar(45) DEFAULT NULL,
  `negocio` enum('Oficina','Comercial','Transportes','Restaurante','Farmacia','Lavandaria','Prestação de Serviço','Layout','Ginásio','Centro Infantil') DEFAULT 'Comercial',
  `obs_ft` varchar(700) DEFAULT NULL,
  `prazo_ft` varchar(150) DEFAULT NULL,
  `local_carregamento` varchar(200) DEFAULT NULL,
  `conta_bancaria7` varchar(700) DEFAULT NULL,
  `conta_bancaria8` varchar(700) DEFAULT NULL,
  `slogan` varchar(45) DEFAULT NULL,
  `obs_devolucao` varchar(300) DEFAULT NULL,
  `teclado` enum('Normal','Toutch') DEFAULT 'Normal',
  `data_licenca` date DEFAULT NULL,
  `regime` enum('Regime de Exclusão','Regime Simplificado','Regime Geral') DEFAULT 'Regime de Exclusão',
  `regime_contrato` enum('anual','mensal') DEFAULT 'anual',
  `config_armazens` enum('Multi_armazem','Uni_armazem') DEFAULT 'Multi_armazem',
  `usar_dois_precos` enum('sim','nao') DEFAULT 'nao',
  `impressora_cozinha` varchar(45) DEFAULT NULL,
  `chave_mestre` varchar(45) DEFAULT NULL,
  `data_fecho` date DEFAULT NULL,
  `tesouraria` enum('Mostrar','Ocultar') DEFAULT 'Mostrar',
  `rh` enum('Mostrar','Ocultar') DEFAULT 'Mostrar',
  `comercial` enum('Mostrar','Ocultar') DEFAULT 'Mostrar',
  `janela_servico` enum('Manter fixa','Não Manter fixa') DEFAULT 'Não Manter fixa',
  `impressora_sala` varchar(45) DEFAULT NULL,
  `prazo_proforma` int(10) unsigned DEFAULT NULL,
  `desactivar_lugares` enum('Sim','Nao') DEFAULT 'Sim',
  `hora_comeco_venda` time DEFAULT NULL,
  `hora_termino_venda` time DEFAULT NULL,
  `tipo_fecho_caixa` enum('Normal','Simplificado','Detalhado') DEFAULT 'Detalhado',
  `enviar_email` enum('Nao','Sim') DEFAULT 'Sim',
  `stock_consulta` enum('Activo','Desactivo') NOT NULL DEFAULT 'Desactivo',
  `tipo_ficha_tecnica` enum('A','B','Nenhum') NOT NULL,
  `posto` varchar(45) DEFAULT NULL,
  `impressora_caixa` varchar(45) DEFAULT NULL,
  `segundo_monitor` enum('Abrir','Esconder') DEFAULT 'Esconder',
  `alterar_preco` enum('Bloquear','Permitir') DEFAULT 'Bloquear',
  `tela_venda` enum('NORMAL','LATEST','POS') DEFAULT 'NORMAL',
  `hora_fecho_geral` time DEFAULT '08:00:00',
  `envio_cozinha` varchar(12) NOT NULL DEFAULT 'Automatico',
  PRIMARY KEY (`idDadosInsitiuicao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_departamento` (
  `pk_departamento` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_departamento`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_desconto` (
  `idDesconto` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `quantidade` double unsigned NOT NULL,
  `fk_produto` int(11) NOT NULL,
  `fk_cliente` int(11) NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `valor` double DEFAULT '0',
  PRIMARY KEY (`idDesconto`),
  KEY `fk_tb_desconto_tb_produto1_idx` (`fk_produto`),
  KEY `fk_tb_desconto_tb_cliente1_idx` (`fk_cliente`),
  KEY `fk_tb_desconto_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_tb_desconto_tb_cliente1` FOREIGN KEY (`fk_cliente`) REFERENCES `tb_cliente` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_desconto_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_desconto_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_desconto_regra` (
  `pk_regra` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(120) NOT NULL DEFAULT '',
  `todos_clientes` tinyint(1) NOT NULL DEFAULT '1',
  `todos_produtos` tinyint(1) NOT NULL DEFAULT '1',
  `quantidade_minima` double NOT NULL DEFAULT '1',
  `percentagem` double NOT NULL DEFAULT '0',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `data_registo` datetime DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_regra`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_desconto_regra_cliente` (
  `fk_regra` int(11) NOT NULL,
  `fk_cliente` int(11) NOT NULL,
  PRIMARY KEY (`fk_regra`,`fk_cliente`),
  KEY `idx_drc_cliente` (`fk_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_desconto_regra_produto` (
  `fk_regra` int(11) NOT NULL,
  `fk_produto` int(11) NOT NULL,
  PRIMARY KEY (`fk_regra`,`fk_produto`),
  KEY `idx_drp_produto` (`fk_produto`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_email_agendamento` (
  `pk_agendamento` int(11) NOT NULL AUTO_INCREMENT,
  `fk_contacto` int(11) NOT NULL,
  `hora` char(5) NOT NULL,
  `dias` char(7) NOT NULL DEFAULT '1111111',
  `relatorios` varchar(255) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `ultimo_envio` datetime DEFAULT NULL,
  PRIMARY KEY (`pk_agendamento`),
  KEY `idx_email_ag_contacto` (`fk_contacto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_email_config` (
  `chave` varchar(60) NOT NULL,
  `valor` text,
  PRIMARY KEY (`chave`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_email_contacto` (
  `pk_contacto` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(120) NOT NULL,
  `cargo` varchar(80) DEFAULT NULL,
  `email` varchar(150) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `data_registo` datetime DEFAULT NULL,
  `recebe_fecho` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`pk_contacto`),
  UNIQUE KEY `uk_email_endereco` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_email_envio` (
  `pk_envio` int(11) NOT NULL AUTO_INCREMENT,
  `data_envio` datetime NOT NULL,
  `fk_contacto` int(11) DEFAULT NULL,
  `nome` varchar(120) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `relatorio` varchar(80) DEFAULT NULL,
  `modo` varchar(10) NOT NULL,
  `estado` varchar(10) NOT NULL,
  `detalhe` varchar(500) DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_envio`),
  KEY `idx_email_envio_data` (`data_envio`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_encomenda` (
  `idEncomenda` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `data_encomenda` datetime NOT NULL,
  `data_entrega_prevista` date NOT NULL,
  `idCliente` bigint(20) unsigned NOT NULL,
  `total_encomenda` varchar(45) NOT NULL,
  `status_entrega` tinyint(1) DEFAULT NULL,
  `obs` varchar(45) NOT NULL,
  `idUsuario` int(11) NOT NULL,
  PRIMARY KEY (`idEncomenda`),
  KEY `FK_tb_encomenda_1` (`idCliente`),
  KEY `FK_tb_encomenda_2` (`idUsuario`),
  CONSTRAINT `FK_tb_encomenda_1` FOREIGN KEY (`idCliente`) REFERENCES `tb_clientes_encomenda` (`idCliente`),
  CONSTRAINT `FK_tb_encomenda_2` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_entrada` (
  `idEntrada` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `data_entrada` date NOT NULL,
  `idProduto` int(11) DEFAULT NULL,
  `quantidade` double DEFAULT NULL,
  `idUsuario` int(11) NOT NULL,
  `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1',
  `status_eliminado` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idEntrada`),
  KEY `FK_tb_entrada_1` (`idUsuario`),
  KEY `FK_tb_entrada_3` (`idArmazemFK`) USING BTREE,
  CONSTRAINT `FK_tb_entrada_1` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`),
  CONSTRAINT `FK_tb_entrada_3` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_entrada_vasilhame` (
  `pk_entrada_vasilhame` int(10) NOT NULL AUTO_INCREMENT,
  `data_entrada` date DEFAULT NULL,
  `hora_entrada` time DEFAULT NULL,
  `fk_usuario` int(10) DEFAULT NULL,
  `fk_amazem` int(10) unsigned DEFAULT '1',
  PRIMARY KEY (`pk_entrada_vasilhame`),
  KEY `usuario` (`fk_usuario`),
  KEY `armazem` (`fk_amazem`) USING BTREE,
  CONSTRAINT `armazem` FOREIGN KEY (`fk_amazem`) REFERENCES `tb_armazem` (`codigo`),
  CONSTRAINT `usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_especialidade` (
  `pk_especialidade` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) NOT NULL,
  PRIMARY KEY (`pk_especialidade`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_estado_civil` (
  `pk_estado_civil` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_estado_civil`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_estorno` (
  `pk_estorno` int(11) NOT NULL AUTO_INCREMENT,
  `data_estorno` date NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1',
  `hora_estorno` time NOT NULL,
  `status_eliminado` varchar(45) NOT NULL,
  `obs` varchar(1000) NOT NULL,
  PRIMARY KEY (`pk_estorno`),
  KEY `usuarioFk_idx` (`fk_usuario`),
  KEY `armazensFk_idx` (`idArmazemFK`),
  CONSTRAINT `armazensFk` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `usuarioFk` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_falta` (
  `idFaltaPK` int(11) NOT NULL AUTO_INCREMENT,
  `n_falta` double DEFAULT NULL,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `descricao_falta` varchar(200) DEFAULT NULL,
  `idFuncionarioFK` int(11) DEFAULT NULL,
  `justificada_injustificada` tinyint(4) DEFAULT NULL,
  `descricao_justificativa` varchar(200) DEFAULT NULL,
  `data_justificativa` date DEFAULT NULL,
  `fk_tipo_falta` int(11) DEFAULT NULL,
  PRIMARY KEY (`idFaltaPK`),
  KEY `FkFuncionai` (`idFuncionarioFK`),
  CONSTRAINT `FkFuncionai` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_fecho_geral` (
  `pk_fecho_geral` int(11) NOT NULL AUTO_INCREMENT,
  `data_referencia` date NOT NULL,
  `inicio` datetime NOT NULL,
  `fim` datetime NOT NULL,
  `gerado_em` datetime NOT NULL,
  `modo` varchar(20) NOT NULL,
  `origem` varchar(120) DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  `numero_fechos` int(11) NOT NULL DEFAULT '0',
  `total` decimal(30,2) NOT NULL DEFAULT '0.00',
  `estado` varchar(20) NOT NULL,
  `detalhe` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`pk_fecho_geral`),
  UNIQUE KEY `uk_fecho_geral_data` (`data_referencia`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_fecho_geral_config` (
  `id` int(11) NOT NULL,
  `hora` time NOT NULL DEFAULT '08:00:00',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `imprimir` tinyint(1) NOT NULL DEFAULT '1',
  `enviar` tinyint(1) NOT NULL DEFAULT '1',
  `hora_hoje` time DEFAULT NULL,
  `data_hora_hoje` date DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_forma_pagamento` (
  `pk_forma_pagamento` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `descricao` varchar(50) NOT NULL,
  PRIMARY KEY (`pk_forma_pagamento`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_fornecedor` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(200) DEFAULT NULL,
  `telefone` varchar(200) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `site` varchar(45) DEFAULT NULL,
  `endereco` varchar(200) DEFAULT NULL,
  `nif` varchar(45) DEFAULT NULL,
  `fk_regime` int(11) DEFAULT NULL,
  PRIMARY KEY (`codigo`),
  KEY `newfk_regime` (`fk_regime`),
  CONSTRAINT `newfk_regime` FOREIGN KEY (`fk_regime`) REFERENCES `regime` (`pk_regime`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_funcao` (
  `pk_funcao` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_funcao`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_funcionario` (
  `idFuncionario` int(11) NOT NULL AUTO_INCREMENT,
  `numero_funcionario` varchar(100) DEFAULT NULL,
  `nome` varchar(45) DEFAULT NULL,
  `telefone` varchar(45) DEFAULT NULL,
  `morada` varchar(45) DEFAULT NULL,
  `user_name` varchar(45) DEFAULT NULL,
  `password` varchar(45) DEFAULT NULL,
  `habilitacao_literaria` varchar(100) DEFAULT NULL,
  `dias_instituicao` varchar(100) DEFAULT NULL,
  `fk_funcao` int(11) DEFAULT NULL,
  `fk_departamento` int(11) DEFAULT NULL,
  `fk_grau_academico` int(11) DEFAULT NULL,
  `fk_especialidade` int(11) DEFAULT NULL,
  `nif` varchar(100) DEFAULT NULL,
  `data_nascimento` date DEFAULT NULL,
  `docID` varchar(45) DEFAULT NULL,
  `ndocID` varchar(100) DEFAULT NULL,
  `data_emissao_docID` date DEFAULT NULL,
  `data_validade_docID` date DEFAULT NULL,
  `fk_estado_civil` int(11) DEFAULT NULL,
  `idStatusFK` int(11) DEFAULT '1',
  `fkUsuario` int(11) DEFAULT NULL,
  `fk_modalidade` int(11) NOT NULL,
  `fk_empresa` int(11) NOT NULL,
  `sexo` enum('Masculino','Feminino') DEFAULT NULL,
  `n_seguranca_social` varchar(100) DEFAULT NULL,
  `desconto_seguranca_social` enum('Sim','Não') DEFAULT NULL,
  `data_inicio_contrato` date DEFAULT NULL,
  `data_fim_contrato` date DEFAULT NULL,
  `telefone_1` varchar(50) DEFAULT NULL,
  `tipo_contrato` enum('Determinado','Indeterminado') DEFAULT NULL,
  `duracao_contrato` enum('1 Mes','3 Meses','6 Meses','9 Meses','12 Meses','Indeterminado') DEFAULT NULL,
  `data_contrato` date DEFAULT NULL,
  `conta_fechada` tinyint(4) DEFAULT '0',
  `motivo_fecho` enum('Despediu-se','Foi Despedido','Contrato Terminado') DEFAULT NULL,
  `photo` longblob,
  `telefone_2` varchar(50) DEFAULT NULL,
  `forma_pagamento` enum('Transferência','Depósito','Cash') DEFAULT NULL,
  `activo` int(11) DEFAULT NULL,
  `data_validade_bi` date DEFAULT NULL,
  `nbi` varchar(45) DEFAULT NULL,
  `fk_forma_pagamento` int(10) unsigned DEFAULT NULL,
  PRIMARY KEY (`idFuncionario`),
  KEY `FkEstadoCivile` (`fk_estado_civil`),
  KEY `FkFuncao` (`fk_funcao`),
  KEY `FkDepartamento` (`fk_departamento`),
  KEY `FkGrauAca` (`fk_grau_academico`),
  KEY `FkEspecial` (`fk_especialidade`),
  KEY `FkStatu` (`idStatusFK`),
  KEY `fkUsuario` (`fkUsuario`),
  KEY `fk_tb_funcionario_modalidade1_idx` (`fk_modalidade`),
  KEY `fk_tb_funcionario_empresa1_idx` (`fk_empresa`),
  CONSTRAINT `FkDepartamento` FOREIGN KEY (`fk_departamento`) REFERENCES `tb_departamento` (`pk_departamento`),
  CONSTRAINT `FkEspecial` FOREIGN KEY (`fk_especialidade`) REFERENCES `tb_especialidade` (`pk_especialidade`),
  CONSTRAINT `FkEstadoCivile` FOREIGN KEY (`fk_estado_civil`) REFERENCES `tb_estado_civil` (`pk_estado_civil`),
  CONSTRAINT `FkFuncao` FOREIGN KEY (`fk_funcao`) REFERENCES `tb_funcao` (`pk_funcao`),
  CONSTRAINT `FkGrauAca` FOREIGN KEY (`fk_grau_academico`) REFERENCES `tb_grau_academico` (`pk_grau_academico`),
  CONSTRAINT `FkStatu` FOREIGN KEY (`idStatusFK`) REFERENCES `tb_status` (`idStatus`),
  CONSTRAINT `fkUsuario` FOREIGN KEY (`fkUsuario`) REFERENCES `tb_usuario` (`codigo`),
  CONSTRAINT `fk_tb_funcionario_empresa1` FOREIGN KEY (`fk_empresa`) REFERENCES `empresa` (`pk_empresa`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_funcionario_modalidade1` FOREIGN KEY (`fk_modalidade`) REFERENCES `modalidade` (`pk_modalidade`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_grau_academico` (
  `pk_grau_academico` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_grau_academico`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_item_desconto_funcionario` (
  `idItemDescontoFuncionarioPK` int(11) NOT NULL AUTO_INCREMENT,
  `valor_desconto` double DEFAULT NULL,
  `idTipoDescontoFK` int(11) DEFAULT NULL,
  `idFuncionarioFK` int(11) DEFAULT NULL,
  PRIMARY KEY (`idItemDescontoFuncionarioPK`),
  KEY `FkTipoDesconto` (`idTipoDescontoFK`),
  KEY `FkFuncionario` (`idFuncionarioFK`),
  CONSTRAINT `FkFuncionario` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`),
  CONSTRAINT `FkTipoDesconto` FOREIGN KEY (`idTipoDescontoFK`) REFERENCES `tb_tipo_desconto` (`idTipoDescontoPK`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_item_encomenda` (
  `idEncomenda` bigint(20) unsigned NOT NULL DEFAULT '1',
  `idProduto` int(11) NOT NULL,
  `total` double NOT NULL,
  `quantidade` int(10) unsigned NOT NULL,
  `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`codigo`),
  KEY `FK_tb_item_encomenda_1` (`idEncomenda`),
  KEY `FK_tb_item_encomenda_2` (`idProduto`),
  CONSTRAINT `FK_tb_item_encomenda_1` FOREIGN KEY (`idEncomenda`) REFERENCES `tb_encomenda` (`idEncomenda`),
  CONSTRAINT `FK_tb_item_encomenda_2` FOREIGN KEY (`idProduto`) REFERENCES `tb_produto` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_entrada_vasilhame` (
  `pk_item_entrada_vasilhame` int(10) NOT NULL AUTO_INCREMENT,
  `qtd` int(10) NOT NULL,
  `fk_vasilhame` int(10) NOT NULL,
  `fk_entrada_vasilhame` int(10) NOT NULL,
  PRIMARY KEY (`pk_item_entrada_vasilhame`),
  KEY `pk_vasilhame` (`fk_vasilhame`),
  KEY `pk_entrada_vasilhame` (`fk_entrada_vasilhame`),
  CONSTRAINT `pk_entrada_vasilhame` FOREIGN KEY (`fk_entrada_vasilhame`) REFERENCES `tb_entrada_vasilhame` (`pk_entrada_vasilhame`),
  CONSTRAINT `pk_vasilhame` FOREIGN KEY (`fk_vasilhame`) REFERENCES `tb_vasilhame` (`pk_vasilhame`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_entradas` (
  `id_item_entradas` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `id_produto` int(10) NOT NULL,
  `quantidade` double NOT NULL,
  `fk_entradas` int(10) unsigned NOT NULL,
  PRIMARY KEY (`id_item_entradas`),
  KEY `FK_tb_produtos` (`id_produto`),
  KEY `FK_tb_entradas` (`fk_entradas`),
  CONSTRAINT `FK_tb_entradas` FOREIGN KEY (`fk_entradas`) REFERENCES `tb_entrada` (`idEntrada`),
  CONSTRAINT `FK_tb_produtos` FOREIGN KEY (`id_produto`) REFERENCES `tb_produto` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_estorno` (
  `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `fk_estorno` int(11) NOT NULL,
  `fk_produtos` int(11) DEFAULT NULL,
  `quantidade` int(11) NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `estornoFk_idx` (`fk_estorno`),
  KEY `produtosFk_idx` (`fk_produtos`),
  CONSTRAINT `estornoFk` FOREIGN KEY (`fk_estorno`) REFERENCES `tb_estorno` (`pk_estorno`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `produtosFk` FOREIGN KEY (`fk_produtos`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_pedidos` (
  `pk_item_pedidos` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `fk_lugares` int(11) unsigned NOT NULL,
  `fk_produtos` int(11) NOT NULL,
  `qtd` double unsigned DEFAULT NULL,
  `fk_pedidos` int(11) unsigned NOT NULL,
  `status_convertido` tinyint(1) unsigned DEFAULT '0' COMMENT 'verifica se a factura e convertida',
  `total_item` double NOT NULL,
  `status_enviado` tinyint(1) DEFAULT '0',
  `status_efectuado` tinyint(1) DEFAULT '0',
  `data_entrega` datetime DEFAULT NULL,
  `obs` varchar(500) DEFAULT NULL,
  `preco` double DEFAULT NULL,
  PRIMARY KEY (`pk_item_pedidos`) USING BTREE,
  KEY `Index_2_pk_lugares` (`fk_lugares`),
  KEY `Index_3_fk_produtos` (`fk_produtos`),
  KEY `Index_5_fk_pedidos` (`fk_pedidos`),
  CONSTRAINT `FK_tb_item_pedidos_2_fk_lugares` FOREIGN KEY (`fk_lugares`) REFERENCES `tb_lugares` (`pk_lugares`),
  CONSTRAINT `FK_tb_item_pedidos_3_fk_produtos` FOREIGN KEY (`fk_produtos`) REFERENCES `tb_produto` (`codigo`),
  CONSTRAINT `FK_tb_item_pedidos_4_fk_pedidos` FOREIGN KEY (`fk_pedidos`) REFERENCES `tb_pedido` (`pk_pedido`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_permissao` (
  `idItemPermissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `idUsuario` int(11) NOT NULL,
  `idPermissao` bigint(20) unsigned NOT NULL,
  `status` varchar(45) NOT NULL DEFAULT 'false',
  `modulo` varchar(45) NOT NULL DEFAULT '1',
  PRIMARY KEY (`idItemPermissao`),
  KEY `FK_tb_item_permissao_1` (`idUsuario`),
  KEY `FK_tb_item_permissao_2` (`idPermissao`),
  CONSTRAINT `FK_tb_item_permissao_1` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`),
  CONSTRAINT `FK_tb_item_permissao_2` FOREIGN KEY (`idPermissao`) REFERENCES `tb_permissao` (`idPermissao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_pro_forma` (
  `pk_item_pro_forma` int(11) NOT NULL AUTO_INCREMENT,
  `qtd` int(11) DEFAULT NULL,
  `fk_produto` int(11) NOT NULL,
  `fk_pro_forma` int(11) NOT NULL,
  `fk_preco` int(10) unsigned NOT NULL,
  PRIMARY KEY (`pk_item_pro_forma`),
  KEY `fk_tb_item_pro_forma_tb_produto1_idx` (`fk_produto`),
  KEY `fk_tb_item_pro_forma_tb_pro_forma1_idx` (`fk_pro_forma`),
  KEY `fk_tb_item_pro_forma_tb_preco1_idx` (`fk_preco`),
  CONSTRAINT `fk_tb_item_pro_forma_tb_preco1` FOREIGN KEY (`fk_preco`) REFERENCES `tb_preco` (`pk_preco`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_item_pro_forma_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_item_pro_forma_tb_pro_forma1` FOREIGN KEY (`fk_pro_forma`) REFERENCES `tb_pro_forma` (`pk_pro_forma`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_saida_vasilhame` (
  `pk_item_saida_vasilhame` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `fk_vasihame` int(10) unsigned DEFAULT NULL,
  `fk_saida_vazilhame` int(10) unsigned DEFAULT NULL,
  `qtd` int(10) unsigned DEFAULT NULL,
  PRIMARY KEY (`pk_item_saida_vasilhame`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_saidas` (
  `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `fk_saidas_produtos` int(10) unsigned NOT NULL,
  `fk_produtos` int(11) NOT NULL,
  `quantidade` int(10) unsigned NOT NULL,
  `preco_compra` decimal(30,6) DEFAULT NULL,
  `factor_conversao` double DEFAULT '1',
  `quantidade_retalho` double DEFAULT '1',
  PRIMARY KEY (`codigo`),
  KEY `fk_saidas_prod_idx` (`fk_saidas_produtos`),
  KEY `fk_produtos_idx` (`fk_produtos`),
  CONSTRAINT `fk_produtos` FOREIGN KEY (`fk_produtos`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_saidas_prod` FOREIGN KEY (`fk_saidas_produtos`) REFERENCES `tb_saidas_produtos` (`pk_saidas_produtos`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_item_subsidios_funcionario` (
  `idItemSubsidiosFuncionario` int(11) NOT NULL AUTO_INCREMENT,
  `valor_subsidio` double DEFAULT NULL,
  `idSubsidioFK` int(11) DEFAULT NULL,
  `idFuncionarioFK` int(11) DEFAULT NULL,
  PRIMARY KEY (`idItemSubsidiosFuncionario`),
  KEY `FkSubsidios` (`idSubsidioFK`),
  KEY `FkFuncionarios` (`idFuncionarioFK`),
  CONSTRAINT `FkFuncionarios` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`),
  CONSTRAINT `FkSubsidios` FOREIGN KEY (`idSubsidioFK`) REFERENCES `tb_subsidios` (`idSubsidios`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_item_venda` (
  `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `quantidade` double unsigned NOT NULL,
  `valor_iva` double DEFAULT NULL,
  `motivo_isensao` varchar(150) DEFAULT NULL,
  `desconto` double DEFAULT NULL,
  `total` decimal(30,2) unsigned NOT NULL,
  `codigo_venda` int(11) NOT NULL,
  `codigo_produto` int(11) NOT NULL,
  `fk_preco` int(10) unsigned NOT NULL DEFAULT '1',
  `codigo_isensao` varchar(45) DEFAULT NULL,
  `fk_lugares` int(10) unsigned DEFAULT '1',
  `fk_mesas` int(10) unsigned DEFAULT '1',
  `data_servico` date DEFAULT NULL,
  `valor_retencao` double DEFAULT NULL,
  `obs` varchar(500) DEFAULT NULL,
  `data_entrega` datetime DEFAULT NULL,
  `status_entrega` tinyint(1) DEFAULT '0',
  `posicao` int(10) unsigned DEFAULT '0',
  `designacao_item` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`codigo`),
  KEY `fk_tb_venda_has_tb_produto_tb_produto1` (`codigo_produto`),
  KEY `fk_tb_venda_has_tb_produto_tb_venda1` (`codigo_venda`),
  KEY `FK_tb_item_venda_preco` (`fk_preco`),
  KEY `FK_tb_item_venda_4_fk_lugares` (`fk_lugares`),
  KEY `FK_tb_item_venda_5_fk_mesas` (`fk_mesas`),
  CONSTRAINT `FK_tb_item_venda_4_fk_lugares` FOREIGN KEY (`fk_lugares`) REFERENCES `tb_lugares` (`pk_lugares`),
  CONSTRAINT `FK_tb_item_venda_5_fk_mesas` FOREIGN KEY (`fk_mesas`) REFERENCES `tb_mesas` (`pk_mesas`),
  CONSTRAINT `FK_tb_item_venda_preco` FOREIGN KEY (`fk_preco`) REFERENCES `tb_preco` (`pk_preco`),
  CONSTRAINT `fk_tb_venda_has_tb_produto_tb_produto1` FOREIGN KEY (`codigo_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_tb_venda_has_tb_produto_tb_venda1` FOREIGN KEY (`codigo_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_local` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_lugares` (
  `pk_lugares` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) NOT NULL,
  PRIMARY KEY (`pk_lugares`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_mes_rh` (
  `pk_mes_rh` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_mes_rh`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_mesas` (
  `pk_mesas` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `designacao` varchar(45) NOT NULL,
  PRIMARY KEY (`pk_mesas`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_municipio` (
  `idMunicipio` int(11) NOT NULL AUTO_INCREMENT,
  `descrisao` varchar(45) DEFAULT NULL,
  `idProvincia` int(11) DEFAULT NULL,
  PRIMARY KEY (`idMunicipio`),
  KEY `FkProvincia` (`idProvincia`),
  CONSTRAINT `FkProvincia` FOREIGN KEY (`idProvincia`) REFERENCES `tb_provincia` (`idProvincia`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_operacao_sistema` (
  `pk_operacao_sistema` bigint(20) NOT NULL AUTO_INCREMENT,
  `data_abertura` date DEFAULT NULL,
  `hora_abertura` time DEFAULT NULL,
  `data_feicho` date DEFAULT NULL,
  `hora_feicho` time DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_operacao_sistema`),
  KEY `tb_operacao_usuario` (`fk_usuario`),
  CONSTRAINT `tb_operacao_usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_pagamento_credito` (
  `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `data_pagamento` double NOT NULL,
  `valor` double NOT NULL,
  `codigo_venda` int(11) NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `FK_tb_pagamento_credito_1` (`codigo_venda`),
  CONSTRAINT `FK_tb_pagamento_credito_1` FOREIGN KEY (`codigo_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_pais` (
  `idPais` int(11) NOT NULL AUTO_INCREMENT,
  `descrisao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idPais`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_parametros` (
  `codigo` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `Designacao` varchar(45) NOT NULL,
  PRIMARY KEY (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_pedido` (
  `pk_pedido` int(11) unsigned NOT NULL AUTO_INCREMENT,
  `data_pedido` date NOT NULL,
  `hora_pedido` time NOT NULL,
  `fk_mesas` int(11) unsigned DEFAULT '1',
  `status_pedido` tinyint(1) NOT NULL DEFAULT '0',
  `facturado` enum('Espera','Processado') DEFAULT 'Espera',
  `deposito` double DEFAULT '0',
  `valor_em_falta` double DEFAULT '0',
  PRIMARY KEY (`pk_pedido`),
  KEY `Index_2_pk_mesas` (`fk_mesas`),
  CONSTRAINT `FK_tb_pedido_1_pk_mesas` FOREIGN KEY (`fk_mesas`) REFERENCES `tb_mesas` (`pk_mesas`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_permissao` (
  `idPermissao` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `descricao` varchar(100) NOT NULL,
  PRIMARY KEY (`idPermissao`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_preco` (
  `pk_preco` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `data` date NOT NULL,
  `hora` time DEFAULT NULL,
  `preco_compra` decimal(30,6) DEFAULT NULL,
  `percentagem_ganho` decimal(30,6) DEFAULT NULL,
  `fk_produto` int(11) NOT NULL DEFAULT '1',
  `fk_usuario` int(11) NOT NULL DEFAULT '1',
  `preco_venda` decimal(30,6) DEFAULT NULL,
  `qtd_baixo` int(10) unsigned NOT NULL,
  `qtd_alto` int(10) unsigned NOT NULL,
  `preco_anterior` double DEFAULT NULL,
  `retalho` tinyint(4) DEFAULT NULL,
  `preco_medio` decimal(30,6) DEFAULT NULL,
  PRIMARY KEY (`pk_preco`),
  KEY `FK_tb_preco_produto` (`fk_produto`),
  KEY `FK_tb_preco_usuario` (`fk_usuario`),
  CONSTRAINT `FK_tb_preco_produto` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`),
  CONSTRAINT `FK_tb_preco_usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_pro_forma` (
  `pk_pro_forma` int(11) NOT NULL AUTO_INCREMENT,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `fk_cliente` int(11) NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `total` double DEFAULT NULL,
  PRIMARY KEY (`pk_pro_forma`),
  KEY `fk_tb_pro_forma_tb_cliente1_idx` (`fk_cliente`),
  KEY `fk_tb_pro_forma_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_tb_pro_forma_tb_cliente1` FOREIGN KEY (`fk_cliente`) REFERENCES `tb_cliente` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_pro_forma_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_produto` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(700) DEFAULT NULL,
  `preco` decimal(30,2) DEFAULT NULL,
  `data_fabrico` date NOT NULL DEFAULT '2014-01-01',
  `data_expiracao` date NOT NULL DEFAULT '2014-01-01',
  `codBarra` varchar(200) DEFAULT NULL,
  `status` varchar(10) NOT NULL DEFAULT 'false',
  `data_entrada` date NOT NULL DEFAULT '2014-01-01',
  `stocavel` varchar(45) NOT NULL DEFAULT 'true',
  `preco_venda` double DEFAULT '0',
  `percentagem_desconto` double DEFAULT '0',
  `quantidade_desconto` int(10) unsigned DEFAULT '0',
  `codigo_manual` varchar(200) DEFAULT NULL,
  `cod_unidade` int(11) NOT NULL,
  `cod_local` int(11) NOT NULL,
  `cod_fornecedores` int(11) NOT NULL,
  `cod_Tipo_Produto` int(11) DEFAULT NULL,
  `fk_modelo` int(11) DEFAULT NULL,
  `fk_grupo` int(11) DEFAULT NULL,
  `photo` longblob,
  `status_iva` varchar(45) DEFAULT 'true',
  `cozinha` enum('Enviar Ticket','Nao Enviar Ticket','Enviar Sala') DEFAULT 'Nao Enviar Ticket',
  `cod_pai` int(10) unsigned DEFAULT '0',
  `unidade_compra` double DEFAULT '1',
  `factor_conversao` double DEFAULT '1',
  `controla_lote` tinyint(1) DEFAULT '1',
  `cod_user_create` int(10) unsigned DEFAULT NULL,
  `cod_user_update` int(10) unsigned DEFAULT NULL,
  `user_create` varchar(250) DEFAULT NULL,
  `user_update` varchar(250) DEFAULT NULL,
  PRIMARY KEY (`codigo`),
  KEY `fk_tb_produto_tb_tipo_produto` (`cod_Tipo_Produto`),
  KEY `fk_tb_produto_tb_fornecedor1` (`cod_fornecedores`),
  KEY `fk_tb_produto_modelo1_idx` (`fk_modelo`),
  KEY `fk_tb_produto_grupo1_idx` (`fk_grupo`),
  KEY `fk_tb_produto_tb_local1_idx` (`cod_local`),
  KEY `fk_tb_produto_unidade1_idx` (`cod_unidade`),
  CONSTRAINT `fk_tb_produto_grupo1` FOREIGN KEY (`fk_grupo`) REFERENCES `grupo` (`pk_grupo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_produto_modelo1` FOREIGN KEY (`fk_modelo`) REFERENCES `modelo` (`pk_modelo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_produto_tb_fornecedor1` FOREIGN KEY (`cod_fornecedores`) REFERENCES `tb_fornecedor` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_produto_tb_local1` FOREIGN KEY (`cod_local`) REFERENCES `tb_local` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_produto_tb_tipo_produto` FOREIGN KEY (`cod_Tipo_Produto`) REFERENCES `tb_tipo_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_produto_unidade1` FOREIGN KEY (`cod_unidade`) REFERENCES `unidade` (`pk_unidade`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_produto_pecas` (
  `pk_peca` int(11) NOT NULL AUTO_INCREMENT,
  `fk_produto` int(11) NOT NULL,
  `designacao` varchar(120) NOT NULL,
  `quantidade` int(11) NOT NULL DEFAULT '1',
  `ordem` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`pk_peca`),
  KEY `idx_produto_pecas_produto` (`fk_produto`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_profissao` (
  `idProfissao` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` int(11) DEFAULT NULL,
  PRIMARY KEY (`idProfissao`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_provincia` (
  `idProvincia` int(11) NOT NULL AUTO_INCREMENT,
  `descrisao` varchar(45) DEFAULT NULL,
  `idPais` int(11) DEFAULT NULL,
  PRIMARY KEY (`idProvincia`),
  KEY `FkPais` (`idPais`),
  CONSTRAINT `FkPais` FOREIGN KEY (`idPais`) REFERENCES `tb_pais` (`idPais`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_saida_vasilhame` (
  `pk_saida_vasilhame` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `data_saida` date NOT NULL,
  `hora_saida` time NOT NULL,
  `fk_armazem` int(10) unsigned NOT NULL DEFAULT '1',
  `fk_usuario` int(10) NOT NULL,
  `nome_funcionario` varchar(45) NOT NULL,
  PRIMARY KEY (`pk_saida_vasilhame`),
  KEY `fk_tb_saida_vasilhame_armazem` (`fk_armazem`),
  KEY `fk_tb_saida_vasilhame_usuario` (`fk_usuario`),
  CONSTRAINT `fk_tb_saida_vasilhame_armazem` FOREIGN KEY (`fk_armazem`) REFERENCES `tb_armazem` (`codigo`),
  CONSTRAINT `fk_tb_saida_vasilhame_usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_saidas_produtos` (
  `pk_saidas_produtos` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `data_saida` date NOT NULL,
  `fk_usuario` int(11) NOT NULL,
  `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1',
  `hora_saida` time NOT NULL,
  `status_eliminado` varchar(45) NOT NULL,
  `obs` varchar(700) NOT NULL,
  `nome_funcionario` varchar(45) NOT NULL,
  `documento` varchar(45) NOT NULL,
  `destino_id` int(10) unsigned DEFAULT NULL,
  `armazem_destino` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_saidas_produtos`),
  KEY `fk_users_idx` (`fk_usuario`),
  KEY `fk_armazens_idx` (`idArmazemFK`),
  CONSTRAINT `fk_armazens` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_users` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_salario` (
  `idSalarioFK` int(11) NOT NULL AUTO_INCREMENT,
  `valor_tempo` double DEFAULT NULL,
  `idFuncionarioFK` int(11) DEFAULT NULL,
  PRIMARY KEY (`idSalarioFK`),
  KEY `FkFuncionarioFK` (`idFuncionarioFK`),
  CONSTRAINT `FkFuncionarioFK` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_sexo` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `descrisao` varchar(45) DEFAULT NULL,
  `designacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_status` (
  `idStatus` int(11) NOT NULL AUTO_INCREMENT,
  `descrisao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`idStatus`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_stock` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `cod_produto_codigo` int(11) NOT NULL,
  `dataEntrada` datetime DEFAULT NULL,
  `quantidade_existente` double DEFAULT NULL,
  `status` varchar(45) DEFAULT NULL,
  `preco_venda` decimal(10,2) NOT NULL COMMENT 'preco venda local',
  `quant_critica` int(10) unsigned NOT NULL,
  `quant_baixa` int(10) unsigned NOT NULL,
  `quantidade_antiga` int(10) unsigned NOT NULL,
  `cod_armazem` int(10) unsigned NOT NULL DEFAULT '1',
  `preco_venda_grosso` decimal(10,2) DEFAULT NULL,
  `qtd_grosso` double unsigned NOT NULL,
  `preco_venda_fabrica` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`codigo`),
  KEY `fk_tb_stock_tb_produto1` (`cod_produto_codigo`),
  KEY `FK_tb_stock_2` (`cod_armazem`),
  CONSTRAINT `FK_tb_stock_2` FOREIGN KEY (`cod_armazem`) REFERENCES `tb_armazem` (`codigo`),
  CONSTRAINT `fk_tb_stock_tb_produto1` FOREIGN KEY (`cod_produto_codigo`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_stock_mirrow` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `cod_produto_codigo` int(11) NOT NULL,
  `dataEntrada` datetime DEFAULT NULL,
  `quantidade_existente` double DEFAULT NULL,
  `status` varchar(45) DEFAULT NULL,
  `preco_venda` decimal(10,2) NOT NULL,
  `quant_critica` int(10) unsigned NOT NULL,
  `quant_baixa` int(10) unsigned NOT NULL,
  `quantidade_antiga` int(10) unsigned NOT NULL,
  `cod_armazem` int(10) unsigned NOT NULL DEFAULT '1',
  `preco_venda_grosso` decimal(10,2) NOT NULL DEFAULT '0.00',
  `qtd_grosso` int(10) NOT NULL,
  `preco_venda_fabrica` decimal(10,2) DEFAULT '0.00',
  `data_feicho` date DEFAULT NULL,
  PRIMARY KEY (`codigo`),
  KEY `codigo_idx` (`cod_produto_codigo`),
  KEY `codigo_idx1` (`cod_produto_codigo`,`cod_armazem`),
  KEY `codigo_idx2` (`cod_armazem`),
  CONSTRAINT `chaveArmazem` FOREIGN KEY (`cod_armazem`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `codigo` FOREIGN KEY (`cod_produto_codigo`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_subsidios` (
  `idSubsidios` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) DEFAULT NULL,
  `incidencia` tinyint(1) DEFAULT '0',
  `incidencia_inss` tinyint(4) DEFAULT '1',
  PRIMARY KEY (`idSubsidios`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_tempo` (
  `idTempoPK` int(11) NOT NULL AUTO_INCREMENT,
  `tempo_dado` int(11) DEFAULT NULL,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `idFuncionarioFK` int(11) DEFAULT NULL,
  PRIMARY KEY (`idTempoPK`),
  KEY `FkFuncionarioss` (`idFuncionarioFK`),
  CONSTRAINT `FkFuncionarioss` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_tipo_produto` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `designacao` varchar(300) DEFAULT NULL,
  `fk_familia` int(11) NOT NULL,
  PRIMARY KEY (`codigo`),
  KEY `fk_tb_tipo_produto_familia1_idx` (`fk_familia`),
  CONSTRAINT `fk_tb_tipo_produto_familia1` FOREIGN KEY (`fk_familia`) REFERENCES `familia` (`pk_familia`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_tipo_usuario` (
  `idTipoUsuario` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) NOT NULL,
  PRIMARY KEY (`idTipoUsuario`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_usuario` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(45) DEFAULT NULL,
  `senha` varchar(45) DEFAULT NULL,
  `status` varchar(45) DEFAULT NULL,
  `dataNascimento` date DEFAULT NULL,
  `telefone` varchar(45) DEFAULT NULL,
  `email` varchar(45) DEFAULT NULL,
  `endereco` varchar(45) NOT NULL,
  `codigo_sexo` int(11) NOT NULL,
  `userName` varchar(45) DEFAULT NULL,
  `idTipoUsuario` int(10) unsigned NOT NULL DEFAULT '1',
  `sobreNome` varchar(50) DEFAULT NULL,
  `idStatus` int(11) DEFAULT '1',
  `dataUltimoAcesso` datetime DEFAULT NULL,
  PRIMARY KEY (`codigo`),
  KEY `fk_tb_usuario_tb_sexo1` (`codigo_sexo`),
  KEY `FK_tb_usuario_2` (`idTipoUsuario`),
  KEY `Fk_Status_id` (`idStatus`),
  CONSTRAINT `Fk_Status_id` FOREIGN KEY (`idStatus`) REFERENCES `tb_status` (`idStatus`),
  CONSTRAINT `FK_tb_usuario_2` FOREIGN KEY (`idTipoUsuario`) REFERENCES `tb_tipo_usuario` (`idTipoUsuario`),
  CONSTRAINT `fk_tb_usuario_tb_sexo1` FOREIGN KEY (`codigo_sexo`) REFERENCES `tb_sexo` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_validade` (
  `pk_validade` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `data_inicio` date NOT NULL,
  `data_fim` date NOT NULL,
  PRIMARY KEY (`pk_validade`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_vasilhame` (
  `pk_vasilhame` int(10) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) DEFAULT NULL,
  `qtd_existente` double DEFAULT NULL,
  `fk_produto` int(11) DEFAULT NULL,
  `fk_armazem` int(10) unsigned DEFAULT '1',
  PRIMARY KEY (`pk_vasilhame`),
  KEY `produto` (`fk_produto`),
  KEY `pk_vasilhame_armazem` (`fk_armazem`),
  CONSTRAINT `pk_vasilhame_armazem` FOREIGN KEY (`fk_armazem`) REFERENCES `tb_armazem` (`codigo`),
  CONSTRAINT `produto` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_venda` (
  `codigo` int(11) NOT NULL AUTO_INCREMENT,
  `dataVenda` datetime DEFAULT NULL,
  `total_venda` decimal(30,2) NOT NULL,
  `performance` varchar(45) NOT NULL DEFAULT 'false',
  `credito` varchar(45) NOT NULL DEFAULT 'false',
  `valor_entregue` decimal(30,2) NOT NULL,
  `troco` decimal(30,2) NOT NULL,
  `hora` time DEFAULT NULL,
  `nome_cliente` varchar(200) NOT NULL,
  `status_eliminado` varchar(45) NOT NULL DEFAULT 'false',
  `desconto_total` decimal(30,2) DEFAULT '0.00' COMMENT 'Total Geral dos Desconto (desconto comercial + desconto financeiro)',
  `total_iva` decimal(30,2) DEFAULT NULL COMMENT 'Total dos impostos (IVA)',
  `total_geral` decimal(30,2) NOT NULL,
  `cod_fact` varchar(100) DEFAULT NULL,
  `assinatura` varchar(100) DEFAULT NULL,
  `hash_cod` varchar(1000) DEFAULT NULL,
  `obs` varchar(700) DEFAULT NULL,
  `ref_cod_fact` varchar(100) DEFAULT NULL,
  `total_por_extenso` varchar(200) DEFAULT NULL,
  `status_recibo` tinyint(4) DEFAULT '0',
  `desconto_comercial` decimal(30,2) DEFAULT '0.00',
  `desconto_financeiro` decimal(30,2) DEFAULT '0.00',
  `total_incidencia` decimal(30,2) DEFAULT '0.00',
  `local_carga` varchar(75) DEFAULT NULL,
  `local_descarga` varchar(75) DEFAULT NULL,
  `idBanco` int(11) DEFAULT '1',
  `codigo_usuario` int(11) NOT NULL,
  `codigo_cliente` int(11) NOT NULL,
  `idArmazemFK` int(10) unsigned NOT NULL DEFAULT '1',
  `fk_documento` int(11) NOT NULL,
  `fk_ano_economico` int(11) NOT NULL,
  `fk_cambio` int(11) NOT NULL,
  `dataVencimento` date DEFAULT NULL,
  `cliente_nif` varchar(75) DEFAULT NULL,
  `total_incidencia_isento` decimal(30,2) DEFAULT '0.00',
  `ref_data_fact` datetime DEFAULT NULL,
  `cont` int(11) DEFAULT '0',
  `nome_consumidor_final` varchar(100) DEFAULT NULL,
  `referencia` varchar(1000) DEFAULT NULL,
  `matricula` varchar(45) DEFAULT NULL,
  `modelo` varchar(45) DEFAULT NULL,
  `num_chassi` varchar(45) DEFAULT NULL,
  `num_motor` varchar(45) DEFAULT NULL,
  `kilometro` varchar(45) DEFAULT NULL,
  `nome_motorista` varchar(100) DEFAULT NULL,
  `marca_carro` varchar(75) DEFAULT NULL,
  `cor_carro` varchar(75) DEFAULT NULL,
  `n_doc_motorista` varchar(700) DEFAULT NULL,
  `total_retencao` decimal(30,2) DEFAULT NULL,
  `gorjeta` decimal(30,2) DEFAULT NULL,
  `requestID` varchar(45) DEFAULT NULL,
  `estado` enum('V','I','P') DEFAULT NULL,
  `submissionUUID` varchar(1000) DEFAULT NULL,
  `status_convertido_consulta` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`codigo`),
  UNIQUE KEY `cod_fact_UNIQUE` (`cod_fact`) USING BTREE,
  KEY `fk_tb_venda_tb_usuario1` (`codigo_usuario`),
  KEY `fk_tb_venda_tb_cliente1` (`codigo_cliente`),
  KEY `FK_tb_venda_3` (`idArmazemFK`),
  KEY `fk_tb_usuario_banco` (`idBanco`),
  KEY `fk_tb_venda_documento1_idx` (`fk_documento`),
  KEY `fk_tb_venda_ano_economico1_idx` (`fk_ano_economico`),
  KEY `fk_tb_venda_cambio1_idx` (`fk_cambio`),
  KEY `assinatura_UNIQUE` (`assinatura`) USING BTREE,
  KEY `idx_tb_venda_dataVenda` (`dataVenda`),
  KEY `idx_tb_venda_usuario_data` (`codigo_usuario`,`dataVenda`),
  CONSTRAINT `fk_tb_usuario_banco` FOREIGN KEY (`idBanco`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `FK_tb_venda_3` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`),
  CONSTRAINT `fk_tb_venda_ano_economico1` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_venda_cambio1` FOREIGN KEY (`fk_cambio`) REFERENCES `cambio` (`pk_cambio`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_venda_documento1` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_tb_venda_tb_usuario1` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `newfk_cod_cliente` FOREIGN KEY (`codigo_cliente`) REFERENCES `tb_cliente` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `tb_whatsapp_agendamento` (
  `pk_agendamento` int(11) NOT NULL AUTO_INCREMENT,
  `fk_contacto` int(11) NOT NULL,
  `hora` char(5) NOT NULL,
  `dias` char(7) NOT NULL DEFAULT '1111111',
  `relatorios` varchar(255) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `ultimo_envio` datetime DEFAULT NULL,
  PRIMARY KEY (`pk_agendamento`),
  KEY `idx_whatsapp_ag_contacto` (`fk_contacto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_whatsapp_config` (
  `chave` varchar(60) NOT NULL,
  `valor` text,
  PRIMARY KEY (`chave`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_whatsapp_contacto` (
  `pk_contacto` int(11) NOT NULL AUTO_INCREMENT,
  `nome` varchar(120) NOT NULL,
  `cargo` varchar(80) DEFAULT NULL,
  `numero` varchar(20) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `data_registo` datetime DEFAULT NULL,
  `recebe_fecho` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`pk_contacto`),
  UNIQUE KEY `uk_whatsapp_numero` (`numero`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tb_whatsapp_envio` (
  `pk_envio` int(11) NOT NULL AUTO_INCREMENT,
  `data_envio` datetime NOT NULL,
  `fk_contacto` int(11) DEFAULT NULL,
  `nome` varchar(120) DEFAULT NULL,
  `numero` varchar(20) DEFAULT NULL,
  `relatorio` varchar(80) DEFAULT NULL,
  `modo` varchar(10) NOT NULL,
  `estado` varchar(10) NOT NULL,
  `detalhe` varchar(500) DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  PRIMARY KEY (`pk_envio`),
  KEY `idx_whatsapp_envio_data` (`data_envio`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `tipo_conta` (
  `pk_tipo_conta` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `designacao` varchar(75) NOT NULL,
  PRIMARY KEY (`pk_tipo_conta`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `transferencia_armazem` (
  `pk_transferencia_armazem` int(11) NOT NULL AUTO_INCREMENT,
  `data_hora` datetime DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  `nome_usuario` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`pk_transferencia_armazem`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `transferencia_bancaria` (
  `pk_transferencia` int(11) NOT NULL AUTO_INCREMENT,
  `data` date DEFAULT NULL,
  `hora` time DEFAULT NULL,
  `fk_banco_origem` int(11) DEFAULT NULL,
  `fk_banco_destino` int(11) DEFAULT NULL,
  `valor` double DEFAULT NULL,
  `fk_usuario` int(11) DEFAULT NULL,
  `descricao` varchar(900) DEFAULT NULL,
  `nborderaux` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_transferencia`),
  KEY `newfkBancoOrigem` (`fk_banco_origem`),
  KEY `newfkBancoDestino` (`fk_banco_destino`),
  KEY `newfkUsuario` (`fk_usuario`),
  CONSTRAINT `newfkBancoDestino` FOREIGN KEY (`fk_banco_destino`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `newfkBancoOrigem` FOREIGN KEY (`fk_banco_origem`) REFERENCES `tb_banco` (`idBanco`),
  CONSTRAINT `newfkUsuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS `turno` (
  `pk_turno` int(11) NOT NULL AUTO_INCREMENT,
  `data` date DEFAULT NULL,
  `hora_abertura` time DEFAULT NULL,
  `hora_fecho` time DEFAULT NULL,
  `turno` varchar(45) DEFAULT NULL,
  `fk_usuario` int(11) NOT NULL,
  PRIMARY KEY (`pk_turno`),
  KEY `fk_turno_tb_usuario1_idx` (`fk_usuario`),
  CONSTRAINT `fk_turno_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS `unidade` (
  `pk_unidade` int(11) NOT NULL AUTO_INCREMENT,
  `descricao` varchar(45) DEFAULT NULL,
  `abreviacao` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`pk_unidade`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- ---------------------------------------------------------------------
-- 4. Índices
-- ---------------------------------------------------------------------
-- @indice accesso_armazem|fk_accesso_armazem_tb_usuario1_idx|fk_usuario
ALTER TABLE `accesso_armazem` ADD KEY `fk_accesso_armazem_tb_usuario1_idx` (`fk_usuario`);
-- @indice accesso_armazem|fk_accesso_armazem_tb_armazem1_idx|fk_armazem
ALTER TABLE `accesso_armazem` ADD KEY `fk_accesso_armazem_tb_armazem1_idx` (`fk_armazem`);
-- @indice agregado_familiar|fk_agregado_familiar_tb_funcionario1_idx|fk_funcionario
ALTER TABLE `agregado_familiar` ADD KEY `fk_agregado_familiar_tb_funcionario1_idx` (`fk_funcionario`);
-- @indice amortizacao|fk_vendas_idx|fk_venda
ALTER TABLE `amortizacao` ADD KEY `fk_vendas_idx` (`fk_venda`);
-- @indice amortizacao|fk_usuarios_idx|fk_usuario
ALTER TABLE `amortizacao` ADD KEY `fk_usuarios_idx` (`fk_usuario`);
-- @indice amortizacao_divida|fk_usuario_armotizacoes_idx|fk_usuario
ALTER TABLE `amortizacao_divida` ADD KEY `fk_usuario_armotizacoes_idx` (`fk_usuario`);
-- @indice amortizacao_divida|fk_venda_amortizacoes_idx|fk_venda
ALTER TABLE `amortizacao_divida` ADD KEY `fk_venda_amortizacoes_idx` (`fk_venda`);
-- @indice anexos|fk_anexos_tb_funcionario1_idx|fk_funcionario
ALTER TABLE `anexos` ADD KEY `fk_anexos_tb_funcionario1_idx` (`fk_funcionario`);
-- @indice anexos|fk_anexos_tb_usuario1_idx|fk_usuario
ALTER TABLE `anexos` ADD KEY `fk_anexos_tb_usuario1_idx` (`fk_usuario`);
-- @indice ano_economico|serie_UNIQUE|serie
ALTER TABLE `ano_economico` ADD UNIQUE KEY `serie_UNIQUE` (`serie`);
-- @indice cambio|fk_cambio_moeda1_idx|fk_moeda
ALTER TABLE `cambio` ADD KEY `fk_cambio_moeda1_idx` (`fk_moeda`);
-- @indice compras|fk_compras_documento1_idx|fk_documento
ALTER TABLE `compras` ADD KEY `fk_compras_documento1_idx` (`fk_documento`);
-- @indice compras|fk_compras_tb_fornecedor1_idx|fk_fornecedor
ALTER TABLE `compras` ADD KEY `fk_compras_tb_fornecedor1_idx` (`fk_fornecedor`);
-- @indice compras|newfk_codigo_usuario|codigo_usuario
ALTER TABLE `compras` ADD KEY `newfk_codigo_usuario` (`codigo_usuario`);
-- @indice compras|newfk_fk_armazem|idArmazemFK
ALTER TABLE `compras` ADD KEY `newfk_fk_armazem` (`idArmazemFK`);
-- @indice compras|newfk_ano_economicos|fk_ano_economico
ALTER TABLE `compras` ADD KEY `newfk_ano_economicos` (`fk_ano_economico`);
-- @indice deposito_bancario|newfkBanc|fk_banco
ALTER TABLE `deposito_bancario` ADD KEY `newfkBanc` (`fk_banco`);
-- @indice deposito_bancario|newfkUsuari|fk_usuario
ALTER TABLE `deposito_bancario` ADD KEY `newfkUsuari` (`fk_usuario`);
-- @indice entrada_tesouraria|newfkUserss|fk_usuario
ALTER TABLE `entrada_tesouraria` ADD KEY `newfkUserss` (`fk_usuario`);
-- @indice entrada_tesouraria|newfk_bank|fk_banco
ALTER TABLE `entrada_tesouraria` ADD KEY `newfk_bank` (`fk_banco`);
-- @indice fecho_contrato|fk_fecho_contrato_tb_funcionario1_idx|fk_funcionario
ALTER TABLE `fecho_contrato` ADD KEY `fk_fecho_contrato_tb_funcionario1_idx` (`fk_funcionario`);
-- @indice fecho_contrato|fk_fecho_contrato_tb_usuario1_idx|fk_usuario
ALTER TABLE `fecho_contrato` ADD KEY `fk_fecho_contrato_tb_usuario1_idx` (`fk_usuario`);
-- @indice fecho_periodo|fk_fecho_periodo_tb_usuario1_idx|fk_usuario
ALTER TABLE `fecho_periodo` ADD KEY `fk_fecho_periodo_tb_usuario1_idx` (`fk_usuario`);
-- @indice fecho_periodo|fk_fecho_periodo_tb_ano1_idx|fk_ano
ALTER TABLE `fecho_periodo` ADD KEY `fk_fecho_periodo_tb_ano1_idx` (`fk_ano`);
-- @indice fecho_periodo|fk_fecho_periodo_tb_mes_rh1_idx|fk_periodo
ALTER TABLE `fecho_periodo` ADD KEY `fk_fecho_periodo_tb_mes_rh1_idx` (`fk_periodo`);
-- @indice forma_pagamento_item|fk_vend_idx|fk_venda
ALTER TABLE `forma_pagamento_item` ADD KEY `fk_vend_idx` (`fk_venda`);
-- @indice forma_pagamento_item|fk_forma_pagamento_idx|fk_forma_pagamento
ALTER TABLE `forma_pagamento_item` ADD KEY `fk_forma_pagamento_idx` (`fk_forma_pagamento`);
-- @indice ginasio_pedido|idx_ginasio_pedido_estado|estado,fk_cliente
ALTER TABLE `ginasio_pedido` ADD KEY `idx_ginasio_pedido_estado` (`estado`,`fk_cliente`);
-- @indice ginasio_pedido|idx_ginasio_pedido_venda|fk_venda
ALTER TABLE `ginasio_pedido` ADD KEY `idx_ginasio_pedido_venda` (`fk_venda`);
-- @indice grupo|designacao_UNIQUE|designacao
ALTER TABLE `grupo` ADD UNIQUE KEY `designacao_UNIQUE` (`designacao`);
-- @indice item_caixa|fk_item_caixa_caixa1_idx|fk_caixa
ALTER TABLE `item_caixa` ADD KEY `fk_item_caixa_caixa1_idx` (`fk_caixa`);
-- @indice item_caixa|fk_item_caixa_forma_pagamento1_idx|fk_forma_pagamento
ALTER TABLE `item_caixa` ADD KEY `fk_item_caixa_forma_pagamento1_idx` (`fk_forma_pagamento`);
-- @indice item_compras|fk_item_compras_tb_produto1_idx|fk_produto
ALTER TABLE `item_compras` ADD KEY `fk_item_compras_tb_produto1_idx` (`fk_produto`);
-- @indice item_compras|fk_item_compras_compras1_idx|fk_compra
ALTER TABLE `item_compras` ADD KEY `fk_item_compras_compras1_idx` (`fk_compra`);
-- @indice item_recibo_rh|fk_item_recibo_rh_recibo_rh1_idx|fk_recibo_rh
ALTER TABLE `item_recibo_rh` ADD KEY `fk_item_recibo_rh_recibo_rh1_idx` (`fk_recibo_rh`);
-- @indice item_salario_extra|fk_item_salario_extra_master_table1_idx|fk_master_table
ALTER TABLE `item_salario_extra` ADD KEY `fk_item_salario_extra_master_table1_idx` (`fk_master_table`);
-- @indice item_salario_extra|fk_item_salario_extra_tb_funcionario1_idx|fk_tb_funcionario
ALTER TABLE `item_salario_extra` ADD KEY `fk_item_salario_extra_tb_funcionario1_idx` (`fk_tb_funcionario`);
-- @indice item_salario_extra|fk_item_salario_extra_tb_usuario1_idx|fk_tb_usuario
ALTER TABLE `item_salario_extra` ADD KEY `fk_item_salario_extra_tb_usuario1_idx` (`fk_tb_usuario`);
-- @indice itens_nota|fk_itens_nota_notas1_idx|fk_nota
ALTER TABLE `itens_nota` ADD KEY `fk_itens_nota_notas1_idx` (`fk_nota`);
-- @indice levantamento_bancario|newfkBancs|fk_banco
ALTER TABLE `levantamento_bancario` ADD KEY `newfkBancs` (`fk_banco`);
-- @indice levantamento_bancario|newfkUsuar|fk_usuario
ALTER TABLE `levantamento_bancario` ADD KEY `newfkUsuar` (`fk_usuario`);
-- @indice linha_transferencia|fk_linha_transferencia_transferencia_armazem1_idx|fk_transferencia_armazem
ALTER TABLE `linha_transferencia` ADD KEY `fk_linha_transferencia_transferencia_armazem1_idx` (`fk_transferencia_armazem`);
-- @indice master_table|fk_master_table_master_table1_idx|fk_master_table
ALTER TABLE `master_table` ADD KEY `fk_master_table_master_table1_idx` (`fk_master_table`);
-- @indice mensalidade_cliente_historico|idx_cliente|cliente_id
ALTER TABLE `mensalidade_cliente_historico` ADD KEY `idx_cliente` (`cliente_id`);
-- @indice mensalidade_multa|idx_venda|venda_id
ALTER TABLE `mensalidade_multa` ADD KEY `idx_venda` (`venda_id`);
-- @indice mensalidade_multa|idx_cliente|cliente_id
ALTER TABLE `mensalidade_multa` ADD KEY `idx_cliente` (`cliente_id`);
-- @indice mensalidade_multa|idx_data|data
ALTER TABLE `mensalidade_multa` ADD KEY `idx_data` (`data`);
-- @indice modelo|fk_modelo_marca1_idx|fk_marca
ALTER TABLE `modelo` ADD KEY `fk_modelo_marca1_idx` (`fk_marca`);
-- @indice movimentacao|idx_movimentacao_produto_data|produto_id,data_mov
ALTER TABLE `movimentacao` ADD KEY `idx_movimentacao_produto_data` (`produto_id`,`data_mov`);
-- @indice notas|assinatura_UNIQUE|assinatura
ALTER TABLE `notas` ADD UNIQUE KEY `assinatura_UNIQUE` (`assinatura`);
-- @indice notas|fk_tb_venda_tb_usuario1|codigo_usuario
ALTER TABLE `notas` ADD KEY `fk_tb_venda_tb_usuario1` (`codigo_usuario`);
-- @indice notas|fk_tb_venda_tb_cliente1|codigo_cliente
ALTER TABLE `notas` ADD KEY `fk_tb_venda_tb_cliente1` (`codigo_cliente`);
-- @indice notas|FK_tb_venda_3|idArmazemFK
ALTER TABLE `notas` ADD KEY `FK_tb_venda_3` (`idArmazemFK`);
-- @indice notas|fk_tb_usuario_banco|idBanco
ALTER TABLE `notas` ADD KEY `fk_tb_usuario_banco` (`idBanco`);
-- @indice notas|fk_tb_venda_documento1_idx|fk_documento
ALTER TABLE `notas` ADD KEY `fk_tb_venda_documento1_idx` (`fk_documento`);
-- @indice notas|fk_tb_venda_ano_economico1_idx|fk_ano_economico
ALTER TABLE `notas` ADD KEY `fk_tb_venda_ano_economico1_idx` (`fk_ano_economico`);
-- @indice notas|fk_tb_venda_cambio1_idx|fk_cambio
ALTER TABLE `notas` ADD KEY `fk_tb_venda_cambio1_idx` (`fk_cambio`);
-- @indice notas_compras|fk_bancos_idx|idBanco
ALTER TABLE `notas_compras` ADD KEY `fk_bancos_idx` (`idBanco`);
-- @indice notas_compras|fkUsers_idx|codigo_usuario
ALTER TABLE `notas_compras` ADD KEY `fkUsers_idx` (`codigo_usuario`);
-- @indice notas_compras|fk_forn_idx|fk_fornecedor
ALTER TABLE `notas_compras` ADD KEY `fk_forn_idx` (`fk_fornecedor`);
-- @indice notas_compras|codigo_armaze_idx|idArmazemFK
ALTER TABLE `notas_compras` ADD KEY `codigo_armaze_idx` (`idArmazemFK`);
-- @indice notas_compras|fk_docs_idx|fk_documento
ALTER TABLE `notas_compras` ADD KEY `fk_docs_idx` (`fk_documento`);
-- @indice notas_compras|ano_econ_idx|fk_ano_economico
ALTER TABLE `notas_compras` ADD KEY `ano_econ_idx` (`fk_ano_economico`);
-- @indice notas_item|fk_venda_idx_1|fk_venda
ALTER TABLE `notas_item` ADD KEY `fk_venda_idx_1` (`fk_venda`);
-- @indice notas_item|fk_produto_idx|fk_produto
ALTER TABLE `notas_item` ADD KEY `fk_produto_idx` (`fk_produto`);
-- @indice notas_item|fk_preco_12_idx|fk_preco
ALTER TABLE `notas_item` ADD KEY `fk_preco_12_idx` (`fk_preco`);
-- @indice notas_item|fk_nota_12_idx|fk_nota
ALTER TABLE `notas_item` ADD KEY `fk_nota_12_idx` (`fk_nota`);
-- @indice notas_item_compras|codig_compra_idx|fk_compras
ALTER TABLE `notas_item_compras` ADD KEY `codig_compra_idx` (`fk_compras`);
-- @indice notas_item_compras|cod_prods_idx|fk_produto
ALTER TABLE `notas_item_compras` ADD KEY `cod_prods_idx` (`fk_produto`);
-- @indice notas_item_compras|cod_not_idx|fk_nota_compras
ALTER TABLE `notas_item_compras` ADD KEY `cod_not_idx` (`fk_nota_compras`);
-- @indice pagamento_subsidio_feria_natal|fk_pagamento_subsidio_feria_natal_tb_funcionario1_idx|fk_funcionario
ALTER TABLE `pagamento_subsidio_feria_natal` ADD KEY `fk_pagamento_subsidio_feria_natal_tb_funcionario1_idx` (`fk_funcionario`);
-- @indice pagamento_subsidio_feria_natal|fk_pagamento_subsidio_feria_natal_tb_usuario1_idx|fk_usuario
ALTER TABLE `pagamento_subsidio_feria_natal` ADD KEY `fk_pagamento_subsidio_feria_natal_tb_usuario1_idx` (`fk_usuario`);
-- @indice pedido_feria|fk_pedido_feria_tb_funcionario1_idx|fk_funcionario
ALTER TABLE `pedido_feria` ADD KEY `fk_pedido_feria_tb_funcionario1_idx` (`fk_funcionario`);
-- @indice pedido_feria|fk_pedido_feria_tb_usuario1_idx|fk_usuario
ALTER TABLE `pedido_feria` ADD KEY `fk_pedido_feria_tb_usuario1_idx` (`fk_usuario`);
-- @indice previo_aviso|fk_previo_aviso_tb_usuario1_idx|fk_usuario
ALTER TABLE `previo_aviso` ADD KEY `fk_previo_aviso_tb_usuario1_idx` (`fk_usuario`);
-- @indice previo_aviso|fk_previo_aviso_tb_funcionario1_idx|fk_funcionario
ALTER TABLE `previo_aviso` ADD KEY `fk_previo_aviso_tb_funcionario1_idx` (`fk_funcionario`);
-- @indice produto_imposto|fk_produto_imposto_tb_produto1_idx|fk_produto
ALTER TABLE `produto_imposto` ADD KEY `fk_produto_imposto_tb_produto1_idx` (`fk_produto`);
-- @indice produto_imposto|fk_produto_imposto_imposto1_idx|fk_imposto
ALTER TABLE `produto_imposto` ADD KEY `fk_produto_imposto_imposto1_idx` (`fk_imposto`);
-- @indice produto_isento|fk_produto_isento_produtos_motivos_isensao1_idx|fk_produtos_motivos_isensao
ALTER TABLE `produto_isento` ADD KEY `fk_produto_isento_produtos_motivos_isensao1_idx` (`fk_produtos_motivos_isensao`);
-- @indice produto_isento|fk_produto_isento_tb_produto1|fk_produto
ALTER TABLE `produto_isento` ADD KEY `fk_produto_isento_tb_produto1` (`fk_produto`);
-- @indice promocao|fk_promocao_tb_usuario1_idx|fk_usuario
ALTER TABLE `promocao` ADD KEY `fk_promocao_tb_usuario1_idx` (`fk_usuario`);
-- @indice recibo_rh|fk_recibo_rh_forma_pagamento1_idx|fk_forma_pagamento
ALTER TABLE `recibo_rh` ADD KEY `fk_recibo_rh_forma_pagamento1_idx` (`fk_forma_pagamento`);
-- @indice recibo_rh|fk_recibo_rh_tb_funcionario1_idx|fk_funcionario
ALTER TABLE `recibo_rh` ADD KEY `fk_recibo_rh_tb_funcionario1_idx` (`fk_funcionario`);
-- @indice recibo_rh|fk_fecho_periodo_idx|fk_fecho_periodo
ALTER TABLE `recibo_rh` ADD KEY `fk_fecho_periodo_idx` (`fk_fecho_periodo`);
-- @indice rh_processo_disciplinar|fk_funcionario|fk_funcionario
ALTER TABLE `rh_processo_disciplinar` ADD KEY `fk_funcionario` (`fk_funcionario`);
-- @indice rh_processo_evento|fk_processo|fk_processo
ALTER TABLE `rh_processo_evento` ADD KEY `fk_processo` (`fk_processo`);
-- @indice saidas_tesouraria|newfkUsers|fk_usuario
ALTER TABLE `saidas_tesouraria` ADD KEY `newfkUsers` (`fk_usuario`);
-- @indice saidas_tesouraria|newfkBanks|fk_banco
ALTER TABLE `saidas_tesouraria` ADD KEY `newfkBanks` (`fk_banco`);
-- @indice servico_retencao|fk_prods_idx|fk_produto
ALTER TABLE `servico_retencao` ADD KEY `fk_prods_idx` (`fk_produto`);
-- @indice servico_retencao|fk_retencao_idx|fk_retencao
ALTER TABLE `servico_retencao` ADD KEY `fk_retencao_idx` (`fk_retencao`);
-- @indice tb_acerto|Fk_produto|idProduto
ALTER TABLE `tb_acerto` ADD KEY `Fk_produto` (`idProduto`);
-- @indice stock_diario|idx_stock_diario_produto_armazem_data|produto_id,armazem_id,data_registro
ALTER TABLE `stock_diario` ADD KEY `idx_stock_diario_produto_armazem_data` (`produto_id`,`armazem_id`,`data_registro`);
-- @indice tb_acerto|Fk_user|idUsuario
ALTER TABLE `tb_acerto` ADD KEY `Fk_user` (`idUsuario`);
-- @indice tb_acerto|Fk_armazem|idArmazemFK
ALTER TABLE `tb_acerto` ADD KEY `Fk_armazem` (`idArmazemFK`);
-- @indice tb_adiantamento|Fkfuncionar|idFuncionarioFK
ALTER TABLE `tb_adiantamento` ADD KEY `Fkfuncionar` (`idFuncionarioFK`);
-- @indice tb_conta|FkBanco|idBancoFK
ALTER TABLE `tb_conta` ADD KEY `FkBanco` (`idBancoFK`);
-- @indice tb_conta|FkFunciona|idFuncionarioFK
ALTER TABLE `tb_conta` ADD KEY `FkFunciona` (`idFuncionarioFK`);
-- @indice tb_desconto|fk_tb_desconto_tb_produto1_idx|fk_produto
ALTER TABLE `tb_desconto` ADD KEY `fk_tb_desconto_tb_produto1_idx` (`fk_produto`);
-- @indice tb_desconto|fk_tb_desconto_tb_cliente1_idx|fk_cliente
ALTER TABLE `tb_desconto` ADD KEY `fk_tb_desconto_tb_cliente1_idx` (`fk_cliente`);
-- @indice tb_desconto|fk_tb_desconto_tb_usuario1_idx|fk_usuario
ALTER TABLE `tb_desconto` ADD KEY `fk_tb_desconto_tb_usuario1_idx` (`fk_usuario`);
-- @indice tb_desconto_regra_cliente|idx_drc_cliente|fk_cliente
ALTER TABLE `tb_desconto_regra_cliente` ADD KEY `idx_drc_cliente` (`fk_cliente`);
-- @indice tb_desconto_regra_produto|idx_drp_produto|fk_produto
ALTER TABLE `tb_desconto_regra_produto` ADD KEY `idx_drp_produto` (`fk_produto`);
-- @indice tb_email_agendamento|idx_email_ag_contacto|fk_contacto
ALTER TABLE `tb_email_agendamento` ADD KEY `idx_email_ag_contacto` (`fk_contacto`);
-- @indice tb_email_contacto|uk_email_endereco|email
ALTER TABLE `tb_email_contacto` ADD UNIQUE KEY `uk_email_endereco` (`email`);
-- @indice tb_email_envio|idx_email_envio_data|data_envio
ALTER TABLE `tb_email_envio` ADD KEY `idx_email_envio_data` (`data_envio`);
-- @indice tb_encomenda|FK_tb_encomenda_1|idCliente
ALTER TABLE `tb_encomenda` ADD KEY `FK_tb_encomenda_1` (`idCliente`);
-- @indice tb_encomenda|FK_tb_encomenda_2|idUsuario
ALTER TABLE `tb_encomenda` ADD KEY `FK_tb_encomenda_2` (`idUsuario`);
-- @indice tb_entrada|FK_tb_entrada_1|idUsuario
ALTER TABLE `tb_entrada` ADD KEY `FK_tb_entrada_1` (`idUsuario`);
-- @indice tb_entrada|FK_tb_entrada_3|idArmazemFK
ALTER TABLE `tb_entrada` ADD KEY `FK_tb_entrada_3` (`idArmazemFK`) USING BTREE;
-- @indice tb_entrada_vasilhame|usuario|fk_usuario
ALTER TABLE `tb_entrada_vasilhame` ADD KEY `usuario` (`fk_usuario`);
-- @indice tb_entrada_vasilhame|armazem|fk_amazem
ALTER TABLE `tb_entrada_vasilhame` ADD KEY `armazem` (`fk_amazem`) USING BTREE;
-- @indice tb_estorno|usuarioFk_idx|fk_usuario
ALTER TABLE `tb_estorno` ADD KEY `usuarioFk_idx` (`fk_usuario`);
-- @indice tb_estorno|armazensFk_idx|idArmazemFK
ALTER TABLE `tb_estorno` ADD KEY `armazensFk_idx` (`idArmazemFK`);
-- @indice tb_falta|FkFuncionai|idFuncionarioFK
ALTER TABLE `tb_falta` ADD KEY `FkFuncionai` (`idFuncionarioFK`);
-- @indice tb_fecho_geral|uk_fecho_geral_data|data_referencia
ALTER TABLE `tb_fecho_geral` ADD UNIQUE KEY `uk_fecho_geral_data` (`data_referencia`);
-- @indice tb_fornecedor|newfk_regime|fk_regime
ALTER TABLE `tb_fornecedor` ADD KEY `newfk_regime` (`fk_regime`);
-- @indice tb_funcionario|FkEstadoCivile|fk_estado_civil
ALTER TABLE `tb_funcionario` ADD KEY `FkEstadoCivile` (`fk_estado_civil`);
-- @indice tb_funcionario|FkFuncao|fk_funcao
ALTER TABLE `tb_funcionario` ADD KEY `FkFuncao` (`fk_funcao`);
-- @indice tb_funcionario|FkDepartamento|fk_departamento
ALTER TABLE `tb_funcionario` ADD KEY `FkDepartamento` (`fk_departamento`);
-- @indice tb_funcionario|FkGrauAca|fk_grau_academico
ALTER TABLE `tb_funcionario` ADD KEY `FkGrauAca` (`fk_grau_academico`);
-- @indice tb_funcionario|FkEspecial|fk_especialidade
ALTER TABLE `tb_funcionario` ADD KEY `FkEspecial` (`fk_especialidade`);
-- @indice tb_funcionario|FkStatu|idStatusFK
ALTER TABLE `tb_funcionario` ADD KEY `FkStatu` (`idStatusFK`);
-- @indice tb_funcionario|fkUsuario|fkUsuario
ALTER TABLE `tb_funcionario` ADD KEY `fkUsuario` (`fkUsuario`);
-- @indice tb_funcionario|fk_tb_funcionario_modalidade1_idx|fk_modalidade
ALTER TABLE `tb_funcionario` ADD KEY `fk_tb_funcionario_modalidade1_idx` (`fk_modalidade`);
-- @indice tb_funcionario|fk_tb_funcionario_empresa1_idx|fk_empresa
ALTER TABLE `tb_funcionario` ADD KEY `fk_tb_funcionario_empresa1_idx` (`fk_empresa`);
-- @indice tb_item_desconto_funcionario|FkTipoDesconto|idTipoDescontoFK
ALTER TABLE `tb_item_desconto_funcionario` ADD KEY `FkTipoDesconto` (`idTipoDescontoFK`);
-- @indice tb_item_desconto_funcionario|FkFuncionario|idFuncionarioFK
ALTER TABLE `tb_item_desconto_funcionario` ADD KEY `FkFuncionario` (`idFuncionarioFK`);
-- @indice tb_item_encomenda|FK_tb_item_encomenda_1|idEncomenda
ALTER TABLE `tb_item_encomenda` ADD KEY `FK_tb_item_encomenda_1` (`idEncomenda`);
-- @indice tb_item_encomenda|FK_tb_item_encomenda_2|idProduto
ALTER TABLE `tb_item_encomenda` ADD KEY `FK_tb_item_encomenda_2` (`idProduto`);
-- @indice tb_item_entrada_vasilhame|pk_vasilhame|fk_vasilhame
ALTER TABLE `tb_item_entrada_vasilhame` ADD KEY `pk_vasilhame` (`fk_vasilhame`);
-- @indice tb_item_entrada_vasilhame|pk_entrada_vasilhame|fk_entrada_vasilhame
ALTER TABLE `tb_item_entrada_vasilhame` ADD KEY `pk_entrada_vasilhame` (`fk_entrada_vasilhame`);
-- @indice tb_item_entradas|FK_tb_produtos|id_produto
ALTER TABLE `tb_item_entradas` ADD KEY `FK_tb_produtos` (`id_produto`);
-- @indice tb_item_entradas|FK_tb_entradas|fk_entradas
ALTER TABLE `tb_item_entradas` ADD KEY `FK_tb_entradas` (`fk_entradas`);
-- @indice tb_item_estorno|estornoFk_idx|fk_estorno
ALTER TABLE `tb_item_estorno` ADD KEY `estornoFk_idx` (`fk_estorno`);
-- @indice tb_item_estorno|produtosFk_idx|fk_produtos
ALTER TABLE `tb_item_estorno` ADD KEY `produtosFk_idx` (`fk_produtos`);
-- @indice tb_item_pedidos|Index_2_pk_lugares|fk_lugares
ALTER TABLE `tb_item_pedidos` ADD KEY `Index_2_pk_lugares` (`fk_lugares`);
-- @indice tb_item_pedidos|Index_3_fk_produtos|fk_produtos
ALTER TABLE `tb_item_pedidos` ADD KEY `Index_3_fk_produtos` (`fk_produtos`);
-- @indice tb_item_pedidos|Index_5_fk_pedidos|fk_pedidos
ALTER TABLE `tb_item_pedidos` ADD KEY `Index_5_fk_pedidos` (`fk_pedidos`);
-- @indice tb_item_permissao|FK_tb_item_permissao_1|idUsuario
ALTER TABLE `tb_item_permissao` ADD KEY `FK_tb_item_permissao_1` (`idUsuario`);
-- @indice tb_item_permissao|FK_tb_item_permissao_2|idPermissao
ALTER TABLE `tb_item_permissao` ADD KEY `FK_tb_item_permissao_2` (`idPermissao`);
-- @indice tb_item_pro_forma|fk_tb_item_pro_forma_tb_produto1_idx|fk_produto
ALTER TABLE `tb_item_pro_forma` ADD KEY `fk_tb_item_pro_forma_tb_produto1_idx` (`fk_produto`);
-- @indice tb_item_pro_forma|fk_tb_item_pro_forma_tb_pro_forma1_idx|fk_pro_forma
ALTER TABLE `tb_item_pro_forma` ADD KEY `fk_tb_item_pro_forma_tb_pro_forma1_idx` (`fk_pro_forma`);
-- @indice tb_item_pro_forma|fk_tb_item_pro_forma_tb_preco1_idx|fk_preco
ALTER TABLE `tb_item_pro_forma` ADD KEY `fk_tb_item_pro_forma_tb_preco1_idx` (`fk_preco`);
-- @indice tb_item_saidas|fk_saidas_prod_idx|fk_saidas_produtos
ALTER TABLE `tb_item_saidas` ADD KEY `fk_saidas_prod_idx` (`fk_saidas_produtos`);
-- @indice tb_item_saidas|fk_produtos_idx|fk_produtos
ALTER TABLE `tb_item_saidas` ADD KEY `fk_produtos_idx` (`fk_produtos`);
-- @indice tb_item_subsidios_funcionario|FkSubsidios|idSubsidioFK
ALTER TABLE `tb_item_subsidios_funcionario` ADD KEY `FkSubsidios` (`idSubsidioFK`);
-- @indice tb_item_subsidios_funcionario|FkFuncionarios|idFuncionarioFK
ALTER TABLE `tb_item_subsidios_funcionario` ADD KEY `FkFuncionarios` (`idFuncionarioFK`);
-- @indice tb_item_venda|fk_tb_venda_has_tb_produto_tb_produto1|codigo_produto
ALTER TABLE `tb_item_venda` ADD KEY `fk_tb_venda_has_tb_produto_tb_produto1` (`codigo_produto`);
-- @indice tb_item_venda|fk_tb_venda_has_tb_produto_tb_venda1|codigo_venda
ALTER TABLE `tb_item_venda` ADD KEY `fk_tb_venda_has_tb_produto_tb_venda1` (`codigo_venda`);
-- @indice tb_item_venda|FK_tb_item_venda_preco|fk_preco
ALTER TABLE `tb_item_venda` ADD KEY `FK_tb_item_venda_preco` (`fk_preco`);
-- @indice tb_item_venda|FK_tb_item_venda_4_fk_lugares|fk_lugares
ALTER TABLE `tb_item_venda` ADD KEY `FK_tb_item_venda_4_fk_lugares` (`fk_lugares`);
-- @indice tb_item_venda|FK_tb_item_venda_5_fk_mesas|fk_mesas
ALTER TABLE `tb_item_venda` ADD KEY `FK_tb_item_venda_5_fk_mesas` (`fk_mesas`);
-- @indice tb_municipio|FkProvincia|idProvincia
ALTER TABLE `tb_municipio` ADD KEY `FkProvincia` (`idProvincia`);
-- @indice tb_operacao_sistema|tb_operacao_usuario|fk_usuario
ALTER TABLE `tb_operacao_sistema` ADD KEY `tb_operacao_usuario` (`fk_usuario`);
-- @indice tb_pagamento_credito|FK_tb_pagamento_credito_1|codigo_venda
ALTER TABLE `tb_pagamento_credito` ADD KEY `FK_tb_pagamento_credito_1` (`codigo_venda`);
-- @indice tb_pedido|Index_2_pk_mesas|fk_mesas
ALTER TABLE `tb_pedido` ADD KEY `Index_2_pk_mesas` (`fk_mesas`);
-- @indice tb_preco|FK_tb_preco_produto|fk_produto
ALTER TABLE `tb_preco` ADD KEY `FK_tb_preco_produto` (`fk_produto`);
-- @indice tb_preco|FK_tb_preco_usuario|fk_usuario
ALTER TABLE `tb_preco` ADD KEY `FK_tb_preco_usuario` (`fk_usuario`);
-- @indice tb_pro_forma|fk_tb_pro_forma_tb_cliente1_idx|fk_cliente
ALTER TABLE `tb_pro_forma` ADD KEY `fk_tb_pro_forma_tb_cliente1_idx` (`fk_cliente`);
-- @indice tb_pro_forma|fk_tb_pro_forma_tb_usuario1_idx|fk_usuario
ALTER TABLE `tb_pro_forma` ADD KEY `fk_tb_pro_forma_tb_usuario1_idx` (`fk_usuario`);
-- @indice tb_produto|fk_tb_produto_tb_tipo_produto|cod_Tipo_Produto
ALTER TABLE `tb_produto` ADD KEY `fk_tb_produto_tb_tipo_produto` (`cod_Tipo_Produto`);
-- @indice tb_produto|fk_tb_produto_tb_fornecedor1|cod_fornecedores
ALTER TABLE `tb_produto` ADD KEY `fk_tb_produto_tb_fornecedor1` (`cod_fornecedores`);
-- @indice tb_produto|fk_tb_produto_modelo1_idx|fk_modelo
ALTER TABLE `tb_produto` ADD KEY `fk_tb_produto_modelo1_idx` (`fk_modelo`);
-- @indice tb_produto|fk_tb_produto_grupo1_idx|fk_grupo
ALTER TABLE `tb_produto` ADD KEY `fk_tb_produto_grupo1_idx` (`fk_grupo`);
-- @indice tb_produto|fk_tb_produto_tb_local1_idx|cod_local
ALTER TABLE `tb_produto` ADD KEY `fk_tb_produto_tb_local1_idx` (`cod_local`);
-- @indice tb_produto|fk_tb_produto_unidade1_idx|cod_unidade
ALTER TABLE `tb_produto` ADD KEY `fk_tb_produto_unidade1_idx` (`cod_unidade`);
-- @indice tb_produto_pecas|idx_produto_pecas_produto|fk_produto
ALTER TABLE `tb_produto_pecas` ADD KEY `idx_produto_pecas_produto` (`fk_produto`);
-- @indice tb_provincia|FkPais|idPais
ALTER TABLE `tb_provincia` ADD KEY `FkPais` (`idPais`);
-- @indice tb_saida_vasilhame|fk_tb_saida_vasilhame_armazem|fk_armazem
ALTER TABLE `tb_saida_vasilhame` ADD KEY `fk_tb_saida_vasilhame_armazem` (`fk_armazem`);
-- @indice tb_saida_vasilhame|fk_tb_saida_vasilhame_usuario|fk_usuario
ALTER TABLE `tb_saida_vasilhame` ADD KEY `fk_tb_saida_vasilhame_usuario` (`fk_usuario`);
-- @indice tb_saidas_produtos|fk_users_idx|fk_usuario
ALTER TABLE `tb_saidas_produtos` ADD KEY `fk_users_idx` (`fk_usuario`);
-- @indice tb_saidas_produtos|fk_armazens_idx|idArmazemFK
ALTER TABLE `tb_saidas_produtos` ADD KEY `fk_armazens_idx` (`idArmazemFK`);
-- @indice tb_salario|FkFuncionarioFK|idFuncionarioFK
ALTER TABLE `tb_salario` ADD KEY `FkFuncionarioFK` (`idFuncionarioFK`);
-- @indice tb_stock|fk_tb_stock_tb_produto1|cod_produto_codigo
ALTER TABLE `tb_stock` ADD KEY `fk_tb_stock_tb_produto1` (`cod_produto_codigo`);
-- @indice tb_stock|FK_tb_stock_2|cod_armazem
ALTER TABLE `tb_stock` ADD KEY `FK_tb_stock_2` (`cod_armazem`);
-- @indice tb_stock_mirrow|codigo_idx|cod_produto_codigo
ALTER TABLE `tb_stock_mirrow` ADD KEY `codigo_idx` (`cod_produto_codigo`);
-- @indice tb_stock_mirrow|codigo_idx1|cod_produto_codigo,cod_armazem
ALTER TABLE `tb_stock_mirrow` ADD KEY `codigo_idx1` (`cod_produto_codigo`,`cod_armazem`);
-- @indice tb_stock_mirrow|codigo_idx2|cod_armazem
ALTER TABLE `tb_stock_mirrow` ADD KEY `codigo_idx2` (`cod_armazem`);
-- @indice tb_tempo|FkFuncionarioss|idFuncionarioFK
ALTER TABLE `tb_tempo` ADD KEY `FkFuncionarioss` (`idFuncionarioFK`);
-- @indice tb_tipo_produto|fk_tb_tipo_produto_familia1_idx|fk_familia
ALTER TABLE `tb_tipo_produto` ADD KEY `fk_tb_tipo_produto_familia1_idx` (`fk_familia`);
-- @indice tb_usuario|fk_tb_usuario_tb_sexo1|codigo_sexo
ALTER TABLE `tb_usuario` ADD KEY `fk_tb_usuario_tb_sexo1` (`codigo_sexo`);
-- @indice tb_usuario|FK_tb_usuario_2|idTipoUsuario
ALTER TABLE `tb_usuario` ADD KEY `FK_tb_usuario_2` (`idTipoUsuario`);
-- @indice tb_usuario|Fk_Status_id|idStatus
ALTER TABLE `tb_usuario` ADD KEY `Fk_Status_id` (`idStatus`);
-- @indice tb_vasilhame|produto|fk_produto
ALTER TABLE `tb_vasilhame` ADD KEY `produto` (`fk_produto`);
-- @indice tb_vasilhame|pk_vasilhame_armazem|fk_armazem
ALTER TABLE `tb_vasilhame` ADD KEY `pk_vasilhame_armazem` (`fk_armazem`);
-- @indice tb_venda|cod_fact_UNIQUE|cod_fact
ALTER TABLE `tb_venda` ADD UNIQUE KEY `cod_fact_UNIQUE` (`cod_fact`) USING BTREE;
-- @indice tb_venda|fk_tb_venda_tb_usuario1|codigo_usuario
ALTER TABLE `tb_venda` ADD KEY `fk_tb_venda_tb_usuario1` (`codigo_usuario`);
-- @indice tb_venda|fk_tb_venda_tb_cliente1|codigo_cliente
ALTER TABLE `tb_venda` ADD KEY `fk_tb_venda_tb_cliente1` (`codigo_cliente`);
-- @indice tb_venda|FK_tb_venda_3|idArmazemFK
ALTER TABLE `tb_venda` ADD KEY `FK_tb_venda_3` (`idArmazemFK`);
-- @indice tb_venda|fk_tb_usuario_banco|idBanco
ALTER TABLE `tb_venda` ADD KEY `fk_tb_usuario_banco` (`idBanco`);
-- @indice tb_venda|fk_tb_venda_documento1_idx|fk_documento
ALTER TABLE `tb_venda` ADD KEY `fk_tb_venda_documento1_idx` (`fk_documento`);
-- @indice tb_venda|fk_tb_venda_ano_economico1_idx|fk_ano_economico
ALTER TABLE `tb_venda` ADD KEY `fk_tb_venda_ano_economico1_idx` (`fk_ano_economico`);
-- @indice tb_venda|fk_tb_venda_cambio1_idx|fk_cambio
ALTER TABLE `tb_venda` ADD KEY `fk_tb_venda_cambio1_idx` (`fk_cambio`);
-- @indice tb_venda|assinatura_UNIQUE|assinatura
ALTER TABLE `tb_venda` ADD KEY `assinatura_UNIQUE` (`assinatura`) USING BTREE;
-- @indice tb_venda|idx_tb_venda_dataVenda|dataVenda
ALTER TABLE `tb_venda` ADD KEY `idx_tb_venda_dataVenda` (`dataVenda`);
-- @indice tb_venda|idx_tb_venda_usuario_data|codigo_usuario,dataVenda
ALTER TABLE `tb_venda` ADD KEY `idx_tb_venda_usuario_data` (`codigo_usuario`,`dataVenda`);
-- @indice tb_whatsapp_agendamento|idx_whatsapp_ag_contacto|fk_contacto
ALTER TABLE `tb_whatsapp_agendamento` ADD KEY `idx_whatsapp_ag_contacto` (`fk_contacto`);
-- @indice tb_whatsapp_contacto|uk_whatsapp_numero|numero
ALTER TABLE `tb_whatsapp_contacto` ADD UNIQUE KEY `uk_whatsapp_numero` (`numero`);
-- @indice tb_whatsapp_envio|idx_whatsapp_envio_data|data_envio
ALTER TABLE `tb_whatsapp_envio` ADD KEY `idx_whatsapp_envio_data` (`data_envio`);
-- @indice transferencia_bancaria|newfkBancoOrigem|fk_banco_origem
ALTER TABLE `transferencia_bancaria` ADD KEY `newfkBancoOrigem` (`fk_banco_origem`);
-- @indice transferencia_bancaria|newfkBancoDestino|fk_banco_destino
ALTER TABLE `transferencia_bancaria` ADD KEY `newfkBancoDestino` (`fk_banco_destino`);
-- @indice transferencia_bancaria|newfkUsuario|fk_usuario
ALTER TABLE `transferencia_bancaria` ADD KEY `newfkUsuario` (`fk_usuario`);
-- @indice turno|fk_turno_tb_usuario1_idx|fk_usuario
ALTER TABLE `turno` ADD KEY `fk_turno_tb_usuario1_idx` (`fk_usuario`);

-- ---------------------------------------------------------------------
-- 5. Chaves estrangeiras
-- ---------------------------------------------------------------------
-- @fk accesso_armazem|fk_accesso_armazem_tb_armazem1|fk_armazem|tb_armazem
ALTER TABLE `accesso_armazem` ADD CONSTRAINT `fk_accesso_armazem_tb_armazem1` FOREIGN KEY (`fk_armazem`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk accesso_armazem|fk_accesso_armazem_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `accesso_armazem` ADD CONSTRAINT `fk_accesso_armazem_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk agregado_familiar|fk_agregado_familiar_tb_funcionario1|fk_funcionario|tb_funcionario
ALTER TABLE `agregado_familiar` ADD CONSTRAINT `fk_agregado_familiar_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk amortizacao|fk_usuarios|fk_usuario|tb_usuario
ALTER TABLE `amortizacao` ADD CONSTRAINT `fk_usuarios` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk amortizacao|fk_vendas|fk_venda|tb_venda
ALTER TABLE `amortizacao` ADD CONSTRAINT `fk_vendas` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk amortizacao_divida|fk_usuario_armotizacoes|fk_usuario|tb_usuario
ALTER TABLE `amortizacao_divida` ADD CONSTRAINT `fk_usuario_armotizacoes` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk amortizacao_divida|fk_venda_amortizacoes|fk_venda|tb_venda
ALTER TABLE `amortizacao_divida` ADD CONSTRAINT `fk_venda_amortizacoes` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk anexos|fk_anexos_tb_funcionario1|fk_funcionario|tb_funcionario
ALTER TABLE `anexos` ADD CONSTRAINT `fk_anexos_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk anexos|fk_anexos_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `anexos` ADD CONSTRAINT `fk_anexos_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk cambio|fk_cambio_moeda1|fk_moeda|moeda
ALTER TABLE `cambio` ADD CONSTRAINT `fk_cambio_moeda1` FOREIGN KEY (`fk_moeda`) REFERENCES `moeda` (`pk_moeda`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk compras|fk_compras_documento1|fk_documento|documento
ALTER TABLE `compras` ADD CONSTRAINT `fk_compras_documento1` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk compras|fk_compras_tb_fornecedor1|fk_fornecedor|tb_fornecedor
ALTER TABLE `compras` ADD CONSTRAINT `fk_compras_tb_fornecedor1` FOREIGN KEY (`fk_fornecedor`) REFERENCES `tb_fornecedor` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk compras|newfk_ano_economicos|fk_ano_economico|ano_economico
ALTER TABLE `compras` ADD CONSTRAINT `newfk_ano_economicos` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`);
-- @fk compras|newfk_codigo_usuario|codigo_usuario|tb_usuario
ALTER TABLE `compras` ADD CONSTRAINT `newfk_codigo_usuario` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk compras|newfk_fk_armazem|idArmazemFK|tb_armazem
ALTER TABLE `compras` ADD CONSTRAINT `newfk_fk_armazem` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`);
-- @fk deposito_bancario|newfkBanc|fk_banco|tb_banco
ALTER TABLE `deposito_bancario` ADD CONSTRAINT `newfkBanc` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`);
-- @fk deposito_bancario|newfkUsuari|fk_usuario|tb_usuario
ALTER TABLE `deposito_bancario` ADD CONSTRAINT `newfkUsuari` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk entrada_tesouraria|newfkUserss|fk_usuario|tb_usuario
ALTER TABLE `entrada_tesouraria` ADD CONSTRAINT `newfkUserss` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk entrada_tesouraria|newfk_bank|fk_banco|tb_banco
ALTER TABLE `entrada_tesouraria` ADD CONSTRAINT `newfk_bank` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`);
-- @fk fecho_contrato|fk_fecho_contrato_tb_funcionario1|fk_funcionario|tb_funcionario
ALTER TABLE `fecho_contrato` ADD CONSTRAINT `fk_fecho_contrato_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk fecho_contrato|fk_fecho_contrato_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `fecho_contrato` ADD CONSTRAINT `fk_fecho_contrato_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk fecho_periodo|fk_fecho_periodo_tb_ano1|fk_ano|tb_ano
ALTER TABLE `fecho_periodo` ADD CONSTRAINT `fk_fecho_periodo_tb_ano1` FOREIGN KEY (`fk_ano`) REFERENCES `tb_ano` (`idAno`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk fecho_periodo|fk_fecho_periodo_tb_mes_rh1|fk_periodo|tb_mes_rh
ALTER TABLE `fecho_periodo` ADD CONSTRAINT `fk_fecho_periodo_tb_mes_rh1` FOREIGN KEY (`fk_periodo`) REFERENCES `tb_mes_rh` (`pk_mes_rh`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk fecho_periodo|fk_fecho_periodo_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `fecho_periodo` ADD CONSTRAINT `fk_fecho_periodo_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk forma_pagamento_item|fk_forma_pagamento|fk_forma_pagamento|forma_pagamento
ALTER TABLE `forma_pagamento_item` ADD CONSTRAINT `fk_forma_pagamento` FOREIGN KEY (`fk_forma_pagamento`) REFERENCES `forma_pagamento` (`pk_forma_pagamento`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk forma_pagamento_item|fk_vend|fk_venda|tb_venda
ALTER TABLE `forma_pagamento_item` ADD CONSTRAINT `fk_vend` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_caixa|fk_item_caixa_caixa1|fk_caixa|caixa
ALTER TABLE `item_caixa` ADD CONSTRAINT `fk_item_caixa_caixa1` FOREIGN KEY (`fk_caixa`) REFERENCES `caixa` (`pk_caixa`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_caixa|fk_item_caixa_forma_pagamento1|fk_forma_pagamento|forma_pagamento
ALTER TABLE `item_caixa` ADD CONSTRAINT `fk_item_caixa_forma_pagamento1` FOREIGN KEY (`fk_forma_pagamento`) REFERENCES `forma_pagamento` (`pk_forma_pagamento`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_compras|fk_item_compras_compras1|fk_compra|compras
ALTER TABLE `item_compras` ADD CONSTRAINT `fk_item_compras_compras1` FOREIGN KEY (`fk_compra`) REFERENCES `compras` (`pk_compra`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_compras|fk_item_compras_tb_produto1|fk_produto|tb_produto
ALTER TABLE `item_compras` ADD CONSTRAINT `fk_item_compras_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_recibo_rh|fk_item_recibo_rh_recibo_rh1|fk_recibo_rh|recibo_rh
ALTER TABLE `item_recibo_rh` ADD CONSTRAINT `fk_item_recibo_rh_recibo_rh1` FOREIGN KEY (`fk_recibo_rh`) REFERENCES `recibo_rh` (`pk_recibo_rh`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_salario_extra|fk_item_salario_extra_master_table1|fk_master_table|master_table
ALTER TABLE `item_salario_extra` ADD CONSTRAINT `fk_item_salario_extra_master_table1` FOREIGN KEY (`fk_master_table`) REFERENCES `master_table` (`pk_master_table`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_salario_extra|fk_item_salario_extra_tb_funcionario1|fk_tb_funcionario|tb_funcionario
ALTER TABLE `item_salario_extra` ADD CONSTRAINT `fk_item_salario_extra_tb_funcionario1` FOREIGN KEY (`fk_tb_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk item_salario_extra|fk_item_salario_extra_tb_usuario1|fk_tb_usuario|tb_usuario
ALTER TABLE `item_salario_extra` ADD CONSTRAINT `fk_item_salario_extra_tb_usuario1` FOREIGN KEY (`fk_tb_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk itens_nota|fk_itens_nota_notas1|fk_nota|notas
ALTER TABLE `itens_nota` ADD CONSTRAINT `fk_itens_nota_notas1` FOREIGN KEY (`fk_nota`) REFERENCES `notas` (`pk_nota`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk levantamento_bancario|newfkBancs|fk_banco|tb_banco
ALTER TABLE `levantamento_bancario` ADD CONSTRAINT `newfkBancs` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`);
-- @fk levantamento_bancario|newfkUsuar|fk_usuario|tb_usuario
ALTER TABLE `levantamento_bancario` ADD CONSTRAINT `newfkUsuar` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk linha_transferencia|fk_linha_transferencia_transferencia_armazem1|fk_transferencia_armazem|transferencia_armazem
ALTER TABLE `linha_transferencia` ADD CONSTRAINT `fk_linha_transferencia_transferencia_armazem1` FOREIGN KEY (`fk_transferencia_armazem`) REFERENCES `transferencia_armazem` (`pk_transferencia_armazem`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk master_table|fk_master_table_master_table1|fk_master_table|master_table
ALTER TABLE `master_table` ADD CONSTRAINT `fk_master_table_master_table1` FOREIGN KEY (`fk_master_table`) REFERENCES `master_table` (`pk_master_table`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk modelo|fk_modelo_marca1|fk_marca|marca
ALTER TABLE `modelo` ADD CONSTRAINT `fk_modelo_marca1` FOREIGN KEY (`fk_marca`) REFERENCES `marca` (`pk_marca`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas|fk_tb_usuario_banco_1|idBanco|tb_banco
ALTER TABLE `notas` ADD CONSTRAINT `fk_tb_usuario_banco_1` FOREIGN KEY (`idBanco`) REFERENCES `tb_banco` (`idBanco`);
-- @fk notas|FK_tb_venda_31|idArmazemFK|tb_armazem
ALTER TABLE `notas` ADD CONSTRAINT `FK_tb_venda_31` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`);
-- @fk notas|fk_tb_venda_ano_economico11|fk_ano_economico|ano_economico
ALTER TABLE `notas` ADD CONSTRAINT `fk_tb_venda_ano_economico11` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas|fk_tb_venda_cambio11|fk_cambio|cambio
ALTER TABLE `notas` ADD CONSTRAINT `fk_tb_venda_cambio11` FOREIGN KEY (`fk_cambio`) REFERENCES `cambio` (`pk_cambio`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas|fk_tb_venda_documento11|fk_documento|documento
ALTER TABLE `notas` ADD CONSTRAINT `fk_tb_venda_documento11` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas|fk_tb_venda_tb_cliente11|codigo_cliente|tb_cliente
ALTER TABLE `notas` ADD CONSTRAINT `fk_tb_venda_tb_cliente11` FOREIGN KEY (`codigo_cliente`) REFERENCES `tb_cliente` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas|fk_tb_venda_tb_usuario11|codigo_usuario|tb_usuario
ALTER TABLE `notas` ADD CONSTRAINT `fk_tb_venda_tb_usuario11` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_compras|ano_econ|fk_ano_economico|ano_economico
ALTER TABLE `notas_compras` ADD CONSTRAINT `ano_econ` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_compras|codigo_armaze|idArmazemFK|tb_armazem
ALTER TABLE `notas_compras` ADD CONSTRAINT `codigo_armaze` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_compras|documentos_fk|fk_documento|documento
ALTER TABLE `notas_compras` ADD CONSTRAINT `documentos_fk` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_compras|fkUsers|codigo_usuario|tb_usuario
ALTER TABLE `notas_compras` ADD CONSTRAINT `fkUsers` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_compras|fk_bancos|idBanco|tb_banco
ALTER TABLE `notas_compras` ADD CONSTRAINT `fk_bancos` FOREIGN KEY (`idBanco`) REFERENCES `tb_banco` (`idBanco`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_compras|fk_forn|fk_fornecedor|tb_fornecedor
ALTER TABLE `notas_compras` ADD CONSTRAINT `fk_forn` FOREIGN KEY (`fk_fornecedor`) REFERENCES `tb_fornecedor` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_item|fk_nota_12|fk_nota|notas
ALTER TABLE `notas_item` ADD CONSTRAINT `fk_nota_12` FOREIGN KEY (`fk_nota`) REFERENCES `notas` (`pk_nota`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk notas_item|fk_preco|fk_preco|tb_preco
ALTER TABLE `notas_item` ADD CONSTRAINT `fk_preco` FOREIGN KEY (`fk_preco`) REFERENCES `tb_preco` (`pk_preco`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk notas_item|fk_produto_12|fk_produto|tb_produto
ALTER TABLE `notas_item` ADD CONSTRAINT `fk_produto_12` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk notas_item|fk_venda_12|fk_venda|tb_venda
ALTER TABLE `notas_item` ADD CONSTRAINT `fk_venda_12` FOREIGN KEY (`fk_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk notas_item_compras|codig_compra|fk_compras|compras
ALTER TABLE `notas_item_compras` ADD CONSTRAINT `codig_compra` FOREIGN KEY (`fk_compras`) REFERENCES `compras` (`pk_compra`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_item_compras|cod_not|fk_nota_compras|notas_compras
ALTER TABLE `notas_item_compras` ADD CONSTRAINT `cod_not` FOREIGN KEY (`fk_nota_compras`) REFERENCES `notas_compras` (`pk_nota_compras`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk notas_item_compras|cod_prods|fk_produto|tb_produto
ALTER TABLE `notas_item_compras` ADD CONSTRAINT `cod_prods` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk pagamento_subsidio_feria_natal|fk_pagamento_subsidio_feria_natal_tb_funcionario1|fk_funcionario|tb_funcionario
ALTER TABLE `pagamento_subsidio_feria_natal` ADD CONSTRAINT `fk_pagamento_subsidio_feria_natal_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk pagamento_subsidio_feria_natal|fk_pagamento_subsidio_feria_natal_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `pagamento_subsidio_feria_natal` ADD CONSTRAINT `fk_pagamento_subsidio_feria_natal_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk pedido_feria|fk_pedido_feria_tb_funcionario1|fk_funcionario|tb_funcionario
ALTER TABLE `pedido_feria` ADD CONSTRAINT `fk_pedido_feria_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk pedido_feria|fk_pedido_feria_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `pedido_feria` ADD CONSTRAINT `fk_pedido_feria_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk previo_aviso|fk_previo_aviso_tb_funcionario1|fk_funcionario|tb_funcionario
ALTER TABLE `previo_aviso` ADD CONSTRAINT `fk_previo_aviso_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk previo_aviso|fk_previo_aviso_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `previo_aviso` ADD CONSTRAINT `fk_previo_aviso_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk produto_imposto|fk_produto_imposto_imposto1|fk_imposto|imposto
ALTER TABLE `produto_imposto` ADD CONSTRAINT `fk_produto_imposto_imposto1` FOREIGN KEY (`fk_imposto`) REFERENCES `imposto` (`pk_imposto`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk produto_imposto|fk_produto_imposto_tb_produto1|fk_produto|tb_produto
ALTER TABLE `produto_imposto` ADD CONSTRAINT `fk_produto_imposto_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk produto_isento|fk_produto_isento_produtos_motivos_isensao1|fk_produtos_motivos_isensao|produtos_motivos_isensao
ALTER TABLE `produto_isento` ADD CONSTRAINT `fk_produto_isento_produtos_motivos_isensao1` FOREIGN KEY (`fk_produtos_motivos_isensao`) REFERENCES `produtos_motivos_isensao` (`pk_produtos_motivos_isensao`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk produto_isento|fk_produto_isento_tb_produto1|fk_produto|tb_produto
ALTER TABLE `produto_isento` ADD CONSTRAINT `fk_produto_isento_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk promocao|fk_promocao_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `promocao` ADD CONSTRAINT `fk_promocao_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk recibo_rh|fk_fecho_periodo|fk_fecho_periodo|fecho_periodo
ALTER TABLE `recibo_rh` ADD CONSTRAINT `fk_fecho_periodo` FOREIGN KEY (`fk_fecho_periodo`) REFERENCES `fecho_periodo` (`pk_fecho_periodo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk recibo_rh|fk_recibo_rh_forma_pagamento1|fk_forma_pagamento|forma_pagamento
ALTER TABLE `recibo_rh` ADD CONSTRAINT `fk_recibo_rh_forma_pagamento1` FOREIGN KEY (`fk_forma_pagamento`) REFERENCES `forma_pagamento` (`pk_forma_pagamento`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk recibo_rh|fk_recibo_rh_tb_funcionario1|fk_funcionario|tb_funcionario
ALTER TABLE `recibo_rh` ADD CONSTRAINT `fk_recibo_rh_tb_funcionario1` FOREIGN KEY (`fk_funcionario`) REFERENCES `tb_funcionario` (`idFuncionario`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk saidas_tesouraria|newfkBanks|fk_banco|tb_banco
ALTER TABLE `saidas_tesouraria` ADD CONSTRAINT `newfkBanks` FOREIGN KEY (`fk_banco`) REFERENCES `tb_banco` (`idBanco`);
-- @fk saidas_tesouraria|newfkUsers|fk_usuario|tb_usuario
ALTER TABLE `saidas_tesouraria` ADD CONSTRAINT `newfkUsers` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk servico_retencao|fk_prods|fk_produto|tb_produto
ALTER TABLE `servico_retencao` ADD CONSTRAINT `fk_prods` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk servico_retencao|fk_retencao|fk_retencao|retencao
ALTER TABLE `servico_retencao` ADD CONSTRAINT `fk_retencao` FOREIGN KEY (`fk_retencao`) REFERENCES `retencao` (`pk_retencao`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_acerto|Fk_armazem|idArmazemFK|tb_armazem
ALTER TABLE `tb_acerto` ADD CONSTRAINT `Fk_armazem` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`);
-- @fk tb_acerto|Fk_produto|idProduto|tb_produto
ALTER TABLE `tb_acerto` ADD CONSTRAINT `Fk_produto` FOREIGN KEY (`idProduto`) REFERENCES `tb_produto` (`codigo`);
-- @fk tb_acerto|Fk_user|idUsuario|tb_usuario
ALTER TABLE `tb_acerto` ADD CONSTRAINT `Fk_user` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_adiantamento|Fkfuncionar|idFuncionarioFK|tb_funcionario
ALTER TABLE `tb_adiantamento` ADD CONSTRAINT `Fkfuncionar` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`);
-- @fk tb_conta|FkBanco|idBancoFK|tb_banco
ALTER TABLE `tb_conta` ADD CONSTRAINT `FkBanco` FOREIGN KEY (`idBancoFK`) REFERENCES `tb_banco` (`idBanco`);
-- @fk tb_conta|FkFunciona|idFuncionarioFK|tb_funcionario
ALTER TABLE `tb_conta` ADD CONSTRAINT `FkFunciona` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`);
-- @fk tb_desconto|fk_tb_desconto_tb_cliente1|fk_cliente|tb_cliente
ALTER TABLE `tb_desconto` ADD CONSTRAINT `fk_tb_desconto_tb_cliente1` FOREIGN KEY (`fk_cliente`) REFERENCES `tb_cliente` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_desconto|fk_tb_desconto_tb_produto1|fk_produto|tb_produto
ALTER TABLE `tb_desconto` ADD CONSTRAINT `fk_tb_desconto_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_desconto|fk_tb_desconto_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `tb_desconto` ADD CONSTRAINT `fk_tb_desconto_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_encomenda|FK_tb_encomenda_1|idCliente|tb_clientes_encomenda
ALTER TABLE `tb_encomenda` ADD CONSTRAINT `FK_tb_encomenda_1` FOREIGN KEY (`idCliente`) REFERENCES `tb_clientes_encomenda` (`idCliente`);
-- @fk tb_encomenda|FK_tb_encomenda_2|idUsuario|tb_usuario
ALTER TABLE `tb_encomenda` ADD CONSTRAINT `FK_tb_encomenda_2` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_entrada|FK_tb_entrada_1|idUsuario|tb_usuario
ALTER TABLE `tb_entrada` ADD CONSTRAINT `FK_tb_entrada_1` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_entrada|FK_tb_entrada_3|idArmazemFK|tb_armazem
ALTER TABLE `tb_entrada` ADD CONSTRAINT `FK_tb_entrada_3` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`);
-- @fk tb_entrada_vasilhame|armazem|fk_amazem|tb_armazem
ALTER TABLE `tb_entrada_vasilhame` ADD CONSTRAINT `armazem` FOREIGN KEY (`fk_amazem`) REFERENCES `tb_armazem` (`codigo`);
-- @fk tb_entrada_vasilhame|usuario|fk_usuario|tb_usuario
ALTER TABLE `tb_entrada_vasilhame` ADD CONSTRAINT `usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_estorno|armazensFk|idArmazemFK|tb_armazem
ALTER TABLE `tb_estorno` ADD CONSTRAINT `armazensFk` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_estorno|usuarioFk|fk_usuario|tb_usuario
ALTER TABLE `tb_estorno` ADD CONSTRAINT `usuarioFk` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_falta|FkFuncionai|idFuncionarioFK|tb_funcionario
ALTER TABLE `tb_falta` ADD CONSTRAINT `FkFuncionai` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`);
-- @fk tb_fornecedor|newfk_regime|fk_regime|regime
ALTER TABLE `tb_fornecedor` ADD CONSTRAINT `newfk_regime` FOREIGN KEY (`fk_regime`) REFERENCES `regime` (`pk_regime`);
-- @fk tb_funcionario|FkDepartamento|fk_departamento|tb_departamento
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `FkDepartamento` FOREIGN KEY (`fk_departamento`) REFERENCES `tb_departamento` (`pk_departamento`);
-- @fk tb_funcionario|FkEspecial|fk_especialidade|tb_especialidade
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `FkEspecial` FOREIGN KEY (`fk_especialidade`) REFERENCES `tb_especialidade` (`pk_especialidade`);
-- @fk tb_funcionario|FkEstadoCivile|fk_estado_civil|tb_estado_civil
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `FkEstadoCivile` FOREIGN KEY (`fk_estado_civil`) REFERENCES `tb_estado_civil` (`pk_estado_civil`);
-- @fk tb_funcionario|FkFuncao|fk_funcao|tb_funcao
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `FkFuncao` FOREIGN KEY (`fk_funcao`) REFERENCES `tb_funcao` (`pk_funcao`);
-- @fk tb_funcionario|FkGrauAca|fk_grau_academico|tb_grau_academico
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `FkGrauAca` FOREIGN KEY (`fk_grau_academico`) REFERENCES `tb_grau_academico` (`pk_grau_academico`);
-- @fk tb_funcionario|FkStatu|idStatusFK|tb_status
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `FkStatu` FOREIGN KEY (`idStatusFK`) REFERENCES `tb_status` (`idStatus`);
-- @fk tb_funcionario|fkUsuario|fkUsuario|tb_usuario
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `fkUsuario` FOREIGN KEY (`fkUsuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_funcionario|fk_tb_funcionario_empresa1|fk_empresa|empresa
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `fk_tb_funcionario_empresa1` FOREIGN KEY (`fk_empresa`) REFERENCES `empresa` (`pk_empresa`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_funcionario|fk_tb_funcionario_modalidade1|fk_modalidade|modalidade
ALTER TABLE `tb_funcionario` ADD CONSTRAINT `fk_tb_funcionario_modalidade1` FOREIGN KEY (`fk_modalidade`) REFERENCES `modalidade` (`pk_modalidade`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_desconto_funcionario|FkFuncionario|idFuncionarioFK|tb_funcionario
ALTER TABLE `tb_item_desconto_funcionario` ADD CONSTRAINT `FkFuncionario` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`);
-- @fk tb_item_desconto_funcionario|FkTipoDesconto|idTipoDescontoFK|tb_tipo_desconto
ALTER TABLE `tb_item_desconto_funcionario` ADD CONSTRAINT `FkTipoDesconto` FOREIGN KEY (`idTipoDescontoFK`) REFERENCES `tb_tipo_desconto` (`idTipoDescontoPK`);
-- @fk tb_item_encomenda|FK_tb_item_encomenda_1|idEncomenda|tb_encomenda
ALTER TABLE `tb_item_encomenda` ADD CONSTRAINT `FK_tb_item_encomenda_1` FOREIGN KEY (`idEncomenda`) REFERENCES `tb_encomenda` (`idEncomenda`);
-- @fk tb_item_encomenda|FK_tb_item_encomenda_2|idProduto|tb_produto
ALTER TABLE `tb_item_encomenda` ADD CONSTRAINT `FK_tb_item_encomenda_2` FOREIGN KEY (`idProduto`) REFERENCES `tb_produto` (`codigo`);
-- @fk tb_item_entrada_vasilhame|pk_entrada_vasilhame|fk_entrada_vasilhame|tb_entrada_vasilhame
ALTER TABLE `tb_item_entrada_vasilhame` ADD CONSTRAINT `pk_entrada_vasilhame` FOREIGN KEY (`fk_entrada_vasilhame`) REFERENCES `tb_entrada_vasilhame` (`pk_entrada_vasilhame`);
-- @fk tb_item_entrada_vasilhame|pk_vasilhame|fk_vasilhame|tb_vasilhame
ALTER TABLE `tb_item_entrada_vasilhame` ADD CONSTRAINT `pk_vasilhame` FOREIGN KEY (`fk_vasilhame`) REFERENCES `tb_vasilhame` (`pk_vasilhame`);
-- @fk tb_item_entradas|FK_tb_entradas|fk_entradas|tb_entrada
ALTER TABLE `tb_item_entradas` ADD CONSTRAINT `FK_tb_entradas` FOREIGN KEY (`fk_entradas`) REFERENCES `tb_entrada` (`idEntrada`);
-- @fk tb_item_entradas|FK_tb_produtos|id_produto|tb_produto
ALTER TABLE `tb_item_entradas` ADD CONSTRAINT `FK_tb_produtos` FOREIGN KEY (`id_produto`) REFERENCES `tb_produto` (`codigo`);
-- @fk tb_item_estorno|estornoFk|fk_estorno|tb_estorno
ALTER TABLE `tb_item_estorno` ADD CONSTRAINT `estornoFk` FOREIGN KEY (`fk_estorno`) REFERENCES `tb_estorno` (`pk_estorno`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_estorno|produtosFk|fk_produtos|tb_produto
ALTER TABLE `tb_item_estorno` ADD CONSTRAINT `produtosFk` FOREIGN KEY (`fk_produtos`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_pedidos|FK_tb_item_pedidos_2_fk_lugares|fk_lugares|tb_lugares
ALTER TABLE `tb_item_pedidos` ADD CONSTRAINT `FK_tb_item_pedidos_2_fk_lugares` FOREIGN KEY (`fk_lugares`) REFERENCES `tb_lugares` (`pk_lugares`);
-- @fk tb_item_pedidos|FK_tb_item_pedidos_3_fk_produtos|fk_produtos|tb_produto
ALTER TABLE `tb_item_pedidos` ADD CONSTRAINT `FK_tb_item_pedidos_3_fk_produtos` FOREIGN KEY (`fk_produtos`) REFERENCES `tb_produto` (`codigo`);
-- @fk tb_item_pedidos|FK_tb_item_pedidos_4_fk_pedidos|fk_pedidos|tb_pedido
ALTER TABLE `tb_item_pedidos` ADD CONSTRAINT `FK_tb_item_pedidos_4_fk_pedidos` FOREIGN KEY (`fk_pedidos`) REFERENCES `tb_pedido` (`pk_pedido`);
-- @fk tb_item_permissao|FK_tb_item_permissao_1|idUsuario|tb_usuario
ALTER TABLE `tb_item_permissao` ADD CONSTRAINT `FK_tb_item_permissao_1` FOREIGN KEY (`idUsuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_item_permissao|FK_tb_item_permissao_2|idPermissao|tb_permissao
ALTER TABLE `tb_item_permissao` ADD CONSTRAINT `FK_tb_item_permissao_2` FOREIGN KEY (`idPermissao`) REFERENCES `tb_permissao` (`idPermissao`);
-- @fk tb_item_pro_forma|fk_tb_item_pro_forma_tb_preco1|fk_preco|tb_preco
ALTER TABLE `tb_item_pro_forma` ADD CONSTRAINT `fk_tb_item_pro_forma_tb_preco1` FOREIGN KEY (`fk_preco`) REFERENCES `tb_preco` (`pk_preco`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_pro_forma|fk_tb_item_pro_forma_tb_produto1|fk_produto|tb_produto
ALTER TABLE `tb_item_pro_forma` ADD CONSTRAINT `fk_tb_item_pro_forma_tb_produto1` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_pro_forma|fk_tb_item_pro_forma_tb_pro_forma1|fk_pro_forma|tb_pro_forma
ALTER TABLE `tb_item_pro_forma` ADD CONSTRAINT `fk_tb_item_pro_forma_tb_pro_forma1` FOREIGN KEY (`fk_pro_forma`) REFERENCES `tb_pro_forma` (`pk_pro_forma`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_saidas|fk_produtos|fk_produtos|tb_produto
ALTER TABLE `tb_item_saidas` ADD CONSTRAINT `fk_produtos` FOREIGN KEY (`fk_produtos`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_saidas|fk_saidas_prod|fk_saidas_produtos|tb_saidas_produtos
ALTER TABLE `tb_item_saidas` ADD CONSTRAINT `fk_saidas_prod` FOREIGN KEY (`fk_saidas_produtos`) REFERENCES `tb_saidas_produtos` (`pk_saidas_produtos`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_item_subsidios_funcionario|FkFuncionarios|idFuncionarioFK|tb_funcionario
ALTER TABLE `tb_item_subsidios_funcionario` ADD CONSTRAINT `FkFuncionarios` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`);
-- @fk tb_item_subsidios_funcionario|FkSubsidios|idSubsidioFK|tb_subsidios
ALTER TABLE `tb_item_subsidios_funcionario` ADD CONSTRAINT `FkSubsidios` FOREIGN KEY (`idSubsidioFK`) REFERENCES `tb_subsidios` (`idSubsidios`);
-- @fk tb_item_venda|FK_tb_item_venda_4_fk_lugares|fk_lugares|tb_lugares
ALTER TABLE `tb_item_venda` ADD CONSTRAINT `FK_tb_item_venda_4_fk_lugares` FOREIGN KEY (`fk_lugares`) REFERENCES `tb_lugares` (`pk_lugares`);
-- @fk tb_item_venda|FK_tb_item_venda_5_fk_mesas|fk_mesas|tb_mesas
ALTER TABLE `tb_item_venda` ADD CONSTRAINT `FK_tb_item_venda_5_fk_mesas` FOREIGN KEY (`fk_mesas`) REFERENCES `tb_mesas` (`pk_mesas`);
-- @fk tb_item_venda|FK_tb_item_venda_preco|fk_preco|tb_preco
ALTER TABLE `tb_item_venda` ADD CONSTRAINT `FK_tb_item_venda_preco` FOREIGN KEY (`fk_preco`) REFERENCES `tb_preco` (`pk_preco`);
-- @fk tb_item_venda|fk_tb_venda_has_tb_produto_tb_produto1|codigo_produto|tb_produto
ALTER TABLE `tb_item_venda` ADD CONSTRAINT `fk_tb_venda_has_tb_produto_tb_produto1` FOREIGN KEY (`codigo_produto`) REFERENCES `tb_produto` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk tb_item_venda|fk_tb_venda_has_tb_produto_tb_venda1|codigo_venda|tb_venda
ALTER TABLE `tb_item_venda` ADD CONSTRAINT `fk_tb_venda_has_tb_produto_tb_venda1` FOREIGN KEY (`codigo_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk tb_municipio|FkProvincia|idProvincia|tb_provincia
ALTER TABLE `tb_municipio` ADD CONSTRAINT `FkProvincia` FOREIGN KEY (`idProvincia`) REFERENCES `tb_provincia` (`idProvincia`);
-- @fk tb_operacao_sistema|tb_operacao_usuario|fk_usuario|tb_usuario
ALTER TABLE `tb_operacao_sistema` ADD CONSTRAINT `tb_operacao_usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_pagamento_credito|FK_tb_pagamento_credito_1|codigo_venda|tb_venda
ALTER TABLE `tb_pagamento_credito` ADD CONSTRAINT `FK_tb_pagamento_credito_1` FOREIGN KEY (`codigo_venda`) REFERENCES `tb_venda` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;
-- @fk tb_pedido|FK_tb_pedido_1_pk_mesas|fk_mesas|tb_mesas
ALTER TABLE `tb_pedido` ADD CONSTRAINT `FK_tb_pedido_1_pk_mesas` FOREIGN KEY (`fk_mesas`) REFERENCES `tb_mesas` (`pk_mesas`);
-- @fk tb_preco|FK_tb_preco_produto|fk_produto|tb_produto
ALTER TABLE `tb_preco` ADD CONSTRAINT `FK_tb_preco_produto` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`);
-- @fk tb_preco|FK_tb_preco_usuario|fk_usuario|tb_usuario
ALTER TABLE `tb_preco` ADD CONSTRAINT `FK_tb_preco_usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_pro_forma|fk_tb_pro_forma_tb_cliente1|fk_cliente|tb_cliente
ALTER TABLE `tb_pro_forma` ADD CONSTRAINT `fk_tb_pro_forma_tb_cliente1` FOREIGN KEY (`fk_cliente`) REFERENCES `tb_cliente` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_pro_forma|fk_tb_pro_forma_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `tb_pro_forma` ADD CONSTRAINT `fk_tb_pro_forma_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_produto|fk_tb_produto_grupo1|fk_grupo|grupo
ALTER TABLE `tb_produto` ADD CONSTRAINT `fk_tb_produto_grupo1` FOREIGN KEY (`fk_grupo`) REFERENCES `grupo` (`pk_grupo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_produto|fk_tb_produto_modelo1|fk_modelo|modelo
ALTER TABLE `tb_produto` ADD CONSTRAINT `fk_tb_produto_modelo1` FOREIGN KEY (`fk_modelo`) REFERENCES `modelo` (`pk_modelo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_produto|fk_tb_produto_tb_fornecedor1|cod_fornecedores|tb_fornecedor
ALTER TABLE `tb_produto` ADD CONSTRAINT `fk_tb_produto_tb_fornecedor1` FOREIGN KEY (`cod_fornecedores`) REFERENCES `tb_fornecedor` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_produto|fk_tb_produto_tb_local1|cod_local|tb_local
ALTER TABLE `tb_produto` ADD CONSTRAINT `fk_tb_produto_tb_local1` FOREIGN KEY (`cod_local`) REFERENCES `tb_local` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_produto|fk_tb_produto_tb_tipo_produto|cod_Tipo_Produto|tb_tipo_produto
ALTER TABLE `tb_produto` ADD CONSTRAINT `fk_tb_produto_tb_tipo_produto` FOREIGN KEY (`cod_Tipo_Produto`) REFERENCES `tb_tipo_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_produto|fk_tb_produto_unidade1|cod_unidade|unidade
ALTER TABLE `tb_produto` ADD CONSTRAINT `fk_tb_produto_unidade1` FOREIGN KEY (`cod_unidade`) REFERENCES `unidade` (`pk_unidade`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_provincia|FkPais|idPais|tb_pais
ALTER TABLE `tb_provincia` ADD CONSTRAINT `FkPais` FOREIGN KEY (`idPais`) REFERENCES `tb_pais` (`idPais`);
-- @fk tb_saida_vasilhame|fk_tb_saida_vasilhame_armazem|fk_armazem|tb_armazem
ALTER TABLE `tb_saida_vasilhame` ADD CONSTRAINT `fk_tb_saida_vasilhame_armazem` FOREIGN KEY (`fk_armazem`) REFERENCES `tb_armazem` (`codigo`);
-- @fk tb_saida_vasilhame|fk_tb_saida_vasilhame_usuario|fk_usuario|tb_usuario
ALTER TABLE `tb_saida_vasilhame` ADD CONSTRAINT `fk_tb_saida_vasilhame_usuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk tb_saidas_produtos|fk_armazens|idArmazemFK|tb_armazem
ALTER TABLE `tb_saidas_produtos` ADD CONSTRAINT `fk_armazens` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_saidas_produtos|fk_users|fk_usuario|tb_usuario
ALTER TABLE `tb_saidas_produtos` ADD CONSTRAINT `fk_users` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_salario|FkFuncionarioFK|idFuncionarioFK|tb_funcionario
ALTER TABLE `tb_salario` ADD CONSTRAINT `FkFuncionarioFK` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`);
-- @fk tb_stock|FK_tb_stock_2|cod_armazem|tb_armazem
ALTER TABLE `tb_stock` ADD CONSTRAINT `FK_tb_stock_2` FOREIGN KEY (`cod_armazem`) REFERENCES `tb_armazem` (`codigo`);
-- @fk tb_stock|fk_tb_stock_tb_produto1|cod_produto_codigo|tb_produto
ALTER TABLE `tb_stock` ADD CONSTRAINT `fk_tb_stock_tb_produto1` FOREIGN KEY (`cod_produto_codigo`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_stock_mirrow|chaveArmazem|cod_armazem|tb_armazem
ALTER TABLE `tb_stock_mirrow` ADD CONSTRAINT `chaveArmazem` FOREIGN KEY (`cod_armazem`) REFERENCES `tb_armazem` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_stock_mirrow|codigo|cod_produto_codigo|tb_produto
ALTER TABLE `tb_stock_mirrow` ADD CONSTRAINT `codigo` FOREIGN KEY (`cod_produto_codigo`) REFERENCES `tb_produto` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_tempo|FkFuncionarioss|idFuncionarioFK|tb_funcionario
ALTER TABLE `tb_tempo` ADD CONSTRAINT `FkFuncionarioss` FOREIGN KEY (`idFuncionarioFK`) REFERENCES `tb_funcionario` (`idFuncionario`);
-- @fk tb_tipo_produto|fk_tb_tipo_produto_familia1|fk_familia|familia
ALTER TABLE `tb_tipo_produto` ADD CONSTRAINT `fk_tb_tipo_produto_familia1` FOREIGN KEY (`fk_familia`) REFERENCES `familia` (`pk_familia`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_usuario|Fk_Status_id|idStatus|tb_status
ALTER TABLE `tb_usuario` ADD CONSTRAINT `Fk_Status_id` FOREIGN KEY (`idStatus`) REFERENCES `tb_status` (`idStatus`);
-- @fk tb_usuario|FK_tb_usuario_2|idTipoUsuario|tb_tipo_usuario
ALTER TABLE `tb_usuario` ADD CONSTRAINT `FK_tb_usuario_2` FOREIGN KEY (`idTipoUsuario`) REFERENCES `tb_tipo_usuario` (`idTipoUsuario`);
-- @fk tb_usuario|fk_tb_usuario_tb_sexo1|codigo_sexo|tb_sexo
ALTER TABLE `tb_usuario` ADD CONSTRAINT `fk_tb_usuario_tb_sexo1` FOREIGN KEY (`codigo_sexo`) REFERENCES `tb_sexo` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_vasilhame|pk_vasilhame_armazem|fk_armazem|tb_armazem
ALTER TABLE `tb_vasilhame` ADD CONSTRAINT `pk_vasilhame_armazem` FOREIGN KEY (`fk_armazem`) REFERENCES `tb_armazem` (`codigo`);
-- @fk tb_vasilhame|produto|fk_produto|tb_produto
ALTER TABLE `tb_vasilhame` ADD CONSTRAINT `produto` FOREIGN KEY (`fk_produto`) REFERENCES `tb_produto` (`codigo`);
-- @fk tb_venda|fk_tb_usuario_banco|idBanco|tb_banco
ALTER TABLE `tb_venda` ADD CONSTRAINT `fk_tb_usuario_banco` FOREIGN KEY (`idBanco`) REFERENCES `tb_banco` (`idBanco`);
-- @fk tb_venda|FK_tb_venda_3|idArmazemFK|tb_armazem
ALTER TABLE `tb_venda` ADD CONSTRAINT `FK_tb_venda_3` FOREIGN KEY (`idArmazemFK`) REFERENCES `tb_armazem` (`codigo`);
-- @fk tb_venda|fk_tb_venda_ano_economico1|fk_ano_economico|ano_economico
ALTER TABLE `tb_venda` ADD CONSTRAINT `fk_tb_venda_ano_economico1` FOREIGN KEY (`fk_ano_economico`) REFERENCES `ano_economico` (`pk_ano_economico`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_venda|fk_tb_venda_cambio1|fk_cambio|cambio
ALTER TABLE `tb_venda` ADD CONSTRAINT `fk_tb_venda_cambio1` FOREIGN KEY (`fk_cambio`) REFERENCES `cambio` (`pk_cambio`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_venda|fk_tb_venda_documento1|fk_documento|documento
ALTER TABLE `tb_venda` ADD CONSTRAINT `fk_tb_venda_documento1` FOREIGN KEY (`fk_documento`) REFERENCES `documento` (`pk_documento`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_venda|fk_tb_venda_tb_usuario1|codigo_usuario|tb_usuario
ALTER TABLE `tb_venda` ADD CONSTRAINT `fk_tb_venda_tb_usuario1` FOREIGN KEY (`codigo_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;
-- @fk tb_venda|newfk_cod_cliente|codigo_cliente|tb_cliente
ALTER TABLE `tb_venda` ADD CONSTRAINT `newfk_cod_cliente` FOREIGN KEY (`codigo_cliente`) REFERENCES `tb_cliente` (`codigo`);
-- @fk transferencia_bancaria|newfkBancoDestino|fk_banco_destino|tb_banco
ALTER TABLE `transferencia_bancaria` ADD CONSTRAINT `newfkBancoDestino` FOREIGN KEY (`fk_banco_destino`) REFERENCES `tb_banco` (`idBanco`);
-- @fk transferencia_bancaria|newfkBancoOrigem|fk_banco_origem|tb_banco
ALTER TABLE `transferencia_bancaria` ADD CONSTRAINT `newfkBancoOrigem` FOREIGN KEY (`fk_banco_origem`) REFERENCES `tb_banco` (`idBanco`);
-- @fk transferencia_bancaria|newfkUsuario|fk_usuario|tb_usuario
ALTER TABLE `transferencia_bancaria` ADD CONSTRAINT `newfkUsuario` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`);
-- @fk turno|fk_turno_tb_usuario1|fk_usuario|tb_usuario
ALTER TABLE `turno` ADD CONSTRAINT `fk_turno_tb_usuario1` FOREIGN KEY (`fk_usuario`) REFERENCES `tb_usuario` (`codigo`) ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ---------------------------------------------------------------------
-- 6. Vistas
-- ---------------------------------------------------------------------
-- @vista funcionario_view
CREATE OR REPLACE VIEW `funcionario_view` AS select `tb_funcionario`.`idFuncionario` AS `idFuncionario`,`tb_funcionario`.`numero_funcionario` AS `ID`,`tb_funcionario`.`nome` AS `nome`,`tb_funcionario`.`telefone` AS `telefone`,`tb_funcionario`.`morada` AS `morada`,`tb_funcionario`.`user_name` AS `user_name`,`tb_funcionario`.`password` AS `password`,`tb_funcionario`.`habilitacao_literaria` AS `habilitacao_literaria`,`tb_funcionario`.`dias_instituicao` AS `dias_instituicao`,`tb_funcionario`.`fk_funcao` AS `fk_funcao`,`tb_funcionario`.`fk_departamento` AS `fk_departamento`,`tb_funcionario`.`fk_grau_academico` AS `fk_grau_academico`,`tb_funcionario`.`fk_especialidade` AS `fk_especialidade`,`tb_funcionario`.`nif` AS `nif`,`tb_funcionario`.`data_nascimento` AS `data_nascimento`,`tb_funcionario`.`docID` AS `docID`,`tb_funcionario`.`ndocID` AS `ndocID`,`tb_funcionario`.`data_emissao_docID` AS `data_emissao_docID`,`tb_funcionario`.`data_validade_docID` AS `data_validade_docID`,`tb_funcionario`.`fk_estado_civil` AS `fk_estado_civil`,`tb_funcionario`.`idStatusFK` AS `idStatusFK`,`tb_funcionario`.`fkUsuario` AS `fkUsuario`,`tb_funcionario`.`fk_modalidade` AS `fk_modalidade`,`tb_funcionario`.`fk_empresa` AS `fk_empresa`,`tb_funcionario`.`sexo` AS `sexo`,`tb_funcionario`.`n_seguranca_social` AS `n_seguranca_social`,`tb_funcionario`.`desconto_seguranca_social` AS `desconto_seguranca_social`,`tb_funcionario`.`data_inicio_contrato` AS `data_inicio_contrato`,`tb_funcionario`.`data_fim_contrato` AS `data_fim_contrato`,`tb_funcionario`.`telefone_1` AS `telefone_1`,`tb_funcionario`.`tipo_contrato` AS `tipo_contrato`,`tb_funcionario`.`duracao_contrato` AS `duracao_contrato`,`tb_funcionario`.`data_contrato` AS `data_contrato`,`tb_funcionario`.`conta_fechada` AS `conta_fechada`,`tb_funcionario`.`motivo_fecho` AS `motivo_fecho`,`tb_funcionario`.`photo` AS `photo`,`tb_funcionario`.`telefone_2` AS `telefone_2`,`tb_funcionario`.`activo` AS `activo`,`tb_funcao`.`designacao` AS `funcao` from (`tb_funcionario` join `tb_funcao`) where (`tb_funcionario`.`fk_funcao` = `tb_funcao`.`pk_funcao`);

-- ---------------------------------------------------------------------
-- 7. Funções, procedimentos e triggers
-- ---------------------------------------------------------------------

SET sql_mode = 'NO_AUTO_VALUE_ON_ZERO';
-- @rotina TRIGGER|trg_caixa_abertura
DELIMITER $$
CREATE TRIGGER `trg_caixa_abertura` BEFORE INSERT ON `caixa` FOR EACH ROW BEGIN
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
END $$
DELIMITER ;

SET sql_mode = 'NO_AUTO_VALUE_ON_ZERO';
-- @rotina TRIGGER|trg_caixa_fecho
DELIMITER $$
CREATE TRIGGER `trg_caixa_fecho` BEFORE UPDATE ON `caixa` FOR EACH ROW BEGIN
    -- ao fechar: nunca antes da hora do servidor (PC atrasado)
    IF OLD.data_fecho IS NULL AND NEW.data_fecho IS NOT NULL AND NEW.data_fecho < NOW() THEN
        SET NEW.data_fecho = NOW();
    END IF;
END $$
DELIMITER ;

SET sql_mode = 'NO_AUTO_VALUE_ON_ZERO';
-- @rotina TRIGGER|trg_tb_stock_update_rev
DELIMITER $$
CREATE TRIGGER `trg_tb_stock_update_rev` AFTER UPDATE ON `tb_stock` FOR EACH ROW BEGIN
  IF @sync_in_progress IS NULL THEN
    SET @sync_in_progress = TRUE;
    
    IF EXISTS (
        SELECT 1 FROM stock_diario
        WHERE produto_id = NEW.cod_produto_codigo
          AND armazem_id = NEW.cod_armazem
          AND data_registro = CURDATE()
    ) THEN
        UPDATE stock_diario
        SET quantidade = NEW.quantidade_existente
        WHERE produto_id = NEW.cod_produto_codigo
          AND armazem_id = NEW.cod_armazem
          AND data_registro = CURDATE();
		  
    ELSE
        INSERT INTO stock_diario (produto_id, quantidade, data_registro, armazem_id)
        VALUES (NEW.cod_produto_codigo, NEW.quantidade_existente, CURDATE(), NEW.cod_armazem);
		
    END IF;

    SET @sync_in_progress = NULL;
  END IF;
END $$
DELIMITER ;

SET sql_mode = 'NO_AUTO_VALUE_ON_ZERO';
-- @rotina TRIGGER|trg_venda_numero_diario
DELIMITER $$
CREATE TRIGGER `trg_venda_numero_diario` BEFORE INSERT ON `tb_venda` FOR EACH ROW BEGIN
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
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|cai
DELIMITER $$
CREATE FUNCTION `cai`(
	$cod_usuario int
) RETURNS datetime
begin
	declare $data_fecho datetime default null;
	select data_fecho  from caixa where pk_caixa  =
	( select max(pk_caixa) from caixa where cod_usuario_abertura  = $cod_usuario) into $data_fecho;
	return $data_fecho;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|encript_pass
DELIMITER $$
CREATE FUNCTION `encript_pass`( passwordText varchar(45) ) RETURNS varchar(45) CHARSET latin1
BEGIN

	return PASSWORD ( passwordText );

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|exiteAssociado
DELIMITER $$
CREATE FUNCTION `exiteAssociado`(
	$cod_pai int
) RETURNS tinyint(1)
begin
	declare $tamanho int default 0; 
	select count(*) from tb_produto where cod_pai = $cod_pai into $tamanho;
	if $tamanho > 0 then return true;
	else return false;
	end if;
end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|fn_calcula_preco_medio
DELIMITER $$
CREATE FUNCTION `fn_calcula_preco_medio`(
    p_produto INT,
    p_preco_novo DECIMAL(10,2),
    p_qtd_entrar INT
) RETURNS decimal(10,2)
    DETERMINISTIC
BEGIN
    DECLARE qtd_existente INT DEFAULT 0;
    DECLARE preco_medio_atual DECIMAL(10,2) DEFAULT 0;
    DECLARE peso_novo INT DEFAULT 0;
    DECLARE novo_preco_medio DECIMAL(10,2) DEFAULT 0;

    SELECT SUM(quantidade_existente)
    INTO qtd_existente
    FROM tb_stock
    WHERE cod_produto_codigo = p_produto;

    SELECT preco_medio
    INTO preco_medio_atual
    FROM tb_preco
    WHERE fk_produto = p_produto
    ORDER BY pk_preco DESC
    LIMIT 1;

    SET peso_novo = IF(p_qtd_entrar > 0, p_qtd_entrar, qtd_existente);

    SET novo_preco_medio = 
        (preco_medio_atual * qtd_existente + p_preco_novo * peso_novo) 
        / GREATEST(qtd_existente + peso_novo, 1); 

    RETURN novo_preco_medio;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|fn_total_subtotal_iliquido
DELIMITER $$
CREATE FUNCTION `fn_total_subtotal_iliquido`(
    p_data1 DATE,
    p_data2 DATE,
    p_documento INT,
    p_codigo_venda INT
) RETURNS decimal(15,2)
    DETERMINISTIC
BEGIN

    DECLARE v_total DECIMAL(15,2);

    SELECT COALESCE(
        SUM(i.quantidade * p.preco_venda),
        0
    )
    INTO v_total
    FROM tb_item_venda i
    INNER JOIN tb_venda v
        ON v.codigo = i.codigo_venda
    INNER JOIN tb_preco p
        ON p.pk_preco = i.fk_preco
    WHERE v.codigo = p_codigo_venda
      AND DATE(v.dataVenda) BETWEEN p_data1 AND p_data2
      AND v.fk_documento = p_documento;

    RETURN v_total;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getDataAberturaCaixaByUsuario
DELIMITER $$
CREATE FUNCTION `getDataAberturaCaixaByUsuario`(
	$cod_usuario int,
	$data_caixa date
) RETURNS datetime
begin
	declare $data_abertura datetime;
	select data_abertura  from caixa where pk_caixa  = 
	( select min(pk_caixa) from caixa where cod_usuario_abertura = $cod_usuario and date(data_abertura) = $data_caixa ) into $data_abertura ;

	return $data_abertura;
end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getDataFechoCaixaByUsuario
DELIMITER $$
CREATE FUNCTION `getDataFechoCaixaByUsuario`(
	$cod_usuario int
) RETURNS datetime
begin
	declare $data_fecho datetime default null;
	select data_fecho  from caixa where pk_caixa  = 
	( select max(pk_caixa) from caixa where cod_usuario_abertura  = $cod_usuario) into $data_fecho;
	return $data_fecho;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getDiasAno
DELIMITER $$
CREATE FUNCTION `getDiasAno`(	

	data_licenca date

) RETURNS int(11)
BEGIN

		declare  dias integer default 0; 

        select    datediff ( ADDDATE(data_licenca, INTERVAL 12 month) , data_licenca ) into dias;

RETURN dias;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getNumeroPecasLavandaria
DELIMITER $$
CREATE FUNCTION `getNumeroPecasLavandaria`(
	$status boolean,
	$codFact varchar(100)
) RETURNS int(11)
begin
	
	declare $qtd int default 0;
	select 
		COUNT(*) 
	from tb_item_venda i
	inner join tb_venda v1 on v1.codigo = i.codigo_venda 
	where i.status_entrega = $status
	and v1.cod_fact = $codFact into $qtd;
	return $qtd;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getPosicaoItensTicketAssociados
DELIMITER $$
CREATE FUNCTION `getPosicaoItensTicketAssociados`(
	$cod_pai int , 
	$designacao_pai varchar(300),
	$codFact varchar(100), 
	$posicao int , 
	$nome_cliente varchar(200),
	$telefone_cliente varchar(100),
	$usuario varchar(100),
	$data_entrega date , 
	$obs varchar(500),
	$cod_venda int ) RETURNS int(11)
begin
	declare $designacao varchar(200);
	declare $tamanho, cont int;
	declare itens cursor for ( select designacao from tb_produto where cod_pai = $cod_pai );	
	select count(*) from tb_produto where cod_pai = $cod_pai into $tamanho;
	set cont = 1;
	open itens;
	while cont <= $tamanho do 
		fetch itens into $designacao;
		insert into itens_ticket values(
			$designacao ,
			$designacao_pai,
			$codFact, 
			$posicao, 
			$nome_cliente,
			$telefone_cliente, 
			$usuario,
			$data_entrega, 
			$obs,
			$cod_venda
			);
		set $posicao = $posicao + 1;
		set cont = cont + 1;
	end while;
	close itens;

	return $posicao;
end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getSaldoActual
DELIMITER $$
CREATE FUNCTION `getSaldoActual`(

	$cliente_id int,

    $data_inicio date

) RETURNS decimal(30,2)
BEGIN

	DECLARE SALDO_ACTUAL DECIMAL(30,2) DEFAULT 0.0;

    SELECT 

	saldo_actual 

FROM 

	extrato_conta_cliente 

WHERE 

	pk_extrato_conta_cliente = ( SELECT  MAX( pk_extrato_conta_cliente  ) FROM extrato_conta_cliente  WHERE DATE( data_hora ) = ( SELECT DATE_SUB($data_inicio, INTERVAL 1 DAY ) )   AND cliente_id = $cliente_id) 

INTO SALDO_ACTUAL;

SELECT IFNULL(SALDO_ACTUAL, 0.0) INTO SALDO_ACTUAL;

RETURN SALDO_ACTUAL;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getTotalAmortizacoesByCodFact
DELIMITER $$
CREATE FUNCTION `getTotalAmortizacoesByCodFact`(

	cod_venda int

) RETURNS decimal(10,2)
BEGIN

	declare total decimal(10, 2) default 0.0;

       select sum(a.valor_entregue) from amortizacao_divida a, tb_venda v where a.fk_venda =  'FT 2021/32' and a.fk_venda = v.codigo and v.status_eliminado = 'false'  group by a.fk_venda into  total;

RETURN total;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getTotalConsumo
DELIMITER $$
CREATE FUNCTION `getTotalConsumo`(

     $nome_cliente varchar(200)

) RETURNS decimal(10,2)
BEGIN

   DECLARE TOTAL_CONSUMO DECIMAL(10,2) DEFAULT 0.00;

    SELECT SUM(subtotal) FROM item_alojamento_consumo WHERE fk_linha_alojamento 

	IN ( SELECT pk_linha_alojamento  FROM linhas_alojamento WHERE nome_cliente = $nome_cliente AND estado_alojamento = 'Activo')  INTO TOTAL_CONSUMO;

RETURN TOTAL_CONSUMO;

END $$
DELIMITER ;

SET sql_mode = 'NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getTotalPago
DELIMITER $$
CREATE FUNCTION `getTotalPago`(

	$ref_cod_fact varchar(75)

) RETURNS decimal(30,2)
BEGIN

    DECLARE ID_RECIBO INT DEFAULT 6;

    DECLARE TOTAL_PAGO DECIMAL(30,2) DEFAULT 0.0;

	SELECT sum(valor_entregue) FROM tb_venda WHERE ref_cod_fact = $ref_cod_fact AND fk_documento = ID_RECIBO INTO TOTAL_PAGO;

    SELECT IFNULL(TOTAL_PAGO, 0.0) into  TOTAL_PAGO;

RETURN TOTAL_PAGO;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getValorDeclarado
DELIMITER $$
CREATE FUNCTION `getValorDeclarado`(

		data_abertura date, 

        id_banco int

) RETURNS double
BEGIN

	declare valor double default 0;

    select 

		sum(i.valor_declarado) as total

    from 

		item_caixa i,

        caixa c

	where 

		i.fk_forma_pagamento =  id_banco and

        c.pk_caixa = i.fk_caixa and 

        DATE(c.data_abertura) = data_abertura

	into valor;

RETURN valor;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getValorFormaPagamntoById
DELIMITER $$
CREATE FUNCTION `getValorFormaPagamntoById`(
		$codDoc varchar(100),
		$id_forma_pagamento int
) RETURNS decimal(10,2)
begin
	declare $valor decimal(10,2) default 0;
	select 
	i.valor_real as valor  
	from forma_pagamento_item i 
	inner join tb_venda v on v.codigo  = i.fk_venda 
	inner join forma_pagamento f on f.pk_forma_pagamento  = i.fk_forma_pagamento 
	where v.cod_fact = $codDoc and   i.fk_forma_pagamento  = $id_forma_pagamento into $valor;	

	return $valor;
end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getValorPendente
DELIMITER $$
CREATE FUNCTION `getValorPendente`(

	cod_venda int

) RETURNS decimal(10,2)
BEGIN

	declare total_pendente decimal(10, 2) default -1;

    select valor_pendente from amortizacao_divida where pk_amortizacao_divida  = 

				(select  max(pk_amortizacao_divida) from amortizacao_divida where fk_venda =  cod_venda ) into total_pendente;

RETURN total_pendente;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getValorPendenteBySeguradora
DELIMITER $$
CREATE FUNCTION `getValorPendenteBySeguradora`(
		$cod_seguradora int
) RETURNS decimal(10,2)
begin
	
	declare total,   total_pendente decimal(10, 2) default 0;
	declare $tamanho, $contagem, $cod_venda int default 0;
	
	declare cursor_faturas cursor for (select 
					   v.codigo ,
					   v.cod_fact 
					from  tb_venda v
					inner join tb_cliente c on c.codigo  = v.codigo_cliente 
					inner join entidade e on e.pk_entidade  = c.fk_entidade 
					inner join entidade_seguradora s on s.pk_entidade_seguradora = c.fk_entidade_seguradora
					where c.fk_entidade_seguradora  = 5
					and v.status_eliminado  = 'false'
					and v.fk_documento = 2
	);

	select count(*)  from  tb_venda v
					inner join tb_cliente c on c.codigo  = v.codigo_cliente 
					inner join entidade e on e.pk_entidade  = c.fk_entidade 
					inner join entidade_seguradora s on s.pk_entidade_seguradora = c.fk_entidade_seguradora
					where c.fk_entidade_seguradora  = $cod_seguradora
					and v.status_eliminado  = 'false'
					and v.fk_documento = 2 into $tamanho; 

	open cursor_faturas ;

	set $contagem = 1; 
	while $contagem <= $tamanho do
		 fetch cursor_faturas into $cod_venda;
		 	
    	 select valor_pendente from amortizacao_divida where pk_amortizacao_divida  = 
				(select  max(pk_amortizacao_divida) from amortizacao_divida where fk_venda = $cod_venda   ) into total;
		set total_pendente = total_pendente + total;
		  set $contagem = $contagem + 1;
	end while;
	close cursor_faturas;
		
	RETURN total_pendente;
end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getValorReal
DELIMITER $$
CREATE FUNCTION `getValorReal`(
		data_abertura date, 
        id_banco int

) RETURNS double
BEGIN

	declare valor double default 0;
    select 
		sum(i.valor_real) as total
    from 
		item_caixa i
    inner join  caixa c on c.pk_caixa  = i.fk_caixa 
	where 
		i.fk_forma_pagamento =  id_banco and 
        DATE(c.data_abertura) = data_abertura
	into valor;

RETURN valor;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getValorRealByIdCaixa
DELIMITER $$
CREATE FUNCTION `getValorRealByIdCaixa`(
		data_abertura date, 
        id_banco int,
        id_caixa int

) RETURNS double
BEGIN

	declare valor double default 0;
    select 
		sum(i.valor_real) as total
    from 
		item_caixa i
    inner join  caixa c on c.pk_caixa  = i.fk_caixa 
	where 
		i.fk_forma_pagamento =  id_banco and 
        DATE(c.data_abertura) = data_abertura
        and i.fk_caixa  = id_caixa
	into valor;

RETURN valor;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|getValorRealCaixa
DELIMITER $$
CREATE FUNCTION `getValorRealCaixa`(

		data_abertura date, 

        id_banco int

) RETURNS double
BEGIN

	declare valor double default 0;

    select 

		sum(i.valor_real) as total

    from 

		item_caixa i,

        caixa c

	where 

		i.fk_banco =  id_banco and 

        c.pk_caixa = i.fk_caixa and 

        DATE(c.data_abertura) = data_abertura

	into valor;

RETURN valor;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|get_preco_real
DELIMITER $$
CREATE FUNCTION `get_preco_real`(pk int) RETURNS int(11)
BEGIN
return (SELECT preco_venda FROM tb_preco where fk_produto = pk and qtd_baixo = 1 order by data desc limit 1);
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|ITEM_PEDIDO_CRIAR
DELIMITER $$
CREATE FUNCTION `ITEM_PEDIDO_CRIAR`(

  fk_lugares int(11),
  fk_produtos int(11),
  qtd int(11),
  fk_pedidos int(11),
  status_convertido tinyint(1),
  total_item double,
  status_enviado tinyint(1),
  status_efectuado tinyint(1),
  data_entrega datetime, 
  obs varchar(500),
  preco double

) RETURNS int(11)
BEGIN

	INSERT INTO tb_item_pedidos
	(
		fk_lugares,
		fk_produtos,
		qtd,
		fk_pedidos,
		status_convertido,
		total_item,
		status_enviado,
		status_efectuado,
		data_entrega ,
		obs,
    preco

	)

	VALUES	
	(
		fk_lugares,
		fk_produtos,
		qtd,
		fk_pedidos,
		status_convertido,
		total_item,
		status_enviado,
		status_efectuado,
		data_entrega,
		obs,
    preco
	);
     RETURN last_insert_id();

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|ITEM_VENDA_CRIAR
DELIMITER $$
CREATE FUNCTION `ITEM_VENDA_CRIAR`(

    codigo int(10),

    quantidade double ,

    valor_iva double ,

    motivo_isensao varchar(150) ,

    desconto double ,

    total double ,

    codigo_venda int(11) ,

    codigo_produto int(11) ,

    fk_preco int(10),

    codigo_isensao varchar(45) ,

    fk_lugares int(11),

    fk_mesas int(11),

    data_servico date,

    valor_retencao double,

    obs varchar(150)

) RETURNS int(11)
BEGIN

INSERT INTO tb_item_venda

   (

                codigo,

                quantidade,

                valor_iva,

                motivo_isensao,

                desconto,

                total,

                codigo_venda,

                codigo_produto,

                fk_preco,

                codigo_isensao,

                fk_lugares,

                fk_mesas,

                data_servico,

                valor_retencao,

                 obs

   )

   VALUES

   (

                codigo,

                quantidade,

                valor_iva,

                motivo_isensao,

                desconto,

                total,

                codigo_venda,

                codigo_produto,

                fk_preco,

                codigo_isensao,

                fk_lugares,

                fk_mesas,

                data_servico,

                valor_retencao,

                  obs

        );

        RETURN last_insert_id();

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|NOTA_VENDA_CRIAR
DELIMITER $$
CREATE FUNCTION `NOTA_VENDA_CRIAR`(
 codigo int(11),
dataVenda datetime,
total_venda float ,
performance varchar(45),
credito varchar(45),
valor_entregue double ,
troco double ,
hora time ,
nome_cliente varchar(45) ,
status_eliminado varchar(45),
desconto_total double,
total_iva double,
total_geral double ,
cod_fact varchar(100),
assinatura varchar(100),
hash_cod varchar(1000),
obs varchar(200),
ref_cod_fact varchar(100),
total_por_extenso varchar(200),
status_recibo tinyint(4),
desconto_comercial double,
desconto_financeiro double,
total_incidencia double,
local_carga varchar(75),
local_descarga varchar(75),
codigo_usuario int(11) ,
codigo_cliente int(11) ,
idArmazemFK int(10) ,
fk_documento int(11) ,
fk_ano_economico int(11) ,
fk_cambio int(11) ,
dataVencimento date,
cliente_nif varchar(75),
total_incidencia_isento double,
ref_data_fact datetime,
nome_consumidor_final varchar(45),
referencia varchar(45)
) RETURNS int(11)
BEGIN
   INSERT INTO tb_venda
     (
    codigo,
dataVenda,
total_venda,
performance,
credito,
valor_entregue,
troco,
hora,
nome_cliente,
status_eliminado,
desconto_total,
total_iva,
total_geral,
cod_fact,
assinatura,
hash_cod,
obs,
ref_cod_fact,
total_por_extenso,
status_recibo,
desconto_comercial,
desconto_financeiro,
total_incidencia,
local_carga,
local_descarga,
codigo_usuario,
codigo_cliente,
idArmazemFK,
fk_documento,
fk_ano_economico,
fk_cambio,
dataVencimento,
cliente_nif,
total_incidencia_isento,
ref_data_fact,
nome_consumidor_final,
referencia
   )

    VALUES (
    codigo,
dataVenda,
total_venda,
performance,
credito,
valor_entregue,
troco,
hora,
nome_cliente,
status_eliminado,
desconto_total,
total_iva,
total_geral,
cod_fact,
assinatura,
hash_cod,
obs,
ref_cod_fact,
total_por_extenso,
status_recibo,
desconto_comercial,
desconto_financeiro,
total_incidencia,
local_carga,
local_descarga,
codigo_usuario,
codigo_cliente,
idArmazemFK,
fk_documento,
fk_ano_economico,
fk_cambio,
dataVencimento,
cliente_nif,
total_incidencia_isento,
ref_data_fact,
nome_consumidor_final,
referencia
   );

RETURN last_insert_id();
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|PEDIDO_CRIAR
DELIMITER $$
CREATE FUNCTION `PEDIDO_CRIAR`(

  data_pedido date,

  hora_pedido time,

  fk_mesas int(11),

  status_pedido tinyint(1)

) RETURNS int(11)
BEGIN

	 INSERT INTO tb_pedido

     (

		  data_pedido,

		  hora_pedido,

		  fk_mesas,

		  status_pedido

	 )

	 VALUES	(

		  data_pedido,

		  hora_pedido,

		  fk_mesas,

		  status_pedido

	 );

     RETURN last_insert_id();

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina FUNCTION|VENDA_CRIAR
DELIMITER $$
CREATE FUNCTION `VENDA_CRIAR`(

    codigo int(11),

dataVenda datetime,

total_venda float ,

performance varchar(45),

credito varchar(45),

valor_entregue double ,

troco double ,

hora time ,

nome_cliente varchar(45) ,

status_eliminado varchar(45),

desconto_total double,

total_iva double,

total_geral double ,

cod_fact varchar(100),

assinatura varchar(100),

hash_cod varchar(1000),

obs varchar(400),

ref_cod_fact varchar(100),

total_por_extenso varchar(200),

status_recibo tinyint(4),

desconto_comercial double,

desconto_financeiro double,

total_incidencia double,

local_carga varchar(75),

local_descarga varchar(75),

codigo_usuario int(11) ,

codigo_cliente int(11) ,

idArmazemFK int(10) ,

fk_documento int(11) ,

fk_ano_economico int(11) ,

fk_cambio int(11) ,

dataVencimento date,

cliente_nif varchar(75),

total_incidencia_isento double,

ref_data_fact datetime,

nome_consumidor_final varchar(45),

referencia varchar(45),

matricula varchar(45),

modelo varchar(45),

num_chassi varchar(45),

num_motor varchar(45),

kilometro varchar(45),

nome_motorista varchar(100),

marca_carro varchar(75),

cor_carro varchar(75),

n_doc_motorista varchar(75),

total_retencao double,

gorjeta double

) RETURNS int(11)
BEGIN

   INSERT INTO tb_venda

     (

    codigo,

dataVenda,

total_venda,

performance,

credito,

valor_entregue,

troco,

hora,

nome_cliente,

status_eliminado,

desconto_total,

total_iva,

total_geral,

cod_fact,

assinatura,

hash_cod,

obs,

ref_cod_fact,

total_por_extenso,

status_recibo,

desconto_comercial,

desconto_financeiro,

total_incidencia,

local_carga,

local_descarga,

codigo_usuario,

codigo_cliente,

idArmazemFK,

fk_documento,

fk_ano_economico,

fk_cambio,

dataVencimento,

cliente_nif,

total_incidencia_isento,

ref_data_fact,

nome_consumidor_final,

referencia,

matricula,

modelo,

num_chassi,

num_motor,

kilometro,

nome_motorista,

marca_carro,

cor_carro,

n_doc_motorista,

total_retencao,

gorjeta

   )

    VALUES (

    codigo,

dataVenda,

total_venda,

performance,

credito,

valor_entregue,

troco,

hora,

nome_cliente,

status_eliminado,

desconto_total,

total_iva,

total_geral,

cod_fact,

assinatura,

hash_cod,

obs,

ref_cod_fact,

total_por_extenso,

status_recibo,

desconto_comercial,

desconto_financeiro,

total_incidencia,

local_carga,

local_descarga,

codigo_usuario,

codigo_cliente,

idArmazemFK,

fk_documento,

fk_ano_economico,

fk_cambio,

dataVencimento,

cliente_nif,

total_incidencia_isento,

ref_data_fact,

nome_consumidor_final,

referencia,

matricula,

modelo,

num_chassi,

num_motor,

kilometro,

nome_motorista,

marca_carro,

cor_carro,

n_doc_motorista,

total_retencao,

gorjeta

   );

RETURN last_insert_id();

END $$
DELIMITER ;

SET sql_mode = 'NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|actualiza_iva
DELIMITER $$
CREATE PROCEDURE `actualiza_iva`(

	$id_imposto int,

    $id_tipo_produto int

)
BEGIN

	declare $fk_produto int default 0;

	declare cont int default 0;

    declare size int default 0;

	declare produtos cursor for select codigo from tb_produto ;

    select count(*) from tb_produto into size;

    open produtos;

    while cont < size do

		fetch produtos into $fk_produto;

        insert into produto_imposto(fk_produto, fk_imposto) values($fk_produto, $id_imposto);

		set cont = cont + 1;

    end while;

    close produtos;

    select * from produto_imposto;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|atualizar_precos
DELIMITER $$
CREATE PROCEDURE `atualizar_precos`()
BEGIN
  DECLARE v_pk_preco INT;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|buscar_factura_pendentes_por_cliente
DELIMITER $$
CREATE PROCEDURE `buscar_factura_pendentes_por_cliente`(

	cod_cliente int

)
BEGIN

	declare done int default 0;

    declare cont int default 0;

    declare tamanho int;

    declare total_amortizacoes, total_pendente decimal(10,2) default 0.00;

    declare $codigo int default 0;

    declare $data_venda datetime;

    declare $total_venda, $desconto_total, $total_iva decimal(10,2);

    declare $cod_fact varchar(45);

    declare facturas cursor for 

								select 

									codigo,

									dataVenda,

                                    total_venda,

                                    desconto_total,

                                    total_iva,

                                    cod_fact

								from 

									tb_venda v, 

                                    documento d

								where 

										v.fk_documento = d.pk_documento

										and d.pk_documento = 2

										and v.codigo_cliente = cod_cliente;

         select count(*) from tb_venda v, documento d where v.fk_documento = d.pk_documento and d.pk_documento = 2 and v.codigo_cliente = cod_cliente into tamanho;                         

		 call tabela_facturas_temporaria(); 

		 open facturas;

		 while cont < tamanho do

				set cont = cont + 1;

                fetch facturas into $codigo ,$data_venda,  $total_venda,  $desconto_total, $total_iva, $cod_fact;

                select getTotalAmortizacoesByCodFact( $codigo ) into total_amortizacoes;

				select getValorPendente( $codigo ) into total_pendente;

                if $total_venda > total_amortizacoes then

						 insert  into facturas_temp(

								data_venda,  

								total_venda,  

								desconto_total,

								total_iva, 

                                total_amortizacao,

                                valor_pendente,

								cod_fact

						)

						values(

								$data_venda,  

								$total_venda,  

								$desconto_total,

								$total_iva, 

                                total_amortizacoes,

                                total_pendente,

								$cod_fact

						);

                end if;

         end while;

         close facturas;

		 select * from facturas_temp;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|busca_factura_liquidadas_por_cliente
DELIMITER $$
CREATE PROCEDURE `busca_factura_liquidadas_por_cliente`(

	cod_cliente int

)
BEGIN

    declare done int default 0;

    declare cont int default 0;

    declare tamanho int;

    declare total_amortizacoes decimal(10,2) default 0.00;

    declare $codigo int default 0;

    declare $data_venda datetime;

    declare $total_venda, $desconto_total, $total_iva decimal(10,2);

    declare $cod_fact varchar(45);

    declare facturas cursor for 

								select 

									codigo,

									dataVenda,

                                    total_venda,

                                    desconto_total,

                                    total_iva,

                                    cod_fact

								from 

									tb_venda v, 

                                    documento d

								where 

										v.fk_documento = d.pk_documento

										and d.pk_documento = 2

										and v.codigo_cliente = cod_cliente;

         select count(*) from tb_venda v, documento d where v.fk_documento = d.pk_documento and d.pk_documento = 2 and v.codigo_cliente = cod_cliente into tamanho;                         

		 call tabela_facturas_temporaria(); 

		 open facturas;

		 while cont < tamanho do

				set cont = cont + 1;

                fetch facturas into $codigo ,$data_venda,  $total_venda,  $desconto_total, $total_iva, $cod_fact;

                select getTotalAmortizacoesByCodFact( $codigo ) into total_amortizacoes;

                if $total_venda = total_amortizacoes then

						 insert  into facturas_temp(

								data_venda,  

								total_venda,  

								desconto_total,

								total_iva, 

								cod_fact

						)

						values(

								$data_venda,  

								$total_venda,  

								$desconto_total,

								$total_iva, 

								$cod_fact

						);

                end if;

         end while;

         close facturas;

		 select * from facturas_temp;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|corrigir_todos_precos_tb_preco
DELIMITER $$
CREATE PROCEDURE `corrigir_todos_precos_tb_preco`()
BEGIN
  
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|criar_forma_pagamento_proc
DELIMITER $$
CREATE PROCEDURE `criar_forma_pagamento_proc`(

	valor decimal(10,2),

    referencia varchar(100),

    fk_forma_pagamento int(11),

    fk_venda int(11)

)
BEGIN

	insert into forma_pagamento_item(

		valor ,

		referencia ,

		fk_forma_pagamento ,

		fk_venda 

    )

    values(

		valor ,

		referencia ,

		fk_forma_pagamento ,

		fk_venda 

    );

    select last_insert_id() as LAST_ID;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|CRIAR_PEDIDOS
DELIMITER $$
CREATE PROCEDURE `CRIAR_PEDIDOS`()
BEGIN
  
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|delete_produto
DELIMITER $$
CREATE PROCEDURE `delete_produto`(inicio int )
BEGIN

  declare cont int ;

  set cont = inicio;

  while cont <= 150 do

    delete from tb_preco where fk_produto = cont;

    delete from tb_stock where cod_produto_codigo = cont;

    delete from produto_imposto where fk_produto = cont;

    delete from produto_isento where fk_produto = cont;

    delete from tb_produto where codigo = cont;

    set cont = cont + 1;

  end while;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|dfdfhd
DELIMITER $$
CREATE PROCEDURE `dfdfhd`()
BEGIN

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_EXIST_LOGIN
DELIMITER $$
CREATE PROCEDURE `DM_EXIST_LOGIN`(

        $user_name VARCHAR(50),

        $senha VARCHAR(50)

)
BEGIN

               SELECT codigo FROM tb_usuario WHERE  userName = $user_name AND senha = $senha; 

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_EXIST_PRDUTO
DELIMITER $$
CREATE PROCEDURE `DM_EXIST_PRDUTO`(

        $DESCRICAO VARCHAR(100)

)
BEGIN

               SELECT codigo FROM tb_produto WHERE  designacao = $DESCRICAO;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_EXIST_PRDUTO_ARMAZEM_STOCK
DELIMITER $$
CREATE PROCEDURE `DM_EXIST_PRDUTO_ARMAZEM_STOCK`(

        $codigo INTEGER,

        $cod_armazem int

)
BEGIN

               SELECT cod_produto_codigo FROM tb_stock WHERE  cod_produto_codigo = $codigo  AND cod_armazem = $cod_armazem;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_EXIST_PRDUTO_STOCK
DELIMITER $$
CREATE PROCEDURE `DM_EXIST_PRDUTO_STOCK`(

        $codigo INTEGER

)
BEGIN

               SELECT cod_produto_codigo FROM tb_stock WHERE  cod_produto_codigo = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_CLIENTE
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_CLIENTE`(

    $nome VARCHAR(45) ,

    $morada VARCHAR(45) ,

    $telefone VARCHAR(45) ,

    $Codigo INT,

    $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_cliente(nome, morada, telefone)

                VALUES($nome, $morada, $telefone);

         ELSEIF ($operacao = 2)  THEN

                 UPDATE tb_cliente

                 SET  nome = $nome,

                    morada = $morada,

                    telefone = $telefone

                 WHERE Codigo = $codigo;

        ELSEIF (p_operacao = 3)  THEN

                DELETE FROM  tb_cliente WHERE Codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_ENTRADA
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_ENTRADA`(

     $data_entrada DATETIME ,

     $idProduto INT,

     $quantidade INT,

     $idUsuario INT,

     $idEntrada INT,

     $idArmazemFK INT,

     $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_entrada(data_entrada, idProduto, quantidade, idUsuario, idArmazemFK)

                VALUES($data_entrada, $idProduto, $quantidade, $idUsuario, $idArmazemFK);

         ELSEIF ($operacao = 2)  THEN

                 UPDATE tb_entrada

                 SET  data_entrada = $data_entrada,

                      idProduto= $idProduto,

                      quantidade = $quantidade,

                      idUsuario = $idUsuario,

                      idArmazemFK = $idArmazemFK

                 WHERE idEntrada = $idEntrada;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  tb_entrada WHERE idEntrada = $idEntrada;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_FORNECEDOR
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_FORNECEDOR`(

     $nome VARCHAR(45) ,

     $telefone INTEGER,

     $email VARCHAR(45) ,

     $site VARCHAR(45) ,

     $endereco VARCHAR(45) ,

     $Codigo INT,

     $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_fornecedor(nome, telefone, email , site, endereco )

                VALUES($nome, $telefone, $email, $site, $endereco );

         ELSEIF ($operacao = 2)  THEN

                 UPDATE tb_fornecedor

                 SET  nome = $nome,

                      telefone = $telefone,

                      email = $email,

                      site = $site,

                      endereco = $endereco

                 WHERE Codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  tb_fornecedor WHERE Codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_CLIENTE
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_CLIENTE`($codigo INT)
BEGIN

         SELECT * FROM  tb_cliente WHERE codigo = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_ENTRADA
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_ENTRADA`(

        $codigo INT)
BEGIN

        SELECT * FROM tb_entrada WHERE  idEntrada = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_FORNECEDOR
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_FORNECEDOR`(

        $codigo INT)
BEGIN

        SELECT * FROM tb_fornecedor WHERE  codigo = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_ID_BY_NAME
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_ID_BY_NAME`(

       $nome  VARCHAR (45)

)
BEGIN

        SELECT codigo FROM  tb_usuario WHERE nome = $nome;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_ID_BY_NAME_FORNECEDOR
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_ID_BY_NAME_FORNECEDOR`(

       $nome  VARCHAR (45)

)
BEGIN

        SELECT codigo FROM  tb_fornecedor WHERE nome = $nome;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_ID_BY_NAME_T_PRODUTO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_ID_BY_NAME_T_PRODUTO`(

       $designacao  VARCHAR (45)

)
BEGIN

        SELECT codigo FROM  tb_tipo_produto WHERE designacao = $designacao;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_PRODUTO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_PRODUTO`(

        $codigo INT)
BEGIN

        SELECT * FROM tb_produto WHERE  codigo = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_STOCK
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_STOCK`(

        $codigo INT, $cod_armazem INT)
BEGIN

        SELECT * FROM tb_stock WHERE  cod_produto_codigo = $codigo AND cod_armazem = $cod_armazem;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_TIPO_PRODUTO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_TIPO_PRODUTO`(

        $codigo INT)
BEGIN

        SELECT * FROM tb_tipo_produto WHERE  codigo = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_USERS
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_USERS`( $codigo INT)
BEGIN

      SELECT * FROM  tb_usuario WHERE codigo = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_VENDA
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_VENDA`($codigo INT)
BEGIN

        SELECT * FROM  tb_venda WHERE codigo = $codigo AND credito <> 'true';

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_VENDA_CREDITO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_VENDA_CREDITO`($codigo INT)
BEGIN

        SELECT * FROM  tb_venda WHERE codigo = $codigo AND credito <> 'false';

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_GET_VENDA_REEPRIMIR
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_GET_VENDA_REEPRIMIR`($codigo INT)
BEGIN

        SELECT * FROM  tb_venda WHERE codigo = $codigo;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_ITEM_VENDA
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_ITEM_VENDA`(

     $codvenda INTEGER ,

     $codproduto INTEGER,

     $total DOUBLE,

     $quantidade  INTEGER,

     $Codigo INT,

     $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_item_venda(codigo_venda, codigo_produto, total, quantidade  )

                VALUES($codvenda, $codproduto, $total, $quantidade);

         ELSEIF ($operacao = 2)  THEN

                 UPDATE  tb_item_venda

                 SET  codigo_venda = $codvenda,

                      codigo_produto = $codproduto,

                      total = $total,

                      quantidade = $quantidade

                 WHERE Codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM   tb_item_venda WHERE Codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_PRODUTO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_PRODUTO`(

     $designacao VARCHAR(45) ,

     $preco FLOAT ,

     $cod_Tipo_Produto INT,

     $cod_fornecedores INT,

     $data_fabrico DATE,

     $data_expiracao DATE,

     $data_entrada DATE,

     $codBarra BIGINT,

     $status VARCHAR(10),

     $stocavel VARCHAR(10),

     $Codigo INT,

     $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_produto(designacao, preco, cod_Tipo_Produto, cod_fornecedores,

                data_fabrico, data_expiracao, data_entrada, codBarra, status,  stocavel)

                VALUES($designacao, $preco, $cod_Tipo_Produto, $cod_fornecedores,

                $data_fabrico, $data_expiracao, $data_entrada , $codBarra, $status, $stocavel);

         ELSEIF ($operacao = 2)  THEN

                 UPDATE tb_produto

                 SET  designacao = $designacao,

                      preco = $preco,

                      cod_Tipo_Produto = $cod_Tipo_Produto,

                      cod_fornecedores = $cod_fornecedores,

                      data_expiracao = $data_expiracao,

                      data_entrada = $data_entrada,

                      codBarra = $codBarra,

                      status = $status,

                      stocavel =  $stocavel

                 WHERE codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  tb_produto WHERE codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_SEXO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_SEXO`(

     $designacao VARCHAR(45) ,

     $Codigo INT,

       $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO sexotab(designacao)

                VALUES($designacao );

         ELSEIF ($operacao = 2)  THEN

                 UPDATE sexotab

                 SET  designacao = $designacao,

                      contacto = $contacto

                 WHERE Codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  sexotab WHERE Codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_STOCK
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_STOCK`(

     $cod_produto_codigo INT,

     $dataEntrada VARCHAR(45) ,

     $quantidade_existente INT ,

     $quantidade_antiga INT ,

     $status VARCHAR(10) ,

     $preco_venda FLOAT,

     $preco_venda_fabrica FLOAT,

     $quant_critica int,

     $quant_baixa int,

     $codigo INT,

     $cod_armazem int,

     $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_stock(dataEntrada, quantidade_existente, quantidade_antiga, status, cod_produto_codigo, preco_venda, quant_critica, quant_baixa, cod_armazem, preco_venda_fabrica)

                VALUES($dataEntrada, $quantidade_existente, $quantidade_antiga,  $status, $cod_produto_codigo, $preco_venda, $quant_critica, $quant_baixa, $cod_armazem, $preco_venda_fabrica);

         ELSEIF ($operacao = 2)  THEN

                 UPDATE tb_stock

                 SET  dataEntrada = $dataEntrada,

                      quantidade_existente = $quantidade_existente,

                      status =  $status,

                      cod_produto_codigo = $cod_produto_codigo,

                      preco_venda = $preco_venda,

                      preco_venda_fabrica =  $preco_venda_fabrica,

                      quant_critica = $quant_critica,

                      quant_baixa = $quant_baixa,

                      cod_armazem = $cod_armazem

                 WHERE codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  tb_stock WHERE codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_TIPO_PRODUTO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_TIPO_PRODUTO`(

     $designacao VARCHAR(45) ,

     $Codigo INT,

     $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_tipo_produto(designacao)

                VALUES($designacao );

         ELSEIF ($operacao = 2)  THEN

                 UPDATE tb_tipo_produto

                 SET  designacao = $designacao

                 WHERE codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  tb_tipo_produto WHERE codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_USUARIO
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_USUARIO`(

        $nome VARCHAR(45),

        $senha VARCHAR(45),

        $status VARCHAR(45),

        $dataNascimento  DATE,

        $telefone VARCHAR(45),

        $email VARCHAR(45),

        $endereco VARCHAR(45),

        $codigo_sexo INT ,

        $userName VARCHAR(45),

        $idTipoUsuario INT,

        $codigo INT,

        $operacao INT

)
BEGIN

       IF( $operacao = 1) THEN

                     INSERT INTO  tb_usuario(nome, senha , status ,

                                  dataNascimento, telefone ,email, endereco ,codigo_sexo,

                        userName, idTipoUsuario)

                        VALUES ($nome, $senha , $status ,

                                  $dataNascimento, $telefone ,$email, $endereco ,$codigo_sexo,

                        $userName, $idTipoUsuario);

         ELSEIF ($operacao = 2)  THEN

                 UPDATE tb_usuario

                 SET  nome = $nome,

                      senha  = $senha,

                      status  = $status,

                      dataNascimento = $dataNascimento,

                      telefone = $telefone,

                      email = $email,

                      endereco  = $endereco,

                      codigo_sexo = $codigo_sexo,

                      userName = $userName,

                      idTipoUsuario = $idTipoUsuario

                 WHERE Codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  tb_usuario WHERE codigo = $codigo;

        ELSEIF ($operacao = 4)  THEN

                SELECT * FROM  tb_usuario WHERE codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DM_PROCEDIMENTO_VENDA
DELIMITER $$
CREATE PROCEDURE `DM_PROCEDIMENTO_VENDA`(

     $dataVenda DATE ,

     $hora TIME,

     $Codigo INT,

     $codigo_usuario INT,

     $codigo_cliente INT,

     $nome_cliente VARCHAR(45),

     $total_venda FLOAT,

     $performance VARCHAR(45),

     $credito VARCHAR(45),

     $valor_entregue DOUBLE,

     $troco DOUBLE,

     $idArmazemFK INT,

     $operacao INT

)
BEGIN

  IF( $operacao = 1)  THEN

                INSERT INTO tb_venda(dataVenda,codigo_usuario, codigo_cliente, nome_cliente , total_venda, performance, credito, valor_entregue, troco, idArmazemFK, hora)

                VALUES($dataVenda,$codigo_usuario, $codigo_cliente, $nome_cliente , $total_venda, $performance, $credito, $valor_entregue, $troco, $idArmazemFK, $hora );

         ELSEIF ($operacao = 2)  THEN

                 UPDATE dataVendatab

                 SET  dataVenda = $dataVenda,

                      hora = $hora,

                      codigo_usuario= $codigo_usuario,

                      codigo_cliente = $codigo_cliente,

                      nome_cliente = $nome_cliente,

                      total_venda = $total_venda,

                      performance = $performance,

                      credito = $credito,

                      valor_entregue = $valor_entregue,

                      troco = $troco,

                      idArmazemFK = $idArmazemFK

                 WHERE Codigo = $codigo;

        ELSEIF ($operacao = 3)  THEN

                DELETE FROM  dataVendatab WHERE Codigo = $codigo;

        END IF;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|dsfe
DELIMITER $$
CREATE PROCEDURE `dsfe`()
BEGIN
  
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|DVML_PROCEDIMENTO_GET_PRODUTO_BY_CODIGO_BARRA
DELIMITER $$
CREATE PROCEDURE `DVML_PROCEDIMENTO_GET_PRODUTO_BY_CODIGO_BARRA`(

        $codBarra BIGINT(20)  )
BEGIN

        SELECT * FROM tb_produto WHERE  codBarra = $codBarra;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|ELIMINAR_PRODUTO
DELIMITER $$
CREATE PROCEDURE `ELIMINAR_PRODUTO`(

   $CODIGO INTEGER

)
BEGIN

        DELETE FROM tb_preco WHERE fk_produto = $CODIGO;

        DELETE FROM tb_entrada WHERE idProduto = $CODIGO;

        DELETE FROM tb_preco WHERE fk_produto = $CODIGO;

        DELETE FROM tb_stock WHERE cod_produto_codigo = $CODIGO;

        DELETE FROM tb_preco WHERE fk_produto = $CODIGO;

        DELETE FROM tbacerto WHERE idProduto = $CODIGO;

        DELETE FROM tb_produto WHERE codigo = $CODIGO;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|eliminar_tabela
DELIMITER $$
CREATE PROCEDURE `eliminar_tabela`(

		nome_tabela varchar(75),

        coluna_chave varchar(75)

)
BEGIN

	delete from nome_tabela where coluna_chave > 0;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|encript_all_existing_pass
DELIMITER $$
CREATE PROCEDURE `encript_all_existing_pass`(  )
BEGIN

update tb_usuario set senha = encript_pass(senha)

where codigo is not null;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|esvazia_banco_dados
DELIMITER $$
CREATE PROCEDURE `esvazia_banco_dados`()
BEGIN
		delete from  amortizacao where pk_amortizacao <> 0;
		ALTER TABLE  amortizacao AUTO_INCREMENT = 1 ;		    
		
		delete from  item_caixa where pk_item_caixa <> 0;
		ALTER TABLE  item_caixa AUTO_INCREMENT = 1 ;

	  delete from  tb_item_entradas where id_item_entradas <> 0;
		ALTER TABLE  tb_item_entradas AUTO_INCREMENT = 1 ;

    delete from  tb_item_estorno where codigo <> 0;
		ALTER TABLE  tb_item_estorno AUTO_INCREMENT = 1 ; 
        
		delete from  tb_estorno where pk_estorno <> 0;	
		ALTER TABLE  tb_estorno AUTO_INCREMENT = 1 ;
		
	    delete from  caixa where pk_caixa <> 0;	
		ALTER TABLE  caixa AUTO_INCREMENT = 1 ;  
		
		delete from tb_item_pedidos where pk_item_pedidos <> 0; 	
		ALTER TABLE tb_item_pedidos AUTO_INCREMENT = 1 ;
		
		delete from tb_pedido where pk_pedido <> 0; 	
		ALTER TABLE tb_pedido AUTO_INCREMENT = 1 ;
		
		delete from tb_item_venda where codigo <> 0; 	
		ALTER TABLE tb_item_venda AUTO_INCREMENT = 1 ;
		
		delete from tb_item_saidas where codigo <> 0; 	
		ALTER TABLE tb_item_saidas AUTO_INCREMENT = 1 ;
		
		delete from tb_operacao_sistema where pk_operacao_sistema <> 0;	
		ALTER TABLE tb_operacao_sistema AUTO_INCREMENT = 1 ;
		
		delete from tb_preco where pk_preco <> 0; 	
		ALTER TABLE tb_preco AUTO_INCREMENT = 1 ;

		delete from tb_stock where codigo <> 0; 	
		ALTER TABLE tb_stock AUTO_INCREMENT = 1 ;

		delete from tb_stock_mirrow where codigo <> 0;
		ALTER TABLE tb_stock_mirrow AUTO_INCREMENT = 1 ;

                delete from movimentacao where id <> 0;
		ALTER TABLE movimentacao AUTO_INCREMENT = 1 ;
		
		delete from produto_isento where pk_produto_isento <> 0;	
		ALTER TABLE produto_isento AUTO_INCREMENT = 1 ;	 
		
		delete from produto_imposto where pk_produto_imposto <> 0;	
		ALTER TABLE produto_imposto AUTO_INCREMENT = 1 ;
		
		delete from tb_item_pro_forma where pk_item_pro_forma <> 0; 	
		ALTER TABLE tb_item_pro_forma AUTO_INCREMENT = 1 ;
		
		delete from tb_desconto where idDesconto <> 0; 	
		ALTER TABLE  tb_desconto AUTO_INCREMENT = 1 ;
		
		delete from  tb_acerto where idAcerto <> 0; 
		
		delete from  tb_item_encomenda where idEncomenda <> 0; 	
		ALTER TABLE  tb_item_encomenda AUTO_INCREMENT = 1 ;
		
		delete from  item_compras where pk_itm_compras <> 0; 	
		ALTER TABLE  item_compras AUTO_INCREMENT = 1 ;
		
		delete from  tb_entrada where idEntrada <> 0;	
		ALTER TABLE  tb_entrada AUTO_INCREMENT = 1 ;
		
		delete from  tb_item_entrada_vasilhame where pk_item_entrada_vasilhame <> 0; 	
		ALTER TABLE  tb_item_entrada_vasilhame AUTO_INCREMENT = 1 ;	 
		
		delete from  tb_item_saidas where codigo <> 0; 	
		ALTER TABLE  tb_item_saidas AUTO_INCREMENT = 1 ;
		
		delete from  tb_saidas_produtos where pk_saidas_produtos <> 0;	
		ALTER TABLE  tb_saidas_produtos AUTO_INCREMENT = 1 ;
		
		delete from  turno where pk_turno <> 0;	
		ALTER TABLE  turno AUTO_INCREMENT = 1 ;
		
		delete from  notas_item_compras where pk_notas_item <> 0;	
		ALTER TABLE  notas_item_compras AUTO_INCREMENT = 1 ;
		
		delete from  notas_item where pk_notas_item <> 0;	
		ALTER TABLE  notas_item AUTO_INCREMENT = 1 ;
		
		delete from  notas where pk_nota <> 0;	
		ALTER TABLE  notas AUTO_INCREMENT = 1 ; 
		
		delete from  notas_compras where pk_nota_compras <> 0;	
		ALTER TABLE  notas_compras AUTO_INCREMENT = 1 ;
		
		delete from  forma_pagamento_item where pk_forma_pagamento_item <> 0;	
		ALTER TABLE  forma_pagamento_item AUTO_INCREMENT = 1 ; 
		
		delete from  servico_retencao where pk_servico_retencao <> 0;	
		ALTER TABLE  servico_retencao AUTO_INCREMENT = 1 ; 
		
		delete from  tb_venda where codigo <> 0;	
		ALTER TABLE  tb_venda AUTO_INCREMENT = 1 ;
		
		delete from  compras where pk_compra <> 0;	
		ALTER TABLE  compras AUTO_INCREMENT = 1 ;

                delete from  tb_vasilhame where pk_vasilhame <> 0;
		ALTER TABLE  tb_vasilhame AUTO_INCREMENT = 1 ;
		
		delete from  tb_produto where codigo <> 0;
		ALTER TABLE  tb_produto AUTO_INCREMENT = 1 ;
		
		delete from  tb_tipo_produto where codigo <> 0;
		ALTER TABLE  tb_tipo_produto AUTO_INCREMENT = 1 ;
		
		delete from familia where pk_familia <> 0;	
		ALTER TABLE familia AUTO_INCREMENT = 1 ;
		
		INSERT INTO familia(designacao) VALUES("Serviços");    
		INSERT INTO familia(designacao) VALUES("Produtos");
		delete from  grupo where pk_grupo <> 0;	ALTER TABLE  grupo AUTO_INCREMENT = 1 ;
		
		INSERT INTO grupo(designacao) VALUES("Diferenciado");
		
		delete from  modelo where pk_modelo <> 0;	
		ALTER TABLE  modelo AUTO_INCREMENT = 1 ;
		
		delete from  marca where pk_marca <> 0;	
		ALTER TABLE  marca AUTO_INCREMENT = 1 ;	
		
		delete from  tb_fornecedor where codigo <> 0;	
		ALTER TABLE  tb_fornecedor AUTO_INCREMENT = 1 ;
		
		delete from  tb_cliente where codigo <> 0;	
		ALTER TABLE  tb_cliente AUTO_INCREMENT = 1;
		
		INSERT INTO  marca(designacao) VALUES("Diferenciado");	
		INSERT INTO  modelo(designacao, fk_marca) VALUES("Diferenciado", 1);	
		INSERT INTO  tb_fornecedor(nome, telefone, email, site, endereco, nif, fk_regime) VALUES("Diferenciado", "999-999-999", "N/A", "N/A", "N/A", "999999999", 3);	INSERT INTO  tb_cliente(nome, morada, telefone, nif, email) VALUES("Consumidor Final", "N/A", "999999999", "999999999", "N/A");                
		
		delete from  accesso_armazem where fk_usuario <> 15;	
		ALTER TABLE  accesso_armazem AUTO_INCREMENT = 1 ;
		
		delete from  tb_item_permissao where idUsuario <> 15;	
		ALTER TABLE  tb_item_permissao AUTO_INCREMENT = 1 ;
		
		delete from tb_usuario where codigo <> 15;
		UPDATE documento SET cod_ultimo_doc = 0 , descricao_ultimo_doc = null , ultima_data = "2020-01-01" WHERE pk_documento > 0;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|jjgj
DELIMITER $$
CREATE PROCEDURE `jjgj`()
BEGIN
  
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|preencher_precos_padrao
DELIMITER $$
CREATE PROCEDURE `preencher_precos_padrao`()
BEGIN
    DECLARE size_produto, cont INT DEFAULT 0;
    DECLARE v_codigo INT;

    DECLARE cursor_produtos CURSOR FOR (
        SELECT codigo FROM tb_produto
    );

    SELECT COUNT(*) FROM tb_produto INTO size_produto;

    OPEN cursor_produtos;
    SET cont = 1;

    WHILE cont <= size_produto DO
        FETCH cursor_produtos INTO v_codigo;

        IF NOT EXISTS (
            SELECT 1 FROM tb_preco
            WHERE fk_produto = v_codigo
              AND qtd_baixo = 0
              AND qtd_alto = 5
        ) THEN
            INSERT INTO tb_preco (
                data,
                hora,
                preco_compra,
                percentagem_ganho,
                preco_venda,
                qtd_baixo,
                qtd_alto,
                preco_anterior,
                retalho,
                fk_produto,
                fk_usuario
            )
            VALUES (
                '2025-09-08',
                '08:00:00',
                100.000000,
                0.00,
                100.000000,
                0,
                5,
                100.000000,
                1,
                v_codigo,
                15
            );
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM tb_preco
            WHERE fk_produto = v_codigo
              AND qtd_baixo = 6
              AND qtd_alto = 214748364
        ) THEN
            INSERT INTO tb_preco (
                data,
                hora,
                preco_compra,
                percentagem_ganho,
                preco_venda,
                qtd_baixo,
                qtd_alto,
                preco_anterior,
                retalho,
                fk_produto,
                fk_usuario
            )
            VALUES (
                '2025-09-08',
                '08:00:00',
                100.000000,
                0.00,
                100.000000,
                6,
                214748364,
                100.000000,
                1,
                v_codigo,
                15
            );
        END IF;

        SET cont = cont + 1;
    END WHILE;

    CLOSE cursor_produtos;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_corrigir_todos_precos
DELIMITER $$
CREATE PROCEDURE `proc_corrigir_todos_precos`()
BEGIN
  
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_gerar_relatorio_mensal
DELIMITER $$
CREATE PROCEDURE `proc_gerar_relatorio_mensal`()
BEGIN

  TRUNCATE TABLE relatorio_mensal;

    INSERT INTO relatorio_mensal (
        data_relatorio,
        carne_bovina,
        carne_suina,
        carne_caprina,
        carne_ovina,
        aves,
        ovos,
        enchidos,
        sal,
        temperos,
        peixes
    )
    SELECT
        DATE(v.dataVenda),

        SUM(CASE WHEN tp.designacao = 'CARNE BOVINA'  THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'CARNE SUINA'   THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'CARNE CAPRINA' THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'CARNE OVINA'   THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'AVES'          THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'OVOS'          THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'ENCHIDOS'      THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'SAL'           THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'TEMPEROS'      THEN iv.total ELSE 0 END),
        SUM(CASE WHEN tp.designacao = 'PEIXES'        THEN iv.total ELSE 0 END)

    FROM tb_item_venda iv
    JOIN tb_venda v
        ON v.codigo = iv.codigo_venda
    JOIN tb_produto p
        ON p.codigo = iv.codigo_produto
    JOIN tb_tipo_produto tp
        ON tp.codigo = p.cod_Tipo_Produto
    where v.status_eliminado = 'false'
	and v.fk_documento = 1
    GROUP BY DATE(v.dataVenda);
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_importar_dados_notas_item_para_tb_item_venda
DELIMITER $$
CREATE PROCEDURE `proc_importar_dados_notas_item_para_tb_item_venda`(
	$cod_venda INT,
	$pk_nota VARCHAR(100)
)
BEGIN

	DECLARE $fk_mesas, $fk_lugares INT DEFAULT 1;
	DECLARE $quantidade, size_cursor,  cont  INT;
	DECLARE $valor_iva DOUBLE;
	DECLARE $motivo_isensao VARCHAR(150);
	DECLARE $desconto DOUBLE;
	DECLARE $total DECIMAL(10,2);
	DECLARE $codigo_isencao VARCHAR(50);
	DECLARE $fk_produto INT(11);
	DECLARE $fk_preco INT(10);

	DECLARE cursor_notas_itens CURSOR FOR  ( SELECT
		  quantidade,
		  valor_iva,
		  motivo_isensao,
		  desconto,
		  total,
		  codigo_isencao,
		  fk_produto,
		  fk_preco

		FROM notas_item i INNER JOIN notas n ON n.pk_nota = i.fk_nota WHERE n.cod_nota = $pk_nota
	);

	SELECT COUNT(*) FROM notas_item INTO size_cursor;
	
	SET cont = 1;
	OPEN cursor_notas_itens;
	
	WHILE cont <= size_cursor DO
		FETCH cursor_notas_itens INTO 
		
			$quantidade,
			$valor_iva,
			$motivo_isensao,
			$desconto,
			$total,
			$codigo_isencao,
			$fk_produto,
			$fk_preco;

		INSERT INTO tb_item_venda(
			quantidade,
			valor_iva,
			motivo_isensao,
			desconto,
			total,
			codigo_isensao,
			codigo_produto,
			codigo_venda,
			fk_lugares,
			fk_mesas,
			fk_preco

		) VALUES(
			$quantidade,
			$valor_iva,
			$motivo_isensao,
			$desconto,
			$total,
			$codigo_isencao,
			$fk_produto,
			$cod_venda,
			$fk_lugares,
			$fk_mesas,
			$fk_preco
		
		);

		SET cont = cont + 1;
	END WHILE;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_importar_dados_notas_para_tb_venda
DELIMITER $$
CREATE PROCEDURE `proc_importar_dados_notas_para_tb_venda`()
BEGIN

  DECLARE size_notas, cont INT DEFAULT 0;
  
  DECLARE $pk_nota, $last_id INT;

  DECLARE $dataNota DATETIME;
  DECLARE $total_venda FLOAT; 
  DECLARE $performance VARCHAR(45);
  DECLARE $credito VARCHAR(45); 

  DECLARE $valor_entregue DOUBLE;
  DECLARE $troco DOUBLE; 
  DECLARE $hora TIME;
  DECLARE $nome_cliente VARCHAR(200);

  DECLARE $status_eliminado VARCHAR(45);
  DECLARE $desconto_total DOUBLE; 
  DECLARE $total_iva DOUBLE;
  DECLARE $total_geral DOUBLE;

  DECLARE $cod_nota VARCHAR(100);
  DECLARE $assinatura VARCHAR(100); 
  DECLARE $hash_cod VARCHAR(500);
  DECLARE $motivo VARCHAR(100);

  DECLARE $ref_cod_fact VARCHAR(45);
  DECLARE $total_por_extenso VARCHAR(200); 
  DECLARE $desconto_comercial DOUBLE;
  DECLARE $desconto_finaceiro DOUBLE;

  DECLARE $total_incidencia DOUBLE;
  DECLARE $local_carga VARCHAR(100); 
  DECLARE $local_descarga VARCHAR(100);
  DECLARE $codigo_usuario INT(11);

  DECLARE $codigo_cliente INT(11);
  DECLARE $idArmazemFK INT(11); 
  DECLARE $fk_documento INT(11);
  DECLARE $fk_ano_economico INT(11);

  DECLARE $fk_cambio INT(11);
  DECLARE $cliente_nif VARCHAR(75); 
  DECLARE $total_incidencia_isento DOUBLE;
  DECLARE $ref_data_fact VARCHAR(45);
  
  DECLARE cursor_notas CURSOR FOR   (

      SELECT
			pk_nota,

			dataNota, 
			total_venda , 
			performance,
			credito,

			valor_entregue,
			troco,
			hora,
			nome_cliente,

			status_eliminado,
			desconto_total,
			total_iva,
			total_geral,

			cod_nota,
			assinatura,
			hash_cod,
			motivo,

			ref_cod_fact,
			total_por_extenso,
			desconto_comercial,
			desconto_finaceiro,

			total_incidencia,
			local_carga,
			local_descarga,
			codigo_usuario,

			codigo_cliente,
			idArmazemFK,
			fk_documento,
			fk_ano_economico,

			fk_cambio,
			cliente_nif,
			total_incidencia_isento,
			ref_data_fact

      FROM notas

	);

	 SELECT COUNT(*) FROM notas INTO size_notas;
	 
	 OPEN cursor_notas;
	 SET cont = 1;
	 
	 WHILE cont <= size_notas DO
		FETCH cursor_notas INTO 
			$pk_nota,

			$dataNota, 
			$total_venda , 
			$performance,
			$credito,

			$valor_entregue,
			$troco,
			$hora,
			$nome_cliente,

			$status_eliminado,
			$desconto_total,
			$total_iva,
			$total_geral,

			$cod_nota,
			$assinatura,
			$hash_cod,
			$motivo,

			$ref_cod_fact,
			$total_por_extenso,
			$desconto_comercial,
			$desconto_finaceiro,

			$total_incidencia,
			$local_carga,
			$local_descarga,
			$codigo_usuario,

			$codigo_cliente,
			$idArmazemFK,
			$fk_documento,
			$fk_ano_economico,

			$fk_cambio,
			$cliente_nif,
			$total_incidencia_isento,
			$ref_data_fact;

		INSERT INTO tb_venda(

			dataVenda,
			total_venda,
			performance,
			credito,

			valor_entregue,
			troco,
			hora,
			nome_cliente,

			status_eliminado,
			desconto_total,
			total_iva,
			total_geral,

			cod_fact,
			assinatura,
			hash_cod,
			obs,

			ref_cod_fact,
			total_por_extenso,
			desconto_comercial,
			desconto_financeiro,

			total_incidencia,
			local_carga,
			local_descarga,
			codigo_usuario,

			codigo_cliente,
			idArmazemFK,
			fk_documento,
			fk_ano_economico,

			fk_cambio,
			cliente_nif,
			total_incidencia_isento,
			ref_data_fact

		) VALUES(

			$dataNota, 
			$total_venda , 
			$performance,
			$credito,

			$valor_entregue,
			$troco,
			$hora,
			$nome_cliente,

			$status_eliminado,
			$desconto_total,
			$total_iva,
			$total_geral,

			$cod_nota,
			$assinatura,
			$hash_cod,
			$motivo,

			$ref_cod_fact,
			$total_por_extenso,
			$desconto_comercial,
			$desconto_finaceiro,

			$total_incidencia,
			$local_carga,
			$local_descarga,
			$codigo_usuario,

			$codigo_cliente,
			$idArmazemFK,
			$fk_documento,
			$fk_ano_economico,

			$fk_cambio,
			$cliente_nif,
			$total_incidencia_isento,
			$ref_data_fact

		);

		SET cont = cont + 1;

	END WHILE;
	 
	CLOSE cursor_notas;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_importar_itens
DELIMITER $$
CREATE PROCEDURE `proc_importar_itens`()
BEGIN

  DECLARE size_venda, cont INT DEFAULT 0;
  
  DECLARE $pk_nota, $last_id INT;
  
  DECLARE $codigo INT;
  DECLARE $cod_fact VARCHAR(100); 

  DECLARE cursor_venda CURSOR FOR   (
		SELECT codigo, cod_fact from tb_venda where fk_documento = 5
	);

	SELECT COUNT(*) FROM notas INTO size_venda;
	 
    OPEN cursor_venda;
    SET cont = 1;
	 
	WHILE cont <= size_venda DO
		FETCH cursor_venda INTO $codigo, $cod_fact;
		CALL proc_importar_dados_notas_item_para_tb_item_venda($codigo, $cod_fact);
		SET cont = cont + 1;
	END WHILE;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_import_produtos_to_isento
DELIMITER $$
CREATE PROCEDURE `proc_import_produtos_to_isento`()
BEGIN

    DECLARE size_produto, cont INT DEFAULT 0;
    DECLARE $codigo INT;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_import_produtos_to_stock
DELIMITER $$
CREATE PROCEDURE `proc_import_produtos_to_stock`()
BEGIN

  DECLARE size_produto, cont INT DEFAULT 0;
  DECLARE $codigo INT;

          DECLARE cursor_produtos CURSOR FOR   (
		SELECT codigo from tb_produto
	);

 	SELECT COUNT(*) FROM tb_produto INTO size_produto;
	                 
    OPEN cursor_produtos;
    SET cont = 1;

	WHILE cont <= size_produto DO
		FETCH cursor_produtos INTO $codigo;
                INSERT INTO tb_stock(
                                cod_produto_codigo,
                                dataEntrada,
                                quantidade_existente,
                                status,
                                preco_venda,
                                quant_critica,
                                quant_baixa,
                                quantidade_antiga,
                                cod_armazem,
                                preco_venda_grosso,
                                qtd_grosso,
                                preco_venda_fabrica
                                )
                                 values(
                                         $codigo,
                                         '2024-11-26 19:24:00',
                                         0,
                                         'true',
                                         0.00,
                                         0,
                                         0,
                                         0,
                                         2,
                                         0.00,
                                         6,
                                         0.00
                                 ) ;
		SET cont = cont + 1;
	END WHILE;

      CLOSE   cursor_produtos;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_insert_to_tabela_produtos_isentos
DELIMITER $$
CREATE PROCEDURE `proc_insert_to_tabela_produtos_isentos`()
BEGIN

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_itens_ticket
DELIMITER $$
CREATE PROCEDURE `proc_itens_ticket`(
	$cod_venda int 
)
begin

	declare $cod_produto int;
	declare $designacao varchar(400);
	declare $designacao_pai varchar(400);
	declare	$codFact varchar(100);
	declare $posicao int default 0;
	declare	$nome_cliente varchar(300);
	declare	$telefone_cliente varchar(300);
	declare	$usuario varchar(300);
	declare	$obs varchar(500);
	declare $data_entrega date;
	declare $cont, $tamaho int;

 	declare lista_itens cursor for  
 			( 
 				select 
					p.codigo , 
					p.designacao ,
					v.cod_fact,
					c.nome,
					c.telefone,
					u.nome ,
					v.dataVencimento  as data_entrega,
					i.obs as obs
				from tb_item_venda i 
				inner join tb_venda v on v.codigo  = i.codigo_venda 
				inner join tb_produto p on p.codigo  = i.codigo_produto 
				inner join tb_cliente c on c.codigo  = v.codigo_cliente 
				inner join tb_usuario u on u.codigo  = v.codigo_usuario 
				where v.codigo  = $cod_venda
 			) ; 

	drop table if exists itens_ticket;
	create temporary table itens_ticket(
		designacao varchar(400),
		designacao_pai varchar(400),
		cod_fact varchar(100),
		posicao int,
		nome_cliente varchar(300),
		telefone_cliente varchar(300),
		usuario varchar(300),
		data_entrega date,
		obs varchar(500),
		cod_venda int
		
	);

	select 	count(*) from tb_item_venda i where i.codigo_venda = $cod_venda into $tamaho;
	open lista_itens;
	set $cont = 1;
	set $posicao = 1; 
	while $cont <= $tamaho do
		fetch lista_itens into $cod_produto, $designacao, $codFact, $nome_cliente, $telefone_cliente, $usuario, $data_entrega, $obs;

		if ( select exiteAssociado($cod_produto) ) then 
			
			select  getPosicaoItensTicketAssociados(
				$cod_produto,
				$designacao,
				$codFact, 
				$posicao, 
				$nome_cliente, 
				$telefone_cliente, 
				$usuario,
				$data_entrega, 
				$obs,  
				$cod_venda
			) into $posicao;
			
		else 
			 insert into itens_ticket values($designacao,  "", $codFact, $posicao, $nome_cliente, $telefone_cliente, $usuario, $data_entrega, $obs, $cod_venda);
			 set $posicao = $posicao +1;
			
	   end if;
	   set $cont = $cont + 1;
	end while;
	close lista_itens;

	select * from itens_ticket;

 end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|proc_itens_ticket_associados
DELIMITER $$
CREATE PROCEDURE `proc_itens_ticket_associados`(
	$cod_pai int , 
	$designacao_pai varchar(300),
	$codFact varchar(100), 
	$posicao int , 
	$nome_cliente varchar(200),
	$telefone_cliente varchar(100),
	$usuario varchar(100),
	$data_entrega date , 
	$obs varchar(500),
	$cod_venda int 
)
begin
	
	declare $designacao varchar(200);
	declare $tamanho, cont int;
	declare itens cursor for ( select designacao from tb_produto where cod_pai = $cod_pai );	
	select count(*) from tb_produto where cod_pai = $cod_pai into $tamanho;
	
	set cont = 1;
	open itens;
	while cont <= $tamanho do 
		fetch itens into $designacao;
		insert into itens_ticket values(
			$designacao ,
			$designacao_pai,
			$codFact, 
			$posicao, 
			$nome_cliente,
			$telefone_cliente, 
			$usuario,
			$data_entrega, 
			$obs,
			$cod_venda
			);
		
		set $posicao = $posicao + 1;
		set cont = cont + 1;
	end while;
	close itens;

end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_diario_by_usuario
DELIMITER $$
CREATE PROCEDURE `relatorio_diario_by_usuario`(

	$id_usuario int,
	$id_documento int,
	$data_1 datetime, 
	$data_2 datetime

)
begin
		
	select 
		v.cod_fact ,
		v.dataVenda as data_venda ,
		v.total_geral as valor,
		v.desconto_total as desconto,
		v.total_iva as iva,
		v.total_venda as total,
		d.nome  as nome_instituicao,
		d.nif  as nif_instituicao,
		d.enderecos  as enderecos_inituicao,
		getDataAberturaCaixaByUsuario($id_usuario, $data_1) as data_abertura,
		getDataFechoCaixaByUsuario($id_usuario) as data_fecho,
		(select getValorFormaPagamntoById(v.cod_fact, 1) ) as dinheiro,
		(select getValorFormaPagamntoById(v.cod_fact, 2)) as cartao,
		(select getValorFormaPagamntoById(v.cod_fact, 4)) as transferencia
	from tb_venda v
	inner join tb_usuario u on u.codigo  = v.codigo_usuario 
	inner join tb_dados_instituicao d
	where v.dataVenda between $data_1 and $data_2
	and  u.codigo  = $id_usuario
	and  v.fk_documento = $id_documento
	and  v.performance = 'false'
	and  v.credito = 'false'
	and  v.status_eliminado = 'false';

end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_diario_ft
DELIMITER $$
CREATE PROCEDURE `relatorio_diario_ft`(
	$id_usuario int,
	$id_documento int,
	$data_1 datetime,
	$data_2 datetime

)
begin

	select
		v.cod_fact ,
		v.dataVenda as data_venda ,
		v.total_geral as valor,
		v.desconto_total as desconto,
		v.total_iva as iva,
		v.total_venda as total,
		d.nome  as nome_instituicao,
		d.nif  as nif_instituicao,
		d.enderecos  as enderecos_inituicao,
		getDataAberturaCaixaByUsuario($id_usuario) as data_abertura,
		getDataFechoCaixaByUsuario($id_usuario) as data_fecho,
		(select getValorFormaPagamntoById(v.cod_fact, 1) ) as dinheiro,
		(select getValorFormaPagamntoById(v.cod_fact, 2)) as cartao,
		(select getValorFormaPagamntoById(v.cod_fact, 4)) as transferencia
	from tb_venda v
	inner join tb_usuario u on u.codigo  = v.codigo_usuario 
	inner join tb_dados_instituicao d
	where v.dataVenda between $data_1 and $data_2
	and  u.codigo  = $id_usuario
	and  v.fk_documento = $id_documento
	and  v.performance = 'false'
	and  v.credito = 'false'
	and  v.status_eliminado = 'false';

end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_diario_resumo_caixa
DELIMITER $$
CREATE PROCEDURE `relatorio_diario_resumo_caixa`(
	ano int,
    mes int
)
BEGIN

		select 

			c.usuario_abertura,
            c.usuario_fecho,
			i.fk_caixa,
			c.data_abertura as data_abertura,
			c.data_fecho as data_fecho,
			getValorDeclarado( date(c.data_abertura), 1)  as dinheiro_declarado,
			getValorDeclarado( date(c.data_abertura), 2)  as multicaixa_declarado,

			( 
				getValorDeclarado( date(c.data_abertura), 1)  
								+ 
				getValorDeclarado( date(c.data_abertura), 2)  

			)  as total_declarado ,

			getValorReal( date(c.data_abertura), 1)  as dinheiro_real,
			getValorReal( date(c.data_abertura), 2)  as multicaixa_real,
			(	
				getValorReal( date(c.data_abertura), 1)  
							+
				getValorReal( date(c.data_abertura), 2)  
			) as total_real,

            ( 

				getValorDeclarado( date(c.data_abertura), 1)  
						    	-
                getValorReal( date(c.data_abertura), 1)  

			) as diferenca_dinheiro , 
            ( 
				getValorDeclarado( date(c.data_abertura), 2)  
						    	- 
                getValorReal( date(c.data_abertura), 2)  
			) as diferenca_multicaixa 
			
		from 
			item_caixa i,
			caixa c,
			forma_pagamento f
		where
			c.pk_caixa = i.fk_caixa 							and 
			f.pk_forma_pagamento = i.fk_forma_pagamento  		and
            year(c.data_abertura) = ano 						and 
			month(c.data_abertura) = mes
		group by 
			date (c.data_abertura)

		order by
			date(c.data_abertura) asc;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_diario_resumo_caixa_2
DELIMITER $$
CREATE PROCEDURE `relatorio_diario_resumo_caixa_2`(
	ano int,
    mes int)
begin
		select 
			c.pk_caixa,
			c.usuario_abertura,
		    c.usuario_fecho,
		    c.data_abertura ,
		    c.data_fecho ,
		    c.numero_vendas ,
		    getValorRealByIdCaixa( date(c.data_abertura), 1, c.pk_caixa)  as dinheiro,
			getValorRealByIdCaixa( date(c.data_abertura), 2, c.pk_caixa)  as cartao,
			getValorRealByIdCaixa( date(c.data_abertura), 4, c.pk_caixa)  as transferencia
		from caixa c
		where 
		year(c.data_abertura) = ano and 
		month(c.data_abertura) = mes;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_diario_venda
DELIMITER $$
CREATE PROCEDURE `relatorio_diario_venda`(ano int, id_mes int)
BEGIN
select  
    count(*) as numer_linha,
	date(data_abertura) as data , 
	SUM(numero_vendas) as numero_taloes,
	SUM(total_vendas) as total,
	SUM(total_desconto) as total_desconto,
	SUM(total_iva) as total_iva,
	SUM(total_iliquido) as total_iliquido
	from caixa 
	where  year(data_abertura) = ano 
	and month(data_abertura)  = id_mes
	group by DATE(data_abertura);
end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_forma_pagamento
DELIMITER $$
CREATE PROCEDURE `relatorio_forma_pagamento`(

    $data_1 date,
    $data_2 date,
    $id_armazem int,
    $id_documento int,
    $id_usuario int
)
BEGIN
  	SELECT
	f.designacao AS forma_pagamento,
	sum(i.valor) AS valor
	FROM forma_pagamento_item i
	INNER JOIN tb_venda v ON v.codigo = i.fk_venda
	INNER JOIN forma_pagamento f ON f.pk_forma_pagamento = i.fk_forma_pagamento
	WHERE 
		v.idArmazemFK = $id_armazem
		AND IF ( $id_usuario = 0,  v.codigo_usuario > 0,  v.codigo_usuario = $id_usuario )
		AND DATE(v.dataVenda) BETWEEN $data_1 AND $data_2
        AND v.fk_documento = $id_documento
		AND v.status_eliminado = 'false'
		AND v.credito = 'false'

	GROUP BY f.pk_forma_pagamento;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_gorjeta
DELIMITER $$
CREATE PROCEDURE `relatorio_gorjeta`(

	$data_1 date,

    $data_2 date

)
BEGIN

	DECLARE $cod_cartao INT DEFAULT 2;

	SELECT 

		v.cod_fact,  

        v.dataVenda,    

        u.nome,   

        v.total_geral AS total_factura,   

        forma.designacao AS forma_pagamento,  

        f.valor, 

        f.referencia AS ref,

        v.gorjeta

	FROM 

		tb_venda v

		INNER JOIN forma_pagamento_item f ON f.fk_venda = v.codigo

		INNER JOIN forma_pagamento forma ON forma.pk_forma_pagamento = f.fk_forma_pagamento

		INNER JOIN tb_usuario u ON u.codigo = v.codigo_usuario

	WHERE 

		forma.pk_forma_pagamento = $cod_cartao

	AND 	v.gorjeta > 0 

	AND 	DATE(v.dataVenda) BETWEEN $data_1 AND $data_2

    AND   	v.status_eliminado = 'false'

	AND 	v.credito = 'false';

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_mensal
DELIMITER $$
CREATE PROCEDURE `relatorio_mensal`(
	$cod_doc int ,
	$cod_ano int ,
	$cod_mes int
)
begin
	select 
		d.designacao as documento,
		date(v.dataVenda) as data_venda,
		sum(v.total_venda)  , 
		sum(v.total_geral)
	from tb_venda v
	inner join documento d on d.pk_documento = v.fk_documento
	where year(v.dataVenda) = $cod_ano and month(v.dataVenda) = $cod_mes
	and v.status_eliminado  = 'false'
	and v.fk_documento = $cod_doc
	group by date(v.dataVenda)
	order by v.dataVenda asc;
end $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_produto_top
DELIMITER $$
CREATE PROCEDURE `relatorio_produto_top`(top int, ano int, mes int )
BEGIN

	select

		p.codigo,

		p.designacao ,

                 d.nome,

                 d.enderecos,

                 d.nif,

        t.designacao as subfamilia,

        sum(i.quantidade) as qtd,

        sum(i.total) as subtotal

	from

		tb_item_venda i,

        tb_produto p,

        tb_venda v,

        tb_tipo_produto t,

          tb_dados_instituicao d

	where

		i.codigo_produto = p.codigo

		and v.codigo = codigo_venda

        and t.codigo = p.cod_Tipo_Produto

		and year(v.dataVenda) = ano

		and month(v.dataVenda) = mes

	group by

		p.codigo

    order

		by qtd desc

    limit

		20;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|relatorio_vendas_diarias
DELIMITER $$
CREATE PROCEDURE `relatorio_vendas_diarias`(data_inicio DATE, data_fim DATE)
BEGIN
select
	COUNT(CASE WHEN d.abreviacao IN ('FR', 'FT', 'NC') THEN 1 END) as numero_facturas,
	date(v.dataVenda) as data,
	SUM(CASE WHEN d.abreviacao = 'FR'  THEN v.total_venda ELSE 0 END) as valor_total_fr,
	SUM(CASE WHEN d.abreviacao = 'FT'  THEN v.total_venda ELSE 0 END) as valor_total_ft,
	SUM(CASE WHEN d.abreviacao = 'NC'  THEN v.total_venda ELSE 0 END) as valor_total_nc,
	(
		(SUM(CASE WHEN d.abreviacao = 'FR' THEN v.total_venda ELSE 0 END)
		+ SUM(CASE WHEN d.abreviacao = 'FT' THEN v.total_venda ELSE 0 END))
		- SUM(CASE WHEN d.abreviacao = 'NC' THEN v.total_venda ELSE 0 END)
	) as total_geral,
	i.nome as empresa_nome,
	i.enderecos as empresa_endereco,
	i.telefone as empresa_telefone
	from tb_venda v
	inner join documento d on v.fk_documento = d.pk_documento
	cross join (select nome, enderecos, telefone from tb_dados_instituicao limit 1) i
	where date(v.dataVenda) between data_inicio and data_fim
	group by DATE(v.dataVenda);
END $$
DELIMITER ;

SET sql_mode = 'NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|rh_folha_salario
DELIMITER $$
CREATE PROCEDURE `rh_folha_salario`(

	$periodo VARCHAR(75) 

)
BEGIN

		SELECT 

		r.pk_recibo_rh AS id_recibo, 

		f.numero_funcionario AS numero_funcrionario,

		f.idFuncionario AS id_funcionario,

		f.nome AS nome_funcionario, 

		(

			SELECT iban FROM tb_conta WHERE idFuncionarioFK = id_funcionario

		) AS iban,

        (

			SELECT numero_conta FROM tb_conta WHERE idFuncionarioFK = id_funcionario

		) AS numero_banco,

		( 

			SELECT SUM(remuneracao) AS total_subsidio FROM item_recibo_rh WHERE  fk_recibo_rh = id_recibo

		) AS total_remunueracao,

		( 

			SELECT SUM(desconto) AS total_subsidio FROM item_recibo_rh WHERE  fk_recibo_rh = id_recibo

		) AS total_desconto

	FROM  

		recibo_rh r, 

		tb_funcionario f

	WHERE 

		r.fk_funcionario = f.idFuncionario

	AND

		r.periodo = $periodo

	GROUP BY 

		r.fk_funcionario

	ORDER BY 

		f.nome ASC;

END $$
DELIMITER ;

SET sql_mode = 'NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|rh_folha_salario_completa
DELIMITER $$
CREATE PROCEDURE `rh_folha_salario_completa`(
	$periodo VARCHAR(75) 
)
BEGIN
		SELECT 
		r.pk_recibo_rh AS id_recibo, 
		f.numero_funcionario AS numero_funcrionario,
		f.idFuncionario AS id_funcionario,
		f.nome AS nome_funcionario, 
		(
			SELECT iban FROM tb_conta WHERE idFuncionarioFK = id_funcionario
		) AS conta_bancaria,
	    (
			SELECT total_pago FROM recibo_rh WHERE pk_recibo_rh = id_recibo
		) AS total_pago,
		(
			SELECT total_desconto FROM recibo_rh WHERE pk_recibo_rh = id_recibo
		) AS total_desconto,
		( 
			SELECT vencimento AS total_subsidio FROM item_recibo_rh WHERE descricao LIKE 'Venc%' AND  fk_recibo_rh = id_recibo
		) AS vencimento,
		( 
			SELECT SUM(remuneracao) AS total_subsidio FROM item_recibo_rh WHERE descricao LIKE 'Sub%' AND  fk_recibo_rh = id_recibo
		) AS total_subsidio,

		( 
			SELECT SUM(desconto) AS total_subsidio FROM item_recibo_rh WHERE descricao LIKE 'Falt%' AND  fk_recibo_rh = id_recibo

		) AS total_falta,
		( 
			SELECT SUM(desconto) AS total_subsidio FROM item_recibo_rh WHERE descricao LIKE 'ins%' AND  fk_recibo_rh = id_recibo
		) AS total_seguranca_social,
		( 
			SELECT SUM(desconto) AS total_subsidio FROM item_recibo_rh WHERE descricao LIKE 'irt%' AND  fk_recibo_rh = id_recibo
		) AS total_irt
	FROM 
		recibo_rh r, 
		tb_funcionario f
	WHERE 
		r.fk_funcionario = f.idFuncionario
	AND
		r.periodo = $periodo
	GROUP BY 
		r.fk_funcionario
	ORDER BY 
		f.nome ASC;
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|sdsd
DELIMITER $$
CREATE PROCEDURE `sdsd`()
BEGIN
  
END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,STRICT_ALL_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,TRADITIONAL,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|tabela_facturas_temporaria
DELIMITER $$
CREATE PROCEDURE `tabela_facturas_temporaria`()
BEGIN

drop table  if exists facturas_temp; 

create temporary table facturas_temp(

data_venda datetime,

        total_venda decimal(10,2),  

        desconto_total decimal(10,2),

        total_iva decimal(10,2), 

        total_amortizacao decimal(10,2),

        valor_pendente decimal(10,2),

        cod_fact varchar(45)

    ) ;

END $$
DELIMITER ;

SET sql_mode = 'STRICT_TRANS_TABLES,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION';
-- @rotina PROCEDURE|xxxxxxxxx
DELIMITER $$
CREATE PROCEDURE `xxxxxxxxx`()
BEGIN
  
END $$
DELIMITER ;
SET sql_mode = '';

-- ---------------------------------------------------------------------
-- 8. tb_permissao: completa as permissões em falta (e as descrições vazias)
-- ---------------------------------------------------------------------
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 1, 'Venda' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 1);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 2, 'Listar Usuarios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 2);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 3, 'Inventario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 3);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 4, 'Relatorio de Vendas por Intervalo de Datas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 4);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 5, 'Listar Venda Credito' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 5);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 6, 'Registro de Entradas no Stock' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 6);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 7, 'Relatorio Diario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 7);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 8, 'Listagens de Todos os Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 8);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 9, 'Cadastrar Usuario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 9);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 10, 'Anulamento de Factura' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 10);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 11, 'Stock' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 11);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 12, 'Produto' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 12);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 13, 'Fornecedor' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 13);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 14, 'Categoria' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 14);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 15, 'Reemprimir Factura' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 15);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 16, 'Pagamento Credito' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 16);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 17, 'Entrada de Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 17);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 18, 'Listar Venda Por Usuario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 18);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 19, 'Permissao' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 19);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 20, 'Produtos a Actualizar' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 20);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 21, 'Percentagem de Desconto' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 21);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 22, 'Cadastrar Cliente' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 22);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 23, 'Efectuar Encomenda' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 23);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 24, 'Listagens de Encomendas por Cliente' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 24);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 25, 'Listagens de Todas Encomendas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 25);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 26, 'Adicioanr Saldo' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 26);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 27, 'Eliminar Encomenda' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 27);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 28, 'Dados da Empresa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 28);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 29, 'Listagens de Todos os Produtos com Desconto' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 29);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 30, 'Listagem de Vasilhames' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 30);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 31, 'Cadastro de Cliente' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 31);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 32, 'Vasilhame' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 32);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 33, 'Imprimir Credêncial' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 33);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 34, 'Anulamento de Entrada de Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 34);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 35, 'Reciclagem' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 35);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 36, 'Listar Vasilhames' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 36);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 37, 'Relatorio de Vendas Por Usuario e Data' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 37);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 38, 'Relatorio de Venda a Credito' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 38);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 39, 'Relatorio de Quantidade de Produtos Vendidos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 39);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 40, 'Listar Todos os Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 40);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 41, 'Listagem de Todos os Produtos com Desconto' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 41);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 42, 'Compra Por Fazer' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 42);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 43, 'Relatorio de Pre-Forma' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 43);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 44, 'Relatorio de Quatidades de Produtos Vendidos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 44);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 45, 'Cadastro de Armazem' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 45);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 46, 'Precos por Percentagem' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 46);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 47, 'Imprimir Precos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 47);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 48, 'Reemprimir Pro-Forma' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 48);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 49, 'Saldos de Contas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 49);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 50, 'Reimprimir Adiantamento de Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 50);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 51, 'Reimprimir Saida de Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 51);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 52, 'Reimprimir Entrada de Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 52);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 53, 'Mapa do Balanco' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 53);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 54, 'Extrato de Movimentos Bancarios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 54);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 55, 'Relatorios de Saidas do Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 55);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 56, 'Relatorios de Entradas no Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 56);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 57, 'Transferencias Bancarias' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 57);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 58, 'Levantamento Bancario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 58);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 59, 'Deposito Bancario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 59);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 60, 'Saida Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 60);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 61, 'Entrada Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 61);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 62, 'Cadastro Usuario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 62);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 63, 'Permissoes de Usuarios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 63);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 64, 'Reimprimir Adiantamento' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 64);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 65, 'Funcionarios Desactivos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 65);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 66, 'Funcionarios Activos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 66);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 67, 'Mapa de Faltas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 67);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 68, 'Folha de Salario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 68);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 69, 'Salario dos Funcionarios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 69);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 70, 'Contas dos Funcionarios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 70);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 71, 'Processamento de Salario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 71);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 72, 'Conta do Funcionario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 72);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 73, 'Definicao de Salario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 73);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 74, 'Adiantamento de Salario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 74);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 75, 'Marcacao de Faltas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 75);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 76, 'Subsidios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 76);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 77, 'Funcionario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 77);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 78, 'Definicao de Salario' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 78);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 79, 'Acerto Stock' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 79);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 80, 'Relatorio Diario de Todas Vendas em Tempo Real' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 80);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 81, 'Converter Proformas em Facturas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 81);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 82, 'Processar Recibos de Factura' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 82);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 83, 'Notas de Credito e Debito' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 83);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 84, 'Gerar SAFT de Vendas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 84);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 85, 'Relatorio por Fornecedor' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 85);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 86, 'Promoção' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 86);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 87, 'Vendas Detalhadas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 87);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 88, 'Compras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 88);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 89, 'Encomendas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 89);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 90, 'Autorizacao Compras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 90);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 91, 'Solicitacao Compras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 91);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 92, 'Modelo' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 92);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 93, 'Marca' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 93);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 94, 'SubFamilia' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 94);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 95, 'Familia' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 95);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 96, 'Grupo' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 96);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 97, 'Gestao de Turno' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 97);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 98, 'Unidades' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 98);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 99, 'Estornos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 99);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 100, 'Saidas Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 100);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 101, 'Gestao de Mesas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 101);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 102, 'Reimprimir Saidas de Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 102);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 103, 'Relatorios Saidas de Produtos por Datas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 103);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 104, 'Mapa de Existencia' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 104);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 105, 'Anulamentos Saidas Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 105);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 106, 'Gavetas/Prateleiras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 106);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 107, 'Relatorio de Todos Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 107);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 108, 'Vendas Detalhadas por Clientes' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 108);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 109, 'Vendas Detalhadas por Usuarios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 109);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 110, 'Activar Desconto' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 110);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 111, 'Reimprimir Compra' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 111);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 112, 'Relatorio de Vendas por Formas de Pagamentos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 112);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 113, 'Relatorio de Todos Servicos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 113);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 114, 'Relatorio de Notas de Creditos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 114);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 115, 'Relatorio de Acerto de Stock' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 115);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 116, 'Historico de Bonus da Empresa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 116);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 117, 'Relatorio de Compras por Fornecedores' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 117);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 118, 'Relatorio de Vendas por Cliente e Data' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 118);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 119, 'Vendas Detalhadas por Cliente' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 119);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 120, 'Notas Credito Compra' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 120);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 121, 'Relatorio de Quantidades de Produtos Comprados' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 121);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 122, 'Transferencia de Armazem' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 122);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 123, 'Front Office' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 123);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 124, 'Notas de Entrega/Levantamento' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 124);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 125, 'Lista de Clientes' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 125);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 126, 'Reimprimir Nota Credito' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 126);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 127, 'Quebras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 127);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 128, 'Reactivar Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 128);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 129, 'Configuração Sistema' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 129);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 130, 'Abertura de Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 130);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 131, 'Fecho de Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 131);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 132, 'Quebras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 132);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 133, 'Reactivar Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 133);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 134, 'Relatorio Detalhado de Quantidades Vendidos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 134);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 135, 'Gerar SAFT de Compras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 135);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 136, 'Relatorio Transferencias Armazem' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 136);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 137, 'Consultas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 137);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 138, 'Relatorio Quebras' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 138);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 139, 'Relatorio Mensal' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 139);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 140, 'Pedidos Cancelados' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 140);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 141, 'Stock Consultas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 141);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 142, 'Relatorio de Entradas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 142);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 143, 'Cancelamento de Entrada' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 143);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 144, 'Guia Transporte' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 144);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 145, 'Alteração da Guia Transporte' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 145);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 146, 'Converter Guia Transporte Em Documento' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 146);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 147, 'Relatorio Mensal de Clientes Vip' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 147);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 148, 'Anulamentos Entradas Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 148);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 149, 'Cardex' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 149);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 150, 'Acerto Stock Em Massa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 150);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 151, 'Actualização de Preços' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 151);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 152, 'Consultas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 152);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 153, 'Vendas por Cliente (tabela e mapa)' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 153);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 154, 'Controlo Movimentos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 154);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 155, 'Relatório Resumido de Vendas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 155);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 156, 'Relatório Mensalidades' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 156);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 157, 'Desactivar Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 157);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 158, 'Actualizar Codigos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 158);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 159, 'Validade de Produtos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 159);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 160, 'Gerar SAFT de Inventário' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 160);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 161, 'Espelho da Base de Dados' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 161);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 162, 'Controlo de Devedores' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 162);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 163, 'Estado dos Clientes (Mensalidades)' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 163);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 164, 'Inscrições e Reactivações' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 164);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 165, 'Configurar Multa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 165);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 166, 'Relatório de Multas' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 166);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 167, 'Gestão de Fechos de Caixa' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 167);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 168, 'Relatórios por E-mail' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 168);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 169, 'Relatórios por WhatsApp' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 169);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 170, 'Despacho' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 170);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 171, 'Ficha Técnica' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 171);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 172, 'Entradas de Pratos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 172);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 173, 'Criar Pratos' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 173);
INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT 174, 'Criar Ingredientes' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = 174);
UPDATE `tb_permissao` SET `descricao` = 'Venda' WHERE `idPermissao` = 1 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listar Usuarios' WHERE `idPermissao` = 2 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Inventario' WHERE `idPermissao` = 3 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Vendas por Intervalo de Datas' WHERE `idPermissao` = 4 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listar Venda Credito' WHERE `idPermissao` = 5 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Registro de Entradas no Stock' WHERE `idPermissao` = 6 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio Diario' WHERE `idPermissao` = 7 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listagens de Todos os Produtos' WHERE `idPermissao` = 8 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Cadastrar Usuario' WHERE `idPermissao` = 9 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Anulamento de Factura' WHERE `idPermissao` = 10 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Stock' WHERE `idPermissao` = 11 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Produto' WHERE `idPermissao` = 12 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Fornecedor' WHERE `idPermissao` = 13 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Categoria' WHERE `idPermissao` = 14 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reemprimir Factura' WHERE `idPermissao` = 15 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Pagamento Credito' WHERE `idPermissao` = 16 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Entrada de Produtos' WHERE `idPermissao` = 17 AND (`descricao` IS NULL OR TRIM(`descricao`) = '' OR `descricao` = 'Entrada dos Produto');
UPDATE `tb_permissao` SET `descricao` = 'Listar Venda Por Usuario' WHERE `idPermissao` = 18 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Permissao' WHERE `idPermissao` = 19 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Produtos a Actualizar' WHERE `idPermissao` = 20 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Percentagem de Desconto' WHERE `idPermissao` = 21 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Cadastrar Cliente' WHERE `idPermissao` = 22 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Efectuar Encomenda' WHERE `idPermissao` = 23 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listagens de Encomendas por Cliente' WHERE `idPermissao` = 24 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listagens de Todas Encomendas' WHERE `idPermissao` = 25 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Adicioanr Saldo' WHERE `idPermissao` = 26 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Eliminar Encomenda' WHERE `idPermissao` = 27 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Dados da Empresa' WHERE `idPermissao` = 28 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listagens de Todos os Produtos com Desconto' WHERE `idPermissao` = 29 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listagem de Vasilhames' WHERE `idPermissao` = 30 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Cadastro de Cliente' WHERE `idPermissao` = 31 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Vasilhame' WHERE `idPermissao` = 32 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Imprimir Credêncial' WHERE `idPermissao` = 33 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Anulamento de Entrada de Produtos' WHERE `idPermissao` = 34 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reciclagem' WHERE `idPermissao` = 35 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listar Vasilhames' WHERE `idPermissao` = 36 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Vendas Por Usuario e Data' WHERE `idPermissao` = 37 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Venda a Credito' WHERE `idPermissao` = 38 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Quantidade de Produtos Vendidos' WHERE `idPermissao` = 39 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listar Todos os Produtos' WHERE `idPermissao` = 40 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Listagem de Todos os Produtos com Desconto' WHERE `idPermissao` = 41 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Compra Por Fazer' WHERE `idPermissao` = 42 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Pre-Forma' WHERE `idPermissao` = 43 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Quatidades de Produtos Vendidos' WHERE `idPermissao` = 44 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Cadastro de Armazem' WHERE `idPermissao` = 45 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Precos por Percentagem' WHERE `idPermissao` = 46 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Imprimir Precos' WHERE `idPermissao` = 47 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reemprimir Pro-Forma' WHERE `idPermissao` = 48 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Saldos de Contas' WHERE `idPermissao` = 49 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reimprimir Adiantamento de Caixa' WHERE `idPermissao` = 50 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reimprimir Saida de Caixa' WHERE `idPermissao` = 51 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reimprimir Entrada de Caixa' WHERE `idPermissao` = 52 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Mapa do Balanco' WHERE `idPermissao` = 53 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Extrato de Movimentos Bancarios' WHERE `idPermissao` = 54 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorios de Saidas do Caixa' WHERE `idPermissao` = 55 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorios de Entradas no Caixa' WHERE `idPermissao` = 56 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Transferencias Bancarias' WHERE `idPermissao` = 57 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Levantamento Bancario' WHERE `idPermissao` = 58 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Deposito Bancario' WHERE `idPermissao` = 59 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Saida Caixa' WHERE `idPermissao` = 60 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Entrada Caixa' WHERE `idPermissao` = 61 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Cadastro Usuario' WHERE `idPermissao` = 62 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Permissoes de Usuarios' WHERE `idPermissao` = 63 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reimprimir Adiantamento' WHERE `idPermissao` = 64 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Funcionarios Desactivos' WHERE `idPermissao` = 65 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Funcionarios Activos' WHERE `idPermissao` = 66 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Mapa de Faltas' WHERE `idPermissao` = 67 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Folha de Salario' WHERE `idPermissao` = 68 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Salario dos Funcionarios' WHERE `idPermissao` = 69 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Contas dos Funcionarios' WHERE `idPermissao` = 70 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Processamento de Salario' WHERE `idPermissao` = 71 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Conta do Funcionario' WHERE `idPermissao` = 72 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Definicao de Salario' WHERE `idPermissao` = 73 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Adiantamento de Salario' WHERE `idPermissao` = 74 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Marcacao de Faltas' WHERE `idPermissao` = 75 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Subsidios' WHERE `idPermissao` = 76 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Funcionario' WHERE `idPermissao` = 77 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Definicao de Salario' WHERE `idPermissao` = 78 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Acerto Stock' WHERE `idPermissao` = 79 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio Diario de Todas Vendas em Tempo Real' WHERE `idPermissao` = 80 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Converter Proformas em Facturas' WHERE `idPermissao` = 81 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Processar Recibos de Factura' WHERE `idPermissao` = 82 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Notas de Credito e Debito' WHERE `idPermissao` = 83 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Gerar SAFT de Vendas' WHERE `idPermissao` = 84 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio por Fornecedor' WHERE `idPermissao` = 85 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Promoção' WHERE `idPermissao` = 86 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Vendas Detalhadas' WHERE `idPermissao` = 87 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Compras' WHERE `idPermissao` = 88 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Encomendas' WHERE `idPermissao` = 89 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Autorizacao Compras' WHERE `idPermissao` = 90 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Solicitacao Compras' WHERE `idPermissao` = 91 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Modelo' WHERE `idPermissao` = 92 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Marca' WHERE `idPermissao` = 93 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'SubFamilia' WHERE `idPermissao` = 94 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Familia' WHERE `idPermissao` = 95 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Grupo' WHERE `idPermissao` = 96 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Gestao de Turno' WHERE `idPermissao` = 97 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Unidades' WHERE `idPermissao` = 98 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Estornos' WHERE `idPermissao` = 99 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Saidas Produtos' WHERE `idPermissao` = 100 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Gestao de Mesas' WHERE `idPermissao` = 101 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reimprimir Saidas de Produtos' WHERE `idPermissao` = 102 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorios Saidas de Produtos por Datas' WHERE `idPermissao` = 103 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Mapa de Existencia' WHERE `idPermissao` = 104 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Anulamentos Saidas Produtos' WHERE `idPermissao` = 105 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Gavetas/Prateleiras' WHERE `idPermissao` = 106 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Todos Produtos' WHERE `idPermissao` = 107 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Vendas Detalhadas por Clientes' WHERE `idPermissao` = 108 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Vendas Detalhadas por Usuarios' WHERE `idPermissao` = 109 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Activar Desconto' WHERE `idPermissao` = 110 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reimprimir Compra' WHERE `idPermissao` = 111 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Vendas por Formas de Pagamentos' WHERE `idPermissao` = 112 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Todos Servicos' WHERE `idPermissao` = 113 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Notas de Creditos' WHERE `idPermissao` = 114 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Acerto de Stock' WHERE `idPermissao` = 115 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Historico de Bonus da Empresa' WHERE `idPermissao` = 116 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Compras por Fornecedores' WHERE `idPermissao` = 117 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Vendas por Cliente e Data' WHERE `idPermissao` = 118 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Vendas Detalhadas por Cliente' WHERE `idPermissao` = 119 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Notas Credito Compra' WHERE `idPermissao` = 120 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Quantidades de Produtos Comprados' WHERE `idPermissao` = 121 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Transferencia de Armazem' WHERE `idPermissao` = 122 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Front Office' WHERE `idPermissao` = 123 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Notas de Entrega/Levantamento' WHERE `idPermissao` = 124 AND (`descricao` IS NULL OR TRIM(`descricao`) = '' OR `descricao` = 'Nota de Levantamento');
UPDATE `tb_permissao` SET `descricao` = 'Lista de Clientes' WHERE `idPermissao` = 125 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reimprimir Nota Credito' WHERE `idPermissao` = 126 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Quebras' WHERE `idPermissao` = 127 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reactivar Produtos' WHERE `idPermissao` = 128 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Configuração Sistema' WHERE `idPermissao` = 129 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Abertura de Caixa' WHERE `idPermissao` = 130 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Fecho de Caixa' WHERE `idPermissao` = 131 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Quebras' WHERE `idPermissao` = 132 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Reactivar Produtos' WHERE `idPermissao` = 133 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio Detalhado de Quantidades Vendidos' WHERE `idPermissao` = 134 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Gerar SAFT de Compras' WHERE `idPermissao` = 135 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio Transferencias Armazem' WHERE `idPermissao` = 136 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Consultas' WHERE `idPermissao` = 137 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio Quebras' WHERE `idPermissao` = 138 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio Mensal' WHERE `idPermissao` = 139 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Pedidos Cancelados' WHERE `idPermissao` = 140 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Stock Consultas' WHERE `idPermissao` = 141 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio de Entradas' WHERE `idPermissao` = 142 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Cancelamento de Entrada' WHERE `idPermissao` = 143 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Guia Transporte' WHERE `idPermissao` = 144 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Alteração da Guia Transporte' WHERE `idPermissao` = 145 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Converter Guia Transporte Em Documento' WHERE `idPermissao` = 146 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatorio Mensal de Clientes Vip' WHERE `idPermissao` = 147 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Anulamentos Entradas Produtos' WHERE `idPermissao` = 148 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Cardex' WHERE `idPermissao` = 149 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Acerto Stock Em Massa' WHERE `idPermissao` = 150 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Actualização de Preços' WHERE `idPermissao` = 151 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Consultas' WHERE `idPermissao` = 152 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Vendas por Cliente (tabela e mapa)' WHERE `idPermissao` = 153 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Controlo Movimentos' WHERE `idPermissao` = 154 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatório Resumido de Vendas' WHERE `idPermissao` = 155 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatório Mensalidades' WHERE `idPermissao` = 156 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Desactivar Produtos' WHERE `idPermissao` = 157 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Actualizar Codigos' WHERE `idPermissao` = 158 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Validade de Produtos' WHERE `idPermissao` = 159 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Gerar SAFT de Inventário' WHERE `idPermissao` = 160 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Espelho da Base de Dados' WHERE `idPermissao` = 161 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Controlo de Devedores' WHERE `idPermissao` = 162 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Estado dos Clientes (Mensalidades)' WHERE `idPermissao` = 163 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Inscrições e Reactivações' WHERE `idPermissao` = 164 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Configurar Multa' WHERE `idPermissao` = 165 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatório de Multas' WHERE `idPermissao` = 166 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Gestão de Fechos de Caixa' WHERE `idPermissao` = 167 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatórios por E-mail' WHERE `idPermissao` = 168 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Relatórios por WhatsApp' WHERE `idPermissao` = 169 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Despacho' WHERE `idPermissao` = 170 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Ficha Técnica' WHERE `idPermissao` = 171 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Entradas de Pratos' WHERE `idPermissao` = 172 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Criar Pratos' WHERE `idPermissao` = 173 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');
UPDATE `tb_permissao` SET `descricao` = 'Criar Ingredientes' WHERE `idPermissao` = 174 AND (`descricao` IS NULL OR TRIM(`descricao`) = '');

SET sql_mode = @modo_antes;
SET FOREIGN_KEY_CHECKS = 1;
