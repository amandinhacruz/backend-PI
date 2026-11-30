"""Crescimento/Dashboard: configura a aba Crescimento das startups de demonstração e envia os meses.

    python deploy/popular/crescimento.py --api https://SEU-BACKEND --admin-senha ... --senha-demo ...

- Startups com faturamento: receita, custos diretos, despesas operacionais e caixa de 6 a 9 meses,
  com captações, dívidas e comentários em alguns meses.
- Startups sem faturamento: modelo de negócio, 2 indicadores de tração, marco com progresso, gastos e caixa.
- Os meses são relativos à data de hoje (o último é o mês passado). A API grava cada mês com PUT,
  então rodar de novo atualiza os mesmos meses em vez de duplicar.
Precisa das contas criadas por contas.py.
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from comum import mes, preparar  # noqa: E402
import dados_demo as d  # noqa: E402


def eventos(corpo, evento):
    tipo, valor, comentario = evento
    if tipo == "captacao":
        corpo.update(newFunding=True, fundingAmount=valor)
    else:
        corpo.update(newDebt=True, debtAmount=valor)
    corpo["comment"] = comentario


def com_faturamento(ctx, apelido, p):
    token = ctx.token(apelido)
    ctx.api.put("/crescimento/configuracao", {"mode": "COM_FATURAMENTO", "revenueCriterion": p["criterio"]}, token)
    caixa, receita = p["caixa"], p["receita"]
    for i in range(p["meses"]):
        meses_atras = p["meses"] - i
        r = round(receita * d.ONDAS[i % len(d.ONDAS)])
        custos = round(r * p["custo"])
        despesas = p["despesa"] + i * p["despesa_passo"]
        caixa += r - custos - despesas
        corpo = {"revenue": r, "directCosts": custos, "operatingExpenses": despesas,
                 "newFunding": False, "newDebt": False}
        if meses_atras in p["eventos"]:
            eventos(corpo, p["eventos"][meses_atras])
            caixa += p["eventos"][meses_atras][1]
        if meses_atras in p["comentarios"]:
            corpo["comment"] = p["comentarios"][meses_atras]
        corpo["cash"] = max(caixa, 0)
        ctx.api.put(f"/crescimento/atualizacoes/{mes(meses_atras)}", corpo, token)
        receita *= 1 + p["crescimento"]
    return p["meses"]


def sem_faturamento(ctx, apelido, p):
    token = ctx.token(apelido)
    meses = len(p["gastos"])
    ctx.api.put("/crescimento/configuracao", {
        "mode": "SEM_FATURAMENTO", "businessModel": p["modelo"],
        "indicators": [nome for nome, _ in p["indicadores"]],
        "milestone": p["marco"], "milestoneDeadline": mes(-p["prazo"]) if p["prazo"] else mes(0),
    }, token)
    caixa = p["caixa"]
    for i in range(meses):
        meses_atras = meses - i
        progresso = p["progresso"][i]
        status = "CONCLUIDO" if progresso >= 100 else "NAO_INICIADO" if progresso == 0 else "EM_ANDAMENTO"
        corpo = {
            "expenses": p["gastos"][i],
            "indicators": {nome: valores[i] for nome, valores in p["indicadores"]},
            "milestoneStatus": status, "milestoneProgress": progresso,
            "newFunding": False, "newDebt": False,
        }
        caixa -= p["gastos"][i]
        if meses_atras in p["eventos"]:
            eventos(corpo, p["eventos"][meses_atras])
            caixa += p["eventos"][meses_atras][1]
        if meses_atras in p["comentarios"]:
            corpo["comment"] = p["comentarios"][meses_atras]
        corpo["cash"] = max(caixa, 0)
        ctx.api.put(f"/crescimento/atualizacoes/{mes(meses_atras)}", corpo, token)
    return meses


def main():
    ctx = preparar(__doc__)
    print("Crescimento")
    total = 0
    for apelido, perfil in d.CRESCIMENTO_COM.items():
        total += com_faturamento(ctx, apelido, perfil)
        print(f"  {apelido:<16} com faturamento ({perfil['meses']} meses)")
    for apelido, perfil in d.CRESCIMENTO_SEM.items():
        meses = sem_faturamento(ctx, apelido, perfil)
        total += meses
        print(f"  {apelido:<16} sem faturamento ({meses} meses)")
    print(f"  {len(d.CRESCIMENTO_COM) + len(d.CRESCIMENTO_SEM)} startups, {total} meses enviados")


if __name__ == "__main__":
    main()
