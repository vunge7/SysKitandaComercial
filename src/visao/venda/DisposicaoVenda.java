package visao.venda;

import visao.PainelLotesVenda;

/**
 * Disposição da janela de vendas: {@link VendaLayout} (LATEST, ecrãs
 * grandes) ou {@link VendaLayoutPOS} (POS, 1024x768 ou menos). A lógica e
 * os componentes são os mesmos nas duas.
 */
interface DisposicaoVenda {

    /** Coloca os componentes na janela e define o tamanho e a ordem do Tab. */
    void montar();

    /** Painel de lotes (só farmácia). */
    void mostrarLotes(PainelLotesVenda painel);
}
