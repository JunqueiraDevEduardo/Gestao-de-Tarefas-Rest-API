# Sistema Distribuído de Gestão de Tarefas — Evolução do Trabalho N.º 1 (JavaFX) para o Trabalho N.º 2 (API REST Spring Boot)

**Instituição:** Instituto Superior de Engenharia do Porto (ISEP) — Politécnico do Porto  
**Departamento:** Departamento de Engenharia Eletrotécnica (DEE)  
**Curso:** Mestrado em Engenharia Eletrotécnica e de Computadores (MEEC) — Área de Especialização em Automação e Sistemas  
**Unidade Curricular:** Redes Inteligentes e Serviços (RINTE)  
**Estudante:** Eduardo Miguel Moreira Junqueira (N.º 1251561)  
**Docente / Orientação:** Prof.ª Benedita Malheiro  
**Entrega Final (Trabalho N.º 2):** `T2_1251561.zip` — Data limite: **1 de janeiro de 2027 às 23:59**

---

## 1. Nota de Enquadramento e Evolução do Projeto

Este repositório documenta, de forma transparente e incremental, toda a evolução da aplicação distribuída de **Gestão de Tarefas** desenvolvida no âmbito da UC de **RINTE**, desde a primeira prova de conceito centrada na tecnologia **JavaFX** (Trabalho N.º 1, entregue a 1 de novembro de 2026) até à arquitetura atual baseada numa **API REST completa em Spring Boot** integrada com **MySQL**, **JWT** e o cliente gráfico **JavaFX** (Trabalho N.º 2).

### 1.1 Ponto de Partida — Trabalho N.º 1 (*Framework JavaFX*)

Na primeira fase do projeto ([Framework 1/JavaFX.pdf](Framework%201/JavaFX.pdf) e [Framework 1/Apresentacao_JavaFX.pdf](Framework%201/Apresentacao_JavaFX.pdf)), o foco principal foi estudar a tecnologia **JavaFX** (*OpenJFX*) e demonstrar a sua integração numa arquitetura distribuída de três camadas:

- **Cliente Gráfico (Camada 1):** aplicação *desktop* em JavaFX (`AppTarefas.java`, `Api.java`, `JsonSimples.java`) e interface *Web* auxiliar (`index.html`), comunicando por HTTP/JSON.
- **Servidor (Camada 2):** *Jakarta Servlets* manuais (`LoginServlet`, `LogoutServlet`, `TarefasServlet`, `UtilizadoresServlet`) executados em *Apache Tomcat 11*, com construção manual de JSON (`Json.java`), acesso direto via JDBC (`Db.java`) e sessões mantidas por *cookie* (`JSESSIONID`).
- **Base de Dados (Camada 3):** modelo relacional simplificado em *MySQL* com apenas **2 tabelas** (`utilizadores` e `tarefas`), distinguindo dois perfis de acesso (`ADMIN` e `UTILIZADOR`).

No encerramento do Trabalho N.º 1 (Secção 5.3 do relatório), ficaram claramente identificadas as limitações a superar no Trabalho N.º 2: a necessidade de reforçar a segurança da comunicação com **tokens de autenticação com tempo de vida limitado** e de **estender o modelo de dados** para suportar categorias, prioridades, prazos e maior rigor estrutural no *back-end*.

### 1.2 Decisões Técnicas e Evolução para o Trabalho N.º 2 (*API REST Spring Boot*)

Após a revisão do Modelo Entidade-Relação (ER) com a docente e a análise das limitações da abordagem anterior com *Servlets* manuais, o projeto evoluiu de forma estruturada nas três camadas:

