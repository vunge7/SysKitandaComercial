---
name: importar-lotes-fe
description: Importar lotes de facturas em JSON (Factura/Recibo FR, Consumidor Final) para o Kitanda: registar os serviços em tb_produto, submeter à AGT (Facturação Electrónica Angola, HML ou PROD) e só depois gravar na BD local (tb_venda, itens, pagamento, hash), deixando os próprios JSON como log reproduzível. Usa esta skill sempre que o utilizador falar em lotes/ficheiros JSON de facturas de um mês ou de um cliente para "cadastrar", "submeter à AGT", "comunicar", "lançar no sistema" ou "criar no banco local", numa série FE, ou quando pedir para repetir, retomar, reconstruir ou consultar uma importação destas (pastas tipo facturas_<mes>_<ano>_HML_lotes), mesmo que não diga "importador".
---

# Importar lotes de facturas JSON → AGT → BD local

A ferramenta é `util.fe.importacao.ImportadorLotesFE` (em `src/util/fe/importacao/`). Esta skill descreve como a usar. O procedimento nasceu da importação das 1027 FR de janeiro/2026 da Real Express, em HML, série `FR3726S9356N` (id 5). Esses ficheiros, já em formato de log, estão em
`C:\dvml\clients\comercial\realexpress\anexo\facturas_janeiro_2026_HML_lotes\lotes_janeiro` e servem de exemplo completo.

Regras que a ferramenta segue e porquê:

- **AGT primeiro, BD depois.** Na BD só entra o que a AGT recebeu: V e P gravam normalmente; I grava como I, sem pagamento nem saldo do banco.
- **Os JSON são o log.** Cada documento leva um bloco `_kitanda` com o número, os ajustes, o requestID, o estado, os erros, as tentativas e a linha gravada. Ver `references/formato-log.md`.
- **Um número enviado nunca é reenviado.** A AGT recusa números já submetidos (E46). Por isso o requestID fica no JSON logo a seguir ao envio, antes de se consultar o estado.

## 1. Antes de começar (perguntar/confirmar)

Verifica na BD (ver a memória *mysql-access*: JDBC, porque o cliente `mysql.exe` está bloqueado) e confirma com o utilizador:

1. **Base de dados e ambiente.** A BD é a de `src/util/BDConexao.java` e o ambiente vem de `tb_dados_instituicao.ambiente` (HML/PROD). Pergunta sempre qual é o ambiente; o utilizador pode corrigir-se a meio, como aconteceu ("produção… homologação, desculpe"). Em PROD a ferramenta exige `--confirmo-producao`.
2. **Série.** Tem de ser um `series.id` FR do ano certo. Mostra a designação ao utilizador.
3. **Código de isenção** das linhas `ISE`, por exemplo M19 (`produtos_motivos_isensao.codigo_regime`). A AGT exige `taxExemptionCode` em linhas isentas. Mostra a lista da tabela e deixa o utilizador escolher; não adivinhes.
4. **productCode.** A ferramenta usa os códigos do JSON (ex.: RBT/RBG/RCE) e cria os produtos por `codigo_manual`.
5. **Ordem da numeração.** Por dia, a ferramenta ordena pela hora (`systemEntryDate`) e numera por essa ordem.
6. **Pagamento.** Por defeito: Numerário (forma 1) no banco 1, somando ao saldo, como a venda normal. Utilizador 21, armazém 2 (como nas vendas existentes); confirma estes ids na BD do cliente.
7. **Branch.** Se for preciso mexer no código, cria uma branch própria a partir da actual (o `dev-fe` é o ramo da FE).

Limitações actuais: só FR, só Consumidor Final (999999999), linhas de quantidade 1 sem desconto, taxCode ISE ou NOR. Para mais do que isto, alarga a ferramenta primeiro.

## 2. Compilar e correr

