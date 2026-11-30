"""Dados fictícios de demonstração do Vértice (deploy).

Nomes, empresas e textos são inventados. E-mails usam o domínio configurado (padrão
demo.vertice.local, que não recebe e-mails) e sites usam .example. O apelido de cada conta vira
a parte antes do @ do e-mail.
"""

# --------------------------------------------------------------------------------------------- startups
# apelido, nome, cidade, UF, segmento, estágio, ticket mín., ticket máx., ano, resumo, problema, diferencial
STARTUPS = [
    # Pernambuco (várias distâncias de Recife, para o raio e o passaporte)
    ("irrigafacil", "IrrigaFácil", "Recife", "PE", "Agritech / Agronegócio", "Operação", 30000, 90000, "2021",
     "Sensores de umidade e app que dizem ao pequeno produtor quando e quanto irrigar.",
     "Pequenos produtores desperdiçam água e perdem safra por irrigar no escuro.",
     "Kit de sensores de baixo custo com alertas por WhatsApp."),
    ("canamais", "CanaMais", "Jaboatão dos Guararapes", "PE", "Agritech / Agronegócio", "Operação", 40000, 100000, "2020",
     "Monitoramento por satélite de canaviais para usinas e fornecedores da Zona da Mata.",
     "Falhas de plantio e pragas só são vistas tarde demais no canavial.",
     "Modelos treinados com imagens da Zona da Mata pernambucana."),
    ("olindagro", "OlindAgro", "Olinda", "PE", "Agritech / Agronegócio", "Operação", 25000, 60000, "2022",
     "Marketplace que liga hortas urbanas e periurbanas a restaurantes da Região Metropolitana.",
     "Hortas pequenas não conseguem vender com regularidade para restaurantes.",
     "Logística compartilhada de entregas no mesmo dia."),
    ("vitoriafrutas", "Vitória Frutas", "Vitória de Santo Antão", "PE", "Agritech / Agronegócio", "Operação", 30000, 80000, "2019",
     "Rastreabilidade de frutas da agricultura familiar do QR code à prateleira.",
     "Supermercados exigem rastreabilidade que o pequeno produtor não tem como provar.",
     "Etiqueta com QR code e app offline para o campo."),
    ("agrestedigital", "Agreste Digital", "Caruaru", "PE", "Agritech / Agronegócio", "Operação", 50000, 100000, "2020",
     "Gestão de rebanho leiteiro pelo celular para produtores do Agreste.",
     "Produtores de leite controlam o rebanho em cadernos e perdem produtividade.",
     "Funciona sem internet e sincroniza quando o sinal volta."),
    ("leitedoagreste", "Leite do Agreste", "Garanhuns", "PE", "Agritech / Agronegócio", "Operação", 25000, 70000, "2021",
     "Cooperativa digital que negocia leite e insumos em nome de pequenos produtores.",
     "Produtor isolado vende barato e compra insumo caro.",
     "Compra coletiva e contrato de venda direto com laticínios."),
    ("sertaoverde", "Sertão Verde", "Arcoverde", "PE", "Agritech / Agronegócio", "Operação", 30000, 90000, "2022",
     "Cisternas inteligentes com monitoramento do nível de água para o Sertão.",
     "Famílias do Sertão não sabem quanto dura a água armazenada.",
     "Medidor solar com previsão de consumo."),
    ("vinhosdovale", "Vinhos do Vale", "Petrolina", "PE", "Agritech / Agronegócio", "Operação", 50000, 100000, "2018",
     "Agricultura de precisão para uva e manga irrigadas no Vale do São Francisco.",
     "Exportadores precisam provar qualidade e uso eficiente de água.",
     "Painel de produtividade por talhão integrado às certificações de exportação."),
    ("portopay", "Porto Pay", "Recife", "PE", "Fintech", "Escala", 200000, 800000, "2017",
     "Conta digital e maquininha para comerciantes de feiras e mercados públicos.",
     "Feirantes perdem vendas por não aceitar cartão e Pix com facilidade.",
     "Taxa única e recebimento no mesmo dia."),
    ("saudedamata", "Saúde da Mata", "Paulista", "PE", "Healthtech", "Ideação", 50000, 150000, "2024",
     "Teleconsulta para postos de saúde de municípios da Zona da Mata.",
     "Faltam especialistas nos municípios pequenos.",
     "Agenda integrada ao posto e atendimento por vídeo leve."),
    ("eduagreste", "EduAgreste", "Caruaru", "PE", "Edtech", "Operação", 30000, 120000, "2021",
     "Plataforma de reforço escolar com aulas offline para escolas do interior.",
     "Alunos do interior têm pouca internet e pouco reforço.",
     "Conteúdo baixado uma vez e usado sem conexão."),
    ("logsertao", "LogSertão", "Serra Talhada", "PE", "Logtech / Logística", "Operação", 80000, 250000, "2020",
     "Rotas compartilhadas de entrega entre cidades do Sertão do Pajeú.",
     "Fretes no interior saem caros e demorados.",
     "Consolidação de cargas de vários comerciantes na mesma rota."),
    # outros estados
    ("contafacil", "ContaFácil", "São Paulo", "SP", "Fintech", "Escala", 300000, 1500000, "2016",
     "Contabilidade automatizada para MEIs e pequenas empresas.",
     "Pequenos negócios gastam horas por mês com guias e impostos.",
     "Integração direta com bancos e emissão automática de guias."),
    ("vidamais", "VidaMais Saúde", "Rio de Janeiro", "RJ", "Healthtech", "Operação", 150000, 500000, "2019",
     "Acompanhamento remoto de pacientes crônicos com enfermagem digital.",
     "Pacientes com hipertensão e diabetes abandonam o tratamento entre consultas.",
     "Equipe de enfermagem por mensagem e alertas para o médico."),
    ("aprendaja", "AprendaJá", "Belo Horizonte", "MG", "Edtech", "Operação", 100000, 400000, "2020",
     "Trilhas de qualificação profissional curtas, pelo celular.",
     "Quem trabalha não tem tempo para cursos longos.",
     "Aulas de 5 minutos com certificado reconhecido por empresas parceiras."),
    ("graosdosul", "Grãos do Sul", "Porto Alegre", "RS", "Agritech / Agronegócio", "Operação", 60000, 200000, "2019",
     "Previsão de safra de soja e milho para cooperativas gaúchas.",
     "Cooperativas negociam a safra sem saber quanto vão colher.",
     "Modelo climático regional com dados de sensores das cooperativas."),
    ("rotalivre", "RotaLivre", "Curitiba", "PR", "Logtech / Logística", "Escala", 250000, 900000, "2018",
     "Roteirização de entregas urbanas para varejistas médios.",
     "Entregas atrasam e custam caro por rotas mal planejadas.",
     "Otimização em tempo real com o trânsito e janelas de entrega."),
    ("florestaviva", "Floresta Viva", "Manaus", "AM", "Cleantech / Sustentabilidade", "Ideação", 40000, 150000, "2024",
     "Rastreamento de cadeias de produtos da floresta em pé, como açaí e castanha.",
     "Compradores não conseguem provar a origem sustentável.",
     "Registro na comunidade com foto georreferenciada."),
    ("cearadados", "Ceará Dados", "Fortaleza", "CE", "Inteligência Artificial", "Operação", 80000, 300000, "2021",
     "Atendimento automático com IA para clínicas e escritórios.",
     "Pequenas empresas perdem clientes por não responder rápido.",
     "Assistente treinado com as perguntas reais de cada negócio."),
    ("cidadeagil", "Cidade Ágil", "Brasília", "DF", "Govtech", "Ideação", 50000, 200000, "2023",
     "Ouvidoria digital para prefeituras pequenas.",
     "Pedidos do cidadão se perdem em papel e telefone.",
     "Implantação em um dia e painel aberto de prazos."),
]

