# Popular o banco do deploy (dados de demonstração)

Scripts em Python que criam dados fictícios para as funcionalidades novas do Vértice:
**Crescimento/Dashboard**, **Timeline** e **Comunidades**, além das contas que elas usam.

Tudo é feito **pela API** do backend publicado: os dados passam pelas mesmas validações, regras de
acesso e criptografia (RNF02) dos usuários reais. Por isso não é preciso acesso direto ao banco nem
à chave `VERTICE_ENCRYPTION_KEY`.

## Antes de rodar

- O backend publicado precisa ter as funcionalidades (Crescimento, Timeline e Comunidades). As seis
  comunidades são criadas pelo próprio backend ao iniciar.
- Python 3.9 ou mais novo. Não há dependências para instalar.
- Escolha uma **senha forte para as contas de demonstração** (mínimo de 8 caracteres, com letra
  maiúscula, número e símbolo). Ela não fica no código: é passada na hora.

## Como rodar

Pelo terminal, na pasta do backend (`backend-PI-main`). Primeiro as contas de demonstração (uma
vez), depois as funcionalidades de uma vez (ordem: Crescimento → Timeline → Comunidades):

```powershell
python deploy/popular/contas.py
python deploy/popular/popular_tudo.py
```

Cada script pergunta a **URL do backend publicado** e as **senhas** (sem mostrá-las na tela). Para
não digitar de novo a cada script, defina antes, na mesma janela do terminal:

```powershell
$env:VERTICE_API_URL = "https://SEU-BACKEND"
$env:VERTICE_ADMIN_PASSWORD = "senha do admin"
$env:VERTICE_DEMO_PASSWORD = "senha das contas de demonstração"
```

`popular_tudo.py` não cria contas: ele usa as que `contas.py` criou e avisa se elas não existirem.

Ou um script por vez (cada um aceita os mesmos parâmetros):

```powershell
python deploy/popular/contas.py --api https://SEU-BACKEND --admin-senha "..." --senha-demo "..."
python deploy/popular/crescimento.py --api https://SEU-BACKEND --admin-senha "..." --senha-demo "..."
python deploy/popular/timeline.py --api https://SEU-BACKEND --admin-senha "..." --senha-demo "..."
python deploy/popular/comunidades.py --api https://SEU-BACKEND --admin-senha "..." --senha-demo "..."
```

| Parâmetro | Variável de ambiente | Padrão |
|---|---|---|
| `--api` | `VERTICE_API_URL` | (perguntado no terminal) |
| `--admin-email` | `VERTICE_ADMIN_EMAIL` | `admin@projetopi.com` |
| `--admin-senha` | `VERTICE_ADMIN_PASSWORD` | (perguntado no terminal) |
| `--senha-demo` | `VERTICE_DEMO_PASSWORD` | (perguntado no terminal) |
| `--dominio` | `VERTICE_DEMO_DOMAIN` | `demo.vertice.local` |
| `--sim` | | pula a confirmação para servidor remoto |

Para um servidor que não é `localhost`, os scripts pedem para digitar **SIM** antes de gravar.
Servidores gratuitos (como o Render) "dormem": os scripts tentam de novo quando o servidor demora
para acordar.

**Pode rodar mais de uma vez:** nada é duplicado. Contas existentes são puladas, os meses do
Crescimento são regravados (PUT), e publicações, comentários e mensagens iguais do mesmo autor não
são enviados de novo.

## O que é criado

| Script | Conteúdo |
|---|---|
| `contas.py` | 20 startups (12 em Pernambuco, em várias distâncias de Recife, e 8 em SP, RJ, MG, RS, PR, AM, CE e DF) e 27 investidores, um por capital. Os investidores pedem conexão às startups de Agritech de PE, para o Matching delas ter pedidos. |
| `crescimento.py` | Aba Crescimento de 17 startups: 10 com faturamento (6 a 9 meses de receita, custos, despesas, caixa, captações e dívidas) e 7 sem faturamento (indicadores de tração, marco e fôlego financeiro). Os meses são relativos à data de hoje. |
| `timeline.py` | 12 publicações com curtidas, comentários e compartilhamentos (simples e com comentário). |
| `comunidades.py` | Membros nas 6 comunidades e 23 mensagens em grupo (mensagens, notícias, iniciativas e movimentos internos). |

Os textos e nomes estão em `dados_demo.py`; edite lá para mudar o conteúdo.

## Contas de demonstração

- E-mail: `<apelido>@<domínio>`. Exemplos: `irrigafacil@demo.vertice.local` (startup) e
  `invpe@demo.vertice.local` (investidor de Recife; o apelido é `inv` + a sigla do estado).
- Senha: a que foi passada em `--senha-demo`.
- O domínio `.local` não recebe e-mails. Todos os nomes e empresas são fictícios.

## Observações

- A aba Crescimento informa que os dados **não são verificados**; os números daqui são inventados.
- Para apagar os dados de demonstração, suspenda ou exclua as contas `@<domínio>` pelo painel do
  administrador. Contas suspensas somem do matching, da Timeline e das Comunidades.
