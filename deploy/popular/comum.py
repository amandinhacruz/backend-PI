"""Peças comuns dos scripts que populam o banco do deploy pela API do backend.

Tudo passa pelos mesmos endpoints que o front usa: validações, regras de acesso e criptografia
(RNF02) valem para os dados de demonstração exatamente como valem para usuários reais.

Configuração (parâmetro ou variável de ambiente):
    --api            VERTICE_API_URL          URL do backend (ex.: https://vertice-api.onrender.com)
    --admin-email    VERTICE_ADMIN_EMAIL      e-mail do administrador (padrão: admin@projetopi.com)
    --admin-senha    VERTICE_ADMIN_PASSWORD   senha do administrador (obrigatória)
    --senha-demo     VERTICE_DEMO_PASSWORD    senha das contas de demonstração (obrigatória, sem padrão)
    --dominio        VERTICE_DEMO_DOMAIN      domínio dos e-mails de demonstração (padrão: demo.vertice.local)
    --sim                                     não pergunta antes de gravar num servidor que não é local

O que não for informado é perguntado no terminal (as senhas sem aparecer na tela).

Sem dependências externas: só a biblioteca padrão do Python 3.9+.
"""
import argparse
import datetime as dt
import getpass
import json
import os
import re
import sys
import time
import unicodedata
import urllib.error
import urllib.parse
import urllib.request

# Saída em UTF-8 também no terminal do Windows.
for _saida in (sys.stdout, sys.stderr):
    try:
        _saida.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass


class ErroApi(RuntimeError):
    def __init__(self, metodo, caminho, status, texto):
        super().__init__(f"{metodo} {caminho} -> HTTP {status}: {texto[:300]}")
        self.status = status
        self.texto = texto


class Api:
    """Cliente HTTP mínimo, com novas tentativas em falhas de rede ou HTTP 5xx (servidor acordando)."""

    def __init__(self, base, tentativas=4):
        self.base = base.rstrip("/")
        self.tentativas = tentativas

    def chamar(self, metodo, caminho, corpo=None, token=None, esperado=(200, 201, 204)):
        dados = None if corpo is None else json.dumps(corpo, ensure_ascii=False).encode("utf-8")
        for tentativa in range(1, self.tentativas + 1):
            req = urllib.request.Request(self.base + caminho, data=dados, method=metodo)
            req.add_header("Content-Type", "application/json; charset=utf-8")
            if token:
                req.add_header("Authorization", "Bearer " + token)
            try:
                with urllib.request.urlopen(req, timeout=90) as resp:
                    texto, status = resp.read().decode("utf-8"), resp.status
            except urllib.error.HTTPError as erro:
                texto, status = erro.read().decode("utf-8", "replace"), erro.code
            except (urllib.error.URLError, TimeoutError) as erro:
                if tentativa == self.tentativas:
                    raise ErroApi(metodo, caminho, 0, str(erro)) from erro
                time.sleep(3 * tentativa)
                continue
            if status >= 500 and tentativa < self.tentativas:
                time.sleep(3 * tentativa)
                continue
            if status not in esperado:
                raise ErroApi(metodo, caminho, status, texto)
            return json.loads(texto) if texto else None
        raise RuntimeError("inalcançável")

    def get(self, caminho, token=None):
        return self.chamar("GET", caminho, token=token)

    def post(self, caminho, corpo=None, token=None, esperado=(200, 201, 204)):
        return self.chamar("POST", caminho, corpo, token, esperado)

    def put(self, caminho, corpo=None, token=None):
        return self.chamar("PUT", caminho, corpo, token)


