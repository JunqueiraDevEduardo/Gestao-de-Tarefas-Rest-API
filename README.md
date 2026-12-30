# Sistema Distribuído de Gestão de Tarefas — Evolução do Trabalho N.º 1 (JavaFX) para o Trabalho N.º 2 (API REST Spring Boot 4.2)

**Instituição:** Instituto Superior de Engenharia do Porto (ISEP) — Politécnico do Porto  
**Departamento:** Departamento de Engenharia Eletrotécnica (DEE)  
**Curso:** Mestrado em Engenharia Eletrotécnica e de Computadores (MEEC) — Área de Especialização em Automação e Sistemas  
**Unidade Curricular:** Redes Inteligentes e Serviços (RINTE)  
**Estudante:** Eduardo Miguel Moreira Junqueira (N.º 1251561)  
**Docente / Orientação:** Prof.ª Maria Benedita Campos Neves Malheiro  
**Aplicação em Produção 24/7 (Railway HTTPS):** https://gestao-de-tarefas-rest-api-production.up.railway.app  
**Questionário de Usabilidade (SUS — 10 participantes):** https://docs.google.com/forms/d/e/1FAIpQLScpy8FLoi9-ZSPdHlxDBWqqVw3X0spqZ7ch0NzGuEqd4VyFMQ/viewform  
**Entrega Final (Trabalho N.º 2):** `T2_1251561.zip` — Data limite: **1 de janeiro de 2027 às 23:59**

---

## 1. Nota de Enquadramento e Evolução do Projeto

Este repositório documenta, de forma transparente e incremental, toda a evolução da aplicação distribuída de **Gestão de Tarefas** desenvolvida no âmbito da UC de **Redes Inteligentes e Serviços (RINTE)**, desde a primeira prova de conceito centrada na tecnologia **JavaFX** (Trabalho N.º 1, entregue a 1 de novembro de 2026) até à plataforma completa em produção baseada numa **API REST em Spring Boot 4.2.0**, **MySQL normalizado (5 tabelas)**, **autenticação JWT com revogação em base de dados**, **interface Web trilingue (EN/PT/ES)**, **cliente *desktop* JavaFX atualizado**, **contentorização Docker** e **implantação 24/7 em HTTPS na nuvem Railway** (Trabalho N.º 2).

### 1.1 Ponto de Partida — Trabalho N.º 1 (*Framework JavaFX*)

Na primeira fase do projeto ([Framework JavaFX/JavaFX.pdf](Framework%20JavaFX/JavaFX.pdf) e [Framework JavaFX/Apresentacao_JavaFX.pdf](Framework%20JavaFX/Apresentacao_JavaFX.pdf)), o foco principal foi estudar a tecnologia **JavaFX** (*OpenJFX*) e demonstrar a sua integração numa arquitetura distribuída de três camadas:

- **Cliente Gráfico (Camada 1):** aplicação *desktop* em JavaFX (`AppTarefas.java`, `Api.java`, `JsonSimples.java`) e interface *Web* auxiliar (`index.html`), comunicando por HTTP/JSON.
- **Servidor (Camada 2):** *Jakarta Servlets* manuais (`LoginServlet`, `LogoutServlet`, `TarefasServlet`, `UtilizadoresServlet`) executados em *Apache Tomcat 11*, com construção manual de JSON (`Json.java`), acesso direto via JDBC (`Db.java`) e sessões *stateful* mantidas por *cookie* (`JSESSIONID`).
- **Base de Dados (Camada 3):** modelo relacional simplificado em *MySQL* com apenas **2 tabelas** (`utilizadores` e `tarefas`), distinguindo dois perfis de acesso (`ADMIN` e `UTILIZADOR`).

No encerramento do Trabalho N.º 1 (Secção 5.3 do relatório), ficaram claramente identificadas as limitações a superar no Trabalho N.º 2: reforçar a segurança da comunicação com **tokens de autenticação com tempo de vida limitado e revogação explícita**, **estender o modelo de dados** para suportar categorias, prioridades e prazos, e substituir os *Servlets* manuais por uma arquitetura REST rigorosa e escalável.

