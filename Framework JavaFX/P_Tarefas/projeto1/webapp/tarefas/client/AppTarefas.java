// AppTarefas.java - Presentation Tier (JavaFX Desktop Client) connected to the Spring Boot 4.2 REST API via Bearer JWT.

// Import JavaFX application lifecycle, thread marshaling, property bindings, and UI controls.
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// Import Java collections and functional callback interfaces for asynchronous HTTP execution.
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

// Main JavaFX desktop application decoupled from MySQL, communicating solely via HTTPS/JSON + Bearer JWT.
@SuppressWarnings("unchecked")
public class AppTarefas extends Application {

    // Functional interface representing a blocking REST API call dispatched on a background thread.
    private interface Pedido {
        Api.Resposta chamar() throws Exception;
    }

    // Shared stateless HTTP client holding the configurable base URL and in-memory JWT token.
    private final Api api = new Api();

    // Reactive ObservableLists bound directly to JavaFX TableViews and ComboBoxes.
    private final ObservableList<Map<String, Object>> tarefas = FXCollections.observableArrayList();
    private final ObservableList<Map<String, Object>> categorias = FXCollections.observableArrayList();
    private final ObservableList<Map<String, Object>> prioridades = FXCollections.observableArrayList();
    private final ObservableList<Map<String, Object>> utilizadores = FXCollections.observableArrayList();

    // Primary application window reference and authenticated principal metadata.
    private Stage janela;
    private Map<String, Object> eu;
    // Inline feedback banner and KPI metric labels displayed on the dashboard.
    private Label avisoPrincipal;
    private Label kpiTotal, kpiPendentes, kpiConcluidas;

    // Shared blue institutional inline CSS styles matching the Web client visual identity.
    private static final String BTN_PRIMARY =
            "-fx-background-color:#1D4ED8; -fx-text-fill:white; -fx-font-weight:bold; -fx-background-radius:7; -fx-padding:8 14; -fx-cursor:hand;";
    private static final String BTN_TEAL =
            "-fx-background-color:#0284C7; -fx-text-fill:white; -fx-font-weight:bold; -fx-background-radius:7; -fx-padding:8 14; -fx-cursor:hand;";
    private static final String BTN_GHOST =
            "-fx-background-color:#F8FAFC; -fx-text-fill:#0F172A; -fx-border-color:#CBD5E1; -fx-border-radius:7; -fx-background-radius:7; -fx-padding:7 12; -fx-cursor:hand;";
    private static final String BTN_WARN =
            "-fx-background-color:#D97706; -fx-text-fill:white; -fx-font-weight:bold; -fx-background-radius:7; -fx-padding:7 12; -fx-cursor:hand;";
    private static final String BTN_SUCCESS =
            "-fx-background-color:#15803D; -fx-text-fill:white; -fx-font-weight:bold; -fx-background-radius:7; -fx-padding:7 12; -fx-cursor:hand;";

    // Entry hook invoked by the JavaFX runtime to initialize the primary stage.
    @Override
    public void start(Stage stage) {
        // Store stage reference and set window title.
        janela = stage;
        stage.setTitle("Gestão de Tarefas — Cliente Desktop JavaFX (Spring Boot 4.2 + JWT)");
        // Display the Login / Registration scene initially.
        trocar(ecraAuth());
        // Render the window on screen.
        stage.show();
    }

    // Replace the active Scene and re-center the window cleanly.
    private void trocar(Scene ecra) {
        janela.setScene(ecra);
        janela.sizeToScene();
        janela.centerOnScreen();
    }

    // ==================== AUTHENTICATION SCENE (LOGIN & REGISTER) ====================