# --------------------------------------------------------------------------------------- investidores
# Um por capital. apelido = "inv" + UF minúscula. Todos com Agritech e um segundo segmento.
INVESTIDORES = [
    ("AC", "Rio Branco", "Raimundo Moura"), ("AL", "Maceió", "Luana Cavalcante"), ("AP", "Macapá", "Tiago Ramos"),
    ("AM", "Manaus", "Iara Bentes"), ("BA", "Salvador", "Caio Sampaio"), ("CE", "Fortaleza", "Lívia Holanda"),
    ("DF", "Brasília", "Renato Siqueira"), ("ES", "Vitória", "Paula Coutinho"), ("GO", "Goiânia", "Márcio Teixeira"),
    ("MA", "São Luís", "Beatriz Mendes"), ("MT", "Cuiabá", "Diego Fontes"), ("MS", "Campo Grande", "Helena Prado"),
    ("MG", "Belo Horizonte", "Otávio Andrade"), ("PA", "Belém", "Clara Monteiro"), ("PB", "João Pessoa", "Felipe Brito"),
    ("PR", "Curitiba", "Mariana Kowalski"), ("PE", "Recife", "Bruno Carvalho"), ("PI", "Teresina", "Sofia Nunes"),
    ("RJ", "Rio de Janeiro", "Gustavo Pires"), ("RN", "Natal", "Camila Alves"), ("RS", "Porto Alegre", "Eduardo Weber"),
    ("RO", "Porto Velho", "Larissa Costa"), ("RR", "Boa Vista", "Igor Martins"), ("SC", "Florianópolis", "Vanessa Schmidt"),
    ("SP", "São Paulo", "Rafael Moreira"), ("SE", "Aracaju", "Natália Franco"), ("TO", "Palmas", "André Lacerda"),
]
SEGUNDO_SEGMENTO = ["Fintech", "Healthtech", "Edtech", "Logtech / Logística"]


