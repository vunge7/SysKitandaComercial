# Formato dos JSON depois do `--preparar` (log da importação)

O ficheiro mantém a estrutura do pedido `registarFactura` da AGT, com os valores reais preenchidos, e acrescenta um bloco `_kitanda` (ignorado pela AGT) no topo e em cada documento.

## Topo do ficheiro

```json
{
  "schemaVersion": "1.2",
  "submissionUUID": "...do ficheiro original (ilustrativo)...",
  "taxRegistrationNumber": "5001441337",
  "submissionTimeStamp": "<GERADA_NO_ENVIO>",
  "softwareInfo": {
    "softwareInfoDetail": {"productId": "Kitanda", "productVersion": "1.1", "softwareValidationNumber": "FE/196/AGT/2025"},
    "jwsSoftwareSignature": "<GERADA_NO_ENVIO>"
  },
  "numberOfEntries": 30,
  "documents": [ ... ],
  "_kitanda": {
    "nota": "...",
    "preparadoEm": "2026-11-29T12:06:54Z",
    "config": {
      "bd": "kitanda_db_fe_real_exp", "serieId": 5, "serie": "FR3726S9356N", "documentoId": 1,
      "anoEconomicoId": 7, "ambiente": "HML", "isencao": "M19", "clienteId": 1, "utilizador": 21,
      "armazem": 2, "banco": 1, "cambio": 1, "formaPagamento": 1, "lugar": 1, "mesa": 16,
      "imposto": 1, "eacCode": "12345", "tamanhoLote": 30
    }
  }
}
```

O `config` tem de ser igual em todos os ficheiros da pasta e tem de corresponder à BD (série, ano, ambiente); caso contrário a ferramenta recusa. As assinaturas e o submissionUUID real são gerados em cada envio: o UUID real de cada documento está no `_kitanda` do documento.

## Documento

Os campos da AGT ficam com os valores **exactamente como foram enviados**: `documentNo` com a série, linhas e totais já ajustados, `taxExemptionCode` nas linhas ISE e `companyName` como está em `tb_cliente`. No fim vem o bloco:

```json
"_kitanda": {
  "numeroOriginal": 11,                       // nº no ficheiro de origem (FR <SERIE>/11)
  "ajusteArredondamento": "RBG base 41869.30->41869.29 | net+iva 1422828.30+5861.70 -> 1422828.29+5861.71",
  "valoresOriginais": { "lines": [{"productCode","creditAmount","taxContribution"}...], "documentTotals": {...} },
  "requestID": "202600003887621",             // escrito logo a seguir ao registarFactura
  "submissionUUID": "e98bc9aa-...",
  "submetidoEm": "2026-11-29T...Z",
  "estadoAGT": "V",                           // V | P | I (vazio = ainda por enviar)
  "errosAGT": [],
  "bdLocal": { "tb_venda_codigo": 12, "estado": "V", "assinatura": "FkXA", "hash_cod": "..." },
  "tentativas": [                             // envios anteriores rejeitados (outro número)
    {
      "documentNo": "FR FR3726S9356N/1", "requestID": "202600003887619", "submissionUUID": "...",
      "estadoAGT": "I", "errosAGT": ["E70: ... não corresponde ao imposto apurado (5,861.71)."],
      "lines": [ ...como foram enviadas... ], "documentTotals": { ... },
      "bdLocal": { "tb_venda_codigo": 11, "estado": "I", ... }
    }
  ]
}
```

`ajusteArredondamento` e `valoresOriginais` só aparecem se o documento foi ajustado. `tentativas` só aparece se houve rejeições.

## Como a ferramenta lê cada documento

| Estado no log | Na BD | O que faz |
|---|---|---|
| sem `requestID` | não | envia à AGT (em grupos de `tamanhoLote`) |
| `requestID`, sem estado ou `P` | não | consulta `obterEstado` com esse requestID (não reenvia) |
| `requestID` + `V` | não | reconstrói a linha local a partir do log (sem AGT) |
| `I` (documento final) | — | recusa: decidir com o utilizador e correr `--renumerar` |
| tentativa com `bdLocal` | não | reconstrói a linha I (sem pagamento nem saldo) |
| qualquer | sim | salta |

Tudo é gravado por ordem de número, porque o hash de cada FR usa o hash da anterior (mesmo documento e ano). `bdLocal.tb_venda_codigo` e `hash_cod` mostram o que ficou nesta BD. Numa reconstrução noutra BD o código e o hash podem ser outros, porque dependem das vendas anteriores dessa base.

Os `originais/` guardam os ficheiros tal como vieram (com marcadores). Não os apagues: o `--completar-log` usa-os para as tentativas antigas.