### 1.2 Decisões Técnicas e Consolidação no Trabalho N.º 2 (*API REST Spring Boot 4.2*)

Após a revisão do Modelo Entidade-Relação (ER) com a docente e a análise das limitações da abordagem anterior, o projeto foi reestruturado e consolidado nas três camadas:

1. **Normalização da Base de Dados (de 2 para 5 tabelas — esquema físico estável):**
   - O esquema [DataBase/gestao_tarefas.sql](DataBase/gestao_tarefas.sql) foi revisto e normalizado para cinco tabelas relacionadas por chaves estrangeiras consistentes: `utilizadores`, `categorias`, `prioridades`, `tarefas` (agora com `descricao`, `categoria_id`, `prioridade_id` e `deadline`) e **`tokens_autenticacao`**.
   - Seguindo o requisito de segurança validado em aula, a tabela `tokens_autenticacao` inclui os campos `token` (`VARCHAR(512) UNIQUE`), `usado` (`BOOLEAN DEFAULT FALSE`), `criado_em` e `expira_em`, permitindo controlar explicitamente a expiração e impedir a reutilização de *tokens* após *logout* ou revogação.
   - O esquema físico de 5 tabelas manteve-se inalterado em todas as iterações subsequentes (`spring.jpa.hibernate.ddl-auto=none`), preservando a consistência com o Modelo ER aprovado.
   - A ligação à base de dados respeita o **princípio do menor privilégio**, utilizando em ambiente local a conta dedicada `gestao-tarefas-api` restrita exclusivamente ao esquema `gestao_de_tarefas_base_dados` e, em produção, credenciais injetadas por variáveis de ambiente.

2. **Escolha Tecnológica do *Back-end* (Estudo Comparativo):**
   - Para substituir os *Servlets* manuais por uma API REST completa e escalável, foram avaliadas três opções: *Apache Axis2* (orientado a SOAP/XML), *Jersey* (JAX-RS) e **Spring Boot**.
   - Optou-se por **Spring Boot 4.2.0** (Maven, empacotamento `WAR`, Java 25, **32 classes Java** em `src/main/java` comentadas linha a linha em inglês) por assegurar serialização JSON automática (*Jackson*), gestão limpa de CORS, validação declarativa (*Bean Validation*), persistência com *Spring Data JPA* / *Hibernate 7.4* + *HikariCP*, *Spring Security* integrado e dupla compatibilidade: **Apache Tomcat 11 embutido** e geração de `.war` para *deploy* em **Tomcat 11 externo**.
   - Aplicaram-se boas práticas de desempenho e integridade de transações: `spring.jpa.open-in-view=false`, `@Transactional(readOnly = true)` nas operações de leitura e `@EntityGraph` em `TarefaRepository`, prevenindo `LazyInitializationException` e consultas *N+1*.

3. **Segurança *Stateless*, Auditoria de Criador e Governação de Contas (*JWT + BCrypt*):**
   - A autenticação passou de sessões por *cookie* (`JSESSIONID`) para um modelo *stateless* com **JSON Web Tokens (JJWT 0.13.0, HMAC-SHA384 / HS384)** enviados no cabeçalho `Authorization: Bearer <token>` e validados criptograficamente em conjunto com a tabela `tokens_autenticacao` (`usado = false` e `expira_em > NOW(UTC)`).
   - Para as palavras-passe, adotou-se **BCrypt (fator de custo 12)** nos novos registos, mantendo em `PasswordSecurityService` compatibilidade de verificação e **migração transparente** com os *hashes* **PBKDF2-HMAC-SHA256 (120 000 iterações)** herdados do Trabalho N.º 1, evitando perda de acesso às contas legadas.
   - **Integridade de auditoria sem eliminação física (`DELETE`):** os administradores visualizam o criador (`@username`) de cada tarefa através do campo `criador` em `TarefaResponse` (sem alterar a base de dados); não existe eliminação física de tarefas nem de utilizadores, sendo a governação de contas efetuada por **ativação/desativação lógica** (`PUT /api/utilizadores/{id}/estado`, alternando entre `ATIVO` e `INATIVO`, bloqueando a autodesativação do administrador e impedindo o *login* de contas inativas sem perder o histórico).

