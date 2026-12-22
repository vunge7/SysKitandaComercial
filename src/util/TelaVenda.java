package util;

/**
 * Tela de vendas a abrir, configurada em tb_dados_instituicao.tela_venda.
 * NORMAL = FormVendaResponsivaVisaoTop, LATEST = VendaModernaVisao,
 * POS = VendaModernaVisao com a disposição compacta para ecrãs de 1024x768
 * ou menores (VendaLayoutPOS).
 */
public enum TelaVenda {
    NORMAL,
    LATEST,
    POS;

    /** Valor nulo ou desconhecido devolve NORMAL (fallback). */
    public static TelaVenda fromString(String valor) {
        if (valor != null) {
            for (TelaVenda t : values()) {
                if (t.name().equalsIgnoreCase(valor.trim())) {
                    return t;
                }
            }
        }
        return NORMAL;
    }
}