    // Build the authentication screen containing API server selector, Sign In tab, and Register tab.
    private Scene ecraAuth() {
        // Institutional course header pill.
        Label badge = new Label("ISEP · MEEC – RINTE · SPRING BOOT 4.2 + JWT");
        badge.setStyle("-fx-background-color:#EFF6FF; -fx-text-fill:#1D4ED8; -fx-font-size:11px; -fx-font-weight:bold; -fx-padding:4 10; -fx-background-radius:99;");

        // Main screen title and technical subtitle.
        Label titulo = new Label("Gestão de Tarefas");
        titulo.setStyle("-fx-font-size:26px; -fx-font-weight:bold; -fx-text-fill:#0F172A;");

        Label sub = new Label("Cliente Desktop JavaFX ligado via HTTPS 24/7 (Railway) ou localhost");
        sub.setStyle("-fx-font-size:12px; -fx-text-fill:#64748B;");

        // Editable API endpoint field allowing seamless switching between Railway cloud and localhost.
        TextField servidorField = new TextField(api.getBaseUrl());
        servidorField.setPromptText("URL da API (ex.: https://...up.railway.app/api)");
        Label servidorLbl = new Label("Servidor da API:");
        servidorLbl.setStyle("-fx-font-size:11px; -fx-font-weight:bold; -fx-text-fill:#475569;");

        // Inline alert banner used to show validation or network feedback.
        Label aviso = novoAviso();

        // Tab 1: Sign In form (POST /api/auth/login).
        TextField loginUser = new TextField();
        loginUser.setPromptText("Nome de utilizador");
        PasswordField loginPass = new PasswordField();
        loginPass.setPromptText("Palavra-passe");
        Button entrarBtn = new Button("INICIAR SESSÃO (JWT)");
        entrarBtn.setMaxWidth(Double.MAX_VALUE);
        entrarBtn.setStyle(BTN_PRIMARY);
        entrarBtn.setDefaultButton(true);

        // Dispatch asynchronous login request on button click.
        entrarBtn.setOnAction(e -> {
            api.setBaseUrl(servidorField.getText());
            Map<String, Object> dados = Map.of(
                    "username", loginUser.getText().trim(),
                    "password", loginPass.getText());
            executar(() -> api.post("/auth/login", dados), r -> {
                if (r.ok()) {
                    entrarComRespostaAuth(r);
                    loginPass.clear();
                } else {
                    mostrar(aviso, r.erro(), true);
                }
            }, aviso);
        });

        VBox boxLogin = new VBox(11, loginUser, loginPass, entrarBtn);
        boxLogin.setPadding(new Insets(14, 0, 4, 0));

        // Tab 2: Account Registration form (POST /api/auth/register).
        TextField regUser = new TextField();
        regUser.setPromptText("Nome de utilizador *");
        TextField regNome = new TextField();
        regNome.setPromptText("Nome completo");
        TextField regEmail = new TextField();
        regEmail.setPromptText("Correio eletrónico");
        TextField regTel = new TextField();
        regTel.setPromptText("Contacto telefónico");
        PasswordField regPass = new PasswordField();
        regPass.setPromptText("Palavra-passe * (mín. 6 caracteres)");
        Button regBtn = new Button("REGISTAR CONTA E ACEDER");
        regBtn.setMaxWidth(Double.MAX_VALUE);
        regBtn.setStyle(BTN_TEAL);

        // Dispatch asynchronous self-registration request and sign in immediately on success.
        regBtn.setOnAction(e -> {
            api.setBaseUrl(servidorField.getText());
            Map<String, Object> dados = new LinkedHashMap<>();
            dados.put("username", regUser.getText().trim());
            dados.put("nome", vazioParaNull(regNome.getText()));
            dados.put("email", vazioParaNull(regEmail.getText()));
            dados.put("telefone", vazioParaNull(regTel.getText()));
            dados.put("password", regPass.getText());
            executar(() -> api.post("/auth/register", dados), r -> {
                if (r.ok()) {
                    entrarComRespostaAuth(r);
                    regPass.clear();
                } else {
                    mostrar(aviso, r.erro(), true);
                }
            }, aviso);
        });

        VBox boxReg = new VBox(9, regUser, regNome, regEmail, regTel, regPass, regBtn);
        boxReg.setPadding(new Insets(14, 0, 4, 0));

        // Combine Sign In and Register tabs inside a non-closable TabPane.
        TabPane tabs = new TabPane(
                tabFixa("Iniciar Sessão", boxLogin),
                tabFixa("Registar Conta", boxReg)
        );
        tabs.setStyle("-fx-background-color:transparent;");

        // Attribution footer displaying author and GitHub repository.
        Label rodape = new Label("Criado por Eduardo Junqueira · github.com/JunqueiraDevEduardo/Gestao-de-Tarefas-Rest-API");
        rodape.setStyle("-fx-font-size:10px; -fx-text-fill:#64748B;");

        VBox card = cartao(servidorLbl, servidorField, tabs, aviso);
        VBox root = new VBox(12, badge, titulo, sub, card, rodape);
        root.setPadding(new Insets(26));
        root.setAlignment(Pos.TOP_CENTER);
        root.setPrefWidth(480);
        root.setStyle("-fx-background-color:#F4F6FA;");
        return new Scene(root);
    }