4. **Evolução dos Clientes Desacoplados (*Web* Trilingue + *JavaFX* Bearer JWT):**
   - **Interface *Web* (`tarefas-api/src/main/resources/static/index.html`):** servida diretamente pelo *Spring Boot* em `/`, responsiva para *desktop* e dispositivos móveis, com tema institucional azul, **trilingue (`EN` por omissão | `PT` Português de Portugal | `ES` Espanhol da América Latina)**, secção de enquadramento técnico/glossário e créditos na página de autenticação, proteção anti-XSS (`escapeHtml`), coluna de criador (`@username`) para `ADMIN`, **filtro por criador**, **agrupamento inteligente de tarefas idênticas (`×N`)** (útil após baterias de testes de carga), **paginação (15 tarefas por página)** e gestão lógica de contas (`ATIVO`/`INATIVO`).
   - **Cliente *Desktop* JavaFX (`Framework JavaFX/P_Tarefas/projeto1/webapp/tarefas/client/`):** o **JavaFX não foi substituído** — `Api.java`, `JsonSimples.java` e `AppTarefas.java` foram evoluídos para autenticarem por `Authorization: Bearer <JWT>` e JSON UTF-8, apontando por omissão à instância 24/7 no Railway (editável para `localhost:8080`), suportando registo, categorias, prioridades, prazos, visualização de criador e ativação/desativação lógica de contas.

5. **Contentorização *Docker* e Implantação Contínua 24/7 (*Railway HTTPS*):**
   - Após os testes iniciais de exposição remota com túnel reverso `ngrok`, o serviço foi contentorizado com um `Dockerfile` *multi-stage* (`eclipse-temurin:25-jdk` → `eclipse-temurin:25-jre`) e configurado por variáveis de ambiente (`PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`).
   - A aplicação e a base de dados MySQL encontram-se implantadas **24/7 em HTTPS** no **Railway** (`https://gestao-de-tarefas-rest-api-production.up.railway.app`), eliminando avisos intersticiais de túnel e a dependência de o computador pessoal estar ligado — requisito fundamental para testes de carga reais e para o estudo público de usabilidade (SUS).

---

## 2. Quadro Comparativo: Trabalho N.º 1 vs. Trabalho N.º 2

| Dimensão Técnica | Trabalho N.º 1 (*Framework JavaFX*) | Trabalho N.º 2 (*Sistema Gestão de Tarefas — API REST*) |
| :--- | :--- | :--- |
| **Camada de Apresentação** | Cliente *JavaFX* + *Web* básico (título e estado) | Interface *Web* trilingue (`EN`/`PT`/`ES`) com filtro de criador, agrupamento `×N` e paginação + Cliente *JavaFX* Bearer JWT |
| **Camada *Back-end*** | *Jakarta Servlets* manuais no *Tomcat 11* | **Spring Boot 4.2.0** (Maven, `WAR`, *Spring WebMVC*, *Tomcat 11* embutido/externo, 32 classes Java) |
| **Serialização e Validação** | Construção manual de *strings* (`Json.java`) | Serialização automática (*Jackson*) com **8 Java Records DTO** e *Bean Validation* |
| **Persistência de Dados** | JDBC manual (`Db.java`, `PreparedStatement`) | **Spring Data JPA** + *Hibernate ORM 7.4* + *HikariCP* + `@EntityGraph` |
| **Modelo Relacional (MySQL)** | 2 tabelas (`utilizadores`, `tarefas`) | **5 tabelas normalizadas** (`utilizadores`, `tokens_autenticacao`, `categorias`, `prioridades`, `tarefas`) |
| **Autenticação e Sessão** | *Cookie* de sessão (`JSESSIONID`) | **Stateless JWT (HS384)** + controlo de revogação (`usado`, `expira_em`) em BD |
| **Segurança de Palavras-Passe** | PBKDF2 (`120 000` iterações) | **BCrypt (força 12)** com migração transparente de *hashes* PBKDF2 legados |
| **Governação e Auditoria** | Eliminação física direta | **Sem eliminação física (`DELETE`)**; auditoria de `criador` (`@username`) e ativação/desativação lógica (`ATIVO`/`INATIVO`) |
| **Exposição e Testes** | 8 testes funcionais manuais em `localhost` | **Docker + Railway HTTPS 24/7**, Postman (**22/22** asserções + 100 iterações), suite Python (`10` seq + `1/10/100/1000` carga) e **SUS ($n=10$)** |

