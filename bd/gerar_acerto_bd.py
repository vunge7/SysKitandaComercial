# -*- coding: utf-8 -*-
"""
Gera src/util/acerto/acerto_bd.sql: a estrutura da última versão da base de
dados (tabelas, colunas, ENUM, índices, chaves estrangeiras, vista, funções,
procedimentos e triggers) mais as linhas da tb_permissao, para acertar a base
de um cliente com uma versão antiga (botão "Reajuste BD" do login).

Uso (na raiz do projecto):
    python bd/gerar_acerto_bd.py [bd_nova] [bd_antiga]
    (por omissão kitanda_db_rest e kitanda_db_kiro1)

O script gerado traz a estrutura COMPLETA, não só a diferença para a base
antiga: cada passo leva uma linha "-- @..." que o programa (util.acerto.AcertoBD)
verifica antes de o correr (a coluna só se cria se faltar, o tipo só muda para
alargar, os ENUM juntam os valores). Serve assim para qualquer versão antiga e
pode correr-se mais de uma vez. A base antiga serve para o relatório da
comparação, impresso no fim.
"""
import io
import os
import re
import subprocess
import sys
from datetime import datetime

NOVA = sys.argv[1] if len(sys.argv) > 1 else "kitanda_db_rest"
ANTIGA = sys.argv[2] if len(sys.argv) > 2 else "kitanda_db_kiro1"
SAIDA = os.path.join("src", "util", "acerto", "acerto_bd.sql")
BIN = r"C:\Program Files (x86)\MySQL\MySQL Server 5.1\bin"
os.environ["MYSQL_PWD"] = os.environ.get("MYSQL_PWD", "DoV90x?#")


def mysqldump(bd):
    return subprocess.check_output([os.path.join(BIN, "mysqldump.exe"), "-uroot", "--no-data", "--routines",
                                    "--triggers", "--skip-comments", "--skip-add-drop-table",
                                    "--default-character-set=utf8", bd]).decode("utf-8")


def consulta(sql):
    out = subprocess.check_output([os.path.join(BIN, "mysql.exe"), "-uroot", "-N", "-B",
                                   "--default-character-set=utf8", "-e", sql]).decode("utf-8")
    linhas = []
    for l in out.replace("\r", "").split("\n"):
        if l == "":
            continue
        linhas.append([None if c == "NULL" else c.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")
                       for c in l.split("\t")])
    return linhas


def tabelas(dump):
    """{tabela: {'create': texto, 'colunas': [(nome, def)], 'indices': [...], 'fks': [...]}}"""
    res = {}
    for m in re.finditer(r"^CREATE TABLE `([^`]+)` \((.*?)\n\)([^;]*);", dump, re.S | re.M):
        nome, corpo, opcoes = m.group(1), m.group(2), m.group(3)
        t = {"create": None, "colunas": [], "indices": [], "fks": []}
        for l in corpo.split("\n"):
            l = l.strip().rstrip(",")
            if not l:
                continue
            if l.startswith("`"):
                t["colunas"].append((l[1:l.index("`", 1)], l))
            elif l.startswith("CONSTRAINT"):
                mm = re.match(r"CONSTRAINT `([^`]+)` FOREIGN KEY \(([^)]*)\) REFERENCES `([^`]+)`", l)
                t["fks"].append((mm.group(1), mm.group(2).replace("`", ""), mm.group(3), l))
            elif l.startswith("PRIMARY KEY"):
                t["pk"] = l
            else:
                mm = re.match(r"(UNIQUE |FULLTEXT )?KEY `([^`]+)` \((.*)\)", l)
                cols = ",".join(re.sub(r"\(\d+\)", "", c).strip("` ") for c in mm.group(3).split(","))
                t["indices"].append((mm.group(2), cols, l))
        opcoes = re.sub(r" AUTO_INCREMENT=\d+", "", opcoes)
        t["create"] = "CREATE TABLE IF NOT EXISTS `%s` (%s\n)%s;" % (nome, corpo, opcoes)
        res[nome] = t
    return res