    // Store the JWT from AuthResponse, switch to the dashboard scene, and load all remote data.
    private void entrarComRespostaAuth(Api.Resposta r) {
        Map<String, Object> auth = (Map<String, Object>) r.json();
        api.setToken(String.valueOf(auth.get("token")));
        eu = auth;
        trocar(ecraPrincipal());
        carregarTudo();
    }

    // ==================== MAIN DASHBOARD SCENE ====================

    // Build the authenticated dashboard adapting columns and admin controls to the user's RBAC role.
    private Scene ecraPrincipal() {
        boolean admin = "ADMIN".equalsIgnoreCase(String.valueOf(eu.get("papel")));
        avisoPrincipal = novoAviso();

        // Top navigation bar displaying authenticated username, role, and active API endpoint.
        Label ola = new Label("Gestão de Tarefas  ·  " + eu.get("username") + " (" + eu.get("papel") + ")");
        ola.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill:white;");

        Label urlInfo = new Label(api.getBaseUrl());
        urlInfo.setStyle("-fx-font-size:11px; -fx-text-fill:#DBEAFE;");

        VBox tituloBox = new VBox(2, ola, urlInfo);
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        // Button triggering a full refresh of categories, priorities, tasks, and users.
        Button atualizarBtn = new Button("Atualizar");
        atualizarBtn.setStyle("-fx-background-color:rgba(255,255,255,0.2); -fx-text-fill:white; -fx-font-weight:bold; -fx-background-radius:6; -fx-cursor:hand;");
        atualizarBtn.setOnAction(e -> carregarTudo());

        // Logout button revoking the JWT in MySQL before clearing local client state.
        Button sair = new Button("Terminar Sessão");
        sair.setStyle("-fx-background-color:white; -fx-text-fill:#1D4ED8; -fx-font-weight:bold; -fx-background-radius:6; -fx-cursor:hand;");
        sair.setOnAction(e -> executar(() -> api.post("/auth/logout", Map.of()), r -> {
            api.clearToken();
            eu = null;
            tarefas.clear();
            utilizadores.clear();
            trocar(ecraAuth());
        }, avisoPrincipal));

        HBox topo = new HBox(10, tituloBox, espaco, atualizarBtn, sair);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(12, 20, 12, 20));
        topo.setStyle("-fx-background-color:#1E3A8A;");

        // KPI summary strip showing total, pending, and completed task counts.
        kpiTotal = new Label("0");
        kpiPendentes = new Label("0");
        kpiConcluidas = new Label("0");
        HBox kpiBar = new HBox(12,
                kpiCard("Total", kpiTotal, "#1D4ED8"),
                kpiCard("Pendentes", kpiPendentes, "#B45309"),
                kpiCard("Concluídas", kpiConcluidas, "#15803D"));

        // Tasks TableView displaying all Assignment 2 fields (plus Creator column for ADMIN).
        TableView<Map<String, Object>> tabela = new TableView<>(tarefas);
        tabela.setPlaceholder(new Label("Sem tarefas registadas."));
        tabela.setPrefHeight(260);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.getColumns().add(coluna("ID", t -> "#" + textoCampo(t, "id")));
        tabela.getColumns().add(coluna("Título", t -> textoCampo(t, "titulo")));
        if (admin) {
            // Expose the creator username so administrators can audit task ownership.
            tabela.getColumns().add(coluna("Criador", t -> "@" + textoCampo(t, "criador")));
        }
        tabela.getColumns().add(coluna("Descrição", t -> textoCampo(t, "descricao")));
        tabela.getColumns().add(coluna("Categoria", t -> textoCampo(t, "categoria")));
        tabela.getColumns().add(coluna("Prioridade", t -> textoCampo(t, "prioridade")));
        tabela.getColumns().add(coluna("Prazo", t -> formatarData(t.get("deadline"))));
        tabela.getColumns().add(coluna("Estado",
                t -> Boolean.TRUE.equals(t.get("concluida")) ? "Concluída" : "Pendente"));

