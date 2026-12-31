# Sistema Distribuído de Gestão de Tarefas — API REST Spring Boot 4.2, JavaFX & Cloud 24/7

**Instituição:** Instituto Superior de Engenharia do Porto (ISEP) — Politécnico do Porto  
**Curso:** Mestrado em Engenharia Eletrotécnica e de Computadores (MEEC) — Automação e Sistemas  
**Unidade Curricular:** Redes Inteligentes e Serviços (RINTE)  
**Estudante:** Eduardo Miguel Moreira Junqueira (N.º 1251561)  
**Docente / Orientação:** Prof.ª Maria Benedita Campos Neves Malheiro  

**Aplicação em Produção 24/7 (Railway HTTPS):** https://gestao-de-tarefas-rest-api-production.up.railway.app  
**Questionário de Usabilidade (SUS — 10 participantes):** https://docs.google.com/forms/d/e/1FAIpQLScpy8FLoi9-ZSPdHlxDBWqqVw3X0spqZ7ch0NzGuEqd4VyFMQ/viewform  

---

## 1. Visão Geral do Projeto (Evolução T1 → T2)

Plataforma distribuída de **Gestão de Tarefas** desenvolvida no âmbito da UC de **RINTE**, documentando a evolução completa desde a prova de conceito inicial em **JavaFX + Jakarta Servlets** (Trabalho N.º 1) até uma solução completa em produção 24/7 baseada em **Spring Boot 4.2.0**, **MySQL normalizado (5 tabelas)**, **JWT HS384 com revogação em base de dados**, **interface Web trilingue**, **cliente *desktop* JavaFX**, **Docker** e **Railway HTTPS** (Trabalho N.º 2).

| Dimensão Técnica | Trabalho N.º 1 (*Framework JavaFX*) | Trabalho N.º 2 (*API REST Spring Boot 4.2*) |
| :--- | :--- | :--- |
| **Clientes (Camada 1)** | Cliente *JavaFX* + *Web* básico | Interface *Web* trilingue (`EN` \| `PT` \| `ES`) + Cliente *Desktop* **JavaFX** (`Bearer JWT`) |
| **Servidor (Camada 2)** | *Jakarta Servlets* manuais no *Tomcat 11* | **Spring Boot 4.2.0** (Java 25, `WAR`, *Tomcat 11*, 32 classes Java, 8 *Records* DTO) |
| **Persistência (Camada 3)** | JDBC manual · 2 tabelas (`utilizadores`, `tarefas`) | **Spring Data JPA** / *Hibernate 7.4* (`@EntityGraph`) · **5 tabelas normalizadas** |
| **Segurança** | *Cookie* `JSESSIONID` + PBKDF2 (`120 000` it.) | **Stateless JWT (HS384)** + revogação em BD + **BCrypt (custo 12)** com migração PBKDF2 |
| **Auditoria e Governação** | Eliminação física direta | **Sem eliminação física (`DELETE`)**; auditoria de `criador` (`@username`) e estado lógico (`ATIVO`/`INATIVO`) |
| **Implantação e Validação** | `localhost` · 8 testes manuais | **Docker + Railway HTTPS 24/7** · Postman (**1 a 1 000 VUs, 0,00 % erro**) · **SUS ($n=10$)** |

---

## 2. Arquitetura e Funcionalidades Implementadas

```text
[ Cliente Desktop JavaFX (AppTarefas + Api.java)  ] ─┐
[ Interface Web Trilingue (index.html — EN/PT/ES) ] ─┼─► HTTPS / JSON (Bearer JWT) ─► [ Spring Boot 4.2.0 (Docker / Railway) ] ─► [ MySQL (5 tabelas) ]
[ Postman (Funcional & Carga 1–1 000 VUs)         ] ─┘       (Produção 24/7)           (SecurityFilter → @RestController → JPA)    (Esquema normalizado)
```

