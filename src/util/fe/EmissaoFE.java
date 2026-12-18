package util.fe;

import entity.TbVenda;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.JOptionPane;
import util.DVML;
import util.fe.payloads.PayloadFactory;

/**
 * Emissão de um documento à AGT a partir de uma janela (venda, recolha, mesas,
 * nota de crédito, recibo).
 * <ul>
 * <li>O documento vai com o seu número. Se a AGT recusar esse NÚMERO - já consta
 * no repositório (E09) ou já foi submetido e rejeitado (E46) - passa ao número
 * seguinte da série e reenvia.</li>
 * <li>Um documento inválido ("I") por outro motivo não se repete sozinho: quem
 * chama mostra {@link #avisarInvalida} e deixa os dados no ecrã para o operador
 * corrigir e voltar a tentar.</li>
 * </ul>
 * O número de um documento inválido nunca é mostrado ao operador: não vale como
 * documento e pode voltar a ser usado.
 */
public final class EmissaoFE {

    private static final int MAX_TENTATIVAS = 5;

    /**
     * Por série ("FR FR3726S8725N/"): o maior número que a AGT já não aceita.
     * Cada tentativa inválida gasta um número; sem isto, depois de cinco seguidas
     * todas as tentativas caíam em números gastos e a série ficava presa.
     */
    static final Map<String, Integer> ULTIMO_RECUSADO = new ConcurrentHashMap<>();

    private EmissaoFE() {
    }

    /** O envio propriamente dito (FacturaElectronicaUtil.criarFE...). */
    public interface Envio {

        boolean enviar() throws Exception;
    }

    /** O documento passou a ter outro número (já em venda.getCodFact()). */
    public interface Renumeracao {

        void aplicar() throws Exception;
    }

    /** Janelas do último envio, por mostrar (ver {@link #mostrarAvisos}). */
    private static final ThreadLocal<List<Runnable>> AVISOS = ThreadLocal.withInitial(ArrayList::new);

    /**
     * Mostra o que o último envio tem a dizer ao operador ("Factura Válida", número
     * trocado...). Chamar depois do commit e de fechar a {@link Reserva}: uma janela
     * aberta antes disso deixava os outros postos à espera do operador.
     */
    public static void mostrarAvisos() {
        List<Runnable> avisos = new ArrayList<>(AVISOS.get());
        AVISOS.get().clear();
        avisos.forEach(Runnable::run);
    }

    /**
     * Não abre janelas: depois de gravar, quem chama usa {@link #mostrarAvisos}.
     *
     * @param aoRenumerar o que fazer quando o número muda (ex.: gravá-lo na venda
     * já inserida); null se a venda só for gravada depois do envio
     * @return o resultado do último envio; false também quando a AGT recusou
     * todos os números tentados (ver {@link #recusada})
     */
    public static boolean enviar(TbVenda venda, Envio envio, Renumeracao aoRenumerar) throws Exception {
        String numeroInicial = venda.getCodFact();
        boolean resposta = false;
        AVISOS.get().clear();
        PayloadFactory.adiarJanelas(AVISOS.get());
        PayloadFactory.setAvisoInvalidaAdiado(true);
        try {
            for (int tentativa = 1; tentativa <= MAX_TENTATIVAS; tentativa++) {
                PayloadFactory.limparUltimosErros();
                // um estado de outra tentativa não vale para este envio
                venda.setRequestID(null);
                venda.setEstado(null);
                venda.setSubmissionUUID(null);
                resposta = envio.enviar();
                boolean numeroRecusado = PayloadFactory.ultimoErroNumeroRecusado();
                if (numeroRecusado || invalida(venda)) {
                    ULTIMO_RECUSADO.merge(serie(venda.getCodFact()), numero(venda.getCodFact()), Math::max);
                }
                if (!numeroRecusado) {
                    break;
                }
                // o requestID / estado são do pedido recusado, não deste documento
                venda.setRequestID(null);
                venda.setEstado(null);
                resposta = false;
                if (tentativa == MAX_TENTATIVAS) {
                    break;
                }
                String seguinte = numeroSeguinte(venda.getCodFact());
                System.err.println("[FE] A AGT recusou o número " + venda.getCodFact() + "; a usar " + seguinte);
                venda.setCodFact(seguinte);
                if (aoRenumerar != null) {
                    aoRenumerar.aplicar();
                }
            }
        } finally {
            PayloadFactory.setAvisoInvalidaAdiado(false);
            PayloadFactory.adiarJanelas(null);
        }
        if (numeroInicial != null && !numeroInicial.equals(venda.getCodFact())
                && !invalida(venda) && !recusada(venda)) {
            String trocado = "O número " + numeroInicial + " já tinha sido usado num envio anterior à AGT.\n\n"
                    + "O documento foi emitido com o número " + venda.getCodFact() + ".";
            AVISOS.get().add(() -> util.ui.Mensagem.showMessageDialog(null, trocado,
                    "Facturação Electrónica", JOptionPane.INFORMATION_MESSAGE));
        }
        return resposta;
    }