1. **Normalização da Base de Dados (de 2 para 5 tabelas):**
   - O esquema [P_Tarefas/projeto1/gestao_tarefas.sql](P_Tarefas/projeto1/gestao_tarefas.sql) foi revisto e normalizado para cinco tabelas relacionadas por chaves estrangeiras consistentes: `utilizadores`, `categorias`, `prioridades`, `tarefas` (agora com `descricao`, `categoria_id`, `prioridade_id` e `deadline`) e **`tokens_autenticacao`**.
   - Seguindo o requisito de segurança validado em aula, a tabela `tokens_autenticacao` inclui os campos `token` (`VARCHAR(512) UNIQUE`), `usado` (`BOOLEAN DEFAULT FALSE`), `criado_em` e `expira_em`, permitindo controlar explicitamente a expiração e impedir a reutilização de *tokens* após *logout* ou revogação.
   - A ligação à base de dados continua a respeitar o **princípio do menor privilégio**, utilizando uma conta dedicada (`gestao-tarefas-api`) restrita exclusivamente ao esquema `gestao_de_tarefas_base_dados`.

2. **Escolha Tecnológica do *Back-end* (Estudo Comparativo):**
   - Para substituir os *Servlets* manuais por uma API REST completa e escalável, foram avaliadas três opções: *Apache Axis2* (orientado a SOAP/XML), *Jersey* (JAX-RS) e **Spring Boot**.
   - Optou-se por **Spring Boot 4.2.0** (Maven, empacotamento `WAR`, Java 25) por assegurar serialização JSON automática, gestão limpa de CORS, persistência declarativa com *Spring Data JPA* / *Hibernate 7.4*, *Spring Security* integrado e dupla compatibilidade de execução: **Apache Tomcat 11 embutido** em desenvolvimento e geração de `.war` para *deploy* em **Tomcat 11 externo**.

3. **Segurança Moderna com Migração Sem Quebras (*JWT + BCrypt*):**
   - A autenticação passou de sessões por *cookie* (`JSESSIONID`) para um modelo *stateless* com **JSON Web Tokens (JJWT 0.13.0, HS256)** enviados no cabeçalho `Authorization: Bearer <token>` e validados em conjunto com a tabela `tokens_autenticacao`.
   - Para as palavras-passe, adotou-se **BCrypt (força 12)** nos novos registos, mantendo em `PasswordSecurityService` compatibilidade de verificação (e migração transparente) com os *hashes* **PBKDF2 (120 000 iterações)** herdados do Trabalho N.º 1 (`admin` e `eduardo`), evitando perda de acesso às contas iniciais.

4. **Continuidade e Evolução do Cliente *JavaFX* e da Interface *Web*:**
   - O **JavaFX não é substituído** — permanece como o cliente *desktop* oficial na Camada de Apresentação, desacoplado do *back-end* e da base de dados. Na fase final deste trabalho, `Api.java`, `AppTarefas.java` e `index.html` serão adaptados para autenticarem por `Bearer JWT` e tirarem partido das novas entidades (`categorias`, `prioridades`, `descricao` e `deadline`).

5. **Desafios Técnicos Reais Superados Durante o Desenvolvimento:**
   - Resolução de conflitos de esquema e chaves estrangeiras na recriação limpa do MySQL (`Erro 3734`).
   - Diagnóstico e correção da autenticação `caching_sha2_password` no *MySQL 26.10* em macOS Apple Silicon (permissões `0600` nas chaves privadas `server-key.pem` e `private_key.pem` para ativação real de TLS/RSA no *MySQL Workbench* e no conector JDBC).
   - Organização do ambiente de desenvolvimento com migração de VS Code para **Eclipse IDE for Enterprise Java and Web Developers** com *Spring Tools 5.5.0*, versionamento estruturado por *Pull Requests* no GitHub (`#1` a `#4`) e exposição segura da API local via túnel HTTPS **ngrok** para testes remotos e de carga no *Postman*.

---

## 2. Quadro Comparativo: Trabalho N.º 1 vs. Trabalho N.º 2