def apelido_investidor(uf):
    return "inv" + uf.lower()


# ------------------------------------------------------------------------------------------ crescimento
# Com faturamento: a receita parte de "receita" (há N meses) e cresce "crescimento" ao mês, com
# variações de "ondas"; custos diretos = "custo" x receita; despesas sobem "despesa_passo" ao mês.
# "eventos": {meses_atras: ("captacao"|"divida", valor, comentário)}; "comentarios": {meses_atras: texto}.
CRESCIMENTO_COM = {
    "irrigafacil": dict(criterio="RECEBIDA", meses=9, receita=28000, crescimento=0.09, custo=0.30, despesa=52000,
                        despesa_passo=1500, caixa=380000,
                        eventos={4: ("captacao", 250000, "Rodada anjo com investidores do Recife.")},
                        comentarios={1: "Recorde: 140 produtores ativos e churn abaixo de 2%."}),
    "canamais": dict(criterio="FATURADA", meses=8, receita=55000, crescimento=0.06, custo=0.25, despesa=70000,
                     despesa_passo=1200, caixa=520000,
                     eventos={3: ("divida", 150000, "Linha de crédito para comprar imagens de satélite.")},
                     comentarios={2: "Dois novos contratos com usinas da Zona da Mata."}),
    "vitoriafrutas": dict(criterio="FATURADA", meses=6, receita=18000, crescimento=0.11, custo=0.35, despesa=34000,
                          despesa_passo=800, caixa=190000, eventos={}, comentarios={1: "Entramos em mais duas redes de supermercados."}),
    "agrestedigital": dict(criterio="RECEBIDA", meses=7, receita=31000, crescimento=0.07, custo=0.28, despesa=45000,
                           despesa_passo=1000, caixa=260000, eventos={}, comentarios={}),
    "vinhosdovale": dict(criterio="FATURADA", meses=9, receita=72000, crescimento=0.05, custo=0.30, despesa=80000,
                         despesa_passo=1000, caixa=640000,
                         eventos={6: ("captacao", 400000, "Seed com fundo do Vale do São Francisco.")},
                         comentarios={1: "Safra de exportação com 100% dos talhões monitorados."}),
    "portopay": dict(criterio="RECEBIDA", meses=9, receita=180000, crescimento=0.08, custo=0.40, despesa=150000,
                     despesa_passo=4000, caixa=1800000, eventos={5: ("captacao", 2000000, "Série A concluída.")},
                     comentarios={1: "50 mil comerciantes ativos."}),
    "eduagreste": dict(criterio="RECEBIDA", meses=6, receita=22000, crescimento=0.06, custo=0.20, despesa=38000,
                       despesa_passo=500, caixa=210000, eventos={}, comentarios={2: "Contrato com mais 12 escolas municipais."}),
    "contafacil": dict(criterio="RECEBIDA", meses=9, receita=410000, crescimento=0.05, custo=0.22, despesa=330000,
                       despesa_passo=5000, caixa=3200000, eventos={}, comentarios={}),
    "vidamais": dict(criterio="FATURADA", meses=8, receita=95000, crescimento=0.07, custo=0.45, despesa=90000,
                     despesa_passo=2000, caixa=900000, eventos={2: ("divida", 300000, "Financiamento para ampliar a equipe de enfermagem.")},
                     comentarios={}),
    "rotalivre": dict(criterio="FATURADA", meses=9, receita=260000, crescimento=0.04, custo=0.30, despesa=210000,
                      despesa_passo=3000, caixa=2100000, eventos={}, comentarios={1: "Expansão para Joinville e Londrina."}),
}
ONDAS = [1.0, 1.03, 0.96, 1.02, 0.99, 1.04, 0.98, 1.01, 1.0]

