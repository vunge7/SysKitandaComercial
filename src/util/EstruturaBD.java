package util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Garante, no arranque, as colunas da tb_dados_instituicao que a entidade
 * TbDadosInstituicao mapeia. Se faltar uma só coluna, o JPA não consegue ler a
 * ficha da empresa (foi o caso de alterar_desconto e ambiente numa base FE).
 *
 * <p>
 * Só ACRESCENTA colunas em falta, com o valor que o sistema já assumia quando a
 * coluna não existia (ex.: ambiente = PROD, permissões = Permitir). Nunca altera
 * nem apaga colunas existentes. Corre numa ligação própria (o ALTER TABLE faz
 * commit implícito) e, se falhar, o arranque continua como antes.
 */
public final class EstruturaBD {

    /** { coluna, definição } — a mesma definição das bases actualizadas. */
    private static final String[][] DADOS_INSTITUICAO = {
        {"alterar_preco", "ENUM('Permitir','Bloquear') NULL DEFAULT 'Permitir'"},
        {"alterar_iva", "ENUM('Permitir','Bloquear') NULL DEFAULT 'Permitir'"},
        {"alterar_descricao", "ENUM('Permitir','Bloquear') NULL DEFAULT 'Permitir'"},
        {"alterar_desconto", "ENUM('Permitir','Bloquear') NULL DEFAULT 'Permitir'"},
        // facturação electrónica: sem a coluna o sistema já assumia PROD
        {"ambiente", "ENUM('PROD','HML') NULL DEFAULT 'PROD'"},
        {"nome_comercial", "VARCHAR(75) NULL"},
        {"morada_comercial", "VARCHAR(75) NULL"},
        // restaurante: impressora da gaveta e ecrã do cliente no segundo monitor
        {"impressora_caixa", "VARCHAR(45) NULL"},
        {"segundo_monitor", "ENUM('Abrir','Esconder') NULL DEFAULT 'Esconder'"},};

    /** tb_produto: colunas que a entidade TbProduto mapeia. */
    private static final String[][] PRODUTO = {
        {"factor_conversao", "DOUBLE NULL DEFAULT 1"},
        {"controla_lote", "TINYINT(1) NULL DEFAULT 0"},
        {"cod_user_create", "INT(10) UNSIGNED NULL"},
        {"user_create", "VARCHAR(250) NULL"},
        {"cod_user_update", "INT(10) UNSIGNED NULL"},
        {"user_update", "VARCHAR(250) NULL"},};

    /**
     * Mensalidades (entidades ConfiguracaoMesComeco / PagamentoMensalidade): só se
     * as tabelas já existirem. O acerto dos registos antigos (ano = 0) é feito por
     * comercial.mensalidade.Mensalidades.garantirEstrutura nos negócios com mensalidades.
     */
    private static final String[][] CONTRATO_MENSALIDADE = {
        {"ano_inicio", "INT NOT NULL DEFAULT 0"},
        {"dia_pagamento", "INT NOT NULL DEFAULT 0"},};
    private static final String[][] PAGAMENTO_MENSALIDADE = {
        {"ano", "INT NOT NULL DEFAULT 0"},};

    /** tb_venda: consulta de mesa já convertida em factura. */
    private static final String[][] VENDA = {
        {"status_convertido_consulta", "TINYINT(1) NULL DEFAULT 0"},
        // momento real da gravação (systemEntryDate). NULL nos documentos antigos:
        // aí vale a dataVenda, que era o que o sistema já usava
        {"data_registo", "DATETIME NULL"},};

    private static volatile boolean feito;

    private EstruturaBD() {
    }