| Dimensão Técnica | Trabalho N.º 1 (*Framework JavaFX*) | Trabalho N.º 2 (*Sistema Gestão de Tarefas — API REST*) |
| :--- | :--- | :--- |
| **Camada de Apresentação** | Cliente *JavaFX* + *Web* básico (título e estado) | Cliente *JavaFX* + *Web* evoluídos (JWT, categorias, prioridades, descrição e prazo) |
| **Camada *Back-end*** | *Jakarta Servlets* manuais no *Tomcat 11* | **Spring Boot 4.2.0** (Maven, `WAR`, *Spring WebMVC*, *Tomcat 11* embutido/externo) |
| **Serialização JSON** | Construção manual de *strings* (`Json.java`) | Serialização automática (*Jackson 3*) com **DTOs** validados (`Bean Validation`) |
| **Persistência de Dados** | JDBC manual (`Db.java`, `PreparedStatement`) | **Spring Data JPA** + *Hibernate ORM 7.4* + *HikariCP* |
| **Modelo Relacional (MySQL)** | 2 tabelas (`utilizadores`, `tarefas`) | **5 tabelas normalizadas** (`utilizadores`, `tokens_autenticacao`, `categorias`, `prioridades`, `tarefas`) |
| **Autenticação e Sessão** | *Cookie* de sessão (`JSESSIONID`) | **Stateless JWT (HS256)** + controlo de revogação (`usado`, `expira_em`) em BD |
| **Segurança de Palavras-Passe** | PBKDF2 (`120 000` iterações) | **BCrypt (força 12)** com migração transparente de *hashes* PBKDF2 legados |
| **Exposição e Testes** | Testes funcionais manuais locais (8 casos) | Testes funcionais + segurança JWT + **testes de carga Postman (1 a 100 VUs)** via `localhost` e `ngrok` |

---

## 3. Arquitetura e Contrato da API REST (Alvo Final do T2)

```text
[ Cliente Desktop JavaFX (AppTarefas + Api.java) ] ─┐
[ Interface Web (index.html + fetch)             ] ─┼─► HTTP / JSON (Bearer JWT) ─► [ Spring Boot 4.2.0 (:8080) ] ─► [ MySQL 26.10 (:3306) ]
[ Postman (Testes Funcionais e Carga 1–100 VUs)  ] ─┘     (via localhost / ngrok)     (Security → Controller → JPA)    (5 tabelas normalizadas)
```

### *Endpoints* Planeados e Regras de Autorização

| Método | *Endpoint* | Acesso | Descrição |
| :---: | :--- | :--- | :--- |
| `GET` | `/api/health` | Público | Verificação do estado da API |
| `POST` | `/api/auth/register` | Público | Registo de novo utilizador com *hash* **BCrypt 12** |
| `POST` | `/api/auth/login` | Público | Autenticação, emissão de **JWT** e registo em `tokens_autenticacao` |
| `POST` | `/api/auth/logout` | Autenticado (JWT) | Invalidação do *token* atual (`usado = true` na BD) |
| `GET` | `/api/auth/me` | Autenticado (JWT) | Consulta do perfil do utilizador autenticado |
| `GET` | `/api/categorias` | Público | Listagem de categorias (`Trabalho`, `Pessoal`, ...) |
| `POST` | `/api/categorias` | `ADMIN` | Criação de nova categoria |
| `GET` | `/api/prioridades` | Público | Listagem de prioridades ordenadas por nível (`Alta`, `Média`, `Baixa`) |
| `GET` | `/api/tarefas` | Autenticado (JWT) | `ADMIN`: todas as tarefas · `UTILIZADOR`: apenas as suas |
| `POST` | `/api/tarefas` | Autenticado (JWT) | Criação de tarefa (com categoria, prioridade, descrição e *deadline*) |
| `PUT` | `/api/tarefas/{id}` | Autenticado (JWT) | Atualização de tarefa (`ADMIN`: qualquer · `UTILIZADOR`: apenas própria) |
| `DELETE` | `/api/tarefas/{id}` | `ADMIN` | Eliminação de tarefa (utilizador comum recebe `403 Forbidden`) |
| `GET/POST/DELETE` | `/api/utilizadores` | `ADMIN` | Gestão administrativa de contas de utilizador |

---

## 4. Ponto de Situação Honesto e Tudo o que Falta para Concluir (20/12/2026)

