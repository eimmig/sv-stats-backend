# Changelog

Cada linha de `[Unreleased]` é um link para a issue do Jira que a gerou (story ou subtask),
formato `- [chave](url) - título` — sem prosa, sem categoria. Escrita automaticamente por
`tools/jira_story.py` no momento em que a issue é criada (ver `docs/CI-CD.md` seção "Changelog
por serviço"). O "porquê" de cada mudança vive na issue e na mensagem de commit, não aqui.

## [Unreleased]
- Dia da aposta na dimensao de data passa a ser o dia em Brasilia (America/Sao_Paulo), nao em UTC: aposta feita depois das 21h caia no dia seguinte e sumia do filtro "Hoje"
- [SV-876](https://stakevault.atlassian.net/browse/SV-876) - Remodelagem do modelo dimensional: chave de data, duas datas e fim da agregada diaria
- [SV-877](https://stakevault.atlassian.net/browse/SV-877) - Chave de data inteira e duas datas na fato
- [SV-878](https://stakevault.atlassian.net/browse/SV-878) - Medicao do dashboard antes e depois
- [SV-879](https://stakevault.atlassian.net/browse/SV-879) - Documentacao, CHANGELOG e verificacao final

## [0.8.0] - 2026-11-16

## [0.7.0] - 2026-11-16
- [SV-860](https://stakevault.atlassian.net/browse/SV-860) - Intervalo do ROI com t de Student
- [SV-861](https://stakevault.atlassian.net/browse/SV-861) - Quantil t no intervalo do ROI
- [SV-866](https://stakevault.atlassian.net/browse/SV-866) - Rota admin para apagar o schema e o cache de uma organizacao
- [SV-867](https://stakevault.atlassian.net/browse/SV-867) - Rota DELETE e teste

## [0.6.1] - 2026-11-10

## [0.6.0] - 2026-11-10
- [SV-847](https://stakevault.atlassian.net/browse/SV-847) - Estatistica sobre a data montada em dim_date
- [SV-848](https://stakevault.atlassian.net/browse/SV-848) - Migration e teste
- [SV-849](https://stakevault.atlassian.net/browse/SV-849) - Implantacao e medicao
- [SV-858](https://stakevault.atlassian.net/browse/SV-858) - Serie mensal da tabela fato em ordem cronologica
- [SV-859](https://stakevault.atlassian.net/browse/SV-859) - ORDER BY e teste

## [0.5.2] - 2026-11-09

## [0.5.1] - 2026-11-09
- [SV-838](https://stakevault.atlassian.net/browse/SV-838) - Recalculo das somas diarias com orcamento por rodada
- [SV-839](https://stakevault.atlassian.net/browse/SV-839) - Limite por rodada, intervalo de 60 s e testes
- [SV-840](https://stakevault.atlassian.net/browse/SV-840) - Implantacao e rodada c2-500m repetida
- [SV-844](https://stakevault.atlassian.net/browse/SV-844) - Cache das dimensoes, SET de schema so quando muda e cache do schema existente
- [SV-845](https://stakevault.atlassian.net/browse/SV-845) - Implementacao e testes
- [SV-846](https://stakevault.atlassian.net/browse/SV-846) - Implantacao e carga de diagnostico repetida

## [0.5.0] - 2026-11-09

## [0.4.2] - 2026-11-09
- [SV-824](https://stakevault.atlassian.net/browse/SV-824) - Agregacoes do dashboard filtrado em paralelo
- [SV-825](https://stakevault.atlassian.net/browse/SV-825) - ConcurrentCalls, propagacao do tenant e uso no dashboard
- [SV-826](https://stakevault.atlassian.net/browse/SV-826) - Implantacao, medicao e docs
- [SV-832](https://stakevault.atlassian.net/browse/SV-832) - Somas diarias por segmento e cache do dashboard por filtro
- [SV-833](https://stakevault.atlassian.net/browse/SV-833) - Migration, recalculo, leitura agregada, agendador e cache por filtro
- [SV-834](https://stakevault.atlassian.net/browse/SV-834) - Implantacao, medicao e docs

## [0.4.1] - 2026-11-09

## [0.4.0] - 2026-11-09

## [0.3.1] - 2026-11-02
- [SV-791](https://stakevault.atlassian.net/browse/SV-791) - winRate sem apostas devolvidas no denominador
- [SV-792](https://stakevault.atlassian.net/browse/SV-792) - winRate com ganhas / (ganhas + perdidas)
- [SV-793](https://stakevault.atlassian.net/browse/SV-793) - CHANGELOG e verificacao final
- [SV-810](https://stakevault.atlassian.net/browse/SV-810) - Vantagem sobre a probabilidade implicita e intervalos de confianca em BetMetrics
- [SV-811](https://stakevault.atlassian.net/browse/SV-811) - Agregados com probabilidade implicita e somatorios do ROI
- [SV-812](https://stakevault.atlassian.net/browse/SV-812) - Intervalos de confianca e vantagem em BetMetrics
- [SV-813](https://stakevault.atlassian.net/browse/SV-813) - CHANGELOG e verificacao final
- [SV-821](https://stakevault.atlassian.net/browse/SV-821) - Serie mensal do dashboard sem filtro no cache do Redis
- [SV-822](https://stakevault.atlassian.net/browse/SV-822) - Chave da serie mensal, uso no dashboard e testes
- [SV-823](https://stakevault.atlassian.net/browse/SV-823) - Implantacao, medicao e docs

## [0.3.0] - 2026-10-06

## [0.2.1] - 2026-09-30

- Consumo tolerante a consumidores concorrentes (`feat-027`): `BetCreated` que chega depois de um `BetSettled` completa `betType`, `dateId` e times da linha do fato; dimensões gravadas com `INSERT ... ON CONFLICT DO NOTHING`; `UNIQUE (day, month, year)` em `dim_date`; testes de integração em PostgreSQL 18 e Redis 8
- [SV-671](https://stakevault.atlassian.net/browse/SV-671) - Validar SonarCloud tambem em push pra main (nao so pull_request)
- [SV-672](https://stakevault.atlassian.net/browse/SV-672) - ci.yml: push so pra main habilita os 2 steps de SonarCloud, com continue-on-error
- [SV-709](https://stakevault.atlassian.net/browse/SV-709) - Consumo tolerante a ordem e dimensoes idempotentes (+ Testcontainers PG18/Redis 8)
- [SV-710](https://stakevault.atlassian.net/browse/SV-710) - Teste que reproduz BetSettled antes de BetCreated
- [SV-711](https://stakevault.atlassian.net/browse/SV-711) - processCreated completa a linha criada por um BetSettled adiantado
- [SV-712](https://stakevault.atlassian.net/browse/SV-712) - Dimensoes e dim_date idempotentes sob concorrencia
- [SV-713](https://stakevault.atlassian.net/browse/SV-713) - Testcontainers: postgres:18-alpine e redis:8-alpine
- [SV-714](https://stakevault.atlassian.net/browse/SV-714) - CHANGELOG e verificacao final
- [SV-746](https://stakevault.atlassian.net/browse/SV-746) - Testar /actuator/health/liveness no HealthChecksTest
- [SV-747](https://stakevault.atlassian.net/browse/SV-747) - Teste de GET /actuator/health/liveness
- [SV-748](https://stakevault.atlassian.net/browse/SV-748) - CHANGELOG e verificacao final
- [SV-749](https://stakevault.atlassian.net/browse/SV-749) - Corrida entre BetCreated e BetSettled da mesma aposta em fact_bet: teste de convergencia e insercao idempotente
- [SV-750](https://stakevault.atlassian.net/browse/SV-750) - Porta FactBetRepository.insertIfAbsent (INSERT ON CONFLICT DO NOTHING)
- [SV-751](https://stakevault.atlassian.net/browse/SV-751) - ProcessBetEventService converge Created/Settled concorrentes e teste de concorrencia
- [SV-752](https://stakevault.atlassian.net/browse/SV-752) - CHANGELOG e verificacao final
- [SV-753](https://stakevault.atlassian.net/browse/SV-753) - Invalidar o cache em afterCommit e remover existsById morto das portas de dimensao
- [SV-754](https://stakevault.atlassian.net/browse/SV-754) - Remover existsById morto das 6 portas de dimensao
- [SV-755](https://stakevault.atlassian.net/browse/SV-755) - Invalidar o cache de metricas em afterCommit
- [SV-756](https://stakevault.atlassian.net/browse/SV-756) - CHANGELOG e verificacao final
- [SV-757](https://stakevault.atlassian.net/browse/SV-757) - BetEventListenerIntegrationTest: await que nao tolera a primeira leitura vazia
- [SV-758](https://stakevault.atlassian.net/browse/SV-758) - Awaitility ignora NoSuchElementException nos testes de listener
- [SV-759](https://stakevault.atlassian.net/browse/SV-759) - CHANGELOG e verificacao final

## [0.2.0] - 2026-09-24

- Remover todos os comentários restantes do código, testes e configuração (convenção de zero comentário, `docs/convencoes.md`)
- [SV-588](https://stakevault.atlassian.net/browse/SV-588) - Extrair LocalizedRuntimeException (3o harness do epic-034 da raiz)
- [SV-589](https://stakevault.atlassian.net/browse/SV-589) - Extrair LocalizedRuntimeException e migrar as 5 excecoes
- [SV-590](https://stakevault.atlassian.net/browse/SV-590) - CHANGELOG e verificacao final
- [SV-607](https://stakevault.atlassian.net/browse/SV-607) - Filtro betType (pre/live) em GET /api/v1/statistics/search
- [SV-608](https://stakevault.atlassian.net/browse/SV-608) - Filtro betType na busca, converter e testes
- [SV-609](https://stakevault.atlassian.net/browse/SV-609) - Contrato, CHANGELOG e verificacao final
- [SV-641](https://stakevault.atlassian.net/browse/SV-641) - Segmento byTeam em GET /api/v1/statistics
- [SV-642](https://stakevault.atlassian.net/browse/SV-642) - Agregacao por time com cache
- [SV-643](https://stakevault.atlassian.net/browse/SV-643) - byTeam no bundle, contrato e verificacao final

## [0.1.0] - 2026-09-23

- `feat-020` - processCreated aceita reprocessar FACT_BET ainda pending, companion de
  bets-service `feat-019` (sem story própria - fluxo direto).
- [SV-9](https://stakevault.atlassian.net/browse/SV-9) - Alinhar as chaves de projeto ao padrão do SonarCloud
- [SV-110](https://stakevault.atlassian.net/browse/SV-110) - Setup do projeto + consumidor RabbitMQ
- [SV-111](https://stakevault.atlassian.net/browse/SV-111) - Endurecer pipeline de CI antes do bootstrap (porta o padrao ja validado de bets-service)
- [SV-112](https://stakevault.atlassian.net/browse/SV-112) - Bootstrap do pom.xml e esqueleto hexagonal
- [SV-113](https://stakevault.atlassian.net/browse/SV-113) - Conexao Postgres com profiles dev/test/prod
- [SV-114](https://stakevault.atlassian.net/browse/SV-114) - Provisionamento de schema de tenant (Flyway lazy) + filtro X-Tenant-Id + rota admin X-Admin-Api-Key
- [SV-115](https://stakevault.atlassian.net/browse/SV-115) - Gate de cobertura JaCoCo 80%
- [SV-116](https://stakevault.atlassian.net/browse/SV-116) - Scaffold de i18n (MessageSource) e teste smoke
- [SV-117](https://stakevault.atlassian.net/browse/SV-117) - Health checks do Actuator
- [SV-118](https://stakevault.atlassian.net/browse/SV-118) - .env.example e logging estruturado
- [SV-119](https://stakevault.atlassian.net/browse/SV-119) - Consumidor RabbitMQ BetCreated/BetSettled (adapter/in/messaging)
- [SV-120](https://stakevault.atlassian.net/browse/SV-120) - CHANGELOG e verificacao final
- [SV-124](https://stakevault.atlassian.net/browse/SV-124) - Modelo OLAP (esquema estrela) + idempotencia
- [SV-125](https://stakevault.atlassian.net/browse/SV-125) - Migration Flyway do esquema estrela + PROCESSED_EVENT
- [SV-126](https://stakevault.atlassian.net/browse/SV-126) - Multi-tenancy do Hibernate + enforcement de X-Tenant-Id
- [SV-127](https://stakevault.atlassian.net/browse/SV-127) - Entidades JPA e persistencia (domain + adapter)
- [SV-128](https://stakevault.atlassian.net/browse/SV-128) - CHANGELOG e verificacao final
- [SV-129](https://stakevault.atlassian.net/browse/SV-129) - Consumo dos eventos - insert em BetCreated, upsert em BetSettled
- [SV-130](https://stakevault.atlassian.net/browse/SV-130) - Upsert real em FactBetRepository + resolucao de dimensoes
- [SV-131](https://stakevault.atlassian.net/browse/SV-131) - Plugar BetCreated/BetSettled no BetEventListener com idempotencia real
- [SV-132](https://stakevault.atlassian.net/browse/SV-132) - CHANGELOG e verificacao final
- [SV-133](https://stakevault.atlassian.net/browse/SV-133) - RF09 - Calculo de metricas
- [SV-134](https://stakevault.atlassian.net/browse/SV-134) - Agregacao real em FactBetRepository (overall + segmentado por sport/market/betting-house)
- [SV-135](https://stakevault.atlassian.net/browse/SV-135) - Servico de calculo de metricas (ROI, taxa de acerto) a partir do agregado
- [SV-136](https://stakevault.atlassian.net/browse/SV-136) - CHANGELOG e verificacao final
- [SV-137](https://stakevault.atlassian.net/browse/SV-137) - Cache Redis cache-aside
- [SV-138](https://stakevault.atlassian.net/browse/SV-138) - Bootstrap Redis + porta/adapter de cache (sem invalidacao ainda)
- [SV-139](https://stakevault.atlassian.net/browse/SV-139) - Agregacao mensal + orquestracao cache-aside + invalidacao no consumo do evento
- [SV-140](https://stakevault.atlassian.net/browse/SV-140) - CHANGELOG e verificacao final
- [SV-141](https://stakevault.atlassian.net/browse/SV-141) - RF11 - Endpoint GET /api/v1/statistics com filtros dinamicos
- [SV-142](https://stakevault.atlassian.net/browse/SV-142) - StatisticsFilter + agregacao filtrada em FactBetRepository/CalculateMetricsUseCase
- [SV-143](https://stakevault.atlassian.net/browse/SV-143) - Bundle de dashboard + endpoint GET /api/v1/statistics
- [SV-144](https://stakevault.atlassian.net/browse/SV-144) - CHANGELOG e verificacao final
- [SV-145](https://stakevault.atlassian.net/browse/SV-145) - Pipeline de CI (GitHub Actions + SonarCloud)
- [SV-146](https://stakevault.atlassian.net/browse/SV-146) - Confirmar pipeline real e corrigir description desatualizada
- [SV-163](https://stakevault.atlassian.net/browse/SV-163) - Porta HTTP fixa (8083)
- [SV-164](https://stakevault.atlassian.net/browse/SV-164) - server.port fixo, CHANGELOG e verificacao final
- [SV-174](https://stakevault.atlassian.net/browse/SV-174) - Corrigir aviso do compilador/IDE (RabbitMQContainer deprecado)
- [SV-175](https://stakevault.atlassian.net/browse/SV-175) - Trocar import de RabbitMQContainer, CHANGELOG e verificacao final
- [SV-268](https://stakevault.atlassian.net/browse/SV-268) - Retry de aplicacao para consumo de eventos (RabbitMQ 4.3+ nao conta nack-requeue pro x-delivery-limit)
- [SV-269](https://stakevault.atlassian.net/browse/SV-269) - Ativar retry de aplicacao no listener (spring-retry + application.yml)
- [SV-270](https://stakevault.atlassian.net/browse/SV-270) - Teste de integracao: falha transitoria esgota tentativas e morta-letra
- [SV-271](https://stakevault.atlassian.net/browse/SV-271) - Vault: registrar a mudanca de comportamento do RabbitMQ 4.3+
- [SV-272](https://stakevault.atlassian.net/browse/SV-272) - CHANGELOG e verificacao final
- [SV-280](https://stakevault.atlassian.net/browse/SV-280) - Dockerfile para imagem de producao
- [SV-281](https://stakevault.atlassian.net/browse/SV-281) - Dockerfile multi-stage + verificacao real do container contra a infra
- [SV-292](https://stakevault.atlassian.net/browse/SV-292) - Busca de estatisticas por combinacao (GET /api/v1/statistics/search)
- [SV-293](https://stakevault.atlassian.net/browse/SV-293) - Schema: DIM_TEAM + team1Id/team2Id/odd em FACT_BET
- [SV-294](https://stakevault.atlassian.net/browse/SV-294) - Consumo do evento: mapear team1/team2/odd + corrigir dateId em processSettled
- [SV-295](https://stakevault.atlassian.net/browse/SV-295) - Query layer: agregacao com avgOdd + serie ordenada para timeline
- [SV-296](https://stakevault.atlassian.net/browse/SV-296) - Calculo de decisao (domain): drawdown maximo + Indice de Sharpe simplificado
- [SV-297](https://stakevault.atlassian.net/browse/SV-297) - Endpoint GET /api/v1/statistics/search
- [SV-298](https://stakevault.atlassian.net/browse/SV-298) - CHANGELOG e verificacao final
- [SV-299](https://stakevault.atlassian.net/browse/SV-299) - DIM_TEAM escopado por esporte + GET /api/v1/statistics/teams
- [SV-300](https://stakevault.atlassian.net/browse/SV-300) - Schema: sportId em DIM_TEAM + chave natural composta
- [SV-301](https://stakevault.atlassian.net/browse/SV-301) - Endpoint GET /api/v1/statistics/teams
- [SV-302](https://stakevault.atlassian.net/browse/SV-302) - CHANGELOG e verificacao final
- [SV-328](https://stakevault.atlassian.net/browse/SV-328) - CI: build e push da imagem Docker pro GHCR
- [SV-329](https://stakevault.atlassian.net/browse/SV-329) - Job build-and-push-image no ci.yml
- [SV-330](https://stakevault.atlassian.net/browse/SV-330) - CHANGELOG e verificacao final
- [SV-336](https://stakevault.atlassian.net/browse/SV-336) - Corrigir SHA pin (S7637) e guard de qualitygate.wait achados na verificacao
- [SV-343](https://stakevault.atlassian.net/browse/SV-343) - Extensao do dashboard consolidado - PRE/LIVE, odd media, vitorias/derrotas, byBetType
- [SV-344](https://stakevault.atlassian.net/browse/SV-344) - BetType persistido em FACT_BET (migration + insert/preservacao no upsert)
- [SV-345](https://stakevault.atlassian.net/browse/SV-345) - wonCount/lostCount/voidCount/preCount/liveCount/avgOdd nos 5 agregados existentes
- [SV-346](https://stakevault.atlassian.net/browse/SV-346) - Segmento byBetType (6o segmento, dimensionId String)
- [SV-347](https://stakevault.atlassian.net/browse/SV-347) - CHANGELOG e verificacao final
- [SV-354](https://stakevault.atlassian.net/browse/SV-354) - Quebra diaria de metricas (GET /api/v1/statistics/daily)
- [SV-355](https://stakevault.atlassian.net/browse/SV-355) - Agregacao diaria (domain + port + query JPQL + repository) com teste de integracao real
- [SV-356](https://stakevault.atlassian.net/browse/SV-356) - Endpoint GET /api/v1/statistics/daily (roi + controller)
- [SV-357](https://stakevault.atlassian.net/browse/SV-357) - CHANGELOG e verificacao final
- [SV-358](https://stakevault.atlassian.net/browse/SV-358) - Segmentos byLeague/byTipster em GET /api/v1/statistics
- [SV-359](https://stakevault.atlassian.net/browse/SV-359) - Agregacao byLeague/byTipster (domain + port + query JPQL + repository) com testes de integracao reais
- [SV-360](https://stakevault.atlassian.net/browse/SV-360) - calculateByLeague/calculateByTipster, StatisticsDashboard, cache-aside (getByLeague/getByTipster + evict) e teste HTTP end-to-end
- [SV-361](https://stakevault.atlassian.net/browse/SV-361) - CHANGELOG e verificacao final
- [SV-426](https://stakevault.atlassian.net/browse/SV-426) - CD: job de deploy automatico (kubectl rollout restart) no ci.yml
- [SV-427](https://stakevault.atlassian.net/browse/SV-427) - Job deploy no ci.yml
- [SV-428](https://stakevault.atlassian.net/browse/SV-428) - CHANGELOG e verificacao final
- [SV-475](https://stakevault.atlassian.net/browse/SV-475) - Alinhar DIM_TEAM com o catalogo de times do dominio
- [SV-476](https://stakevault.atlassian.net/browse/SV-476) - Sincronizar schema JSON vendorizado com o contrato real (achado BLOCKER)
- [SV-477](https://stakevault.atlassian.net/browse/SV-477) - DimensionResolver.resolveTeam passa a aceitar id do catalogo (BetCreated)
- [SV-478](https://stakevault.atlassian.net/browse/SV-478) - Consumir team1Id/team1Name/team2Id/team2Name em BetSettled
- [SV-479](https://stakevault.atlassian.net/browse/SV-479) - CHANGELOG e verificacao final
- [SV-555](https://stakevault.atlassian.net/browse/SV-555) - Reformulacao de marca: StakeVault -> Arka (pom.xml description)
- [SV-556](https://stakevault.atlassian.net/browse/SV-556) - pom.xml: description 'StakeVault' -> 'Arka'
- [SV-557](https://stakevault.atlassian.net/browse/SV-557) - CHANGELOG, verificacao final e revisao do vault
- [SV-567](https://stakevault.atlassian.net/browse/SV-567) - CI: gerar versao (semver + tag + Release + bump de pom.xml + corte de CHANGELOG) ao merge em main
- [SV-568](https://stakevault.atlassian.net/browse/SV-568) - Job 'release' no ci.yml + .github/scripts/cut-changelog.py
- [SV-569](https://stakevault.atlassian.net/browse/SV-569) - CHANGELOG e verificacao final
