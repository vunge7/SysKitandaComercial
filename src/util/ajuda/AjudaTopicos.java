package util.ajuda;

import java.awt.Component;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import util.ajuda.AjudaFormulario.Topico;

/**
 * Perguntas (com vídeo curto) dos formulários de Vendas, Recolha e Compras.
 * Os vídeos estão em ajuda/vendas, ajuda/recolha e ajuda/compras.
 */
public final class AjudaTopicos {

    private AjudaTopicos() {
    }

    public static void vendas(Component pai) {
        AjudaFormulario.abrir(janela(pai), "Vendas", "vendas",
                new Topico("Como pesquiso um produto?", "01_pesquisar_produto.kvid"),
                new Topico("Como faço a abertura do caixa?", "02_abertura_caixa.kvid"),
                new Topico("Como faço o fecho do caixa?", "03_fecho_caixa.kvid"),
                new Topico("Como faço uma factura proforma?", "04_factura_proforma.kvid"),
                new Topico("Como processo uma factura a crédito?", "05_factura_credito.kvid"),
                new Topico("Como processo uma factura recibo?", "06_factura_recibo.kvid"),
                new Topico("Como cadastro um cliente a partir da venda?", "07_cliente_na_venda.kvid"),
                new Topico("Como utilizar a forma de pagamento?", "08_forma_pagamento.kvid"),
                new Topico("Como processar uma venda completa?", "09_venda_completa.kvid"),
                new Topico("Como alterar uma quantidade na tabela de venda?", "10_alterar_quantidade.kvid"),
                new Topico("Como alterar a descrição na tabela de venda?", "11_alterar_descricao.kvid"),
                new Topico("Como aplicar desconto?", "12_aplicar_desconto.kvid"));
    }

    public static void recolha(Component pai) {
        AjudaFormulario.abrir(janela(pai), "Recolha de Roupa", "recolha",
                new Topico("Como adicionar uma venda (as peças da recolha)?", "01_adicionar_venda.kvid"),
                new Topico("Como cadastrar um cliente?", "02_cadastrar_cliente.kvid"),
                new Topico("Como aplicar as taxas normal, expresso e urgência?", "03_taxas.kvid"),
                new Topico("Como funciona a forma de pagamento?", "04_forma_pagamento.kvid"),
                new Topico("Como fazer uma recolha completa?", "05_recolha_completa.kvid"));
    }

    public static void compras(Component pai) {
        AjudaFormulario.abrir(janela(pai), "Compras", "compras",
                new Topico("Como pesquisar um produto?", "01_pesquisar_produto.kvid"),
                new Topico("Como processar uma compra completa?", "02_compra_completa.kvid"),
                new Topico("Como cadastrar um fornecedor?", "03_cadastrar_fornecedor.kvid"),
                new Topico("Como gerir os lotes?", "04_gerir_lotes.kvid"));
    }

    /** Botão "Ajuda" igual em todos os formulários. */
    public static JButton botao(Runnable accao) {
        JButton b = new JButton("Ajuda");
        util.ui.ComponentesWeb.botao(b, util.ui.ComponentesWeb.Variante.PRIMARIO, null, "Vídeos curtos: como trabalhar com este formulário");
        b.addActionListener(e -> accao.run());
        return b;
    }

    private static Window janela(Component pai) {
        return pai == null ? null : pai instanceof Window ? (Window) pai : SwingUtilities.getWindowAncestor(pai);
    }
}