### 4.1 O que já está concluído e integrado em `main`
- [x] **Base de dados normalizada (5 tabelas):** [P_Tarefas/projeto1/gestao_tarefas.sql](P_Tarefas/projeto1/gestao_tarefas.sql), `Modelo-ER.pdf` e diagramas de arquitetura em `drawio/`.
- [x] **Infraestrutura validada:** *MySQL 26.10* com TLS/RSA operacional, utilizador dedicado `gestao-tarefas-api`, túnel `ngrok` e coleção base de testes de carga no *Postman*.
- [x] **Núcleo Spring Boot (`tarefas-api/`):** `pom.xml` (Spring Boot `4.2.0`, WebMVC, JPA, Security, Validation, MySQL Driver, JJWT `0.13.0`), `application.properties`, `TarefasApiApplication.java` e `ServletInitializer.java` (arranque validado em ~1,5 s ligado ao MySQL).
- [x] **Camada `.model` (5/5 entidades JPA concluídas):** `Categoria`, `Prioridade`, `Utilizador`, `TokenAutenticacao`, `Tarefa`.
- [x] **Camada `.repository` (5/5 repositórios JPA concluídos):** `CategoriaRepository`, `PrioridadeRepository`, `UtilizadorRepository`, `TokenAutenticacaoRepository`, `TarefaRepository`.
- [x] **Camada de Segurança (base concluída):** `SecurityProperties.java` (`@ConfigurationProperties("app.security")`) e `PasswordSecurityService.java` (BCrypt 12 + verificação/migração PBKDF2).

### 4.2 O que falta implementar e validar até 01/01/2027 às 23:59 (12 dias restantes)

| Prioridade | Datas Alvo | Tarefa Concreta | Critério de Conclusão |
| :---: | :--- | :--- | :--- |
| **1** | **21 Dez** | **Finalizar `.security` e `.config`** (`JwtService.java`, `JwtAuthenticationFilter.java`, `SecurityConfig.java` — atualmente criados como esqueletos) | Emissão e validação HS256 operacionais + verificação em `tokens_autenticacao` (`usado = false`, `expira_em`) |
| **2** | **21–22 Dez** | **Implementar `.dto` e `.controller`** (`LoginRequest`, `RegisterRequest`, `AuthResponse`, `TarefaRequest`, `TarefaResponse`, `AuthController`, `TarefaController`, `CategoriaController`, `PrioridadeController`, `UtilizadorController` e `@RestControllerAdvice`) | Todos os *endpoints* da Secção 3 a responder em JSON com códigos HTTP corretos (`200`, `201`, `400`, `401`, `403`, `404`) |
| **3** | **23–24 Dez** | **Validação funcional e de segurança (Postman)** | Testar Registo → Login (JWT) → CRUD Tarefas → Regras `ADMIN`/`UTILIZADOR` → Logout (`usado = true`) → Rejeição (`401`) ao tentar reutilizar *token* revogado |
| **4** | **25–26 Dez** | **Atualizar clientes *JavaFX* e *Web*** (`Api.java`, `AppTarefas.java`, `index.html`) | Autenticação por `Authorization: Bearer <JWT>`, suporte a categorias/prioridades/prazos e recolha de capturas de ecrã para o relatório |
| **5** | **27–28 Dez** | **Testes de carga e empacotamento `.war`** | Executar *Collection Runner* no *Postman* (1, 5, 10, 50 e 100 VUs durante 15 s) em `localhost` e via `ngrok`; gerar `.war` com `./mvnw clean package` e recolher gráficos de latência/*throughput* |
| **6** | **29–30 Dez** | **Relatório Técnico-Científico (LaTeX — ISEP MEEC)** | Redigir Capítulos 1 a 5 (incluindo evolução T1→T2, arquitetura, segurança JWT/BCrypt, resultados funcionais e de carga, limitações e referências científicas *b-on*/IEEE) |
| **7** | **31 Dez – 01 Jan** | **Apresentação + Montagem e Submissão de `T2_1251561.zip`** | Concluir diapositivos MEEC–RINTE, remover segredos em texto limpo antes da entrega final, testar o `.zip` e submeter no Moodle antes das **23:59 de 01/01/2027** |