class Contexto:
    """Configuração da execução + sessões já abertas (um login por conta)."""

    def __init__(self, args):
        self.api = Api(args.api)
        self.admin_email = args.admin_email
        self.admin_senha = args.admin_senha
        self.senha = args.senha_demo
        self.dominio = args.dominio
        self._tokens = {}
        self._perfis = {}

    def email(self, apelido):
        return f"{apelido}@{self.dominio}"

    def admin(self):
        if "admin" not in self._tokens:
            self._tokens["admin"] = self.api.post("/auth/login", {"email": self.admin_email, "password": self.admin_senha})["token"]
        return self._tokens["admin"]

    def token(self, apelido):
        if apelido not in self._tokens:
            resposta = self.api.post("/auth/login", {"email": self.email(apelido), "password": self.senha})
            self._tokens[apelido] = resposta["token"]
        return self._tokens[apelido]

    def existe(self, apelido):
        try:
            self.token(apelido)
            return True
        except ErroApi as erro:
            if erro.status in (400, 401, 403, 404):
                return False
            raise

    def perfil(self, apelido):
        """GET /perfil da conta (userId, id do perfil, nome...)."""
        if apelido not in self._perfis:
            proprio = self.api.get("/perfil", self.token(apelido))
            self._perfis[apelido] = proprio.get("startup") or proprio.get("investor")
        return self._perfis[apelido]


def argumentos(descricao):
    parser = argparse.ArgumentParser(description=descricao, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--api", default=os.environ.get("VERTICE_API_URL"), help="URL do backend")
    parser.add_argument("--admin-email", default=os.environ.get("VERTICE_ADMIN_EMAIL", "admin@projetopi.com"))
    parser.add_argument("--admin-senha", default=os.environ.get("VERTICE_ADMIN_PASSWORD"))
    parser.add_argument("--senha-demo", default=os.environ.get("VERTICE_DEMO_PASSWORD"),
                        help="senha das contas de demonstração (mín. 8 caracteres, com maiúscula, número e símbolo)")
    parser.add_argument("--dominio", default=os.environ.get("VERTICE_DEMO_DOMAIN", "demo.vertice.local"))
    parser.add_argument("--sim", action="store_true", help="não pedir confirmação para servidor remoto")
    args = parser.parse_args()
    perguntas = (("api", "VERTICE_API_URL", "URL do backend (ex.: https://vertice-api.onrender.com): ", False),
                 ("admin_senha", "VERTICE_ADMIN_PASSWORD", f"Senha do admin ({args.admin_email}): ", True),
                 ("senha_demo", "VERTICE_DEMO_PASSWORD", "Senha das contas de demonstração: ", True))
    for campo, variavel, pergunta, secreta in perguntas:
        if getattr(args, campo):
            continue
        if not sys.stdin.isatty():
            parser.error(f"informe --{campo.replace('_', '-')} ou a variável {variavel}")
        try:
            valor = (getpass.getpass(pergunta) if secreta else input(pergunta)).strip()
        except (EOFError, KeyboardInterrupt):
            print()
            valor = ""
        if not valor:
            parser.error(f"informe --{campo.replace('_', '-')} ou a variável {variavel}")
        setattr(args, campo, valor)
        # Guarda só neste processo, para os passos seguintes (popular_tudo.py) não perguntarem de novo.
        os.environ[variavel] = valor
    return args


def confirmar_destino(args):
    """Pede confirmação antes de gravar num servidor que não é da própria máquina."""
    host = urllib.parse.urlparse(args.api).hostname or ""
    local = host in ("localhost", "127.0.0.1", "::1") or host.endswith(".localhost")
    if local or args.sim:
        return
    print(f"Vai gravar dados de demonstração em {args.api}.")
    if input("Digite SIM para continuar: ").strip().upper() != "SIM":
        sys.exit("Cancelado.")


def preparar(descricao):
    args = argumentos(descricao)
    confirmar_destino(args)
    ctx = Contexto(args)
    ctx.admin()  # falha cedo se a URL ou a senha do admin estiverem erradas
    return ctx


def slug(texto):
    sem_acento = unicodedata.normalize("NFD", texto).encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]+", "", sem_acento.lower())


def mes(n, hoje=None):
    """'AAAA-MM' de n meses atrás (1 = mês passado; negativo = meses à frente)."""
    base = (hoje or dt.date.today()).replace(day=1)
    total = base.year * 12 + (base.month - 1) - n
    return f"{total // 12}-{total % 12 + 1:02d}"
