package visao.produto;

import java.awt.Window;
import util.ajuda.AjudaFormulario;
import util.ajuda.AjudaFormulario.Topico;

/**
 * Ajuda do formulário de Produtos/Serviços: perguntas e vídeos conforme o
 * negócio (Dados da Instituição). Os vídeos estão em ajuda/produtos/&lt;negócio&gt;/;
 * os outros negócios usam ajuda/produtos/geral/.
 */
final class AjudaProdutos {

    private static final String TITULO = "Cadastro de Produtos e Serviços";

    private AjudaProdutos() {
    }

    static void abrir(Window dono, String negocio) {
        switch (util.ui.Tema.deTexto(negocio)) {
            case LAVANDARIA:
                AjudaFormulario.abrir(dono, TITULO + "  ·  Lavandaria", "produtos/lavandaria",
                        new Topico("Mostra-me como cadastrar um serviço de lavagem (ex.: Lavar Camisa)", "01_cadastrar_lavagem.kvid"),
                        new Topico("Mostra-me como cadastrar um serviço de engomar", "02_cadastrar_engomar.kvid"),
                        new Topico("Mostra-me como alterar o preço de uma lavagem", "03_alterar_preco.kvid"),
                        new Topico("Como adicionar imagem de roupa para a lavandaria", "04_imagem_roupa.kvid"),
                        new Topico("Mostra-me como alterar a descrição de um serviço", "05_alterar_descricao.kvid"),
                        new Topico("Mostra-me como devo aplicar o IVA", "06_aplicar_iva.kvid"),
                        new Topico("Mostra-me como desactivar um serviço que já não se faz", "07_desactivar.kvid"),
                        new Topico("Mostra-me como indicar as peças de um serviço (ex.: Fato = Casaco, Calça, Colete)", "08_pecas_servico.kvid"));
                break;
            case RESTAURANTE:
                AjudaFormulario.abrir(dono, TITULO + "  ·  Restaurante", "produtos/restaurante",
                        new Topico("Mostra-me como cadastrar um prato (vai para a cozinha)", "01_cadastrar_prato.kvid"),
                        new Topico("Mostra-me como cadastrar uma bebida", "02_cadastrar_bebida.kvid"),
                        new Topico("Mostra-me como escolher se o pedido vai para a cozinha ou para a sala", "03_ticket_cozinha.kvid"),
                        new Topico("Mostra-me como adicionar a foto de um prato", "04_foto_prato.kvid"),
                        new Topico("Mostra-me como alterar o preço de um prato ou bebida", "05_alterar_preco.kvid"),
                        new Topico("Mostra-me como dar entrada de bebidas (Compras)", "06_compras.kvid"));
                break;
            case FARMACIA:
                AjudaFormulario.abrir(dono, TITULO + "  ·  Farmácia", "produtos/farmacia",
                        new Topico("Mostra-me como cadastrar um medicamento (com lote e validade)", "01_cadastrar_medicamento.kvid"),
                        new Topico("Mostra-me como cadastrar um medicamento isento de IVA", "02_isento_iva.kvid"),
                        new Topico("Mostra-me como alterar o preço de um medicamento", "03_alterar_preco.kvid"),
                        new Topico("Mostra-me como dar entrada de medicamentos (Compras)", "04_compras.kvid"),
                        new Topico("Mostra-me como desactivar um medicamento", "05_desactivar.kvid"));
                break;
            case GINASIO:
                AjudaFormulario.abrir(dono, TITULO + "  ·  Ginásio", "produtos/ginasio",
                        new Topico("Mostra-me como cadastrar uma mensalidade (plano)", "01_cadastrar_mensalidade.kvid"),
                        new Topico("Mostra-me como cadastrar a taxa de inscrição", "02_cadastrar_inscricao.kvid"),
                        new Topico("Mostra-me como alterar o preço da mensalidade", "03_alterar_preco.kvid"),
                        new Topico("Mostra-me como devo aplicar o IVA", "04_aplicar_iva.kvid"),
                        new Topico("Mostra-me como desactivar um plano que já não existe", "05_desactivar.kvid"));
                break;
            case CENTRO_INFANTIL:
                AjudaFormulario.abrir(dono, TITULO + "  ·  Centro Infantil", "produtos/centro_infantil",
                        new Topico("Mostra-me como cadastrar a mensalidade da creche", "01_cadastrar_mensalidade.kvid"),
                        new Topico("Mostra-me como cadastrar a matrícula / inscrição", "02_cadastrar_matricula.kvid"),
                        new Topico("Mostra-me como cadastrar a alimentação (lanche e refeições)", "03_cadastrar_alimentacao.kvid"),
                        new Topico("Mostra-me como alterar o preço da mensalidade", "04_alterar_preco.kvid"),
                        new Topico("Mostra-me como desactivar um serviço", "05_desactivar.kvid"));
                break;
            default:
                AjudaFormulario.abrir(dono, TITULO, "produtos/geral",
                        new Topico("Mostra-me como se cadastra um produto", "01_cadastrar_produto.kvid"),
                        new Topico("Mostra-me como se cadastra um serviço", "02_cadastrar_servico.kvid"),
                        new Topico("Mostra-me como alterar a descrição de um produto/serviço", "03_alterar_descricao.kvid"),
                        new Topico("Mostra-me como devo alterar o preço de um produto/serviço", "04_alterar_preco.kvid"),
                        new Topico("Mostra-me como activar uma retenção", "05_activar_retencao.kvid"),
                        new Topico("Mostra-me como devo aplicar o IVA", "06_aplicar_iva.kvid"),
                        new Topico("Mostra-me como devo chamar o formulário de Compras", "07_formulario_compras.kvid"),
                        new Topico("Mostra-me como adicionar uma imagem/foto no produto/serviço", "08_adicionar_foto.kvid"));
        }
    }
}
