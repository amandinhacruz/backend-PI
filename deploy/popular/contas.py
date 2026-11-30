"""Contas de demonstração: startups (12 em Pernambuco + 8 em outros estados) e um investidor por
capital (27 estados). Base para os scripts de Crescimento, Timeline e Comunidades.

    python deploy/popular/contas.py --api https://SEU-BACKEND --admin-senha ... --senha-demo ...

- Cadastra pela API, aprova pelo admin e não duplica: quem já existe (login funciona) é pulado.
- Cada investidor pede conexão às startups de Agritech de Pernambuco que aparecem no matching dele,
  para o Matching das startups ter pedidos (e o raio/passaporte da startup ter o que filtrar).
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from comum import ErroApi, preparar  # noqa: E402
import dados_demo as d  # noqa: E402


def criar_startups(ctx):
    criadas = 0
    for (apelido, nome, cidade, uf, segmento, estagio, tmin, tmax, ano, resumo, problema, diferencial) in d.STARTUPS:
        if ctx.existe(apelido):
            continue
        criado = ctx.api.post("/auth/cadastro/startup", {
            "email": ctx.email(apelido), "password": ctx.senha, "name": nome,
            "segment": segmento, "stage": estagio, "city": cidade, "state": uf, "foundedYear": ano,
            "summary": resumo, "problem": problema, "competitiveAdvantages": diferencial,
            "minimumTicket": tmin, "maximumTicket": tmax, "website": f"https://{apelido}.example",
            "profileOwner": "Equipe " + nome, "terms": True, "privacy": True, "dataProcessing": True,
        })
        ctx.api.put(f"/admin/usuarios/{criado['id']}/aprovar", token=ctx.admin())
        criadas += 1
    return criadas


def criar_investidores(ctx):
    criados = 0
    for i, (uf, capital, nome) in enumerate(d.INVESTIDORES):
        apelido = d.apelido_investidor(uf)
        if ctx.existe(apelido):
            continue
        segundo = d.SEGUNDO_SEGMENTO[i % len(d.SEGUNDO_SEGMENTO)]
        criado = ctx.api.post("/auth/cadastro/investidor", {
            "email": ctx.email(apelido), "password": ctx.senha, "name": nome,
            "segments": ["Agritech / Agronegócio", segundo], "stages": ["Ideação", "Operação", "Escala"],
            "ticketMin": 25000, "ticketMax": 500000, "city": capital, "state": uf,
            "aboutInvestor": f"Investidor(a) anjo em {capital}, com foco em agronegócio e {segundo.split(' /')[0].lower()}.",
            "career": "Empreendedor(a) com saída em empresa de tecnologia; hoje investe e mentora startups em estágio inicial.",
            "lookingFor": "Startups com tração comprovada e time disposto a escalar para outros estados.",
            "linkedin": f"https://linkedin.example/in/{apelido}",
            "terms": True, "privacy": True, "dataProcessing": True,
        })
        ctx.api.put(f"/admin/usuarios/{criado['id']}/aprovar", token=ctx.admin())
        criados += 1
    return criados


def pedir_conexoes(ctx):
    """Cada investidor pede conexão às startups de Agritech de PE que estão na fila dele (só as que faltam)."""
    pedidos = 0
    for uf, _, _ in d.INVESTIDORES:
        token = ctx.token(d.apelido_investidor(uf))
        fila = ctx.api.get("/matchmaking/investidor", token)
        for card in fila["items"]:
            if card["location"].endswith("/PE") and "Agritech / Agronegócio" in card["tags"]:
                try:
                    ctx.api.post(f"/matchmaking/investidor/startups/{card['id']}/decisao", {"decision": "accepted"}, token)
                    pedidos += 1
                except ErroApi as erro:
                    if erro.status != 409:  # 409: já decidido antes
                        raise
    return pedidos


def main():
    ctx = preparar(__doc__)
    print("Contas de demonstração")
    print(f"  startups criadas: {criar_startups(ctx)} (de {len(d.STARTUPS)})")
    print(f"  investidores criados: {criar_investidores(ctx)} (de {len(d.INVESTIDORES)})")
    print(f"  pedidos de conexão novos: {pedir_conexoes(ctx)}")
    print(f"  e-mails: <apelido>@{ctx.dominio} (ex.: irrigafacil@{ctx.dominio}, invpe@{ctx.dominio})")


if __name__ == "__main__":
    main()