# Sem faturamento: indicadores (nome, valores do mais antigo ao mais recente), marco, progresso e gastos.
CRESCIMENTO_SEM = {
    "olindagro": dict(modelo="MARKETPLACE", marco="Primeiro restaurante pagante", prazo=2,
                      indicadores=[("Vendedores cadastrados", [8, 14, 21, 30, 38]), ("Compradores cadastrados", [3, 5, 9, 12, 17])],
                      progresso=[10, 30, 45, 70, 85], gastos=[9000, 10000, 11000, 12500, 13000], caixa=95000,
                      eventos={}, comentarios={1: "Piloto com 17 restaurantes em Olinda e Recife."}),
    "leitedoagreste": dict(modelo="B2B", marco="Concluir os pilotos", prazo=1,
                           indicadores=[("Pilotos ativos", [1, 2, 2, 3, 4, 4]), ("Cartas de intenção (LOIs)", [0, 1, 2, 2, 3, 5])],
                           progresso=[10, 25, 40, 55, 75, 90], gastos=[12000, 12500, 13000, 14000, 14500, 15000], caixa=140000,
                           eventos={3: ("captacao", 80000, "Aporte de programa estadual de inovação.")}, comentarios={}),
    "sertaoverde": dict(modelo="B2C", marco="Lançar o MVP", prazo=0,
                        indicadores=[("Lista de espera", [120, 300, 560, 900]), ("Famílias no piloto", [5, 12, 25, 40])],
                        progresso=[30, 60, 85, 100], gastos=[7000, 8000, 9500, 11000], caixa=70000,
                        eventos={}, comentarios={1: "MVP lançado: 40 famílias de Arcoverde usando o medidor."}),
    "saudedamata": dict(modelo="B2B2C", marco="Primeiro município contratante", prazo=3,
                        indicadores=[("Municípios em piloto", [1, 1, 2, 3]), ("Consultas realizadas", [40, 95, 180, 310])],
                        progresso=[15, 30, 45, 60], gastos=[15000, 16000, 17500, 18000], caixa=160000,
                        eventos={}, comentarios={}),
    "logsertao": dict(modelo="B2B", marco="Conquistar o primeiro cliente pagante", prazo=1,
                      indicadores=[("Pilotos ativos", [2, 3, 5, 6, 8]), ("Entregas no piloto", [60, 140, 260, 410, 600])],
                      progresso=[20, 40, 60, 80, 95], gastos=[18000, 19000, 21000, 22000, 23000], caixa=210000,
                      eventos={}, comentarios={1: "Cinco transportadoras do Pajeú já usam as rotas compartilhadas."}),
    "florestaviva": dict(modelo="B2B", marco="Lançar o MVP", prazo=2,
                         indicadores=[("Comunidades parceiras", [1, 2, 4]), ("Lotes rastreados", [5, 18, 42])],
                         progresso=[20, 45, 65], gastos=[8000, 9000, 10000], caixa=85000, eventos={}, comentarios={}),
    "cidadeagil": dict(modelo="B2B", marco="Concluir os pilotos", prazo=2,
                       indicadores=[("Prefeituras em piloto", [1, 2, 3]), ("Pedidos registrados", [120, 340, 700])],
                       progresso=[25, 50, 70], gastos=[14000, 15000, 15500], caixa=130000, eventos={}, comentarios={}),
}

