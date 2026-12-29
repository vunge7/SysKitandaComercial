package rh.web;

import java.awt.Window;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/**
 * Tabelas auxiliares do RH, partilhadas pelos ecrãs: feriados do ano (com as
 * pontes e tolerâncias decretadas) e as definições (dias de férias, prazos
 * do processo disciplinar).
 */
public final class TabelasRH {

    private TabelasRH() {
    }

    // ---------------------------------------------------------------- feriados
    /** Edita os feriados de um ano. Sem nada gravado, mostra os nacionais para confirmar. */
    public static void feriados(Window dono) {
        int anoActual = LocalDate.now().getYear();
        JComboBox<Integer> cbAno = new JComboBox<>(new Integer[]{anoActual - 1, anoActual, anoActual + 1});
        cbAno.setSelectedItem(anoActual);
        FormularioWeb.combo(cbAno);
        DefaultTableModel m = new DefaultTableModel(new String[]{"Data (dd/mm/aaaa)", "Designação"}, 0);
        JTable t = new JTable(m);
        comercial.caixa.UiCaixa.tabela(t, new int[]{140, 420}, ComponentesWeb.AZUL);
        Runnable carregar = () -> {
            m.setRowCount(0);
            try (Connection cn = DadosRH.ligacao()) {
                for (Map.Entry<LocalDate, String> e : DadosRH.feriados(cn, (Integer) cbAno.getSelectedItem()).entrySet()) {
                    m.addRow(new Object[]{UiRH.data(e.getKey()), e.getValue()});
                }
            } catch (Exception e) {
                UiRH.erro(dono, e);
            }
        };
        cbAno.addActionListener(e -> carregar.run());
        carregar.run();

        JButton novo = UiRH.botao("Acrescentar", ComponentesWeb.Variante.SECUNDARIO, "Ponte, tolerância ou feriado municipal",
                () -> m.addRow(new Object[]{"", ""}));
        JButton tirar = UiRH.botao("Retirar", ComponentesWeb.Variante.SECUNDARIO, "Retirar a linha seleccionada", () -> {
            int l = t.getSelectedRow();
            if (l >= 0) {
                m.removeRow(t.convertRowIndexToModel(l));
            }
        });
        JButton nacionais = UiRH.botao("Repor nacionais", ComponentesWeb.Variante.SECUNDARIO, "Voltar à lista de feriados nacionais de Angola", () -> {
            m.setRowCount(0);
            for (Map.Entry<LocalDate, String> e : CalendarioRH.feriadosNacionais((Integer) cbAno.getSelectedItem()).entrySet()) {
                m.addRow(new Object[]{UiRH.data(e.getKey()), e.getValue()});
            }
        });
        JDialog[] d = new JDialog[1];
        JButton gravar = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, null, () -> {
            if (t.isEditing()) {
                t.getCellEditor().stopCellEditing();
            }
            int ano = (Integer) cbAno.getSelectedItem();
            Map<LocalDate, String> f = new LinkedHashMap<>();
            for (int i = 0; i < m.getRowCount(); i++) {
                String dt = String.valueOf(m.getValueAt(i, 0)).trim(), des = String.valueOf(m.getValueAt(i, 1)).trim();
                if (dt.isEmpty() && des.isEmpty()) {
                    continue;
                }
                LocalDate data;
                try {
                    data = LocalDate.parse(dt, UiRH.DATA);
                } catch (DateTimeParseException ex) {
                    UiRH.aviso(d[0], "Data inválida na linha " + (i + 1) + ": \"" + dt + "\" (use dd/mm/aaaa).");
                    return;
                }
                if (data.getYear() != ano) {
                    UiRH.aviso(d[0], "A data " + dt + " não é de " + ano + ".");
                    return;
                }
                f.put(data, des.isEmpty() ? "Feriado" : des);
            }
            try (Connection cn = DadosRH.ligacao()) {
                DadosRH.gravarFeriados(cn, ano, f);
            } catch (Exception e) {
                throw UiRH.falha(e);
            }
            UiRH.info(d[0], f.size() + " feriados gravados para " + ano + ".");
        });
        JButton fechar = UiRH.botao("Fechar", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose());
        d[0] = UiRH.dialogo(dono, "Feriados", FormularioWeb.pilha(8,
                FormularioWeb.grelha(140, 2, ComponentesWeb.campo("Ano", cbAno),
                        FormularioWeb.dica("Fins de semana e feriados não contam como dias úteis (férias e faltas).")),
                FormularioWeb.dica("Acrescente as pontes e tolerâncias decretadas; o que gravar substitui a lista do ano.")),
                UiRH.rolagem(t), 680, 560, novo, tirar, nacionais, gravar, fechar);
        d[0].setVisible(true);
    }

    // ---------------------------------------------------------------- imposto sobre o salário
    /** Escalões do IRT / IRPS, uma tabela por data de entrada em vigor. */
    public static void imposto(Window dono) {
        JComboBox<ImpostoSalario.Tabela> cb = new JComboBox<>();
        javax.swing.JTextField nome = new javax.swing.JTextField();
        com.toedter.calendar.JDateChooser inicio = UiRH.escolhaData(null);
        javax.swing.JTextField isencao = new javax.swing.JTextField();
        FormularioWeb.combo(cb);
        FormularioWeb.campoTexto(nome, isencao);
        DefaultTableModel m = new DefaultTableModel(new String[]{"Acima de (Kz)", "Parcela fixa (Kz)", "Taxa (%)"}, 0);
        JTable t = new JTable(m);
        comercial.caixa.UiCaixa.tabela(t, new int[]{200, 200, 120}, ComponentesWeb.AZUL);
        int[] id = {0};
        Runnable mostrar = () -> {
            ImpostoSalario.Tabela x = (ImpostoSalario.Tabela) cb.getSelectedItem();
            if (x == null) {
                return;
            }
            id[0] = x.id;
            nome.setText(x.nome);
            inicio.setDate(UiRH.paraDate(x.inicio));
            isencao.setText(UiRH.moeda(x.isencaoSubsidio));
            m.setRowCount(0);
            for (ImpostoSalario.Escalao e : x.escaloes) {
                m.addRow(new Object[]{UiRH.moeda(e.acima), UiRH.moeda(e.parcela), String.valueOf(e.taxa).replace('.', ',')});
            }
        };
        Runnable carregar = () -> {
            try (Connection cn = DadosRH.ligacao()) {
                cb.setModel(new javax.swing.DefaultComboBoxModel<>(ImpostoSalario.tabelas(cn).toArray(new ImpostoSalario.Tabela[0])));
            } catch (Exception e) {
                UiRH.erro(dono, e);
            }
            mostrar.run();
        };
        cb.addActionListener(e -> mostrar.run());
        carregar.run();

        JDialog[] d = new JDialog[1];
        JButton nova = UiRH.botao("Nova tabela", ComponentesWeb.Variante.PRIMARIO, "Parte desta tabela; altere os valores e a data", () -> {
            id[0] = 0;
            nome.setText("IRPS");
            inicio.setDate(UiRH.paraDate(LocalDate.of(Math.max(2027, LocalDate.now().getYear()), 1, 1)));
            UiRH.info(d[0], "Altere os escalões, a isenção e a data pelos valores publicados e carregue em Gravar.\nAs tabelas anteriores não mudam.");
        });
        JButton linha = UiRH.botao("Acrescentar escalão", ComponentesWeb.Variante.SECUNDARIO, null, () -> m.addRow(new Object[]{"", "", ""}));
        JButton tirar = UiRH.botao("Retirar escalão", ComponentesWeb.Variante.SECUNDARIO, null, () -> {
            int l = t.getSelectedRow();
            if (l >= 0) {
                m.removeRow(t.convertRowIndexToModel(l));
            }
        });
        JButton gravar = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, null, () -> {
            if (t.isEditing()) {
                t.getCellEditor().stopCellEditing();
            }
            ImpostoSalario.Tabela x = new ImpostoSalario.Tabela();
            x.id = id[0];
            x.nome = nome.getText().trim();
            x.inicio = UiRH.data(inicio.getDate());
            Double livre = ImpostoSalario.numero(isencao.getText());
            String erro = livre == null ? "Indique a parte isenta dos subsídios." : null;
            for (int i = 0; i < m.getRowCount() && erro == null; i++) {
                Double a = ImpostoSalario.numero(m.getValueAt(i, 0)), p = ImpostoSalario.numero(m.getValueAt(i, 1)), tx = ImpostoSalario.numero(m.getValueAt(i, 2));
                if (a == null || p == null || tx == null) {
                    erro = "Valor inválido na linha " + (i + 1) + ".";
                } else {
                    x.escaloes.add(new ImpostoSalario.Escalao(a, p, tx));
                }
            }
            erro = erro == null ? ImpostoSalario.erro(x) : erro;
            for (int i = 0; i < cb.getItemCount() && erro == null; i++) {
                if (cb.getItemAt(i).id != x.id && cb.getItemAt(i).inicio.equals(x.inicio)) {
                    erro = "Já existe uma tabela com início em " + UiRH.data(x.inicio) + ".";
                }
            }
            if (erro != null) {
                UiRH.aviso(d[0], erro);
                return;
            }
            x.isencaoSubsidio = livre;
            if (!ComponentesWeb.confirmarOperacao(d[0], "Tabela do imposto", x.nome + " a partir de " + UiRH.data(x.inicio)
                    + ", com " + x.escaloes.size() + " escalões.\nOs recibos já processados não mudam.")) {
                return;
            }
            try (Connection cn = DadosRH.ligacao()) {
                ImpostoSalario.gravar(cn, x);
            } catch (Exception e) {
                throw UiRH.falha(e);
            }
            carregar.run();
        });
        JButton fechar = UiRH.botao("Fechar", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose());
        d[0] = UiRH.dialogo(dono, "Tabela do IRT / IRPS", FormularioWeb.pilha(8,
                FormularioWeb.grelha(170, 4, ComponentesWeb.campo("Tabela", cb), ComponentesWeb.campo("Imposto", nome),
                        ComponentesWeb.campo("Em vigor desde", inicio), ComponentesWeb.campo("Isento por subsídio (Kz)", isencao)),
                FormularioWeb.dica("Imposto = parcela fixa + (matéria colectável − \"acima de\") × taxa. A isenção é para alimentação e transporte, cada um.")),
                UiRH.rolagem(t), 860, 600, nova, linha, tirar, gravar, fechar);
        d[0].setVisible(true);
    }

    // ---------------------------------------------------------------- subsídios, remunerações e abonos
    /** O que entra no recibo além do salário: nome e se paga INSS. */
    public static void itensSalario(Window dono) {
        java.util.List<InssSalario.Item> l = new java.util.ArrayList<>();
        DefaultTableModel m = new DefaultTableModel(new String[]{"Tipo", "Nome", "Paga INSS", "Faltas reduzem"}, 0) {
            @Override
            public Class<?> getColumnClass(int c) {
                return c >= 2 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 1 ? !l.get(r).nomeFixo() : c == 2 || c == 3 && l.get(r).grupo == 0;
            }
        };
        JTable t = new JTable(m);
        comercial.caixa.UiCaixa.tabela(t, new int[]{120, 330, 110, 130}, ComponentesWeb.AZUL);
        Runnable carregar = () -> {
            l.clear();
            m.setRowCount(0);
            try (Connection cn = DadosRH.ligacao()) {
                l.addAll(InssSalario.itens(cn));
            } catch (Exception e) {
                UiRH.erro(dono, e);
            }
            for (InssSalario.Item i : l) {
                m.addRow(new Object[]{i.tipo(), i.nome, i.pagaInss, i.reduzFaltas});
            }
        };
        carregar.run();

        JDialog[] d = new JDialog[1];
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Subsídio", "Remuneração", "Abono"});
        javax.swing.JTextField nome = new javax.swing.JTextField();
        FormularioWeb.combo(tipo);
        FormularioWeb.campoTexto(nome);
        JButton juntar = UiRH.botao("Acrescentar", ComponentesWeb.Variante.PRIMARIO, null, () -> {
            InssSalario.Item i = new InssSalario.Item();
            i.grupo = new int[]{0, 1, 3}[tipo.getSelectedIndex()];
            i.nome = nome.getText().trim();
            if (i.nome.isEmpty()) {
                UiRH.aviso(d[0], "Escreva o nome do item.");
                return;
            }
            i.pagaInss = !InssSalario.isentoPeloNome(i.nome);
            l.add(i);
            m.addRow(new Object[]{i.tipo(), i.nome, i.pagaInss, i.reduzFaltas});
            nome.setText("");
            t.scrollRectToVisible(t.getCellRect(m.getRowCount() - 1, 0, true));
        });
        JButton gravar = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, null, () -> {
            if (t.isEditing()) {
                t.getCellEditor().stopCellEditing();
            }
            for (int r = 0; r < l.size(); r++) {
                InssSalario.Item i = l.get(r);
                i.nome = String.valueOf(m.getValueAt(r, 1)).trim();
                i.pagaInss = Boolean.TRUE.equals(m.getValueAt(r, 2));
                i.reduzFaltas = Boolean.TRUE.equals(m.getValueAt(r, 3));
            }
            String erro = InssSalario.erro(l);
            if (erro != null) {
                UiRH.aviso(d[0], erro);
                return;
            }
            try (Connection cn = DadosRH.ligacao()) {
                InssSalario.gravar(cn, l);
            } catch (Exception e) {
                throw UiRH.falha(e);
            }
            carregar.run();
            UiRH.info(d[0], "Gravado. Vale para os próximos recibos; os já processados não mudam.");
        });
        JButton fechar = UiRH.botao("Fechar", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose());
        d[0] = UiRH.dialogo(dono, "Subsídios, abonos e INSS", FormularioWeb.pilha(8,
                FormularioWeb.grelha(200, 3, ComponentesWeb.campo("Tipo", tipo), ComponentesWeb.campo("Nome", nome), ComponentesWeb.campo(" ", juntar)),
                FormularioWeb.dica("Por lei não pagam INSS: subsídio de férias, abono de família e outras prestações sociais. Tudo o resto paga.")),
                UiRH.rolagem(t), 760, 600, gravar, fechar);
        d[0].setVisible(true);
    }

    // ---------------------------------------------------------------- definições
    /** Dias de férias por ano e prazos do processo disciplinar. */
    public static void definicoes(Window dono) {
        JSpinner spFerias, spAntecedencia, spDecisao, spInstauracao;
        try (Connection cn = DadosRH.ligacao()) {
            spFerias = numero(DadosRH.configInt(cn, DadosRH.C_DIAS_FERIAS, 22), 0, 60);
            spAntecedencia = numero(DadosRH.configInt(cn, DadosRH.C_ANTECEDENCIA_ENTREVISTA, 3), 0, 30);
            spDecisao = numero(DadosRH.configInt(cn, DadosRH.C_PRAZO_DECISAO, 30), 1, 180);
            spInstauracao = numero(DadosRH.configInt(cn, DadosRH.C_PRAZO_INSTAURACAO, 30), 1, 365);
        } catch (Exception e) {
            UiRH.erro(dono, e);
            return;
        }
        JDialog[] d = new JDialog[1];
        JButton gravar = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, null, () -> {
            try (Connection cn = DadosRH.ligacao()) {
                DadosRH.gravarConfig(cn, DadosRH.C_DIAS_FERIAS, String.valueOf(spFerias.getValue()));
                DadosRH.gravarConfig(cn, DadosRH.C_ANTECEDENCIA_ENTREVISTA, String.valueOf(spAntecedencia.getValue()));
                DadosRH.gravarConfig(cn, DadosRH.C_PRAZO_DECISAO, String.valueOf(spDecisao.getValue()));
                DadosRH.gravarConfig(cn, DadosRH.C_PRAZO_INSTAURACAO, String.valueOf(spInstauracao.getValue()));
            } catch (Exception e) {
                throw UiRH.falha(e);
            }
            d[0].dispose();
        });
        JButton fechar = UiRH.botao("Cancelar", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose());
        d[0] = UiRH.dialogo(dono, "Definições do RH",
                FormularioWeb.dica("Valores por omissão; confirme-os com o jurista da empresa."),
                FormularioWeb.pilha(10,
                        UiRH.rotuloSecao("Férias"),
                        ComponentesWeb.campo("Dias úteis de férias por ano (ano completo)", spFerias),
                        UiRH.rotuloSecao("Processo disciplinar"),
                        ComponentesWeb.campo("Prazo para instaurar, a contar do conhecimento dos factos (dias)", spInstauracao),
                        ComponentesWeb.campo("Antecedência mínima da entrevista após a convocatória (dias úteis)", spAntecedencia),
                        ComponentesWeb.campo("Prazo para a decisão, a contar da entrevista (dias)", spDecisao)),
                560, 460, gravar, fechar);
        d[0].setVisible(true);
    }

    private static JSpinner numero(int valor, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(Math.max(min, Math.min(max, valor)), min, max, 1));
        FormularioWeb.spinner(s);
        return s;
    }
}
