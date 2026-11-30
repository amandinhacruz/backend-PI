"""Comunidades: coloca as contas de demonstração nas comunidades e cria as conversas em grupo
(mensagens, notícias, iniciativas e movimentos internos).

    python deploy/popular/comunidades.py --api https://SEU-BACKEND --admin-senha ... --senha-demo ...

As seis comunidades são criadas pelo próprio backend ao iniciar. Rodar de novo não duplica: entrar
duas vezes não muda nada e mensagem igual do mesmo autor é pulada. Precisa das contas de contas.py.
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from comum import preparar  # noqa: E402
import dados_demo as d  # noqa: E402


def main():
    ctx = preparar(__doc__)
    print("Comunidades")
    qualquer = d.COMUNIDADES["captacao"][0][0]
    por_slug = {c["slug"]: c for c in ctx.api.get("/comunidades", ctx.token(qualquer))}
    faltando = set(d.COMUNIDADES) - set(por_slug)
    if faltando:
        sys.exit(f"Comunidades não encontradas no backend: {', '.join(sorted(faltando))}. "
                 "Confira se o backend publicado tem a funcionalidade de Comunidades.")

    for slug, (membros, mensagens) in d.COMUNIDADES.items():
        comunidade_id = por_slug[slug]["id"]
        for apelido in membros:
            ctx.api.post(f"/comunidades/{comunidade_id}/entrar", token=ctx.token(apelido))
        enviadas = 0
        ja_enviadas = {}
        for autor, categoria, texto in mensagens:
            if autor not in ja_enviadas:
                historico = ctx.api.get(f"/comunidades/{comunidade_id}/mensagens", ctx.token(autor))
                ja_enviadas[autor] = {m["text"] for m in historico if m["sender"] == "me"}
            if texto in ja_enviadas[autor]:
                continue
            ctx.api.post(f"/comunidades/{comunidade_id}/mensagens", {"text": texto, "category": categoria}, ctx.token(autor))
            ja_enviadas[autor].add(texto)
            enviadas += 1
        print(f"  {por_slug[slug]['name']:<34} {len(membros)} membros, {enviadas} mensagens novas")


if __name__ == "__main__":
    main()
