package rh.web;

import java.sql.Connection;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;
import util.ui.MenuWeb;

/** Mapas do salário de um mês: geral, banco, INSS, IRT e recibos. */
public class MapasWeb extends JFrame {

    private final JComboBox<String> mes = new JComboBox<>(), ano = new JComboBox<>();

    /** mesInicial e anoInicial podem ser null (mês actual). */
    public MapasWeb(String mesInicial, String anoInicial) {
        try (Connection cn = DadosRH.ligacao()) {
            for (String a : PeriodosWeb.anos(cn)) {
                ano.addItem(a);
            }
            for (PeriodosWeb.Periodo p : PeriodosWeb.meses(cn, String.valueOf(LocalDate.now().getYear()))) {
                mes.addItem(p.nome);
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        FormularioWeb.combo(mes, ano);
        ano.setSelectedItem(anoInicial != null ? anoInicial : String.valueOf(LocalDate.now().getYear()));
        mes.setSelectedIndex(Math.min(mes.getItemCount(), LocalDate.now().getMonthValue()) - 1);
        if (mesInicial != null) {
            mes.setSelectedItem(mesInicial);
        }
        UiRH.janela(this, "Mapas do Salário", "Escolha o mês e carregue no mapa", null, FormularioWeb.pilha(12,
                FormularioWeb.cartao("Mês", ComponentesWeb.AZUL_VIVO, FormularioWeb.grelha(200, 4,
                        ComponentesWeb.campo("Mês", mes), ComponentesWeb.campo("Ano", ano))),
                FormularioWeb.grelha(230, 3,
                        cartao(MenuWeb.Simbolo.PRANCHETA, "Folha geral", "Salário, subsídios, faltas e descontos", () -> new rh.visao.ResumoMapa(m(), a())),
                        cartao(MenuWeb.Simbolo.PESSOAS, "Mapa do banco", "Conta e valor a transferir", () -> new rh.visao.ResumoMapaBanco(m(), a())),
                        cartao(MenuWeb.Simbolo.PRANCHETA, "Mapa do INSS", "Parte do trabalhador e da empresa", () -> new rh.visao.ResumoINSS(m(), a())),
                        cartao(MenuWeb.Simbolo.PRANCHETA, "Mapa do IRT / IRPS", "Imposto retido a cada funcionário", () -> new rh.visao.ResumoIRT(m(), a())),
                        cartao(MenuWeb.Simbolo.RECIBO, "Recibos do mês", "Todos os recibos já processados", this::recibos))),
                FormularioWeb.dica("Só aparecem salários já processados"), UiRH.sair(this));
        FormularioWeb.ajustar(this, 940, 700, 560, 460);
    }

    private String m() {
        return String.valueOf(mes.getSelectedItem());
    }

    private String a() {
        return String.valueOf(ano.getSelectedItem());
    }

    private void recibos() {
        try {
            new lista.ReciboSalarioColectivo(Integer.parseInt(a()), m());
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
    }

    private JButton cartao(MenuWeb.Simbolo s, String titulo, String texto, Runnable r) {
        JButton b = new JButton(titulo);
        b.addActionListener(e -> UiRH.executar(this, r));
        MenuWeb.cartaoModulo(b, s, titulo, texto, 230, 150);
        return b;
    }
}