- **Base de Dados Relacional Normalizada (5 tabelas):** `utilizadores`, `tokens_autenticacao` (`token UNIQUE`, `usado`, `criado_em`, `expira_em`), `categorias`, `prioridades` e `tarefas` (com `descricao`, `categoria_id`, `prioridade_id` e `deadline`), em [DataBase/gestao_tarefas.sql](DataBase/gestao_tarefas.sql).
- **Segurança *Stateless* e RBAC:** autenticação **JWT (HS384)** com validação criptográfica + verificação em `tokens_autenticacao` (revogação imediata no *logout*), cifragem **BCrypt (custo 12)** com retrocompatibilidade PBKDF2 e separação de perfis **`ADMIN`** e **`UTILIZADOR`**.
- **Auditoria sem Eliminação Física:** o perfil `ADMIN` visualiza o criador (`@username`) de cada tarefa e gere contas por **ativação/desativação lógica** (`ATIVO` ↔ `INATIVO`), preservando integralmente o histórico sem `DELETE`.
- **Interface *Web* Trilingue (`EN` \| `PT` \| `ES`):** responsiva para *desktop* e *mobile*, servida diretamente pelo *Spring Boot* em `/`, com contexto técnico/glossário, filtro por criador (`ADMIN`), agrupamento de tarefas idênticas (`×N`), paginação (15 linhas/página) e proteção anti-XSS.
- **Cliente *Desktop* JavaFX:** atualizado para `Authorization: Bearer <JWT>` e JSON UTF-8, sincronizado em tempo real com a mesma API REST 24/7 no Railway.
- **Contentorização e Produção 24/7:** `Dockerfile` *multi-stage* (`JDK 25` → `JRE 25`) implantado continuamente no **Railway** com certificado HTTPS automático e observabilidade em tempo real.

---

## 3. Contrato da API REST (14 *Endpoints*)

| Método | *Endpoint* | Acesso | Códigos HTTP | Descrição |
| :---: | :--- | :--- | :---: | :--- |
| `GET` | `/api/health` | Público | `200` | Verificação de disponibilidade da API (`{"status":"UP"}`) |
| `POST` | `/api/auth/register` | Público | `201`, `400`, `409` | Registo de conta (`UTILIZADOR`) com *hash* **BCrypt 12** e emissão de JWT |
| `POST` | `/api/auth/login` | Público | `200`, `401` | Autenticação BCrypt/PBKDF2 (bloqueia `INATIVO`) e emissão de **JWT HS384** |
| `POST` | `/api/auth/logout` | Autenticado | `200`, `401` | Revogação imediata do *token* atual (`usado = true` na BD) |
| `GET` | `/api/auth/me` | Autenticado | `200`, `401` | Consulta do perfil autenticado (sem expor `passwordHash`) |
| `GET` | `/api/categorias` | Público | `200` | Listagem de categorias disponíveis |
| `POST` | `/api/categorias` | `ADMIN` | `201`, `400`, `403` | Criação administrativa de nova categoria |
| `GET` | `/api/prioridades` | Público | `200` | Listagem de prioridades ordenadas por nível (`1`–`3`) |
| `GET` | `/api/tarefas` | Autenticado | `200`, `401` | `ADMIN`: todas as tarefas (com `criador`) · `UTILIZADOR`: apenas próprias |
| `POST` | `/api/tarefas` | Autenticado | `201`, `400`, `404` | Criação de tarefa (título, descrição, categoria, prioridade e prazo) |
| `PUT` | `/api/tarefas/{id}` | Autenticado | `200`, `400`, `404` | Atualização de tarefa (`ADMIN`: qualquer · `UTILIZADOR`: apenas própria) |
| `GET` | `/api/utilizadores` | `ADMIN` | `200`, `403` | Listagem administrativa de utilizadores (sem `passwordHash`) |
| `POST` | `/api/utilizadores` | `ADMIN` | `201`, `400`, `403`, `409` | Criação administrativa de conta (`UTILIZADOR` ou `ADMIN`) |
| `PUT` | `/api/utilizadores/{id}/estado` | `ADMIN` | `200`, `400`, `403`, `404` | Ativação/desativação lógica (`ATIVO` ↔ `INATIVO`), bloqueando autodesativação |

---

## 4. Resultados Experimentais Validados (Produção Railway — 31/12/2026)

### 4.1 Validação Funcional e Desempenho Sequencial (*Postman Runner*)

