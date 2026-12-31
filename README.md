# Distributed Task Management System — Spring Boot 4.2 REST API, JavaFX & 24/7 Cloud

**Institution:** Instituto Superior de Engenharia do Porto (ISEP) — Polytechnic of Porto  
**Degree:** M.Sc. in Electrical and Computer Engineering (MEEC) — Automation and Systems  
**Course:** Intelligent Networks and Services (RINTE)  
**Student:** Eduardo Miguel Moreira Junqueira (Student No. 1251561)  
**Advisor:** Prof. Maria Benedita Campos Neves Malheiro  

**Live 24/7 Production App (Railway HTTPS):** https://gestao-de-tarefas-rest-api-production.up.railway.app  
**Usability Survey (SUS — 10 Participants):** https://docs.google.com/forms/d/e/1FAIpQLScpy8FLoi9-ZSPdHlxDBWqqVw3X0spqZ7ch0NzGuEqd4VyFMQ/viewform  

---

## 1. Project Overview (Assignment 1 → Assignment 2 Evolution)

Distributed **Task Management** platform engineered for the **RINTE** graduate course, documenting the complete evolution from an initial **JavaFX + Jakarta Servlets** prototype (Assignment 1) to a full 24/7 cloud-deployed production platform built on **Spring Boot 4.2.0**, a **normalized 5-table MySQL schema**, **JWT HS384 authentication with database-backed revocation**, a **trilingual Web UI**, an **upgraded JavaFX desktop client**, **Docker**, and **Railway HTTPS** (Assignment 2).

| Technical Dimension | Assignment 1 (*JavaFX Framework*) | Assignment 2 (*Spring Boot 4.2 REST API*) |
| :--- | :--- | :--- |
| **Clients (Presentation Tier)** | *JavaFX* client + basic *Web* UI | Trilingual *Web* UI (`EN` \| `PT` \| `ES`) + **JavaFX** Desktop Client (`Bearer JWT`) |
| **Server (Service Tier)** | Manual *Jakarta Servlets* on *Tomcat 11* | **Spring Boot 4.2.0** (Java 25, `WAR`, *Tomcat 11*, 32 Java classes, 8 DTO *Records*) |
| **Persistence (Data Tier)** | Manual JDBC · 2 tables (`utilizadores`, `tarefas`) | **Spring Data JPA** / *Hibernate 7.4* (`@EntityGraph`) · **5 normalized tables** |
| **Security** | Session *cookie* (`JSESSIONID`) + PBKDF2 (`120,000` it.) | **Stateless JWT (HS384)** + DB revocation + **BCrypt (cost 12)** with PBKDF2 migration |
| **Audit & Governance** | Direct physical deletion | **No physical `DELETE`**; task `criador` (`@username`) audit & logical status (`ATIVO`/`INATIVO`) |
| **Deployment & Validation** | `localhost` · 8 manual tests | **Docker + Railway HTTPS 24/7** · Postman (**1 to 1,000 VUs, 0.00% error**) · **SUS ($n=10$)** |

---

## 2. Architecture & Implemented Features

```text
[ JavaFX Desktop Client (AppTarefas + Api.java)  ] ─┐
[ Trilingual Web UI (index.html — EN/PT/ES)      ] ─┼─► HTTPS / JSON (Bearer JWT) ─► [ Spring Boot 4.2.0 (Docker / Railway) ] ─► [ MySQL (5 tables) ]
[ Postman (Functional & Load 1–1,000 VUs)        ] ─┘      (24/7 Production)          (SecurityFilter → @RestController → JPA)    (Normalized schema)
```