        // Action button toggling completion status via PUT /api/tarefas/{id}.
        Button alternar = new Button("✓ Concluir / Reabrir");
        alternar.setStyle(BTN_GHOST);
        alternar.setOnAction(e -> {
            Map<String, Object> t = tabela.getSelectionModel().getSelectedItem();
            if (t == null) { mostrar(avisoPrincipal, "Selecione primeiro uma tarefa na tabela.", true); return; }
            boolean feita = Boolean.TRUE.equals(t.get("concluida"));
            atualizarTarefaCompleta(t, String.valueOf(t.get("titulo")), !feita, "Estado atualizado.");
        });

        // Action button opening an inline dialog to rename the selected task.
        Button editar = new Button("Editar Título");
        editar.setStyle(BTN_GHOST);
        editar.setOnAction(e -> {
            Map<String, Object> t = tabela.getSelectionModel().getSelectedItem();
            if (t == null) { mostrar(avisoPrincipal, "Selecione primeiro uma tarefa na tabela.", true); return; }
            TextInputDialog dialogo = new TextInputDialog(String.valueOf(t.get("titulo")));
            dialogo.setTitle("Editar Tarefa");
            dialogo.setHeaderText(null);
            dialogo.setContentText("Novo título:");
            dialogo.initOwner(janela);
            dialogo.showAndWait()
                    .map(String::trim)
                    .filter(novo -> !novo.isEmpty())
                    .ifPresent(novo -> atualizarTarefaCompleta(t, novo,
                            Boolean.TRUE.equals(t.get("concluida")), "Tarefa atualizada."));
        });

        // Task actions toolbar (physical deletion is intentionally prohibited for audit integrity).
        HBox acoes = new HBox(8, alternar, editar);

        // Task creation form supporting title, description, category, priority, and deadline.
        TextField novoTitulo = new TextField();
        novoTitulo.setPromptText("Título da tarefa *");
        HBox.setHgrow(novoTitulo, Priority.ALWAYS);

        TextField novaDesc = new TextField();
        novaDesc.setPromptText("Descrição (opcional)");
        HBox.setHgrow(novaDesc, Priority.ALWAYS);

        ComboBox<Map<String, Object>> cbCat = criarComboOpcao(categorias, "Sem categoria");
        ComboBox<Map<String, Object>> cbPrio = criarComboOpcao(prioridades, "Sem prioridade");

        TextField novoPrazo = new TextField();
        novoPrazo.setPromptText("Prazo (AAAA-MM-DD HH:mm)");
        novoPrazo.setPrefWidth(190);

        Button adicionarBtn = new Button("+ Adicionar Tarefa");
        adicionarBtn.setStyle(BTN_PRIMARY);
        adicionarBtn.setOnAction(e -> {
            String tituloTxt = novoTitulo.getText().trim();
            if (tituloTxt.isEmpty()) { mostrar(avisoPrincipal, "Escreva o título da tarefa.", true); return; }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("titulo", tituloTxt);
            payload.put("descricao", vazioParaNull(novaDesc.getText()));
            payload.put("categoriaId", idSelecionado(cbCat));
            payload.put("prioridadeId", idSelecionado(cbPrio));
            payload.put("concluida", false);
            payload.put("deadline", normalizarDeadline(novoPrazo.getText()));

            executar(() -> api.post("/tarefas", payload), r -> {
                if (r.ok()) {
                    novoTitulo.clear();
                    novaDesc.clear();
                    novoPrazo.clear();
                }
                depoisDeAcao(r, "Tarefa criada com sucesso.");
            }, avisoPrincipal);
        });

        HBox linhaForm1 = new HBox(8, novoTitulo, novaDesc);
        HBox linhaForm2 = new HBox(8, cbCat, cbPrio, novoPrazo, adicionarBtn);
        linhaForm2.setAlignment(Pos.CENTER_LEFT);