---

## 3. Arquitetura e Contrato da API REST (14 *Endpoints* Ativos)

```text
[ Cliente Desktop JavaFX (AppTarefas + Api.java)  ] ─┐
[ Interface Web Trilingue (index.html — EN/PT/ES) ] ─┼─► HTTPS / JSON (Bearer JWT) ─► [ Spring Boot 4.2.0 (Docker / Railway) ] ─► [ MySQL (5 tabelas) ]
[ Postman (22/22) & Suite Python (1–1 000 carga)  ] ─┘     (Railway 24/7 / local)      (SecurityFilter → @RestController → JPA)    (gestao_de_tarefas_base_dados)
```

### *Endpoints* Implementados e Regras de Autorização

| Método | *Endpoint* | Acesso | Códigos HTTP | Descrição |
| :---: | :--- | :--- | :---: | :--- |
| `GET` | `/api/health` | Público | `200` | Verificação do estado da API (`{"status":"UP"}`) |
| `POST` | `/api/auth/register` | Público | `201`, `400`, `409` | Registo de novo utilizador (`UTILIZADOR`) com *hash* **BCrypt 12** e emissão de JWT |
| `POST` | `/api/auth/login` | Público | `200`, `401` | Autenticação BCrypt/PBKDF2 (rejeita contas `INATIVO`), migração transparente, emissão de **JWT (HS384)** e registo em `tokens_autenticacao` |
| `POST` | `/api/auth/logout` | Autenticado (JWT) | `200`, `401` | Invalidação imediata do *token* atual (`usado = true` na BD) |
| `GET` | `/api/auth/me` | Autenticado (JWT) | `200`, `401` | Consulta do perfil do utilizador autenticado (sem expor `passwordHash`) |
| `GET` | `/api/categorias` | Público | `200` | Listagem de categorias (`Trabalho`, `Pessoal`, ...) |
| `POST` | `/api/categorias` | `ADMIN` | `201`, `400`, `403` | Criação administrativa de nova categoria |
| `GET` | `/api/prioridades` | Público | `200` | Listagem de prioridades ordenadas por nível (`Alta`=1, `Média`=2, `Baixa`=3) |
| `GET` | `/api/tarefas` | Autenticado (JWT) | `200`, `401` | `ADMIN`: todas as tarefas (com campo `criador`) · `UTILIZADOR`: apenas as suas |
| `POST` | `/api/tarefas` | Autenticado (JWT) | `201`, `400`, `404` | Criação de tarefa associada ao utilizador autenticado (categoria, prioridade, descrição e *deadline*) |
| `PUT` | `/api/tarefas/{id}` | Autenticado (JWT) | `200`, `400`, `404` | Atualização de tarefa (`ADMIN`: qualquer · `UTILIZADOR`: apenas própria) |
| `GET` | `/api/utilizadores` | `ADMIN` | `200`, `403` | Listagem administrativa de contas (sem `passwordHash`) |
| `POST` | `/api/utilizadores` | `ADMIN` | `201`, `400`, `403`, `409` | Criação administrativa de conta (`UTILIZADOR` ou `ADMIN`) |
| `PUT` | `/api/utilizadores/{id}/estado` | `ADMIN` | `200`, `400`, `403`, `404` | Ativação/desativação lógica (`ATIVO` ↔ `INATIVO`), bloqueando autodesativação |

> **Nota de governação:** Os pedidos `DELETE` sobre `/api/tarefas/{id}` e `/api/utilizadores/{id}` foram deliberadamente removidos do contrato para garantir integridade de auditoria e preservação de histórico sem alterar o esquema relacional.

