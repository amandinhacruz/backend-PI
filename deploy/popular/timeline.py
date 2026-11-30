"""Timeline: publicações das contas de demonstração, com curtidas, comentários e compartilhamentos.

    python deploy/popular/timeline.py --api https://SEU-BACKEND --admin-senha ... --senha-demo ...

Rodar de novo não duplica: publicação, comentário ou compartilhamento com o mesmo texto e o mesmo
autor é reaproveitado; curtir de novo não muda nada. Precisa das contas criadas por contas.py.
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from comum import ErroApi, preparar  # noqa: E402
import dados_demo as d  # noqa: E402


def publicacoes_do_autor(ctx, apelido):
    """Publicações já feitas pela conta (até 60 mais recentes)."""
    user_id = ctx.perfil(apelido)["userId"]
    posts, antes = [], None
    for _ in range(3):
        pagina = ctx.api.get(f"/timeline/usuarios/{user_id}" + (f"?antes={antes}" if antes else ""), ctx.token(apelido))
        posts += pagina
        if len(pagina) < 20:
            break
        antes = pagina[-1]["id"]
    return posts


def publicar(ctx, apelido, texto, compartilhada=None, existentes=None):
    """Publica (ou reaproveita a publicação igual que já existe) e devolve o id."""
    for post in existentes if existentes is not None else publicacoes_do_autor(ctx, apelido):
        mesma_original = (post.get("sharedPost") or {}).get("id") == compartilhada
        if post["text"] == texto and (compartilhada is None or mesma_original):
            return post["id"], False
    criado = ctx.api.post("/timeline", {"text": texto, "sharedPostId": compartilhada}, ctx.token(apelido))
    return criado["id"], True


def main():
    ctx = preparar(__doc__)
    print("Timeline")
    novas = comentarios = curtidas = compartilhamentos = 0
    cache = {}
    for autor, texto, quem_curte, lista_comentarios, lista_compartilhamentos in d.TIMELINE:
        cache.setdefault(autor, publicacoes_do_autor(ctx, autor))
        post_id, criada = publicar(ctx, autor, texto, existentes=cache[autor])
        novas += criada

        for apelido in quem_curte:
            ctx.api.post(f"/timeline/{post_id}/curtida", token=ctx.token(apelido))
            curtidas += 1

        ja_comentados = {(c["author"]["userId"], c["text"]) for c in ctx.api.get(f"/timeline/{post_id}/comentarios", ctx.token(autor))}
        for apelido, comentario in lista_comentarios:
            if (ctx.perfil(apelido)["userId"], comentario) in ja_comentados:
                continue
            ctx.api.post(f"/timeline/{post_id}/comentarios", {"text": comentario}, ctx.token(apelido))
            comentarios += 1

        for apelido, comentario in lista_compartilhamentos:
            if comentario is None:
                try:  # compartilhamento simples: a API recusa (409) se já existir
                    ctx.api.post("/timeline", {"text": None, "sharedPostId": post_id}, ctx.token(apelido))
                    compartilhamentos += 1
                except ErroApi as erro:
                    if erro.status != 409:
                        raise
            else:
                _, criado = publicar(ctx, apelido, comentario, compartilhada=post_id)
                compartilhamentos += criado
    print(f"  publicações novas: {novas} (de {len(d.TIMELINE)})")
    print(f"  comentários novos: {comentarios} | compartilhamentos novos: {compartilhamentos} | curtidas aplicadas: {curtidas}")


if __name__ == "__main__":
    main()
