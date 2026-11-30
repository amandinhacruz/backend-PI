"""Roda na ordem: Crescimento -> Timeline -> Comunidades.

    python deploy/popular/popular_tudo.py --api https://SEU-BACKEND --admin-senha ... --senha-demo ...

Aceita os mesmos parâmetros (ou variáveis de ambiente) dos scripts separados. Pode rodar de novo:
nada é duplicado. As contas de demonstração precisam existir (crie antes com contas.py).
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import comunidades  # noqa: E402
import crescimento  # noqa: E402
import timeline  # noqa: E402
from comum import Contexto, argumentos, confirmar_destino  # noqa: E402
import dados_demo as d  # noqa: E402


def main():
    # Confirma o destino uma vez; os passos seguintes não perguntam de novo.
    args = argumentos(__doc__)
    confirmar_destino(args)
    if "--sim" not in sys.argv:
        sys.argv.append("--sim")
    ctx = Contexto(args)
    ctx.admin()  # falha cedo se a URL ou a senha do admin estiverem erradas
    if not ctx.existe(d.STARTUPS[0][0]):
        sys.exit(f"As contas de demonstração não existem em {args.api} (ou a senha das contas está errada).\n"
                 "Crie antes com: python deploy/popular/contas.py")
    for passo in (crescimento, timeline, comunidades):
        passo.main()
        print()
    print("Pronto.")


if __name__ == "__main__":
    main()