---

## 4. Ponto de Situação e Cronograma (30/12/2026)

### 4.1 Módulos Concluídos, Validados e Em Produção
- [x] **Base de dados normalizada (5 tabelas):** [DataBase/gestao_tarefas.sql](DataBase/gestao_tarefas.sql), [DataBase/Modelo-ER.pdf](DataBase/Modelo-ER.pdf) e diagramas de arquitetura em [drawio/](drawio/).
- [x] **Back-end completo em Spring Boot 4.2.0 (`tarefas-api/`):** 32 classes Java (`.model`, `.repository`, `.dto`, `.config`, `.security`, `.controller`, `RestExceptionHandler`) + teste `TarefasApiApplicationTests.java`, comentadas linha a linha em inglês.
- [x] **Segurança, Auditoria e Governação:** `JwtService` (HS384), `JwtAuthenticationFilter` (validação criptográfica + tabela `tokens_autenticacao`), `PasswordSecurityService` (BCrypt 12 + migração PBKDF2), `SecurityConfig` (JSON UTF-8 `401`/`403`, CORS, RBAC), campo `criador` em `TarefaResponse` e ativação/desativação lógica em `UtilizadorController`.
- [x] **Interface *Web* Trilingue (`EN` | `PT` | `ES`) e Cliente *Desktop* JavaFX:** ambos atualizados para `Bearer JWT`, tema institucional azul, visualização/filtro por criador, agrupamento de duplicadas (`×N`), paginação (15/página) e gestão lógica de contas.
- [x] **Contentorização e Implantação 24/7 na Nuvem:** `tarefas-api/Dockerfile` (*multi-stage* JDK 25 → JRE 25) em produção no **Railway** (`https://gestao-de-tarefas-rest-api-production.up.railway.app`) com MySQL gerido.
- [x] **Validação Funcional e Segurança no Postman:** coleção de 14 pedidos / **22 asserções** executada contra o Railway com **22/22 testes aprovados (100 %)**, incluindo validação de revogação de JWT (`401`) e bateria de **100 iterações**.
- [x] **Infraestrutura dos 3 Testes da UC (Aula 16/12/2026):**
  1. **Desempenho (10 pedidos sequenciais por caso → Volume B + Latência $\mu \pm \sigma$):** [tests/run_api_tests.py](tests/run_api_tests.py).
  2. **Carga (`1`, `10`, `100`, `1 000` pedidos simultâneos → Latência $\mu \pm \sigma$, Respostas OK e Taxa de Erro %):** [tests/run_api_tests.py](tests/run_api_tests.py).
  3. **Usabilidade (SUS público online para 10 participantes):** formulário Google Forms ativo e pronto para análise estatística em https://analysis.sus.tools.
- [x] **Relatório LaTeX e Apresentação MEEC–RINTE:** estrutura atualizada em Português de Portugal (repositório `Gestao_Tarefas_LaTeX_template` e [Apresentacao_Gestao_de_Tarefas_API_REST.pptx](Apresentacao_Gestao_de_Tarefas_API_REST.pptx) com 8 diapositivos e notas orais).

### 4.2 Últimos Passos Antes da Entrega Final (`01/01/2027 às 23:59`)

| Prioridade | Data Alvo | Tarefa Concreta | Critério de Conclusão |
| :---: | :--- | :--- | :--- |
| **1** | **30–31 Dez** | **Registar resultados finais de Desempenho e Carga** | Executar `python3 tests/run_api_tests.py` (`10` sequenciais e `1, 10, 100, 1 000` simultâneos) contra o Railway e preencher as tabelas do Capítulo 4 e Diapositivo 6 |
| **2** | **30–31 Dez** | **Concluir estudo de Usabilidade (SUS, $n = 10$)** | Recolher as 10 respostas reais no Google Forms, processar o CSV em https://analysis.sus.tools e inserir a pontuação SUS no Capítulo 4/5 e Diapositivo 7 |
| **3** | **31 Dez – 01 Jan** | **Compilar PDF final, montar e submeter `T2_1251561.zip`** | Gerar PDF final no TeXposit/LaTeX, validar ausência de segredos em texto limpo no `.zip`, testar o pacote e submeter no Moodle antes das **23:59 de 01/01/2027** |