Usa sempre o **JDK 8**, tanto a compilar como a correr. Com o Java 21 e o locale pt_PT, o `DecimalFormat` mete NBSP nos milhares e partes coisas da app. O classpath leva `dist/lib/*` porque é aí que estão o eclipselink e o JAXB. Corre a partir da **raiz do projecto**: as chaves são lidas de `Chaves/` e o openssl assina o hash. Compila para a scratchpad, não para `build/classes` (ver a memória *netbeans-compile-on-save*).

```bash
cd /c/dvml/projects/desktop/SysKitandaComercial
J8="/c/Program Files/Java/jdk1.8.0_202/bin"
OUT='C:\...\scratchpad\classes'          # caminho Windows (o java.exe não percebe /c/...)
"$J8/javac" -nowarn -encoding UTF-8 -proc:none -sourcepath src -cp "lib/*;dist/lib/*" -d "$OUT" src/util/fe/importacao/ImportadorLotesFE.java
imp(){ KITANDA_DB_PASSWORD='<senha de BDConexao>' "$J8/java" -Dfile.encoding=UTF-8 -cp "$OUT;src;lib/*;dist/lib/*" util.fe.importacao.ImportadorLotesFE --pasta 'C:\...\lotes' "$@" 2>&1 | grep -v '^\[EL'; }
```

A primeira compilação demora cerca de 1 minuto, porque compila as dependências da app.

## 3. Sequência

1. **Backup** das tabelas tocadas (`tb_produto`, `tb_preco`, `produto_imposto`, `produto_isento`, `tb_venda`, `tb_item_venda`, `forma_pagamento_item`, `tb_banco`) para `<bd>_bk_<aaaammdd>`, com `CREATE TABLE … LIKE` + `INSERT … SELECT`.
2. `imp --preparar --serie-id N --isencao MXX [--primeiro N] [--utilizador 21 --armazem 2 --banco 1 --forma-pagamento 1]`. Copia os JSON originais para `originais/`, numera a partir do maior número da série na BD +1, ajusta o IVA à regra da AGT (§4), preenche os marcadores (`<SERIE>`, `<CODIGO_ISENCAO>`, NIF, `<CAE>` = 12345, como a app) e grava a configuração em `_kitanda.config` de cada ficheiro. Não toca na BD nem na AGT.
3. `imp --simular`. Mostra o total gross, os estados no log, quantas linhas estão fora da regra (tem de dar 0), o que falta gravar e escreve uma amostra do payload em `resultado/amostra_payload.json`. Mostra a amostra ao utilizador.
4. `imp --piloto`. Envia um só documento. Se vier V, confirma na BD (tb_venda, itens com o código de isenção, forma_pagamento_item, saldo, hash/assinatura) e pede ao utilizador para ver a factura na app.
5. `imp --lote 1` e depois `imp --todos`. O `--todos` pode demorar mais de meia hora (o limite de pedidos 429 obriga a esperar 2 minutos). Corre-o em segundo plano com `-Xmx512m` e `grep --line-buffered` (senão o output só aparece no fim). Se a máquina ficar sem memória, o Claude Code pode matar o processo; nesse caso é só voltar a correr, porque os requestIDs já estão no JSON. Acompanha pela BD: `SELECT estado, COUNT(*) … WHERE cod_fact LIKE 'FR <serie>/%' GROUP BY estado`.
6. **Verificação final.** A contagem da série tem de ser igual ao nº de documentos (mais as tentativas I gravadas), sem números em falta. A soma de `total_venda` dos V/P tem de ser igual à soma dos `grossTotal`. Se houver P, lista-os, porque a consulta de estado da app ou o `ComunicacaoPendentesFE` os actualizam mais tarde.