    /** Acrescenta as colunas em falta (uma vez por arranque). */
    public static synchronized void garantir() {
        if (feito) {
            return;
        }
        feito = true;
        try (Connection cn = BDConexao.novaLigacao()) {
            // registo de actividade primeiro (bd/log_actividade.sql): as alterações seguintes já ficam registadas
            try (Statement st = cn.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS log_actividade ("
                        + " pk_log_actividade BIGINT NOT NULL AUTO_INCREMENT, data_hora DATETIME NOT NULL,"
                        + " cod_usuario INT NULL, nome_usuario VARCHAR(100) NULL, modulo VARCHAR(50) NULL,"
                        + " formulario VARCHAR(100) NULL, accao VARCHAR(30) NULL, entidade VARCHAR(50) NULL,"
                        + " id_registo VARCHAR(50) NULL, descricao VARCHAR(500) NULL, valor_anterior TEXT NULL,"
                        + " valor_novo TEXT NULL, nome_maquina VARCHAR(75) NULL, ip_maquina VARCHAR(75) NULL,"
                        + " PRIMARY KEY (pk_log_actividade), KEY idx_log_act_data (data_hora),"
                        + " KEY idx_log_act_usuario (cod_usuario), KEY idx_log_act_entidade (entidade, id_registo)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
            }
            garantirColunas(cn, "tb_dados_instituicao", DADOS_INSTITUICAO);
            garantirColunas(cn, "tb_produto", PRODUTO);
            garantirColunas(cn, "tb_venda", VENDA);
            seExistir(cn, "configuracao_mes_comeco", CONTRATO_MENSALIDADE);
            seExistir(cn, "pagamento_mensalidade", PAGAMENTO_MENSALIDADE);
            // referências (códigos de barra adicionais) do ecrã de produtos
            try (Statement st = cn.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS referencias ("
                        + " id BIGINT(20) NOT NULL AUTO_INCREMENT, cod_barra VARCHAR(250) DEFAULT NULL,"
                        + " produto_id INT(11) DEFAULT NULL, obs VARCHAR(250) DEFAULT NULL,"
                        + " data_referencia DATE DEFAULT NULL, usuario_id INT(11) DEFAULT NULL,"
                        + " PRIMARY KEY (id)) ENGINE=InnoDB DEFAULT CHARSET=latin1");
            }
            // lotes (farmácia): entrada na compra, baixa FEFO na venda, devolução na NC
            try (Statement st = cn.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS lote ("
                        + " id INT(11) NOT NULL AUTO_INCREMENT, fk_produto INT(11) NOT NULL,"
                        + " numero_lote VARCHAR(50) NOT NULL, data_entrada DATE NOT NULL,"
                        + " data_fabrica DATE DEFAULT NULL, data_validade DATE NOT NULL, qtd DOUBLE DEFAULT '0',"
                        + " estado ENUM('ACTIVO','DESACTIVO','EXPIRADO','ESGOTADO') NOT NULL DEFAULT 'ACTIVO',"
                        + " fk_armazem INT(10) UNSIGNED NOT NULL, PRIMARY KEY (id)) ENGINE=InnoDB DEFAULT CHARSET=latin1");
                st.execute("CREATE TABLE IF NOT EXISTS lote_movimento ("
                        + " id INT(11) NOT NULL AUTO_INCREMENT, fk_lote INT(11) NOT NULL, fk_operacao INT(11) NOT NULL,"
                        + " tipo ENUM('VENDA','DEVOLUCAO','COMPRA','TRANSF_SAIDA','TRANSF_ENTRADA') NOT NULL,"
                        + " qtd INT(10) UNSIGNED NOT NULL, qtd_devolvida INT(10) UNSIGNED NOT NULL DEFAULT '0',"
                        + " data_mov DATETIME NOT NULL, PRIMARY KEY (id)) ENGINE=InnoDB DEFAULT CHARSET=latin1");
            }
        } catch (Exception e) {
            System.err.println("[EstruturaBD] não foi possível verificar a estrutura: " + e.getMessage());
        }
    }

    private static void seExistir(Connection cn, String tabela, String[][] colunas) throws Exception {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SHOW TABLES LIKE '" + tabela + "'")) {
            if (!rs.next()) {
                return;
            }
        }
        garantirColunas(cn, tabela, colunas);
    }

    static void garantirColunas(Connection cn, String tabela, String[][] colunas) throws Exception {
        Set<String> existentes = new HashSet<>();
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SHOW COLUMNS FROM `" + tabela + "`")) {
            while (rs.next()) {
                existentes.add(rs.getString(1).toLowerCase(Locale.ROOT));
            }
        }
        for (String[] c : colunas) {
            if (existentes.contains(c[0].toLowerCase(Locale.ROOT))) {
                continue;
            }
            try (Statement st = cn.createStatement()) {
                st.execute("ALTER TABLE `" + tabela + "` ADD COLUMN `" + c[0] + "` " + c[1]);
                System.out.println("[EstruturaBD] " + tabela + "." + c[0] + " criada");
            } catch (Exception e) {
                System.err.println("[EstruturaBD] " + tabela + "." + c[0] + ": " + e.getMessage());
            }
        }
    }
}