### 4.3 Cronograma Global do Trabalho N.º 2 (9 Semanas — 2/11/2026 a 1/1/2027)

| Fases / Tarefas | S1 (2/11–8/11) | S2 (9/11–15/11) | S3 (16/11–22/11) | S4 (23/11–29/11) | S5 (30/11–6/12) | S6 (7/12–13/12) | S7 (14/12–20/12) | S8 (21/12–27/12) | S9 (28/12–1/1) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Pesquisa e Revisão Científica** (*b-on*, REST, Spring Boot, JPA, JWT, JavaFX, SUS) | 1 | 1 | 1 | 1 | 1 | 1 | 1 | 0 | 0 |
| **Especificação, Modelo ER (5 tabelas) e Diagramas** | 1 | 1 | 1 | 0 | 1 | 0 | 0 | 0 | 0 |
| **Base de Dados MySQL, TLS/RSA, Túnel `ngrok` e Docker/Railway 24/7** | 0 | 1 | 1 | 1 | 1 | 1 | 0 | 1 | 1 |
| **Back-end Core (`.model`, `.repository`, `BCrypt`)** | 0 | 0 | 0 | 0 | 0 | 1 | 1 | 0 | 0 |
| **JWT HS384, `.dto`, `.controller`, Auditoria e Evolução *JavaFX* / *Web* Trilingue** | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 1 |
| **Validação Postman (22/22), Desempenho, Carga (1–1 000) e Usabilidade (SUS)** | 0 | 0 | 0 | 1 | 1 | 0 | 0 | 1 | 1 |
| **Relatório LaTeX, Apresentação (8 slides) e Submissão `T2_1251561.zip`** | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 1 |

---

## 5. Estrutura do Repositório

```text
Gestao-de-Tarefas-Rest-API/
├── README.md                                          # Este documento (evolução T1 → T2, contrato da API, testes e execução)
├── Apresentacao_Gestao_de_Tarefas_API_REST.pptx       # Apresentação MEEC–RINTE (8 diapositivos + notas orais em PT-PT)
├── Guia_Continuacao_Projeto_Gestao_Tarefas.pdf        # Guia técnico de continuidade
├── TunelnGROK.png                                     # Registo da validação inicial via túnel ngrok
├── DataBase/                                          # Esquema físico MySQL e modelação ER
│   ├── gestao_tarefas.sql                             # DDL + dados iniciais (5 tabelas normalizadas)
│   ├── DATABASEWORKBENCH.sql                          # Exportação auxiliar MySQL Workbench
│   ├── Modelo-ER.pdf / Modelo-ER-darwio.drawio        # Modelo Entidade-Relação oficial
│   └── IMG_20261118_204929140_HDR.jpg                 # Esboço inicial validado em aula
├── drawio/                                            # Diagramas de arquitetura (.drawio)
├── postman/                                           # Coleções e variáveis globais Postman (22/22 asserções)
├── tests/
│   ├── Info-Tests-API.jpg                             # Enunciado dos 3 testes da UC (Aula 16/12/2026)
│   └── run_api_tests.py                               # Suite Python automatizada (Desempenho 10 seq + Carga 1–1 000)
├── Framework JavaFX/                                  # Trabalho N.º 1 (PDFs) + Cliente Desktop JavaFX evoluído
│   ├── JavaFX.pdf                                     # Relatório Trabalho N.º 1
│   ├── Apresentacao_JavaFX.pdf                        # Apresentação Trabalho N.º 1
│   └── P_Tarefas/projeto1/webapp/tarefas/
│       ├── client/                                    # Cliente Desktop JavaFX Bearer JWT (AppTarefas.java, Api.java, JsonSimples.java)
│       └── servidor-tomcat/                           # Interface Web e Servlets legados do T1 (referência histórica)
└── tarefas-api/                                       # Back-end Spring Boot 4.2.0 (Maven / WAR / Docker)
    ├── Dockerfile                                     # Build multi-stage JDK 25 → JRE 25 (Railway 24/7)
    ├── pom.xml                                        # Dependências Spring Boot 4.2.0, JPA, Security, Validation, JJWT 0.13.0
    ├── mvnw / mvnw.cmd                                # Maven Wrapper
    └── src/
        ├── main/
        │   ├── resources/
        │   │   ├── application.properties             # Configuração parametrizada (local + variáveis de ambiente cloud)
        │   │   └── static/index.html                  # Interface Web trilingue (EN/PT/ES), filtro criador, ×N e paginação
        │   └── java/junqueira/dev/eduardo/tarefas_api/
        │       ├── TarefasApiApplication.java         # Classe principal Spring Boot
        │       ├── ServletInitializer.java            # Suporte a deploy WAR em Apache Tomcat 11 externo
        │       ├── config/                            # SecurityConfig, SecurityProperties
        │       ├── security/                          # JwtService (HS384), JwtAuthenticationFilter, PasswordSecurityService
        │       ├── model/                             # 5 entidades JPA (Categoria, Prioridade, Tarefa, TokenAutenticacao, Utilizador)
        │       ├── repository/                        # 5 repositórios Spring Data JPA (com @EntityGraph)
        │       ├── dto/                               # 8 Java Records validados (incluindo TarefaResponse com criador)
        │       └── controller/                        # 6 controladores REST + RestExceptionHandler
        └── test/java/junqueira/dev/eduardo/tarefas_api/
            └── TarefasApiApplicationTests.java        # Teste de arranque do contexto Spring
```