        VBox cartaoTarefas = cartao(
                subtitulo(admin ? "Todas as Tarefas (Auditoria Global Admin)" : "As Minhas Tarefas"),
                tabela, acoes, new Separator(), linhaForm1, linhaForm2);

        VBox raiz = new VBox(14, avisoPrincipal, kpiBar, cartaoTarefas);
        raiz.setPadding(new Insets(16));
        raiz.setStyle("-fx-background-color:#F4F6FA;");

        // Administrator-only governance panel (Category creation + Soft User Activation/Deactivation).
        if (admin) {
            TextField catNome = new TextField();
            catNome.setPromptText("Nome da categoria *");
            TextField catDesc = new TextField();
            catDesc.setPromptText("Descrição");
            HBox.setHgrow(catNome, Priority.ALWAYS);
            HBox.setHgrow(catDesc, Priority.ALWAYS);
            Button criarCatBtn = new Button("+ Categoria");
            criarCatBtn.setStyle(BTN_TEAL);
            criarCatBtn.setOnAction(e -> {
                if (catNome.getText().isBlank()) return;
                Map<String, Object> dados = new LinkedHashMap<>();
                dados.put("nome", catNome.getText().trim());
                dados.put("descricao", vazioParaNull(catDesc.getText()));
                executar(() -> api.post("/categorias", dados), r -> {
                    if (r.ok()) { catNome.clear(); catDesc.clear(); }
                    depoisDeAcao(r, "Categoria criada.");
                }, avisoPrincipal);
            });

            // Registered users table showing role and logical account status (ATIVO / INATIVO).
            TableView<Map<String, Object>> tabelaU = new TableView<>(utilizadores);
            tabelaU.setPlaceholder(new Label("Sem utilizadores."));
            tabelaU.setPrefHeight(140);
            tabelaU.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            tabelaU.getColumns().add(coluna("ID", u -> "#" + textoCampo(u, "id")));
            tabelaU.getColumns().add(coluna("Username", u -> textoCampo(u, "username")));
            tabelaU.getColumns().add(coluna("Email", u -> textoCampo(u, "email")));
            tabelaU.getColumns().add(coluna("Papel", u -> textoCampo(u, "papel")));
            tabelaU.getColumns().add(coluna("Estado", u -> textoCampo(u, "estado")));

            // Toggle selected user account between ATIVO and INATIVO via PUT /api/utilizadores/{id}/estado.
            Button alternarEstadoUserBtn = new Button("Ativar / Desativar Conta Selecionada");
            alternarEstadoUserBtn.setStyle(BTN_WARN);
            alternarEstadoUserBtn.setOnAction(e -> {
                Map<String, Object> u = tabelaU.getSelectionModel().getSelectedItem();
                if (u == null) { mostrar(avisoPrincipal, "Selecione um utilizador na tabela.", true); return; }
                int uid = ((Number) u.get("id")).intValue();
                boolean ativo = "ATIVO".equalsIgnoreCase(String.valueOf(u.get("estado")));
                String proximoEstado = ativo ? "INATIVO" : "ATIVO";
                String acaoTxt = ativo ? "Desativar" : "Reativar";
                confirmar(acaoTxt + " a conta @" + u.get("username") + "?", () ->
                        executar(() -> api.put("/utilizadores/" + uid + "/estado", Map.of("estado", proximoEstado)),
                                r -> depoisDeAcao(r, "Estado da conta atualizado para " + proximoEstado + "."),
                                avisoPrincipal));
            });

            raiz.getChildren().add(cartao(
                    subtitulo("Administração · Categorias e Estado de Contas"),
                    new HBox(8, catNome, catDesc, criarCatBtn),
                    tabelaU, alternarEstadoUserBtn));
        }

        // Wrap dashboard content inside a fit-to-width ScrollPane for smaller screens.
        ScrollPane scroll = new ScrollPane(raiz);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background:#F4F6FA; -fx-background-color:#F4F6FA;");

        VBox layoutFinal = new VBox(topo, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return new Scene(layoutFinal, 1020, admin ? 760 : 620);
    }