# ---------------------------------------------------------------------------------------- timeline
# (autor, texto, curtidas, comentários [(autor, texto)], compartilhamentos [(autor, texto ou None)])
TIMELINE = [
    ("irrigafacil", "Batemos 140 produtores usando o IrrigaFácil no Agreste e na Zona da Mata. Economia média de água: 31%! 💧",
     ["invpe", "invpb", "canamais", "invsp", "agrestedigital"],
     [("invpe", "Resultado excelente! Qual o custo do kit para o produtor hoje?"),
      ("irrigafacil", "Hoje sai por R$ 390 e estamos testando aluguel mensal.")],
     [("invpb", "Ótimo exemplo de tecnologia acessível para o pequeno produtor.")]),
    ("invsp", "Estou montando uma tese para agritechs do Nordeste em estágio de operação. Quem estiver captando entre R$ 50 mil e R$ 300 mil, me chame por aqui.",
     ["canamais", "vinhosdovale", "irrigafacil"], [("vinhosdovale", "Rafael, a Vinhos do Vale está abrindo rodada em breve. Vou te mandar uma mensagem.")], []),
    ("canamais", "Fechamos contrato com mais duas usinas da Zona da Mata. Agora são 38 mil hectares monitorados por satélite.",
     ["invpe", "inval", "irrigafacil"], [], [("invpe", None)]),
    ("portopay", "50 mil comerciantes ativos! Começamos nas feiras de Recife e hoje estamos em 9 estados. Obrigado a cada feirante que acreditou na gente.",
     ["invpe", "invsp", "contafacil", "invrj", "invba", "invce"], [("contafacil", "Parabéns, time! Feira é um mercado gigante e pouco atendido.")], [("invba", None)]),
    ("invrs", "Dica para quem vai fazer pitch: mostre o custo de aquisição de cliente e quanto tempo leva para ele se pagar. É a primeira coisa que olho.",
     ["graosdosul", "rotalivre", "eduagreste", "invsc"], [("eduagreste", "Ótima dica! Vamos incluir no nosso deck."), ("invsc", "Concordo, e o churn junto.")], []),
    ("sertaoverde", "MVP no ar! 40 famílias de Arcoverde já acompanham o nível das cisternas pelo celular. Próximo passo: 200 famílias até o fim do semestre.",
     ["invpe", "invpb", "leitedoagreste"], [("invpb", "Que projeto bonito. Tem dados de economia de água?")], []),
    ("vidamais", "Publicamos nosso estudo: pacientes acompanhados pela enfermagem digital tiveram 27% menos internações em 6 meses.",
     ["invrj", "invsp", "saudedamata", "invmg"], [("saudedamata", "Referência para nós! Podemos conversar sobre o modelo com as prefeituras?")], [("saudedamata", "Leitura obrigatória para quem trabalha com saúde pública.")]),
    ("invce", "Fortaleza está fervendo de startups de IA aplicada. Semana que vem estarei no evento de inovação do Porto Digital, em Recife. Quem vai?",
     ["cearadados", "invpe", "irrigafacil"], [("cearadados", "Estaremos lá com um estande!")], []),
    ("rotalivre", "Expandimos para Joinville e Londrina. Roteirização em tempo real chegando a mais 300 varejistas.", ["invpr", "invsc", "invsp"], [], []),
    ("florestaviva", "Primeiros 42 lotes de açaí rastreados da comunidade até o comprador, com foto e geolocalização. A floresta em pé vale mais.",
     ["invam", "invpa", "invrr", "invap"], [("invam", "Projeto essencial para a região. Me chama para conversar.")], [("invpa", None)]),
    ("eduagreste", "12 novas escolas municipais do Agreste usando nossas aulas offline. Internet ruim não pode ser barreira para aprender.",
     ["invpe", "aprendaja", "invmg"], [("aprendaja", "Que bom ver edtechs focadas no interior!")], []),
    ("cidadeagil", "Nossa ouvidoria digital entrou em piloto em três prefeituras do Entorno do DF. Prazos de resposta caíram pela metade.", ["invdf", "invgo"], [], []),
]