7. **Prova de reconstrução (opcional, sem AGT).** Cria `<bd>_teste` com `CREATE TABLE … LIKE` + `INSERT … SELECT` de todas as tabelas, mas as 8 tabelas do passo 1 vêm do backup. Assim ficam no estado de antes da importação, com os mesmos AUTO_INCREMENT. Copia os JSON para a scratchpad, muda `"bd"` no `_kitanda.config` para `<bd>_teste` e corre `--simular` e depois `--todos` nessa cópia; todas as linhas devem dizer "reconstruído do log, sem chamar a AGT". No fim compara as 8 tabelas das duas BD coluna a coluna, por chave primária. Em janeiro/2026 tudo coincidiu (1038 tb_venda, 2005 itens, 1032 pagamentos, hashes e saldo), confirmando que os JSON chegam para recriar a BD. Apaga a `_teste` quando o utilizador concordar.

Retomar é sempre seguro: basta correr outra vez o mesmo comando. O que já está na BD é saltado. O que tem requestID sem estado final é consultado e não reenviado. O que tem estado no log mas falta na BD é reconstruído sem chamar a AGT, e é isto que permite recriar a BD exactamente a partir dos JSON.

## 4. Regras da AGT aprendidas (HML, 2026-11)

- **E70: IVA por linha = tecto(base × taxa) ao cêntimo.** Exemplo: 41.869,30 × 14% = 5.861,702 → **5.861,71**. Os JSON vêm muitas vezes com outro arredondamento (410 de 1027). O `--preparar` recalcula e ajusta a base de uma linha NOR (a maior), ou em último caso a ISE, para o gross do documento não mudar. O ajuste fica em `ajusteArredondamento`/`valoresOriginais`. Foi o que o utilizador escolheu ("manter o gross do JSON"); pergunta se num caso novo quiserem outra coisa.
- **ISE** leva `taxCode ISE`, `taxPercentage 0`, `taxContribution 0` e `taxExemptionCode`. Sem isto o documento fica I. Foi por isso que as FR de novembro com IVA 0% feitas pela app ficaram I, e o `FacturaElectronicaUtil.construirLineDTO` da venda normal ainda não o faz.
- **E46**: um número já submetido e rejeitado não pode voltar a ser usado.
- **429 / E92 / resultCode 7-8**: em processamento ou limite de pedidos. É só esperar e voltar a consultar. A AGT devolve `[""]` em listas vazias (`documentStatusList`, `errorList`).
- Até 30 documentos por `registarFactura` funciona bem.

## 5. Se aparecer um documento I

A ferramenta pára no fim do lote. O documento I fica gravado na BD como I, com o erro no `_kitanda`. **Não decidas sozinho**; mostra o erro ao utilizador e apresenta as opções:

- **Corrigir e reenviar com novo número** (o que se fez em janeiro): corrige a causa na ferramenta ou no JSON, corre `imp --renumerar` e depois `imp --simular`. O `--renumerar` passa os I para `_kitanda.tentativas` e renumera todos os documentos ainda por enviar a partir do maior número usado +1, mantendo a ordem por hora. O I fica na BD com o seu número e o documento corrigido segue com o número seguinte.
- Não gravar o I na BD local. Nesse caso apaga a linha tb_venda e os itens, com acordo do utilizador.

Erros de pedido (sem requestID no `registarFactura`) não queimam números. Corrige e volta a correr.

## 6. Importações feitas antes deste formato

Se existirem `resultado/resultado.csv` e `submetidos.csv` de uma versão antiga, mas os JSON ainda tiverem marcadores, faz assim:

1. `imp --preparar … --primeiro <o nº usado então> --migrar`.
2. `imp --completar-log`. Preenche o `_kitanda` a partir da BD (estado, requestID, uuid, hash) e confirma que os totais da BD e do JSON coincidem documento a documento. As tentativas I vêm do CSV; os requestIDs saem da BD, porque o Excel estraga os números longos do CSV.

## 7. Depois

Sobe `util.DVML.VERSION_SOFTWARE` se mexeste no código (memória *versao-kitanda*). Diz ao utilizador onde ficaram os JSON-log, os `originais/` e o backup da BD, e quantos documentos ficaram V, P e I.