- **Normalized 5-Table Relational Database:** `utilizadores`, `tokens_autenticacao` (`token UNIQUE`, `usado`, `criado_em`, `expira_em`), `categorias`, `prioridades`, and `tarefas` (including `descricao`, `categoria_id`, `prioridade_id`, and `deadline`), defined in [DataBase/gestao_tarefas.sql](DataBase/gestao_tarefas.sql).
- **Stateless Security & RBAC:** **JWT (HS384)** cryptographic validation combined with database verification in `tokens_autenticacao` (instant revocation on logout), **BCrypt (cost factor 12)** password hashing with transparent legacy PBKDF2 migration, and strict **`ADMIN`** / **`UTILIZADOR`** role-based access control.
- **Auditability Without Physical Deletion:** `ADMIN` users audit the creator (`@username`) of every task and govern accounts via **logical activation/deactivation** (`ATIVO` ↔ `INATIVO`), preserving complete historical records with zero physical `DELETE`.
- **Trilingual Web Interface (`EN` \| `PT` \| `ES`):** responsive for desktop and mobile, served directly by *Spring Boot* at `/`, featuring technical context/glossary cards, Admin creator filtering, identical-task grouping (`×N`), pagination (15 rows/page), and XSS sanitization.
- **JavaFX Desktop Client:** upgraded to `Authorization: Bearer <JWT>` and UTF-8 JSON, synchronized in real time with the same 24/7 Railway REST API.
- **Containerization & 24/7 Cloud Hosting:** multi-stage `Dockerfile` (`JDK 25` → `JRE 25`) continuously deployed on **Railway** with automatic HTTPS and live observability.

---

## 3. REST API Contract (14 Active Endpoints)

| Method | Endpoint | Access | HTTP Codes | Description |
| :---: | :--- | :--- | :---: | :--- |
| `GET` | `/api/health` | Public | `200` | API availability health check (`{"status":"UP"}`) |
| `POST` | `/api/auth/register` | Public | `201`, `400`, `409` | Self-registration (`UTILIZADOR`) with **BCrypt 12** hashing and JWT issuance |
| `POST` | `/api/auth/login` | Public | `200`, `401` | BCrypt/PBKDF2 authentication (blocks `INATIVO`) and **JWT HS384** issuance |
| `POST` | `/api/auth/logout` | Authenticated | `200`, `401` | Immediate revocation of the active token (`usado = true` in MySQL) |
| `GET` | `/api/auth/me` | Authenticated | `200`, `401` | Returns the authenticated user profile (never exposes `passwordHash`) |
| `GET` | `/api/categorias` | Public | `200` | Lists available task categories |
| `POST` | `/api/categorias` | `ADMIN` | `201`, `400`, `403` | Creates a new task category |
| `GET` | `/api/prioridades` | Public | `200` | Lists task priorities ordered by level (`1`–`3`) |
| `GET` | `/api/tarefas` | Authenticated | `200`, `401` | `ADMIN`: all tasks (with `criador`) · `UTILIZADOR`: own tasks only |
| `POST` | `/api/tarefas` | Authenticated | `201`, `400`, `404` | Creates a task (title, description, category, priority, and deadline) |
| `PUT` | `/api/tarefas/{id}` | Authenticated | `200`, `400`, `404` | Updates a task (`ADMIN`: any task · `UTILIZADOR`: own task only) |
| `GET` | `/api/utilizadores` | `ADMIN` | `200`, `403` | Lists registered user accounts (without `passwordHash`) |
| `POST` | `/api/utilizadores` | `ADMIN` | `201`, `400`, `403`, `409` | Administrative account creation (`UTILIZADOR` or `ADMIN`) |
| `PUT` | `/api/utilizadores/{id}/estado` | `ADMIN` | `200`, `400`, `403`, `404` | Logical activation/deactivation (`ATIVO` ↔ `INATIVO`), blocking self-deactivation |

---

## 4. Verified Experimental Results (Railway Production — Dec 31, 2026)

### 4.1 Functional Validation & Sequential Performance (*Postman Runner*)