def rotinas(dump):
    """[(tipo, nome, sql_mode, texto CREATE sem DEFINER)] pela ordem do dump."""
    res = []
    modo = ""
    for bloco in re.finditer(r"SET sql_mode\s*=\s*'([^']*)' \*/ ;|"
                             r"/\*!50003 CREATE\*/ /\*!500(?:17|20) DEFINER=`[^`]*`@`[^`]*`\*/ /\*!50003 "
                             r"(FUNCTION|PROCEDURE|TRIGGER) `([^`]+)`(.*?) \*/;;", dump, re.S):
        if bloco.group(1) is not None:
            modo = bloco.group(1)
            continue
        tipo, nome, resto = bloco.group(2), bloco.group(3), bloco.group(4)
        # as rotinas da base têm centenas de linhas em branco (e \r soltos)
        corpo = re.sub(r"\n(?:[ \t]*\n){2,}", "\n\n", resto.replace("\r", ""))
        res.append((tipo, nome, modo, "CREATE %s `%s`%s" % (tipo, nome, corpo)))
    return res


def vistas(dump):
    res = []
    for m in re.finditer(r"/\*!50001 VIEW `([^`]+)` AS (.*?) \*/;", dump, re.S):
        res.append((m.group(1), "CREATE OR REPLACE VIEW `%s` AS %s;" % (m.group(1), m.group(2))))
    return res


def q(v):
    return "\\N" if v is None else v


def sqlstr(v):
    return "'" + v.replace("\\", "\\\\").replace("'", "''") + "'"