---

## 6. Guia Reproduzível de Execução

### 6.1 Acesso Direto em Produção (24/7 — Recomendado)
- **Interface *Web* Trilingue (`EN` | `PT` | `ES`):** https://gestao-de-tarefas-rest-api-production.up.railway.app
- **Verificação de Disponibilidade da API:**
  ```bash
  curl https://gestao-de-tarefas-rest-api-production.up.railway.app/api/health
  ```

### 6.2 Execução Local (macOS / Linux / Eclipse IDE)

#### Pré-requisitos
- **Java JDK 25+** (ambiente verificado com `javac 27.0.1.1`)
- **MySQL 26.10** (Homebrew — iniciar sempre sem `sudo`)
- **JavaFX SDK 27.0.1** (para compilação/execução do cliente *desktop*)
- **Eclipse IDE for Enterprise Java and Web Developers** (com *Spring Tools 5.5.0*) ou **VS Code**
- **Python 3** (opcional, para executar a suite `tests/run_api_tests.py`)

#### 1. Arrancar e Validar a Base de Dados MySQL Local
```bash
# Iniciar o serviço MySQL (sem sudo)
brew services start mysql

# Verificar a ligação da conta dedicada da API (introduzir a palavra-passe configurada quando solicitada)
mysql -h 127.0.0.1 -P 3306 -u gestao-tarefas-api -p -e "SELECT 'MYSQL_OK', DATABASE();" gestao_de_tarefas_base_dados
```

#### 2. Executar o *Back-end* Spring Boot (`tarefas-api/`)
```bash
cd tarefas-api && ./mvnw spring-boot:run
```
- **No Eclipse IDE:** clique direito em `tarefas-api` → **`Run As` → `Spring Boot App`** (ou através do painel *Boot Dashboard*).
- **Gerar pacote `.war` para *deploy* em *Apache Tomcat 11* externo:**
  ```bash
  cd tarefas-api && ./mvnw clean package
  ```
- **Executar em contentor *Docker* local:**
  ```bash
  docker build -t tarefas-api ./tarefas-api
  ```

#### 3. Compilar e Executar o Cliente *Desktop* JavaFX
*(Aponta por omissão à instância 24/7 no Railway; o campo de URL pode ser alterado na janela de *login* para `http://localhost:8080/api`.)*
```bash
cd "Framework JavaFX/P_Tarefas/projeto1/webapp/tarefas/client"
javac --encoding UTF-8 -d out --module-path ../../../javafx-sdk-27.0.1/lib --add-modules javafx.controls JsonSimples.java Api.java AppTarefas.java
java --module-path ../../../javafx-sdk-27.0.1/lib --add-modules javafx.controls -cp out AppTarefas
```