| Tier / Test Run | Iterations | Duration | Passed Assertions | Avg. Latency | Error Rate | Evidence |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Back-end** (14 requests / 22 assertions) | 1 (warm) | `8.06 s` | `22 / 22` | `474 ms` | `0.00%` | [02_Postman_Functional_Backend](tests/02_Postman_Functional_Backend_1_10_100.png) |
| **Back-end** (10 sequential) | 10 (`140` req) | `59.96 s` | `220 / 220` | `400 ms` | `0.00%` | [02_Postman_Functional_Backend](tests/02_Postman_Functional_Backend_1_10_100.png) |
| **Back-end** (100 sequential) | 100 (`1,400` req) | `8m 58s` | `2,200 / 2,200` | `359 ms` | `0.00%` | [02_Postman_Functional_Backend](tests/02_Postman_Functional_Backend_1_10_100.png) |
| **Back-end** (endurance soak run) | `>450` | `>90 min` | **`9,941 / 9,941`** | `274–490 ms` | **`0.00%`** | [01_Postman_Estabilidade_Prolongada](tests/01_Postman_Estabilidade_Prolongada_9941_Assercoes.png) |
| **Front-end** (`GET /`, 10 seq.) | 10 | `2.87 s` | `10 / 10` (`200`) | `261 ms` | `0.00%` | [03_Postman_Functional_Frontend](tests/03_Postman_Functional_Frontend_1_10_100_1000.png) |
| **Front-end** (`GET /`, 100 seq.) | 100 | `28.76 s` | `100 / 100` (`200`) | `269 ms` | `0.00%` | [03_Postman_Functional_Frontend](tests/03_Postman_Functional_Frontend_1_10_100_1000.png) |
| **Front-end** (`GET /`, 1,000 seq.) | 1,000 | `4m 47s` | **`1,000 / 1,000`** | **`262 ms`** | **`0.00%`** | [03_Postman_Functional_Frontend](tests/03_Postman_Functional_Frontend_1_10_100_1000.png) |

### 4.2 Concurrent Load Tests (`1` to `1,000` Virtual Users × `1 min`, *Fixed* Profile)

