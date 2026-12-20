# Planeamento Técnico-Científico — Trabalho N.º 2 (*Gestão de Tarefas*)

**Instituição:** Instituto Superior de Engenharia do Porto (ISEP) — Departamento de Engenharia Eletrotécnica (DEE)  
**Curso:** Mestrado em Engenharia Eletrotécnica e de Computadores (MEEC) — Área de Especialização em Automação e Sistemas  
**Unidade Curricular:** Redes Inteligentes e Serviços (RINTE)  
**Autor:** Eduardo Miguel Moreira Junqueira (N.º 1251561)  
**Orientação Científica:** Prof.ª Benedita Malheiro  
**Data de Referência:** 20 de dezembro de 2026  
**Data Limite de Submissão:** Sexta-feira, 1 de janeiro de 2027 às 23:59 (*12 dias restantes*)  
**Pacote de Entrega:** `T2_1251561.zip` (Código + Base de Dados + Relatório + Apresentação)

---

## 1. Texto Formal para a Secção `1.3 Planeamento` do Relatório (Estilo ISEP / MEEC)

> [!TIP]
> O texto e a tabela abaixo seguem rigorosamente o registo académico, a estrutura e a notação da **Secção 1.3** do relatório do Trabalho N.º 1 ([JavaFX.pdf](file:///home/antigravity/JunqueiraDevEduardo/Gest-o-de-Tarefas-JavaFX/Framework%201/JavaFX.pdf)), estando prontos a integrar diretamente no documento do Trabalho N.º 2.

### 1.3 Planeamento

Dando continuidade ao trabalho desenvolvido na primeira entrega da Unidade Curricular (UC) de Redes Inteligentes e Serviços (RINTE) — onde foi validada a arquitetura distribuída de três camadas com cliente gráfico *JavaFX*, servidor *Apache Tomcat* e base de dados *MySQL* —, o Trabalho N.º 2 centra-se na consolidação e evolução do sistema distribuído de **Gestão de Tarefas** para uma arquitetura *back-end* profissional baseada em *Spring Boot*, com persistência *Java Persistence API* (JPA), modelo relacional normalizado de cinco entidades, autenticação *stateless* baseada em *JSON Web Tokens* (JWT) com controlo de revogação em base de dados e cifragem segura de palavras-passe (*BCrypt*).

A Tabela 1.1 apresenta o cronograma das principais fases executadas e planeadas de forma autónoma ao longo de 9 semanas, compreendidas entre 2 de novembro de 2026 (imediatamente após a conclusão do Trabalho N.º 1) e a data limite de submissão a 1 de janeiro de 2027.

| Fases / Tarefas | S1 (2/11–8/11) | S2 (9/11–15/11) | S3 (16/11–22/11) | S4 (23/11–29/11) | S5 (30/11–6/12) | S6 (7/12–13/12) | S7 (14/12–20/12) | S8 (21/12–27/12) | S9 (28/12–1/1) | Estado |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| **Pesquisa e Revisão Científica** (*b-on*, REST, Spring Boot, JPA, JWT) | 1 | 1 | 1 | 1 | 1 | 1 | 1 | 0 | 0 | Concluído |
| **Especificação, Modelo ER e Arquitetura** (5 entidades, diagramas) | 1 | 1 | 1 | 0 | 1 | 0 | 0 | 0 | 0 | Concluído |
| **Implementação da Base de Dados e Infraestrutura** (MySQL, TLS, ngrok) | 0 | 1 | 1 | 1 | 1 | 1 | 0 | 0 | 0 | Concluído |
| **Implementação *Back-end* — Núcleo e Segurança** (Spring Boot, JPA, JWT, BCrypt) | 0 | 0 | 0 | 0 | 0 | 1 | 1 | 0 | 0 | Concluído |
| **Implementação *Back-end* — DTOs, Controladores REST e Integração Clientes** | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | Em curso / Planeado |
| **Validação Funcional e Testes de Carga** (Postman 1–100 VUs, JavaFX, Web) | 0 | 0 | 0 | 1 | 1 | 0 | 0 | 1 | 1 | Parcial / Planeado |
| **Relatório Técnico-Científico e Apresentação** (LaTeX, Slides, `T2_1251561.zip`) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 1 | Planeado |

*Tabela 1.1: Cronograma das tarefas do Trabalho N.º 2 (2 de novembro de 2026 a 1 de janeiro de 2027). Legenda: `1` — atividade ativa na semana; `0` — atividade inativa.*

### Código LaTeX Equivalente (Pronto a Colar no Template ISEP)

```latex
\section{Planeamento}

A Tabela~\ref{tab:cronograma_t2} apresenta o cronograma das principais atividades
desenvolvidas e planeadas de forma autónoma ao longo de 9 semanas, entre a conclusão
do Trabalho N.\textsuperscript{o}~1 (2 de novembro de 2026) e a data limite de
submissão do Trabalho N.\textsuperscript{o}~2 (1 de janeiro de 2027).

\begin{table}[htbp]
\centering
\caption{Cronograma das tarefas do Trabalho N.\textsuperscript{o}~2.}
\label{tab:cronograma_t2}
\scriptsize
\setlength{\tabcolsep}{3.5pt}
\begin{tabular}{|l|c|c|c|c|c|c|c|c|c|}
\hline
\rowcolor{gray!25}
\textbf{Tarefas} & \textbf{S1} & \textbf{S2} & \textbf{S3} & \textbf{S4} & \textbf{S5} & \textbf{S6} & \textbf{S7} & \textbf{S8} & \textbf{S9} \\
\rowcolor{gray!15}
 & 2/11--8/11 & 9/11--15/11 & 16/11--22/11 & 23/11--29/11 & 30/11--6/12 & 7/12--13/12 & 14/12--20/12 & 21/12--27/12 & 28/12--1/1 \\
\hline
Pesquisa & \cellcolor{violet!55}1 & \cellcolor{violet!55}1 & \cellcolor{violet!55}1 & \cellcolor{violet!55}1 & \cellcolor{violet!55}1 & \cellcolor{violet!55}1 & \cellcolor{violet!55}1 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 \\
\hline
Arquitetura e BD & \cellcolor{teal!45}1 & \cellcolor{teal!45}1 & \cellcolor{teal!45}1 & \cellcolor{teal!45}1 & \cellcolor{teal!45}1 & \cellcolor{teal!45}1 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 \\
\hline
Implementação API & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{cyan!60}1 & \cellcolor{cyan!60}1 & \cellcolor{cyan!60}1 & \cellcolor{gray!20}0 \\
\hline
Validação e Carga & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{orange!65}1 & \cellcolor{orange!65}1 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{orange!65}1 & \cellcolor{orange!65}1 \\
\hline
Relatório e Slides & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{gray!20}0 & \cellcolor{green!55!black!65}1 & \cellcolor{green!55!black!65}1 \\
\hline
\end{tabular}
\end{table}
```

---

## 2. Ponto de Situação Rigoroso (Baseado no Repositório Git Atual)

```mermaid
flowchart LR
    A["Fase 1: Arquitetura & BD (Concluída)"] --> B["Fase 2: Spring Boot Core, Models & Repositories (Concluída)"]
    B --> C["Fase 3: Segurança JWT & BCrypt (Concluída)"]
    C --> D["Fase 4: DTOs & Controllers REST (A Realizar)"]
    D --> E["Fase 5: Integração JavaFX/Web & Testes de Carga (A Realizar)"]
    E --> F["Fase 6: Relatório, Apresentação & T2_1251561.zip (A Realizar)"]
```

### 2.1 Trabalho Já Executado e Validado (S1 a S7 — até 20/12/2026)

Com base no estado verificado no ramo `main` do repositório (até ao *Pull Request* `#4`, *commit* `07ee5d4`), encontram-se **concluídas** as seguintes componentes de engenharia:

1. **Revisão e Normalização do Modelo de Dados Relacional (`MySQL 26.10`):**
   - Evolução do esquema simplificado de 2 tabelas do T1 para um modelo normalizado de **5 tabelas** em [gestao_tarefas.sql](file:///home/antigravity/JunqueiraDevEduardo/Gest-o-de-Tarefas-JavaFX/P_Tarefas/projeto1/gestao_tarefas.sql): `utilizadores`, `tokens_autenticacao` (com campo `usado BOOLEAN`, `criado_em` e `expira_em`, cumprindo o requisito de não reutilização de *tokens*), `categorias`, `prioridades` e `tarefas`.
   - Criação do utilizador dedicado `gestao-tarefas-api` (princípio do menor privilégio) e resolução de autenticação segura `caching_sha2_password` com chaves RSA/TLS em macOS Apple Silicon e *MySQL Workbench*.
2. **Revisão da Arquitetura Distribuída de 3 Camadas e Estudo Comparativo:**
   - Elaboração e revisão dos diagramas de arquitetura em `drawio/` (`Arquitetura_Gestao_de_Tarefas_Corrigida.drawio`) e do Modelo ER (`Modelo-ER-darwio.drawio`).
   - Análise comparativa entre *Apache Axis2* (SOAP/XML), *Jersey* (JAX-RS) e *Spring Boot*, fundamentando a adoção de **Spring Boot 4.2.0** (empacotamento `WAR`, compatível quer com Tomcat embutido quer com *deploy* em *Apache Tomcat 11*).
   - Configuração de túnel público HTTPS via `ngrok` e preparação da coleção de testes de desempenho no *Postman* (`Testes_ngrok.postman_collection.json`).
3. **Estruturação do Projeto *Back-end* (`tarefas-api`) em Maven / Eclipse IDE:**
   - Configuração integral de `tarefas-api/pom.xml` (Spring Boot `4.2.0`, Java 25, `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `mysql-connector-j`, `jjwt 0.13.0`) e de `application.properties` com ligação validada ao *MySQL* via *HikariCP* e *Hibernate ORM 7.4*.
4. **Camada de Domínio (`.model`) e Persistência (`.repository`) — 100% Concluída:**
   - Implementação das **5 entidades JPA**: `Categoria`, `Prioridade`, `Utilizador`, `TokenAutenticacao` e `Tarefa`.
   - Implementação dos **5 repositórios Spring Data JPA**: `CategoriaRepository`, `PrioridadeRepository`, `UtilizadorRepository`, `TokenAutenticacaoRepository` e `TarefaRepository`.
5. **Camada de Segurança e Autenticação *Stateless* (`.config` e `.security`) — 100% Concluída:**
   - `SecurityProperties` (`@ConfigurationProperties("app.security")`) e `SecurityConfig` (política *stateless*, CORS, regras de acesso por rota e injeção do filtro JWT).
   - `PasswordSecurityService` com **BCrypt (força 12)** e suporte de migração transparente para *hashes* legados PBKDF2 (`120 000` iterações).
   - `JwtService` (assinatura e validação HMAC-SHA256 via JJWT `0.13.0`) e `JwtAuthenticationFilter` (validação criptográfica do *Bearer Token* conjugada com verificação de estado `usado = false` e validade temporal em `tokens_autenticacao`).

---

### 2.2 Trabalho por Realizar até à Submissão (S8 e S9 — 21/12/2026 a 01/01/2027)

1. **Camada de Transferência de Dados (`.dto`):**
   - Criar registos imutáveis (*Java Records*) com validação Bean Validation (`@NotBlank`, `@Size`, `@Email`): `LoginRequest`, `RegisterRequest`, `AuthResponse`, `TarefaRequest`, `TarefaResponse` e `UtilizadorResponse` (garantindo que `passwordHash` nunca é exposto).
2. **Camada de Controladores REST (`.controller`):**
   - `AuthController`: `POST /api/auth/register`, `POST /api/auth/login` (emite JWT e regista em `tokens_autenticacao`), `POST /api/auth/logout` (marca `usado = true`), `GET /api/auth/me`.
   - `TarefaController`: `GET /api/tarefas` (filtragem por perfil `ADMIN` vs. `UTILIZADOR`), `POST /api/tarefas`, `PUT /api/tarefas/{id}`, `DELETE /api/tarefas/{id}` (restrito a `ADMIN`).
   - `CategoriaController` (`/api/health`, `GET/POST /api/categorias`), `PrioridadeController` (`GET /api/prioridades`) e `UtilizadorController` (`GET/POST/DELETE /api/utilizadores` exclusivo `ADMIN`).
   - Tratamento global de exceções (`@RestControllerAdvice`) para respostas JSON uniformes (`400`, `401`, `403`, `404`, `409`).
3. **Adaptação e Integração dos Clientes (*Front-end*):**
   - Atualizar [Api.java](file:///home/antigravity/JunqueiraDevEduardo/Gest-o-de-Tarefas-JavaFX/P_Tarefas/projeto1/webapp/tarefas/client/Api.java) (*JavaFX*) e [index.html](file:///home/antigravity/JunqueiraDevEduardo/Gest-o-de-Tarefas-JavaFX/P_Tarefas/projeto1/webapp/tarefas/servidor-tomcat/index.html) (*Web App*) para autenticarem com cabeçalho `Authorization: Bearer <JWT>`, consumirem os novos campos (`categoria`, `prioridade`, `descricao`, `deadline`) e apontarem para o servidor *Spring Boot* (local e via `ngrok`).
4. **Validação Experimental (Testes Funcionais, Segurança e Carga):**
   - Executar matriz de testes funcionais e de autorização (incluindo tentativas de reutilização de *token* após *logout*, acesso indevido entre utilizadores e eliminação por utilizador comum).
   - Executar testes de carga no *Postman* (1, 5, 10, 50 e 100 VUs durante 15 s) recolhendo latência média/p95, *throughput* (req/s) e taxa de erro, com captura de gráficos para o Capítulo 4 do relatório.
5. **Documentação Académica e Empacotamento Final (`T2_1251561.zip`):**
   - Redigir o Relatório Técnico-Científico final em LaTeX (estrutura ISEP MEEC: Resumo/Abstract, Introdução + Planeamento, Problema/Requisitos, Solução/Arquitetura/Segurança JWT, Testes Funcionais + Carga, Conclusões, Referências científicas *b-on*/IEEE).
   - Preparar a Apresentação em slides (formato institucional MEEC–RINTE, alinhado com [Apresentacao_JavaFX.pdf](file:///home/antigravity/JunqueiraDevEduardo/Gest-o-de-Tarefas-JavaFX/Framework%201/Apresentacao_JavaFX.pdf)).
   - Limpar credenciais sensíveis/ficheiros temporários, gerar o `.war` (`./mvnw package`) e validar o arquivo final **`T2_1251561.zip`**.

---

## 3. Plano Operacional Dia-a-Dia (12 Dias Restantes até 01/01/2027)

| Datas | Objetivo Principal | Entregáveis Concretos |
| :--- | :--- | :--- |
| **21–22 Dez** | **Concluir a API REST (*Spring Boot*)** | Criar `.dto`, `.controller` (`Auth`, `Tarefa`, `Categoria`, `Prioridade`, `Utilizador`) e `@RestControllerAdvice`; validar arranque limpo no Eclipse. |
| **23–24 Dez** | **Testes Funcionais e Segurança na API** | Validar fluxo completo no *Postman*: Registo → Login (JWT) → CRUD Tarefas → Permissões `ADMIN`/`UTILIZADOR` → Logout (`usado = true`) → Bloqueio de reutilização do *token*. |
| **25–26 Dez** | **Integração *JavaFX* e *Web App*** | Atualizar `Api.java` / `AppTarefas.java` e `index.html` para JWT Bearer + categorias/prioridades; recolher capturas de ecrã de ambos os perfis (`ADMIN` e `UTILIZADOR`). |
| **27–28 Dez** | **Testes de Carga e *Deploy* `.war`** | Correr testes de carga no *Postman* (1, 5, 10, 50, 100 VUs) via `localhost` e `ngrok`; testar compilação `./mvnw clean package` (`.war`) e guardar gráficos/métricas. |
| **29–30 Dez** | **Redação Final do Relatório (LaTeX)** | Completar Capítulos 1 a 5 (incluindo pesquisa bibliográfica *b-on* / Roy Fielding / Spring Boot / JWT), figuras, tabelas de resultados e revisão ortográfica/normas IEEE. |
| **31 Dez** | **Apresentação + Montagem do ZIP** | Finalizar slides MEEC–RINTE (8–12 diapositivos com demonstração e métricas); organizar `T2_1251561.zip` e testar extração limpa. |
| **01 Jan (até 18:00)** | **Revisão Final e Submissão Antecipada** | Revisão final de segurança/links e submissão no Moodle com margem de segurança antes das **23:59**. |

---

## 4. Checklist Obrigatória do Pacote de Submissão (`T2_1251561.zip`)

Antes de submeter no Moodle (prazo: **01/01/2027 às 23:59**), confirmar a presença de todos os elementos exigidos no enunciado:

- [ ] **Nome exato do ficheiro:** `T2_1251561.zip`
- [ ] **Base de Dados:** `gestao_tarefas.sql` atualizado (5 tabelas + dados iniciais + `VARCHAR(512)` em `tokens_autenticacao`) e `Modelo-ER.pdf`.
- [ ] **Código *Back-end* (*Spring Boot*):** pasta `tarefas-api/` limpa (sem pasta `target/` pesada ou apenas com `src/`, `pom.xml`, `mvnw`, `README` de execução).
- [ ] **Código *Front-end*:** cliente *JavaFX* (`AppTarefas.java`, `Api.java`, `JsonSimples.java`) e interface *Web* (`index.html`).
- [ ] **Coleção de Testes:** `Testes_ngrok.postman_collection.json` atualizada com os *endpoints* Spring Boot + JWT.
- [ ] **Relatório Técnico-Científico:** PDF compilado em LaTeX no template oficial ISEP/MEEC.
- [ ] **Apresentação:** PDF/PPTX institucional MEEC–RINTE pronta para defesa.

## 5. NECESSÁRIO:


https://dbdiagram.io/d/6b04bfe86514799802e5b05b
https://drive.google.com/file/d/1r79JVlt6nKnhzMiRoAQOSb67hfAkc3c7/view?usp=drive_link


mysql -h 127.0.0.1 -P 3306 -u gestao-tarefas-api -p'Tjx4qGIDad' -e "SELECT 'MYSQL_OK', DATABASE();" gestao_de_tarefas_base_dados

cd ~/Documents/GitHub/JavaFX/tarefas-api && ./mvnw spring-boot:run