| Camada / Ensaio | Iterações | Duração | Asserções OK | Latência Média | Erro (%) | Evidência |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Back-end** (14 pedidos / 22 asserções) | 1 (quente) | `8,06 s` | `22 / 22` | `474 ms` | `0,00 %` | [02_Postman_Functional_Backend](tests/02_Postman_Functional_Backend_1_10_100.png) |
| **Back-end** (10 sequenciais) | 10 (`140` req) | `59,96 s` | `220 / 220` | `400 ms` | `0,00 %` | [02_Postman_Functional_Backend](tests/02_Postman_Functional_Backend_1_10_100.png) |
| **Back-end** (100 sequenciais) | 100 (`1 400` req) | `8m 58s` | `2 200 / 2 200` | `359 ms` | `0,00 %` | [02_Postman_Functional_Backend](tests/02_Postman_Functional_Backend_1_10_100.png) |
| **Back-end** (estabilidade prolongada) | `>450` | `>90 min` | **`9 941 / 9 941`** | `274–490 ms` | **`0,00 %`** | [01_Postman_Estabilidade_Prolongada](tests/01_Postman_Estabilidade_Prolongada_9941_Assercoes.png) |
| **Front-end** (`GET /`, 10 seq.) | 10 | `2,87 s` | `10 / 10` (`200`) | `261 ms` | `0,00 %` | [03_Postman_Functional_Frontend](tests/03_Postman_Functional_Frontend_1_10_100_1000.png) |
| **Front-end** (`GET /`, 100 seq.) | 100 | `28,76 s` | `100 / 100` (`200`) | `269 ms` | `0,00 %` | [03_Postman_Functional_Frontend](tests/03_Postman_Functional_Frontend_1_10_100_1000.png) |
| **Front-end** (`GET /`, 1 000 seq.) | 1 000 | `4m 47s` | **`1 000 / 1 000`** | **`262 ms`** | **`0,00 %`** | [03_Postman_Functional_Frontend](tests/03_Postman_Functional_Frontend_1_10_100_1000.png) |

### 4.2 Testes de Carga Concorrente (`1` a `1 000` Utilizadores Virtuais × `1 min`, Perfil *Fixed*)

| Camada | Utilizadores Virtuais (VUs) | Total de Pedidos | Latência Média | *Throughput* ($\lambda$) | Taxa de Erro | Evidência |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Back-end** (API REST JWT) | `1` | `180` | `320 ms` | `2,98 req/s` | `0,00 %` | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Back-end** (API REST JWT) | `10` | `1 735` | `335 ms` | `28,32 req/s` | `0,00 %` | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Back-end** (API REST JWT) | `100` | `5 047` | `1,18 s` | `82,44 req/s` | `0,00 %` | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Back-end** (API REST JWT) | **`1 000`** | **`6 879`** | `8,77 s` | **`112,28 req/s`** | **`0,00 %`** | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | `1` | `203` | `281 ms` | `3,37 req/s` | `0,00 %` | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | `10` | `2 206` | `260 ms` | `36,49 req/s` | `0,00 %` | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | `100` | `18 487` | `310 ms` | `301,42 req/s` | `0,00 %` | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | **`1 000`** | **`26 448`** | `2,20 s` | **`432,00 req/s`** | **`0,00 %`** | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |

### 4.3 Telemetria na Nuvem (*Railway Observability*) e Usabilidade (*SUS*)
- **Pico no servidor (*Railway*):** **`466 req/s`** no *edge proxy*, **`14 000` respostas `2xx`**, **`0` `4xx`**, **`0` `5xx`**, **`30 MiB/s`** de saída e **`0` registos de erro** ([CPU/RAM](tests/06_Railway_Observability_CPU_RAM_Rede_Publica.png) · [Throughput/2xx](tests/07_Railway_Observability_Throughput_466rps_Status_2xx.png) · [Latência/Error Logs](tests/08_Railway_Observability_Latencia_p50_p95_p99_ErrorLogs.png)).
- **Consumo de recursos sob 1 000 VUs:** *Spring Boot* `~1,30 vCPU` / `~640 MiB RAM`; *MySQL* `< 0,20 vCPU` / `323 MiB RAM` / `177 MiB` disco (estáveis).
- **Usabilidade (SUS — $n = 10$):** avaliação pública online com participantes reais via Google Forms, analisada em https://analysis.sus.tools.