### 4.3 Cronograma Global do Trabalho N.º 2 (9 Semanas — 2/11/2026 a 1/1/2027)

| Fases / Tarefas | S1 (2/11–8/11) | S2 (9/11–15/11) | S3 (16/11–22/11) | S4 (23/11–29/11) | S5 (30/11–6/12) | S6 (7/12–13/12) | S7 (14/12–20/12) | S8 (21/12–27/12) | S9 (28/12–1/1) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Pesquisa e Revisão Científica** (*b-on*, REST, Spring Boot, JPA, JWT, JavaFX) | 1 | 1 | 1 | 1 | 1 | 1 | 1 | 0 | 0 |
| **Especificação, Modelo ER (5 tabelas) e Diagramas** | 1 | 1 | 1 | 0 | 1 | 0 | 0 | 0 | 0 |
| **Base de Dados MySQL, TLS/RSA e Túnel `ngrok`** | 0 | 1 | 1 | 1 | 1 | 1 | 0 | 0 | 0 |
| **Back-end Core (`.model`, `.repository`, `BCrypt`)** | 0 | 0 | 0 | 0 | 0 | 1 | 1 | 0 | 0 |
| **JWT, `.dto`, `.controller` e Evolução *JavaFX* / *Web*** | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 0 |
| **Validação Funcional, Segurança e Testes de Carga (1–100 VUs)** | 0 | 0 | 0 | 1 | 1 | 0 | 0 | 1 | 1 |
| **Relatório LaTeX, Apresentação e Submissão `T2_1251561.zip`** | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 1 |

---

## 5. Estrutura do Repositório

```text
Gest-o-de-Tarefas-JavaFX/
├── README.md                                  # Este documento (evolução T1 → T2, planeamento e execução)
├── Guia_Continuacao_Projeto_Gestao_Tarefas.pdf
├── Framework 1/                               # Trabalho N.º 1 (JavaFX.pdf e Apresentacao_JavaFX.pdf)
├── drawio/                                    # Diagramas de arquitetura (.drawio)
├── P_Tarefas/projeto1/
│   ├── gestao_tarefas.sql                     # Esquema físico MySQL (5 tabelas + dados iniciais)
│   ├── Modelo-ER-darwio.drawio / Modelo-ER.pdf
│   ├── postman/collections/                   # Coleção Postman (testes funcionais e carga)
│   └── webapp/tarefas/
│       ├── client/                            # Cliente Desktop JavaFX (AppTarefas.java, Api.java, JsonSimples.java)
│       └── servidor-tomcat/                   # Interface Web (index.html) e Servlets legados do T1
└── tarefas-api/                               # Back-end Spring Boot 4.2.0 (Maven / WAR)
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src/main/
        ├── resources/application.properties
        └── java/junqueira/dev/eduardo/tarefas_api/
            ├── TarefasApiApplication.java     # Classe principal Spring Boot
            ├── ServletInitializer.java        # Suporte a deploy WAR em Tomcat 11
            ├── model/                         # [Concluído] 5 entidades JPA
            ├── repository/                    # [Concluído] 5 repositórios Spring Data JPA
            ├── config/                        # SecurityProperties [Concluído], SecurityConfig [A concluir]
            ├── security/                      # PasswordSecurityService [Concluído], JwtService & Filter [A concluir]
            ├── dto/                           # [Planeado] Java Records com validação
            └── controller/                    # [Planeado] Controladores REST (@RestController)
```

---

## 6. Guia Reproduzível de Execução (macOS / Eclipse IDE)

### Pré-requisitos
- **Java JDK 25+** (ambiente verificado com `javac 27.0.1.1`)
- **MySQL 26.10** (Homebrew — iniciar sempre sem `sudo`)
- **JavaFX SDK 27.0.1** (em `P_Tarefas/projeto1/javafx-sdk-27.0.1/`)
- **Eclipse IDE for Enterprise Java and Web Developers** (com *Spring Tools 5.5.0*) ou **VS Code**

