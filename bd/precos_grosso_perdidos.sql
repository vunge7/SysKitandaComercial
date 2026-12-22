-- Só leitura: produtos cujo preço grosso é hoje igual ao retalho mas já foi diferente.
SELECT x.fk_produto AS codigo, p.designacao, r.preco_venda AS retalho_actual,
       g.preco_venda AS grosso_actual, g.qtd_baixo AS qtd_grosso_actual,
       h.preco_venda AS ultimo_grosso_diferente, h.qtd_baixo AS qtd_grosso_antiga, h.data AS data_registo
FROM (
    SELECT t.fk_produto,
           MAX(IF(t.qtd_baixo <= 1, t.pk_preco, NULL)) AS pk_retalho,
           MAX(IF(t.qtd_baixo > 1, t.pk_preco, NULL)) AS pk_grosso,
           MAX(IF(t.qtd_baixo > 1 AND t.preco_venda > 0
                  AND t.preco_venda <> CAST(t.retalho_da_altura AS DECIMAL(30,6)), t.pk_preco, NULL)) AS pk_antigo
    FROM (
        SELECT o.pk_preco, o.fk_produto, o.qtd_baixo, o.preco_venda,
               @ret := IF(o.qtd_baixo <= 1, o.preco_venda, IF(@prod = o.fk_produto, @ret, NULL)) AS retalho_da_altura,
               @prod := o.fk_produto AS prod
        FROM ( SELECT pk_preco, fk_produto, qtd_baixo, preco_venda
               FROM tb_preco ORDER BY fk_produto, pk_preco ) o,
             ( SELECT @prod := 0, @ret := NULL ) v
    ) t
    GROUP BY t.fk_produto
) x
JOIN tb_preco r ON r.pk_preco = x.pk_retalho
JOIN tb_preco g ON g.pk_preco = x.pk_grosso
JOIN tb_preco h ON h.pk_preco = x.pk_antigo
JOIN tb_produto p ON p.codigo = x.fk_produto
WHERE r.preco_venda = g.preco_venda
ORDER BY p.designacao;