---

## 5. Estrutura do Repositório

```text
Gestao-de-Tarefas-Rest-API/
├── README.md                                          # Visão geral, arquitetura, contrato da API e resultados
├── Apresentacao_Gestao_de_Tarefas_API_REST.pptx       # Apresentação MEEC–RINTE (8 diapositivos + notas orais)
├── Guia_Continuacao_Projeto_Gestao_Tarefas.pdf        # Guia técnico de continuidade
├── DataBase/                                          # gestao_tarefas.sql (5 tabelas) e Modelo-ER.pdf
├── drawio/                                            # Diagramas de arquitetura (.drawio)
├── postman/                                           # Coleções Postman (Funcional, Carga Backend e Carga Frontend)
├── tests/                                             # Evidências oficiais dos testes (01_ a 08_ + Info-Tests-API.jpg)
├── Framework JavaFX/                                  # Trabalho N.º 1 (PDFs) + Cliente Desktop JavaFX (Bearer JWT)
└── tarefas-api/                                       # Back-end Spring Boot 4.2.0 (Java 25 / WAR / Docker)
    ├── Dockerfile                                     # Build multi-stage JDK 25 → JRE 25 (Railway 24/7)
    ├── pom.xml                                        # Dependências Spring Boot 4.2.0, JPA, Security, JJWT 0.13.0
    └── src/main/
        ├── resources/
        │   ├── application.properties                 # Configuração parametrizada (local + cloud)
        │   └── static/index.html                      # Interface Web trilingue (EN | PT | ES)
        └── java/junqueira/dev/eduardo/tarefas_api/    # 32 classes (.config, .security, .model, .repository, .dto, .controller)
```

---

## 6. Ligações e Documentos de Referência

- **Aplicação Web & API REST 24/7 (Railway HTTPS):** https://gestao-de-tarefas-rest-api-production.up.railway.app
- **Questionário de Usabilidade SUS (Google Forms — 10 participantes):** https://docs.google.com/forms/d/e/1FAIpQLScpy8FLoi9-ZSPdHlxDBWqqVw3X0spqZ7ch0NzGuEqd4VyFMQ/viewform
- **Ferramenta de Análise Estatística SUS:** https://analysis.sus.tools
- **Repositório GitHub — API REST & Clientes:** https://github.com/JunqueiraDevEduardo/Gestao-de-Tarefas-Rest-API
- **Repositório GitHub — Relatório Trabalho N.º 2 (LaTeX ISEP/MEEC):** https://github.com/JunqueiraDevEduardo/Gestao_Tarefas_LaTeX_template
- **Editor TeXposit do Relatório Trabalho N.º 2:** https://app.texposit.com/editor/677dcf4a-b541-45e9-8f24-2b87e3d2eb3c/view
- **Apresentação Trabalho N.º 2 (API REST Gestão de Tarefas):** [Apresentacao_Gestao_de_Tarefas_API_REST.pptx](Apresentacao_Gestao_de_Tarefas_API_REST.pptx)
- **Modelo ER Interativo (*dbdiagram.io*):** https://dbdiagram.io/d/6b04bfe86514799802e5b05b
- **Pasta de Documentação (*Google Drive*):** https://drive.google.com/file/d/1r79JVlt6nKnhzMiRoAQOSb67hfAkc3c7/view?usp=drive_link
- **Relatório e Apresentação Trabalho N.º 1 (JavaFX):** [Framework JavaFX/JavaFX.pdf](Framework%20JavaFX/JavaFX.pdf) · [Framework JavaFX/Apresentacao_JavaFX.pdf](Framework%20JavaFX/Apresentacao_JavaFX.pdf)
- **Guia Técnico de Continuidade:** [Guia_Continuacao_Projeto_Gestao_Tarefas.pdf](Guia_Continuacao_Projeto_Gestao_Tarefas.pdf)