    /** Quanto um posto espera por outro que está a emitir na mesma série. */
    private static final int ESPERA_RESERVA_S = 45;

    /**
     * Reserva a numeração de uma série para este posto, desde que o número é
     * gerado até a venda ficar gravada. Sem ela, dois postos a finalizar ao mesmo
     * tempo geram o mesmo número: um deles é validado na AGT e depois não se
     * consegue gravar (tb_venda.cod_fact é único).
     * <p>
     * É um GET_LOCK do MySQL numa ligação própria: liberta-se ao fechar e também
     * se o posto cair. Fechar logo a seguir ao commit, antes de mensagens e
     * impressões, para não deixar os outros postos à espera do operador.
     */
    public static Reserva reservarSerie(int idSerie) throws Exception {
        return reservar(cn -> String.valueOf(idSerie));
    }

    /**
     * O mesmo, para as Mesas, que numeram pelo documento e pela série do ano
     * económico. Se essa série estiver registada em "series", a reserva é a mesma
     * das outras janelas que a usam.
     */
    public static Reserva reservarDocumentoEAno(int idDocumento, int idAnoEconomico) throws Exception {
        return reservar(cn -> {
            try (PreparedStatement ps = cn.prepareStatement("SELECT s.id FROM series s"
                    + " JOIN ano_economico a ON a.serie = s.designacao"
                    + " WHERE a.pk_ano_economico = ? AND s.fk_documento = ? ORDER BY s.id LIMIT 1")) {
                ps.setInt(1, idAnoEconomico);
                ps.setInt(2, idDocumento);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? String.valueOf(rs.getInt(1)) : "d" + idDocumento + "a" + idAnoEconomico;
                }
            }
        });
    }

    private interface Chave {

        String de(Connection cn) throws SQLException;
    }

    private static Reserva reservar(Chave chave) throws Exception {
        AVISOS.get().clear(); // os de um envio que não chegou a ser gravado não valem para este
        Connection cn = util.BDConexao.novaLigacao();
        try {
            String nome = "kitanda.fe." + cn.getCatalog() + "." + chave.de(cn);
            try (PreparedStatement ps = cn.prepareStatement("SELECT GET_LOCK(?, ?)")) {
                ps.setString(1, nome);
                ps.setInt(2, ESPERA_RESERVA_S);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 1) {
                        return new Reserva(cn);
                    }
                }
            }
            throw new Exception("Outro posto está a emitir um documento nesta série.\n"
                    + "Aguarde um momento e finalize de novo.");
        } catch (Exception e) {
            cn.close();
            throw e;
        }
    }

    /** Ver {@link #reservarSerie}. Fechar mais do que uma vez não faz mal. */
    public static final class Reserva implements AutoCloseable {

        private final Connection ligacao;

        private Reserva(Connection ligacao) {
            this.ligacao = ligacao;
        }

        @Override
        public void close() {
            try {
                ligacao.close(); // o MySQL liberta o GET_LOCK com a ligação
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /** A AGT recebeu o documento e deu-o como inválido ("I"). */
    public static boolean invalida(TbVenda venda) {
        return DVML.ESTADO_INVALIDO.equalsIgnoreCase(venda.getEstado());
    }

    /**
     * A AGT respondeu com erros e não aceitou a submissão (sem requestID): o
     * documento não existe lá. Sem ligação não há erros da AGT, por isso uma
     * venda offline nunca é "recusada".
     */
    public static boolean recusada(TbVenda venda) {
        return (venda.getRequestID() == null || venda.getRequestID().trim().isEmpty())
                && !PayloadFactory.getUltimosErros().isEmpty();
    }

    /** "Factura Inválida, por motivo: ... Volte a tentar.", sem o número do documento. */
    public static void avisarInvalida(TbVenda venda, String tipoDocumento) {
        util.ui.Mensagem.showMessageDialog(null, mensagemInvalida(venda, tipoDocumento),
                titulo(tipoDocumento), JOptionPane.ERROR_MESSAGE);
    }

    /** O texto de {@link #avisarInvalida}, para quem o mostra de outra forma. */
    public static String mensagemInvalida(TbVenda venda, String tipoDocumento) {
        return textoInvalida(tipoDocumento, PayloadFactory.getUltimosErros(), venda.getCodFact());
    }

    static String textoInvalida(String tipoDocumento, List<String> erros, String codFact) {
        LinkedHashSet<String> motivos = new LinkedHashSet<>();
        for (String erro : erros) {
            // a descrição da AGT pode trazer o número do documento
            String m = codFact == null || codFact.trim().isEmpty() ? erro
                    : erro.replace(" (" + codFact.trim() + ")", "").replace(codFact.trim(), "(este documento)");
            m = m.trim().replaceAll("[.\\s]+$", "");
            if (!m.isEmpty()) {
                motivos.add(m);
            }
        }
        String inicio = titulo(tipoDocumento) + ", por motivo: ";
        if (motivos.isEmpty()) {
            return inicio + "a AGT não indicou o motivo.\n\nVolte a tentar.";
        }
        if (motivos.size() == 1) {
            return inicio + motivos.iterator().next() + ".\n\nVolte a tentar.";
        }
        return inicio + "\n• " + String.join("\n• ", new ArrayList<>(motivos)) + "\n\nVolte a tentar.";
    }

    private static String titulo(String tipoDocumento) {
        return tipoDocumento + ("Recibo".equals(tipoDocumento) ? " Inválido" : " Inválida");
    }

    /**
     * A AGT aceita de novo o número de um documento inválido, mas tb_venda.cod_fact
     * é único: a venda inválida que o tinha passa a "FR .../16 (I-37)" (37 = código
     * da venda) e o número fica livre para o documento que vale. Chamar antes de
     * gravar uma venda, na mesma transacção.
     */
    public static void libertarNumero(Connection conn, String codFact) throws SQLException {
        if (codFact == null || codFact.trim().isEmpty()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE tb_venda SET cod_fact = CONCAT(cod_fact, ' (I-', codigo, ')') WHERE cod_fact = ? AND estado = 'I'")) {
            ps.setString(1, codFact);
            ps.executeUpdate();
        }
    }

    /** Grava o número actual numa venda já inserida (usa a transacção de quem chama). */
    public static void gravarNumero(Connection conn, TbVenda venda) throws SQLException {
        libertarNumero(conn, venda.getCodFact());
        try (PreparedStatement ps = conn.prepareStatement("UPDATE tb_venda SET cod_fact = ? WHERE codigo = ?")) {
            ps.setString(1, venda.getCodFact());
            ps.setInt(2, venda.getCodigo());
            ps.executeUpdate();
        }
    }

    /** "FR FR3726S8725N/9" → "FR FR3726S8725N/10", ou o primeiro depois dos já recusados. */
    private static String numeroSeguinte(String codFact) {
        String serie = serie(codFact);
        return serie + (Math.max(numero(codFact), ULTIMO_RECUSADO.getOrDefault(serie, 0)) + 1);
    }

    private static String serie(String codFact) {
        return codFact.substring(0, codFact.lastIndexOf('/') + 1);
    }

    private static int numero(String codFact) {
        return Integer.parseInt(codFact.substring(codFact.lastIndexOf('/') + 1).trim());
    }
}