    // ==================== ASYNCHRONOUS REST COMMUNICATION ====================

    // Fetch categories, priorities, tasks, and (for admins) user accounts concurrently in background threads.
    private void carregarTudo() {
        executar(() -> api.get("/categorias"), r -> {
            if (r.ok() && r.json() instanceof List<?> l) {
                categorias.setAll((List<Map<String, Object>>) l);
            }
        }, avisoPrincipal);

        executar(() -> api.get("/prioridades"), r -> {
            if (r.ok() && r.json() instanceof List<?> l) {
                prioridades.setAll((List<Map<String, Object>>) l);
            }
        }, avisoPrincipal);

        executar(() -> api.get("/tarefas"), r -> {
            if (r.ok() && r.json() instanceof List<?> l) {
                List<Map<String, Object>> lista = (List<Map<String, Object>>) l;
                tarefas.setAll(lista);
                atualizarKpis(lista);
            } else {
                falhou(r);
            }
        }, avisoPrincipal);

        if (eu != null && "ADMIN".equalsIgnoreCase(String.valueOf(eu.get("papel")))) {
            executar(() -> api.get("/utilizadores"), r -> {
                if (r.ok() && r.json() instanceof List<?> l) {
                    utilizadores.setAll((List<Map<String, Object>>) l);
                }
            }, avisoPrincipal);
        }
    }

    // Recalculate and update dashboard KPI counters from the current task list.
    private void atualizarKpis(List<Map<String, Object>> lista) {
        long concluidas = lista.stream().filter(t -> Boolean.TRUE.equals(t.get("concluida"))).count();
        kpiTotal.setText(String.valueOf(lista.size()));
        kpiConcluidas.setText(String.valueOf(concluidas));
        kpiPendentes.setText(String.valueOf(lista.size() - concluidas));
    }

    // Send a complete PUT /api/tarefas/{id} payload preserving existing metadata fields.
    private void atualizarTarefaCompleta(Map<String, Object> t, String titulo, boolean concluida, String msgOk) {
        int id = ((Number) t.get("id")).intValue();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("titulo", titulo);
        payload.put("descricao", t.get("descricao"));
        payload.put("categoriaId", t.get("categoriaId"));
        payload.put("prioridadeId", t.get("prioridadeId"));
        payload.put("concluida", concluida);
        payload.put("deadline", t.get("deadline"));
        executar(() -> api.put("/tarefas/" + id, payload), r -> depoisDeAcao(r, msgOk), avisoPrincipal);
    }

    // Handle write-operation completion by showing feedback and refreshing data.
    private void depoisDeAcao(Api.Resposta r, String mensagemOk) {
        if (r.ok()) {
            if (mensagemOk != null) mostrar(avisoPrincipal, mensagemOk, false);
            carregarTudo();
        } else {
            falhou(r);
        }
    }

    // Handle failed API responses; redirect to Login immediately on HTTP 401 Unauthorized.
    private void falhou(Api.Resposta r) {
        if (r.status() == 401) {
            api.clearToken();
            eu = null;
            trocar(ecraAuth());
        } else {
            mostrar(avisoPrincipal, r.erro(), true);
        }
    }

    // Run blocking HTTP I/O on a daemon thread and marshal UI updates back onto the JavaFX Application Thread.
    private void executar(Pedido pedido, Consumer<Api.Resposta> depois, Label aviso) {
        Thread fio = new Thread(() -> {
            try {
                Api.Resposta r = pedido.chamar();
                Platform.runLater(() -> depois.accept(r));
            } catch (Exception e) {
                Platform.runLater(() -> mostrar(aviso,
                        "Sem ligação ao servidor (" + api.getBaseUrl() + "): " + e.getMessage(), true));
            }
        });
        fio.setDaemon(true);
        fio.start();
    }

    // ==================== UI HELPER METHODS ====================

    // Create a permanent non-closable Tab for the authentication TabPane.
    private Tab tabFixa(String titulo, Node conteudo) {
        Tab t = new Tab(titulo, conteudo);
        t.setClosable(false);
        return t;
    }