# --------------------------------------------------------------------------------------- comunidades
# slug -> (membros, mensagens [(autor, categoria, texto)]). Categorias: MENSAGEM, NOTICIA, INICIATIVA, MOVIMENTO.
COMUNIDADES = {
    "captacao": (
        ["irrigafacil", "canamais", "vinhosdovale", "portopay", "invpe", "invsp", "invrs", "invpb"],
        [("invsp", "NOTICIA", "A Finep abriu edital de subvenção para agritechs, com inscrições até o fim do mês."),
         ("canamais", "MENSAGEM", "Alguém já usou SAFE em rodada anjo no Brasil? Vale a pena ou é melhor mútuo conversível?"),
         ("invrs", "MENSAGEM", "Mútuo conversível ainda é o mais comum por aqui e mais simples juridicamente."),
         ("portopay", "MOVIMENTO", "Concluímos nossa Série A. Obrigado à comunidade pelas dicas no processo!"),
         ("invpe", "INICIATIVA", "Vou organizar uma rodada de pitches de agritechs no Recife no mês que vem. Interessados, respondam aqui.")]),
    "impacto-esg": (
        ["florestaviva", "sertaoverde", "irrigafacil", "invam", "invpa", "invba"],
        [("florestaviva", "INICIATIVA", "Estamos buscando comunidades ribeirinhas para o próximo piloto de rastreabilidade."),
         ("invam", "NOTICIA", "Novo fundo de bioeconomia da Amazônia aberto para startups em estágio inicial."),
         ("sertaoverde", "MENSAGEM", "Como vocês medem impacto social de forma simples para mostrar aos investidores?"),
         ("invba", "MENSAGEM", "Comecem com poucos indicadores e meçam todo mês. Consistência vale mais que complexidade.")]),
    "ia-dados": (
        ["cearadados", "vidamais", "canamais", "invce", "invsp"],
        [("cearadados", "NOTICIA", "Lançamos uma versão do nosso assistente que roda com modelos menores e custa 60% menos."),
         ("vidamais", "MENSAGEM", "Alguém aqui já passou por avaliação de LGPD para dados de saúde com IA?"),
         ("invce", "MENSAGEM", "Vale olhar a comunidade de Cibersegurança & LGPD, tem gente muito boa por lá.")]),
    "ciberseguranca": (
        ["vidamais", "contafacil", "cidadeagil", "invdf", "invrj"],
        [("contafacil", "INICIATIVA", "Abrimos nosso programa de recompensa por falhas (bug bounty). Detalhes no nosso perfil."),
         ("invdf", "NOTICIA", "A ANPD publicou guia novo sobre incidentes de segurança para pequenas empresas."),
         ("vidamais", "MENSAGEM", "Ótimo, estamos revisando nosso plano de resposta a incidentes justamente agora.")]),
    "desenvolvimento": (
        ["rotalivre", "eduagreste", "aprendaja", "logsertao", "invpr"],
        [("rotalivre", "MENSAGEM", "Migramos o roteirizador para filas de mensagens e o tempo de resposta caiu 70%."),
         ("eduagreste", "MENSAGEM", "Quais ferramentas vocês usam para app que funciona offline e sincroniza depois?"),
         ("logsertao", "MENSAGEM", "Usamos banco local no celular com fila de sincronização. Posso mostrar como fizemos."),
         ("aprendaja", "MOVIMENTO", "Estamos contratando duas pessoas desenvolvedoras front-end em BH (remoto possível).")]),
    "ecossistema": (
        ["irrigafacil", "portopay", "cearadados", "saudedamata", "invpe", "invce", "invpb"],
        [("invpe", "NOTICIA", "Inscrições abertas para o programa de aceleração do Porto Digital."),
         ("saudedamata", "MOVIMENTO", "Fomos selecionados para o programa de inovação em saúde do estado!"),
         ("cearadados", "INICIATIVA", "Vamos levar 20 startups do Ceará para um encontro com investidores no Recife. Quem quiser se juntar, avise."),
         ("irrigafacil", "MENSAGEM", "Contem com a gente! Podemos ajudar com o espaço no Recife.")]),
}