| Tier | Virtual Users (VUs) | Total Requests | Avg. Latency | Throughput ($\lambda$) | Error Rate | Evidence |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Back-end** (JWT REST API) | `1` | `180` | `320 ms` | `2.98 req/s` | `0.00%` | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Back-end** (JWT REST API) | `10` | `1,735` | `335 ms` | `28.32 req/s` | `0.00%` | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Back-end** (JWT REST API) | `100` | `5,047` | `1.18 s` | `82.44 req/s` | `0.00%` | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Back-end** (JWT REST API) | **`1,000`** | **`6,879`** | `8.77 s` | **`112.28 req/s`** | **`0.00%`** | [04_Carga_Backend](tests/04_Postman_Performance_Carga_Backend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | `1` | `203` | `281 ms` | `3.37 req/s` | `0.00%` | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | `10` | `2,206` | `260 ms` | `36.49 req/s` | `0.00%` | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | `100` | `18,487` | `310 ms` | `301.42 req/s` | `0.00%` | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |
| **Front-end** (`GET /`) | **`1,000`** | **`26,448`** | `2.20 s` | **`432.00 req/s`** | **`0.00%`** | [05_Carga_Frontend](tests/05_Postman_Performance_Carga_Frontend_1_a_1000_VUs.png) |

### 4.3 Cloud Infrastructure Telemetry (*Railway Observability*) & Usability (*SUS*)
- **Server-side peak (*Railway*):** **`466 req/s`** at the edge proxy, **`14,000` `2xx` responses**, **`0` `4xx`**, **`0` `5xx`**, **`30 MiB/s`** egress, and **`0` error log entries** ([CPU/RAM](tests/06_Railway_Observability_CPU_RAM_Rede_Publica.png) · [Throughput/2xx](tests/07_Railway_Observability_Throughput_466rps_Status_2xx.png) · [Latency/Error Logs](tests/08_Railway_Observability_Latencia_p50_p95_p99_ErrorLogs.png)).
- **Resource utilization at 1,000 VUs:** *Spring Boot* `~1.30 vCPU` / `~640 MiB RAM`; *MySQL* `< 0.20 vCPU` / `323 MiB RAM` / `177 MiB` disk (flat).
- **Usability (SUS — $n = 10$):** public online usability evaluation with real participants via Google Forms, analyzed using https://analysis.sus.tools.

---

## 5. Repository Structure

```text
Gestao-de-Tarefas-Rest-API/
├── README.md                                          # Project overview, architecture, API contract & verified results
├── Apresentacao_Gestao_de_Tarefas_API_REST.pptx       # MEEC–RINTE Presentation (8 slides + speaker notes)
├── Guia_Continuacao_Projeto_Gestao_Tarefas.pdf        # Technical continuation guide
├── DataBase/                                          # gestao_tarefas.sql (5 tables) & Modelo-ER.pdf
├── drawio/                                            # Architecture diagrams (.drawio)
├── postman/                                           # Postman collections (Functional, Backend Load & Frontend Load)
├── tests/                                             # Official test evidence screenshots (01_ to 08_ + Info-Tests-API.jpg)
├── Framework JavaFX/                                  # Assignment 1 (PDFs) + JavaFX Desktop Client (Bearer JWT)
└── tarefas-api/                                       # Spring Boot 4.2.0 Back-end (Java 25 / WAR / Docker)
    ├── Dockerfile                                     # Multi-stage JDK 25 → JRE 25 build (Railway 24/7)
    ├── pom.xml                                        # Spring Boot 4.2.0, JPA, Security, Validation, JJWT 0.13.0
    └── src/main/
        ├── resources/
        │   ├── application.properties                 # Parameterized config (local + cloud environment variables)
        │   └── static/index.html                      # Trilingual Web UI (EN | PT | ES)
        └── java/junqueira/dev/eduardo/tarefas_api/    # 32 classes (.config, .security, .model, .repository, .dto, .controller)
```

---

## 6. Reference Links & Documents

- **Live 24/7 Web App & REST API (Railway HTTPS):** https://gestao-de-tarefas-rest-api-production.up.railway.app
- **SUS Usability Survey (Google Forms — 10 participants):** https://docs.google.com/forms/d/e/1FAIpQLScpy8FLoi9-ZSPdHlxDBWqqVw3X0spqZ7ch0NzGuEqd4VyFMQ/viewform
- **SUS Statistical Analysis Toolkit:** https://analysis.sus.tools
- **GitHub Repository — REST API & Clients:** https://github.com/JunqueiraDevEduardo/Gestao-de-Tarefas-Rest-API
- **GitHub Repository — Assignment 2 Report (LaTeX ISEP/MEEC):** https://github.com/JunqueiraDevEduardo/Gestao_Tarefas_LaTeX_template
- **TeXposit Editor — Assignment 2 Report:** https://app.texposit.com/editor/677dcf4a-b541-45e9-8f24-2b87e3d2eb3c/view
- **Assignment 2 Presentation (Task Management REST API):** [Apresentacao_Gestao_de_Tarefas_API_REST.pptx](Apresentacao_Gestao_de_Tarefas_API_REST.pptx)
- **Interactive ER Diagram (*dbdiagram.io*):** https://dbdiagram.io/d/6b04bfe86514799802e5b05b
- **Documentation Folder (*Google Drive*):** https://drive.google.com/file/d/1r79JVlt6nKnhzMiRoAQOSb67hfAkc3c7/view?usp=drive_link
- **Assignment 1 Report & Presentation (JavaFX):** [Framework JavaFX/JavaFX.pdf](Framework%20JavaFX/JavaFX.pdf) · [Framework JavaFX/Apresentacao_JavaFX.pdf](Framework%20JavaFX/Apresentacao_JavaFX.pdf)
- **Technical Continuation Guide:** [Guia_Continuacao_Projeto_Gestao_Tarefas.pdf](Guia_Continuacao_Projeto_Gestao_Tarefas.pdf)
