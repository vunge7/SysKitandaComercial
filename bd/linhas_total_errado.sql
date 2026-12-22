-- Só leitura: linhas de factura cujo total não corresponde a quantidade x preço
-- (com desconto em % e IVA). "diferenca" positiva: cobrado a mais; negativa: a menos.
-- As facturas já emitidas não se alteram na base: corrigem-se com Nota de Crédito.
-- Diferenças pequenas costumam ser só o preço do produto mudado durante a venda.
SELECT v.codigo AS codigo_venda, v.dataVenda, v.cod_fact, v.status_eliminado, i.codigo_produto,
       COALESCE(i.designacao_item, p.designacao) AS artigo,
       i.quantidade, r.preco_venda AS preco, i.desconto, i.valor_iva,
       i.total AS total_gravado,
       ROUND(i.quantidade * r.preco_venda * (1 - i.desconto / 100) * (1 + i.valor_iva / 100), 2) AS total_esperado,
       ROUND(i.total - i.quantidade * r.preco_venda * (1 - i.desconto / 100) * (1 + i.valor_iva / 100), 2) AS diferenca
FROM tb_item_venda i
JOIN tb_venda v ON v.codigo = i.codigo_venda
JOIN tb_preco r ON r.pk_preco = i.fk_preco
JOIN tb_produto p ON p.codigo = i.codigo_produto
WHERE ABS(i.total - i.quantidade * r.preco_venda * (1 - i.desconto / 100) * (1 + i.valor_iva / 100))
      > GREATEST(1, 0.02 * i.quantidade)
ORDER BY v.dataVenda, i.codigo;