#### 4. Executar a Suite de Testes de Desempenho (10 seq.) e Carga (`1`, `10`, `100`, `1 000`)
```bash
python3 tests/run_api_tests.py https://gestao-de-tarefas-rest-api-production.up.railway.app admin <PASSWORD_ADMIN>
```

---

## 7. Checklist Final para o Pacote `T2_1251561.zip`

- [ ] Ficheiro comprimido nomeado exatamente `T2_1251561.zip`.
- [x] *Script* SQL normalizado ([DataBase/gestao_tarefas.sql](DataBase/gestao_tarefas.sql)) e [DataBase/Modelo-ER.pdf](DataBase/Modelo-ER.pdf).
- [x] Código *back-end* Spring Boot (`tarefas-api/`, com `Dockerfile`, comentários em inglês e sem credenciais sensíveis em texto limpo).
- [x] Código *front-end* **JavaFX** (`Framework JavaFX/.../client/`) e interface **Web** trilingue (`tarefas-api/src/main/resources/static/index.html`) integrados com `Bearer JWT`.
- [x] Coleção de testes Postman (22/22 asserções aprovadas) e *script* de avaliação (`tests/run_api_tests.py`).
- [ ] Resultados finais de Desempenho (`10` seq.), Carga (`1–1 000`) e Usabilidade (**SUS**, $n=10$) inseridos no Relatório e na Apresentação.
- [ ] Relatório Técnico-Científico final em PDF (template LaTeX ISEP/MEEC).
- [x] Apresentação institucional MEEC–RINTE ([Apresentacao_Gestao_de_Tarefas_API_REST.pptx](Apresentacao_Gestao_de_Tarefas_API_REST.pptx)) pronta para defesa oral.

---

## 8. Ligações e Documentos de Referência

- **Aplicação Web & API REST 24/7 (Railway HTTPS):** https://gestao-de-tarefas-rest-api-production.up.railway.app
- **Questionário de Usabilidade SUS (Google Forms — 10 participantes):** https://docs.google.com/forms/d/e/1FAIpQLScpy8FLoi9-ZSPdHlxDBWqqVw3X0spqZ7ch0NzGuEqd4VyFMQ/viewform
- **Ferramenta de Análise Estatística SUS:** https://analysis.sus.tools
- **Repositório GitHub — API REST & Clientes:** https://github.com/JunqueiraDevEduardo/Gestao-de-Tarefas-Rest-API
- **Repositório GitHub — Relatório Trabalho N.º 2 (LaTeX ISEP/MEEC):** https://github.com/JunqueiraDevEduardo/Gestao_Tarefas_LaTeX_template
- **Editor TeXposit do Relatório Trabalho N.º 2:** https://app.texposit.com/editor/677dcf4a-b541-45e9-8f24-2b87e3d2eb3c/view
- **Apresentação Trabalho N.º 2 (API REST Gestão de Tarefas):** [Apresentacao_Gestao_de_Tarefas_API_REST.pptx](Apresentacao_Gestao_de_Tarefas_API_REST.pptx)
- **Modelo ER Interativo (*dbdiagram.io*):** https://dbdiagram.io/d/6b04bfe86514799802e5b05b
- **Pasta de Documentação (*Google Drive*):** https://drive.google.com/file/d/1r79JVlt6nKnhzMiRoAQOSb67hfAkc3c7/view?usp=drive_link
- **Relatório Trabalho N.º 1 (JavaFX):** [Framework JavaFX/JavaFX.pdf](Framework%20JavaFX/JavaFX.pdf)
- **Apresentação Trabalho N.º 1 (JavaFX):** [Framework JavaFX/Apresentacao_JavaFX.pdf](Framework%20JavaFX/Apresentacao_JavaFX.pdf)
- **Guia Técnico de Continuidade:** [Guia_Continuacao_Projeto_Gestao_Tarefas.pdf](Guia_Continuacao_Projeto_Gestao_Tarefas.pdf)