### 1. Arrancar e Validar a Base de Dados MySQL
```bash
# Iniciar o serviço MySQL (sem sudo)
brew services start mysql

# Verificar a ligação da conta dedicada da API (introduzir a palavra-passe configurada quando solicitada)
mysql -h 127.0.0.1 -P 3306 -u gestao-tarefas-api -p -e "SELECT 'MYSQL_OK', DATABASE();" gestao_de_tarefas_base_dados
```

### 2. Executar o *Back-end* Spring Boot (`tarefas-api`)
```bash
cd tarefas-api && ./mvnw spring-boot:run
```
- **No Eclipse IDE:** clique direito em `tarefas-api` → **`Run As` → `Spring Boot App`** (ou através do painel *Boot Dashboard*).
- **Gerar pacote `.war` para *deploy* em Tomcat 11 externo:**
  ```bash
  cd tarefas-api && ./mvnw clean package
  ```

### 3. Compilar e Executar o Cliente *Desktop* JavaFX
```bash
cd P_Tarefas/projeto1/webapp/tarefas/client
javac --encoding UTF-8 -d out --module-path ../../../javafx-sdk-27.0.1/lib --add-modules javafx.controls Api.java JsonSimples.java AppTarefas.java
java --module-path ../../../javafx-sdk-27.0.1/lib --add-modules javafx.controls -cp out AppTarefas
```

### 4. Exposição Pública Temporária para Testes de Carga / Remotos
```bash
ngrok http 8080
```

---

## 7. Checklist Final para o Pacote `T2_1251561.zip`

- [ ] Ficheiro comprimido nomeado exatamente `T2_1251561.zip`.
- [ ] *Script* SQL atualizado (`gestao_tarefas.sql`) e `Modelo-ER.pdf`.
- [ ] Código *back-end* Spring Boot (`tarefas-api/`, sem ficheiros temporários/credenciais sensíveis).
- [ ] Código *front-end* **JavaFX** (`client/`) e interface **Web** (`index.html`) integrados com JWT.
- [ ] Coleção de testes Postman atualizada (`Testes_ngrok.postman_collection.json`) e resultados dos testes de carga (1–100 VUs).
- [ ] Relatório Técnico-Científico final em PDF (template LaTeX ISEP/MEEC).
- [ ] Apresentação institucional (MEEC–RINTE) pronta para defesa oral.

---

## 8. Ligações e Documentos de Referência

- **Modelo ER Interativo (*dbdiagram.io*):** https://dbdiagram.io/d/6b04bfe86514799802e5b05b
- **Pasta de Documentação (*Google Drive*):** https://drive.google.com/file/d/1r79JVlt6nKnhzMiRoAQOSb67hfAkc3c7/view?usp=drive_link
- **Relatório Trabalho N.º 1 (JavaFX):** [Framework 1/JavaFX.pdf](Framework%201/JavaFX.pdf)
- **Apresentação Trabalho N.º 1 (JavaFX):** [Framework 1/Apresentacao_JavaFX.pdf](Framework%201/Apresentacao_JavaFX.pdf)
- **Guia Técnico de Continuidade:** [Guia_Continuacao_Projeto_Gestao_Tarefas.pdf](Guia_Continuacao_Projeto_Gestao_Tarefas.pdf)
- **Repositório GitHub de Relatório Trabalho N.º 2 (API REST Gestão de Tarefas):** https://github.com/JunqueiraDevEduardo/Gestao_Tarefas_LaTeX_template.git
- **Relatório Trabalho N.º 2 (API REST Gestão de Tarefas) TeXposit:** https://app.texposit.com/editor/677dcf4a-b541-45e9-8f24-2b87e3d2eb3c/view
- **Apresentação Trabalho N.º 2 (API REST Gestão de Tarefas):** 
