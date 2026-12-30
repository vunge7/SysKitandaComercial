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

    /** Ficha técnica: uma activa por artigo, com as versões anteriores guardadas. */
    private static final String[][] FICHA = {
        // NULL = ficha anterior a esta versão, ainda por classificar (ver activarFichasAntigas)
        {"activa", "TINYINT(1) NULL"},
        {"versao", "INT NULL DEFAULT 1"},
        // HORA = ingredientes saem na venda; LOTE = saem na Entrada de Pratos
        {"tipo_consumo", "VARCHAR(10) NULL"},};
    private static final String[][] LINHA_FICHA = {
        {"unidade_receita", "VARCHAR(45) NULL"},
        // quantidade da receita x factor = quantidade na unidade do stock
        {"factor_stock", "DOUBLE NULL"},};
    private static final String[][] COZINHA = {
        {"armazem_cozinha", "INT NULL"},
        {"falta_ingredientes", "VARCHAR(10) NULL DEFAULT 'Avisar'"},};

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
            garantirFichaTecnica(cn);
        } catch (Exception e) {
            System.err.println("[EstruturaBD] não foi possível verificar a estrutura: " + e.getMessage());
        }
    }

    /** Ficha técnica e consumo de ingredientes (comercial.restaurante.FichaConsumo). */
    static void garantirFichaTecnica(Connection cn) throws Exception {
        try (Statement st = cn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS ficha_tecnica ("
                    + " id INT(10) UNSIGNED NOT NULL AUTO_INCREMENT, produto_id INT(10) UNSIGNED DEFAULT NULL,"
                    + " data_criacao DATETIME DEFAULT NULL, usuario_id_criacao INT(10) UNSIGNED DEFAULT NULL,"
                    + " data_actualizacao DATETIME DEFAULT NULL, usuario_id_actualizacao INT(10) UNSIGNED DEFAULT NULL,"
                    + " custo_produto DECIMAL(30,2) DEFAULT NULL, percentagem_ganho DECIMAL(30,2) DEFAULT NULL,"
                    + " custo_venda DECIMAL(30,2) DEFAULT NULL, photo BLOB, qtd_composto DOUBLE DEFAULT NULL,"
                    + " prato VARCHAR(100) DEFAULT NULL, PRIMARY KEY (id)) ENGINE=InnoDB DEFAULT CHARSET=latin1");
            st.execute("CREATE TABLE IF NOT EXISTS linha_ficha_tecnica ("
                    + " id INT(10) UNSIGNED NOT NULL AUTO_INCREMENT, igrendiente_id INT(10) UNSIGNED DEFAULT NULL,"
                    + " igrendiente_designacao VARCHAR(115) DEFAULT NULL, unidade VARCHAR(45) DEFAULT NULL,"
                    + " preco_unitario DECIMAL(30,2) DEFAULT NULL, qtd_bruto DOUBLE DEFAULT NULL,"
                    + " qtd_liquido DOUBLE DEFAULT NULL, factor_correcao DOUBLE DEFAULT NULL,"
                    + " custo_total DECIMAL(30,2) DEFAULT NULL, ficha_tecnica_id INT(10) UNSIGNED DEFAULT NULL,"
                    + " unidade_compra DOUBLE DEFAULT NULL, PRIMARY KEY (id)) ENGINE=InnoDB DEFAULT CHARSET=latin1");
            st.execute("CREATE TABLE IF NOT EXISTS consumo_ingrediente ("
                    + " id BIGINT NOT NULL AUTO_INCREMENT, data_mov DATETIME NOT NULL,"
                    + " tipo VARCHAR(12) NOT NULL, id_venda INT NOT NULL DEFAULT 0, id_documento INT NOT NULL DEFAULT 0,"
                    + " produto_id INT NOT NULL, ficha_id INT NOT NULL DEFAULT 0, ingrediente_id INT NOT NULL,"
                    + " doses DOUBLE NOT NULL DEFAULT 0, quantidade DOUBLE NOT NULL DEFAULT 0,"
                    + " perda DOUBLE NOT NULL DEFAULT 0, custo_unitario DECIMAL(30,6) NOT NULL DEFAULT 0,"
                    + " custo_total DECIMAL(30,6) NOT NULL DEFAULT 0, tem_stock TINYINT(1) NOT NULL DEFAULT 1,"
                    + " armazem_id INT NOT NULL, usuario_id INT NOT NULL DEFAULT 0, PRIMARY KEY (id),"
                    + " KEY idx_consumo_venda (id_venda), KEY idx_consumo_ingrediente (ingrediente_id, data_mov)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
        }
        // A entrada de pratos tem vários artigos (tb_item_entradas) e não preenche o do
        // cabeçalho; onde ele era obrigatório nenhuma entrada chegava a ser gravada.
        try (Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT COLUMN_TYPE FROM information_schema.COLUMNS"
                        + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'tb_entrada'"
                        + " AND COLUMN_NAME = 'idProduto' AND IS_NULLABLE = 'NO'")) {
            if (rs.next()) {
                String tipo = rs.getString(1);
                try (Statement alterar = cn.createStatement()) {
                    alterar.execute("ALTER TABLE tb_entrada MODIFY idProduto " + tipo + " NULL");
                }
            }
        }
        garantirColunas(cn, "tb_dados_instituicao", COZINHA);
        garantirColunas(cn, "linha_ficha_tecnica", LINHA_FICHA);
        garantirColunas(cn, "ficha_tecnica", FICHA);
        activarFichasAntigas(cn);
    }

    /**
     * Fichas anteriores às versões (activa NULL). Só fica activa a última de cada
     * artigo, com ingredientes, se a empresa usava fichas (tipo A ou B) e se o
     * nome do prato ainda é o do artigo: há bases em que o código passou para
     * outro artigo e a venda de uma bebida abateria os ingredientes de um cachorro.
     */
    private static void activarFichasAntigas(Connection cn) throws Exception {
        try (Statement st = cn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT 1 FROM ficha_tecnica WHERE activa IS NULL LIMIT 1")) {
                if (!rs.next()) {
                    return;
                }
            }
            String tipo = null;
            try (ResultSet rs = st.executeQuery("SELECT tipo_ficha_tecnica FROM tb_dados_instituicao LIMIT 1")) {
                tipo = rs.next() ? rs.getString(1) : null;
            } catch (Exception e) {
                System.err.println("[EstruturaBD] tipo_ficha_tecnica: " + e.getMessage());
            }
            if ("A".equals(tipo) || "B".equals(tipo)) {
                int n = st.executeUpdate("UPDATE ficha_tecnica f JOIN (SELECT MAX(x.id) AS id FROM ficha_tecnica x"
                        + " JOIN tb_produto p ON p.codigo = x.produto_id AND TRIM(p.designacao) = TRIM(x.prato)"
                        + " WHERE x.activa IS NULL AND EXISTS (SELECT 1 FROM linha_ficha_tecnica l WHERE l.ficha_tecnica_id = x.id)"
                        + " GROUP BY x.produto_id) u ON u.id = f.id"
                        + " SET f.activa = 1, f.tipo_consumo = '" + ("A".equals(tipo) ? "LOTE" : "HORA") + "'");
                System.out.println("[EstruturaBD] fichas técnicas activadas: " + n);
            }
            st.executeUpdate("UPDATE ficha_tecnica SET activa = 0 WHERE activa IS NULL");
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