    // Build a styled KPI card displaying a metric label and colored numeric count.
    private VBox kpiCard(String titulo, Label valor, String cor) {
        Label l = new Label(titulo.toUpperCase());
        l.setStyle("-fx-font-size:10px; -fx-font-weight:bold; -fx-text-fill:#64748B;");
        valor.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:" + cor + ";");
        VBox box = new VBox(2, l, valor);
        box.setPadding(new Insets(10, 16, 10, 16));
        box.setStyle("-fx-background-color:white; -fx-background-radius:10; -fx-border-color:#E2E8F0; -fx-border-radius:10;");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    // Build a ComboBox backed by an ObservableList of JSON maps rendering each item's "nome" field.
    private ComboBox<Map<String, Object>> criarComboOpcao(ObservableList<Map<String, Object>> items, String placeholder) {
        ComboBox<Map<String, Object>> cb = new ComboBox<>(items);
        cb.setPromptText(placeholder);
        cb.setPrefWidth(175);
        cb.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Map<String, Object> item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : textoCampo(item, "nome"));
            }
        });
        cb.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Map<String, Object> item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? placeholder : textoCampo(item, "nome"));
            }
        });
        return cb;
    }

    // Extract the numeric "id" from the currently selected ComboBox map, or null if none selected.
    private Integer idSelecionado(ComboBox<Map<String, Object>> cb) {
        Map<String, Object> sel = cb.getValue();
        if (sel == null || !(sel.get("id") instanceof Number n)) return null;
        return n.intValue();
    }

    // Normalize user-entered deadline text into ISO-8601 LocalDateTime format expected by Spring Boot.
    private String normalizarDeadline(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String s = raw.trim().replace(" ", "T");
        if (s.length() == 10) return s + "T23:59:00";
        if (s.length() == 16) return s + ":00";
        return s;
    }

    // Format an ISO-8601 timestamp string into a concise "YYYY-MM-DD HH:mm" table display value.
    private String formatarData(Object val) {
        if (val == null) return "—";
        String s = val.toString().replace("T", " ");
        return s.length() >= 16 ? s.substring(0, 16) : s;
    }

    // Safely read a map key as a string, falling back to an em dash when null.
    private String textoCampo(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v == null ? "—" : v.toString();
    }

    // Convert blank user input strings to null so optional backend fields remain clean.
    private String vazioParaNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    // Factory helper creating a String-typed TableColumn backed by a lambda value extractor.
    private TableColumn<Map<String, Object>, String> coluna(String nome, Function<Map<String, Object>, String> valor) {
        TableColumn<Map<String, Object>, String> c = new TableColumn<>(nome);
        c.setCellValueFactory(x -> new SimpleStringProperty(valor.apply(x.getValue())));
        return c;
    }

    // Wrap child nodes inside a rounded white card container.
    private VBox cartao(Node... filhos) {
        VBox c = new VBox(10, filhos);
        c.setPadding(new Insets(16));
        c.setStyle("-fx-background-color:white; -fx-background-radius:11; -fx-border-color:#E2E8F0; -fx-border-radius:11;");
        return c;
    }

    // Create a styled section heading label.
    private Label subtitulo(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:#1D4ED8;");
        return l;
    }

    // Create a collapsible feedback banner hidden by default until populated.
    private Label novoAviso() {
        Label l = new Label();
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setVisible(false);
        l.managedProperty().bind(l.visibleProperty());
        return l;
    }

    // Display a green success or red error notification inside the target banner label.
    private void mostrar(Label l, String texto, boolean erro) {
        l.setText(texto);
        l.setStyle(erro
                ? "-fx-background-color:#FEE2E2; -fx-text-fill:#B91C1C; -fx-padding:9 12; -fx-background-radius:7; -fx-font-weight:bold;"
                : "-fx-background-color:#DCFCE7; -fx-text-fill:#15803D; -fx-padding:9 12; -fx-background-radius:7; -fx-font-weight:bold;");
        l.setVisible(true);
    }

    // Show a modal YES/NO confirmation dialog before sensitive state transitions.
    private void confirmar(String texto, Runnable aoConfirmar) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.initOwner(janela);
        a.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> aoConfirmar.run());
    }

    // Standard Java main entry point launching the JavaFX Application lifecycle.
    public static void main(String[] args) {
        launch(args);
    }
}