def main():
    nova, antiga = mysqldump(NOVA), mysqldump(ANTIGA)
    tn, ta = tabelas(nova), tabelas(antiga)
    info = {}
    for t, c, tipo, nulo, omissao in consulta(
            "select table_name,column_name,column_type,is_nullable,column_default from information_schema.columns "
            "where table_schema='%s' order by table_name,ordinal_position" % NOVA):
        info[(t, c)] = (tipo, nulo, omissao)
    vistas_nomes = set(v for v, _ in vistas(nova))
    base = [t for t in tn if t not in vistas_nomes]

    o = io.StringIO()
    w = o.write
    w("-- =====================================================================\n")
    w("-- acerto_bd.sql — Reajuste BD (botão do login, só para o utilizador nº 15)\n")
    w("-- Estrutura da última versão (%s), gerado em %s por bd/gerar_acerto_bd.py\n" % (NOVA, datetime.now().strftime("%d/%m/%Y %H:%M")))
    w("-- Só estrutura e ENUM; dos registos, só a tb_permissao é completada.\n")
    w("-- As linhas \"-- @...\" são verificadas pelo programa (util.acerto.AcertoBD) antes de cada passo:\n")
    w("--   @coluna t|c          cria a coluna só se faltar\n")
    w("--   @tipo t|c|tipo|nulo|omissão   alarga o tipo (nunca estreita), junta os valores do ENUM\n")
    w("--   @indice t|nome|colunas   cria o índice só se não houver um com as mesmas colunas\n")
    w("--   @fk t|nome|coluna|tabela  cria a chave estrangeira só se faltar\n")
    w("--   @rotina TIPO|nome / @vista nome   cria se faltar, senão substitui pela última versão\n")
    w("-- =====================================================================\n\n")
    w("SET NAMES utf8;\nSET FOREIGN_KEY_CHECKS = 0;\nSET @modo_antes = @@sql_mode;\nSET sql_mode = '';\n\n")

    w("-- ---------------------------------------------------------------------\n-- 1. Colunas em falta nas tabelas que já existem\n-- ---------------------------------------------------------------------\n")
    for t in base:
        anterior = None
        for c, d in tn[t]["colunas"]:
            w("-- @coluna %s|%s\nALTER TABLE `%s` ADD COLUMN %s %s;\n" % (t, c, t, d, "FIRST" if anterior is None else "AFTER `%s`" % anterior))
            anterior = c
    w("\n-- ---------------------------------------------------------------------\n-- 2. Tipos e ENUM da última versão (só alargar)\n-- ---------------------------------------------------------------------\n")
    for t in base:
        for c, d in tn[t]["colunas"]:
            tipo, nulo, omissao = info[(t, c)]
            w("-- @tipo %s|%s|%s|%s|%s\nALTER TABLE `%s` MODIFY COLUMN %s;\n" % (t, c, tipo, nulo, q(omissao), t, d))
    w("\n-- ---------------------------------------------------------------------\n-- 3. Tabelas novas\n-- ---------------------------------------------------------------------\n")
    for t in base:
        w(tn[t]["create"] + "\n\n")
    w("-- ---------------------------------------------------------------------\n-- 4. Índices\n-- ---------------------------------------------------------------------\n")
    for t in base:
        for nome, cols, l in tn[t]["indices"]:
            w("-- @indice %s|%s|%s\nALTER TABLE `%s` ADD %s;\n" % (t, nome, cols, t, l))
    w("\n-- ---------------------------------------------------------------------\n-- 5. Chaves estrangeiras\n-- ---------------------------------------------------------------------\n")
    for t in base:
        for nome, col, ref, l in tn[t]["fks"]:
            w("-- @fk %s|%s|%s|%s\nALTER TABLE `%s` ADD %s;\n" % (t, nome, col, ref, t, l))
    w("\n-- ---------------------------------------------------------------------\n-- 6. Vistas\n-- ---------------------------------------------------------------------\n")
    for v, sql in vistas(nova):
        w("-- @vista %s\n%s\n" % (v, sql))
    w("\n-- ---------------------------------------------------------------------\n-- 7. Funções, procedimentos e triggers\n-- ---------------------------------------------------------------------\n")
    for tipo, nome, modo, sql in rotinas(nova):
        # fica sempre a da última versão: o programa apaga a antiga e cria esta
        w("\nSET sql_mode = %s;\n-- @rotina %s|%s\nDELIMITER $$\n%s $$\nDELIMITER ;\n" % (sqlstr(modo), tipo, nome, sql))
    w("SET sql_mode = '';\n")

    w("\n-- ---------------------------------------------------------------------\n-- 8. tb_permissao: completa as permissões em falta (e as descrições vazias)\n-- ---------------------------------------------------------------------\n")
    perm_nova = consulta("select idPermissao, descricao from %s.tb_permissao order by idPermissao" % NOVA)
    perm_antiga = dict((i, d) for i, d in consulta("select idPermissao, descricao from %s.tb_permissao" % ANTIGA))
    for i, d in perm_nova:
        w("INSERT INTO `tb_permissao` (`idPermissao`, `descricao`) SELECT %s, %s FROM DUAL "
          "WHERE NOT EXISTS (SELECT 1 FROM `tb_permissao` p WHERE p.`idPermissao` = %s);\n" % (i, sqlstr(d), i))
        # pelo número: o programa procura as permissões pelo id (a própria base nova tem "Consultas" em 137 e 152)
    for i, d in perm_nova:
        w("UPDATE `tb_permissao` SET `descricao` = %s WHERE `idPermissao` = %s AND (`descricao` IS NULL OR TRIM(`descricao`) = ''" % (sqlstr(d), i))
        if i in perm_antiga and perm_antiga[i] != d:
            w(" OR `descricao` = %s" % sqlstr(perm_antiga[i]))  # nome antigo da mesma permissão
        w(");\n")

    w("\nSET sql_mode = @modo_antes;\nSET FOREIGN_KEY_CHECKS = 1;\n")
    os.makedirs(os.path.dirname(SAIDA), exist_ok=True)
    io.open(SAIDA, "w", encoding="utf-8", newline="\r\n").write(o.getvalue())

    # relatório da comparação
    novas = [t for t in base if t not in ta]
    print("Tabelas novas: " + " ".join(novas))
    colunas = sum(1 for t in base if t in ta for c, _ in tn[t]["colunas"] if c not in dict(ta[t]["colunas"]))
    ro = rotinas(nova)
    print("Gerado %s" % SAIDA)
    print("Comparação %s -> %s: %d tabelas novas, %d colunas em falta, %d funções, %d procedimentos, %d triggers, %d vistas, %d permissões em falta"
          % (ANTIGA, NOVA, len(novas), colunas, sum(1 for r in ro if r[0] == "FUNCTION"), sum(1 for r in ro if r[0] == "PROCEDURE"),
             sum(1 for r in ro if r[0] == "TRIGGER"), len(vistas_nomes), sum(1 for i, _ in perm_nova if i not in perm_antiga)))


if __name__ == "__main__":
    main()
