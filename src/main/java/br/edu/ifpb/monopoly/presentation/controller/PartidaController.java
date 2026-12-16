package br.edu.ifpb.monopoly.presentation.controller;

import br.edu.ifpb.monopoly.application.service.PartidaService;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.jogador.Personagem;
import br.edu.ifpb.monopoly.domain.negociacao.Negociacao;
import br.edu.ifpb.monopoly.domain.negociacao.Proposta;
import br.edu.ifpb.monopoly.domain.partida.Partida;
import br.edu.ifpb.monopoly.domain.partida.ResultadoJogador;
import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.*;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Terreno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.Melhoria;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.ConstrucaoCasa;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.ConstrucaoHotel;
import br.edu.ifpb.monopoly.presentation.view.Recursos;
import br.edu.ifpb.monopoly.presentation.view.TabuleiroView;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

@Component
public class PartidaController {
    private final PartidaService service;
    private final Map<Class<? extends ComandoTurno>, Consumer<ComandoTurno>> editores;
    private Stage stage;
    private String mensagem = "";

    private static final List<Personagem> PERSONAGENS = List.of(
            personagem("Carro", "carro"), personagem("Navio", "navio"),
            personagem("Cachorro", "cachorro"), personagem("Chapéu", "chapeu"),
            personagem("Avião", "aviao"), personagem("Trem", "trem"));
    private static final Map<Class<?>, String> NOMES_MELHORIAS = Map.of(
            ConstrucaoCasa.class, "Casa", ConstrucaoHotel.class, "Hotel");

    public PartidaController(PartidaService service) {
        this.service = service;
        this.editores = Map.of(
                VenderPropriedadeCommand.class, this::selecionarVenda,
                NegociarCommand.class, this::selecionarNegociacao,
                ConstruirCasaCommand.class, this::selecionarConstrucao,
                ConstruirHotelCommand.class, this::selecionarConstrucao,
                VenderMelhoriaCommand.class, this::selecionarMelhoria,
                DeclararFalenciaCommand.class, this::confirmarFalencia);
    }

    private static Personagem personagem(String nome, String arquivo) {
        return new Personagem(nome, "/images/personagens/" + arquivo + ".png");
    }

    public void abrir(Stage stage) {
        this.stage = stage;
        stage.setTitle("Monopoly | Jogo de tabuleiro");
        stage.setMinWidth(1050);
        stage.setMinHeight(760);
        stage.getIcons().add(Recursos.imagem("/images/personagens/carro.png"));
        mostrarConfiguracao();
        stage.setMaximized(true);
        stage.show();
    }

    private void tela(Parent root) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1280, 850);
            scene.getStylesheets().add(Objects.requireNonNull(
                    getClass().getResource("/css/monopoly.css")).toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
    }

    private void mostrarConfiguracao() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("config-root");
        VBox painel = new VBox(15);
        painel.getStyleClass().add("config-card");
        painel.setMaxWidth(690);
        painel.setAlignment(Pos.CENTER_LEFT);
        Label marca = texto("JOGO DE TABULEIRO • MULTIPLAYER LOCAL", "eyebrow");
        Label titulo = texto("MONOPOLY", "hero-title");
        Label subtitulo = texto("Monte a partida e escolha seus peões.", "muted");
        HBox linha = new HBox(12);
        linha.setAlignment(Pos.CENTER_LEFT);
        Spinner<Integer> quantidade = new Spinner<>(2, 6, 2);
        quantidade.setEditable(false);
        quantidade.setPrefWidth(105);
        linha.getChildren().addAll(texto("Jogadores", "section-title"), quantidade,
                texto("Saldo inicial: R$ 1.500,00", "muted"));
        VBox entradas = new VBox(8);
        List<TextField> nomes = new ArrayList<>();
        List<ComboBox<Personagem>> personagens = new ArrayList<>();
        Runnable montar = () -> {
            entradas.getChildren().clear();
            for (int i = 0; i < quantidade.getValue(); i++) {
                TextField nome = new TextField(i < nomes.size() ? nomes.get(i).getText() : "Jogador " + (i + 1));
                nome.setPromptText("Nome do jogador");
                ComboBox<Personagem> personagem = new ComboBox<>(FXCollections.observableArrayList(PERSONAGENS));
                personagem.setCellFactory(lista -> celulaPersonagem());
                personagem.setButtonCell(celulaPersonagem());
                personagem.setValue(i < personagens.size() ? personagens.get(i).getValue() : PERSONAGENS.get(i));
                personagem.setPrefWidth(190);
                HBox.setHgrow(nome, Priority.ALWAYS);
                HBox item = new HBox(10, texto(String.format("%02d", i + 1), "muted"), nome, personagem);
                item.setAlignment(Pos.CENTER_LEFT);
                entradas.getChildren().add(item);
                if (i < nomes.size()) { nomes.set(i, nome); personagens.set(i, personagem); }
                else { nomes.add(nome); personagens.add(personagem); }
            }
        };
        quantidade.valueProperty().addListener((obs, anterior, novo) -> montar.run());
        montar.run();
        Button iniciar = botao("Iniciar partida", "primary");
        iniciar.setMaxWidth(Double.MAX_VALUE);
        iniciar.setOnAction(e -> {
            try {
                List<PartidaService.Participante> participantes = new ArrayList<>();
                for (int i = 0; i < quantidade.getValue(); i++) {
                    participantes.add(new PartidaService.Participante(nomes.get(i).getText().trim(), personagens.get(i).getValue()));
                }
                service.iniciar(participantes);
                mensagem = "Partida iniciada. A ordem dos jogadores foi sorteada.";
                mostrarPartida();
            } catch (RuntimeException ex) { erro(ex); }
        });
        painel.getChildren().addAll(marca, titulo, subtitulo, new Separator(), linha, entradas, iniciar,
                texto("40 casas · 2 dados · propriedades, negociações e construções", "muted"));
        VBox centro = new VBox(painel);
        centro.setAlignment(Pos.CENTER);
        centro.setPadding(new Insets(25));
        root.setCenter(centro);
        tela(root);
    }

    private ListCell<Personagem> celulaPersonagem() {
        return new ListCell<>() {
            @Override protected void updateItem(Personagem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.nome());
                setGraphic(empty || item == null ? null : Recursos.icone(item.caminhoImagem(), 27));
            }
        };
    }

    private void mostrarPartida() {
        Partida partida = service.getPartida();
        if (partida.estaEncerrada()) { mostrarResultado(partida); return; }
        Turno turno = partida.getTurnoAtual();
        BorderPane root = new BorderPane();
        root.getStyleClass().add("game-root");
        HBox topo = new HBox(14);
        topo.getStyleClass().add("topbar");
        topo.setAlignment(Pos.CENTER_LEFT);
        Label marca = texto("MONOPOLY", "brand");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Label vez = texto("VEZ DE " + turno.getJogador().getNome().toUpperCase(java.util.Locale.ROOT), "top-turn");
        Button menu = botao("Nova partida", "top-button");
        menu.setOnAction(e -> { if (confirmar("Nova partida", "A partida atual será descartada. Continuar?")) mostrarConfiguracao(); });
        topo.getChildren().addAll(marca, vez, espaco, menu);
        root.setTop(topo);
        TabuleiroView tabuleiro = new TabuleiroView(partida, centroTabuleiro(turno));
        BorderPane.setMargin(tabuleiro, new Insets(12, 6, 12, 12));
        root.setCenter(tabuleiro);
        ScrollPane scroll = new ScrollPane(painelLateral(partida, turno));
        scroll.getStyleClass().add("sidebar-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefWidth(320);
        scroll.setMinWidth(290);
        BorderPane.setMargin(scroll, new Insets(12, 12, 12, 6));
        root.setRight(scroll);
        tela(root);
    }

    private VBox centroTabuleiro(Turno turno) {
        VBox centro = new VBox(13);
        centro.getStyleClass().add("board-center");
        centro.setAlignment(Pos.CENTER);
        centro.setPadding(new Insets(20));
        Label logo = texto("MONOPOLY", "board-logo");
        Label subtitulo = texto("NEGOCIE · CONSTRUA · CONQUISTE", "eyebrow");
        HBox jogador = new HBox(10, Recursos.icone(turno.getJogador().getPersonagem().caminhoImagem(), 45),
                texto(turno.getJogador().getNome(), "active-name"));
        jogador.setAlignment(Pos.CENTER);
        HBox dados = new HBox(12);
        dados.setAlignment(Pos.CENTER);
        var resultado = turno.getResultadoDados();
        String d1 = resultado == null ? "vazio" : String.valueOf(resultado.primeiroValor());
        String d2 = resultado == null ? "vazio" : String.valueOf(resultado.segundoValor());
        dados.getChildren().addAll(Recursos.icone("/images/dados/" + d1 + ".png", 66),
                Recursos.icone("/images/dados/" + d2 + ".png", 66));
        Label soma = texto(resultado == null ? "Aguardando lançamento" : "Resultado: " + resultado.soma(), "dice-result");
        Label local = texto(service.getPartida().getTabuleiro().getCasa(turno.getJogador().getPosicao()).getNome(), "location");
        local.setWrapText(true);
        Label status = texto(mensagem, "message");
        status.setWrapText(true);
        status.setMaxWidth(440);
        status.setAlignment(Pos.CENTER);
        centro.getChildren().addAll(logo, subtitulo, jogador, dados, soma, local, status);
        if (turno.getPropriedadeOferecida() != null) {
            Propriedade p = turno.getPropriedadeOferecida();
            centro.getChildren().add(texto("Oferta: " + p.getNome() + " • " + Recursos.moeda(p.getPrecoCompra()), "notice"));
        }
        if (turno.getPagamentoPendente() != null) {
            var p = turno.getPagamentoPendente();
            Label aviso = texto(p.descricao() + " • " + Recursos.moeda(p.valor()), "debt");
            aviso.setWrapText(true);
            centro.getChildren().add(aviso);
        }
        return centro;
    }

    private VBox painelLateral(Partida partida, Turno turno) {
        VBox painel = new VBox(11);
        painel.getStyleClass().add("sidebar");
        painel.getChildren().add(texto("JOGADORES", "section-title"));
        for (Jogador jogador : partida.getJogadores()) {
            VBox cartao = new VBox(5);
            cartao.getStyleClass().add("player-card");
            if (jogador == turno.getJogador()) cartao.getStyleClass().add("player-active");
            if (jogador.estaFalido()) cartao.getStyleClass().add("player-bankrupt");
            HBox cabecalho = new HBox(8);
            cabecalho.setAlignment(Pos.CENTER_LEFT);
            VBox info = new VBox(2, texto(jogador.getNome(), "player-name"),
                    texto(jogador.estaFalido() ? "Falido" : jogador == turno.getJogador() ? "Turno atual" : "Aguardando", "muted"));
            Region espaco = new Region();
            HBox.setHgrow(espaco, Priority.ALWAYS);
            cabecalho.getChildren().addAll(Recursos.icone(jogador.getPersonagem().caminhoImagem(), 37), info, espaco,
                    texto(Recursos.moeda(jogador.getSaldo()), "balance"));
            List<Propriedade> propriedades = partida.getTabuleiro().getPropriedadesDe(jogador);
            cartao.getChildren().addAll(cabecalho, texto(propriedades.size() + " propriedades · patrimônio " + Recursos.moeda(partida.calcularPatrimonio(jogador)), "muted"));
            if (!propriedades.isEmpty()) {
                Button detalhes = botao("Ver propriedades", "text-button");
                detalhes.setOnAction(e -> mostrarPropriedades(jogador, propriedades));
                cartao.getChildren().add(detalhes);
            }
            painel.getChildren().add(cartao);
        }
        painel.getChildren().addAll(new Separator(), texto("AÇÕES DO TURNO", "section-title"));
        for (ComandoTurno comando : partida.getComandosDisponiveis()) {
            Button botao = botao(comando.getNome(), comando.getClass() == DeclararFalenciaCommand.class ? "danger" : "action");
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setOnAction(e -> {
                try { editores.getOrDefault(comando.getClass(), c -> executar(c, DadosComando.vazio())).accept(comando); }
                catch (RuntimeException ex) { erro(ex); }
            });
            painel.getChildren().add(botao);
        }
        painel.getChildren().add(texto("As ações são fornecidas pelo estado atual do domínio.", "muted"));
        return painel;
    }

    private void executar(ComandoTurno comando, DadosComando dados) {
        service.executar(comando, dados);
        mensagem = comando.getNome() + " — concluído.";
        mostrarPartida();
    }

    private Jogador atual() { return service.getPartida().getTurnoAtual().getJogador(); }

    private List<Propriedade> propriedadesDe(Jogador jogador) {
        return service.getPartida().getTabuleiro().getPropriedadesDe(jogador);
    }

    // Conversão tipada restrita à apresentação: o domínio atual não expõe uma lista de terrenos.
    private List<Terreno> terrenos() {
        return propriedadesDe(atual()).stream().filter(Terreno.class::isInstance).map(Terreno.class::cast).toList();
    }

    private void selecionarVenda(ComandoTurno comando) {
        escolher("Vender propriedade", "Escolha uma propriedade:", propriedadesDe(atual()),
                p -> p.getNome() + " — " + Recursos.moeda(p.calcularValorVenda()))
                .ifPresent(p -> executar(comando, DadosComando.comPropriedade(p)));
    }

    private void selecionarConstrucao(ComandoTurno comando) {
        escolher(comando.getNome(), "Escolha o terreno:", terrenos(),
                t -> t.getNome() + " — " + t.getQuantidadeCasas() + " casa(s)" + (t.possuiHotel() ? " + hotel" : ""))
                .ifPresent(t -> executar(comando, DadosComando.comTerreno(t)));
    }

    private record ItemMelhoria(Terreno terreno, Melhoria melhoria, int numero) {}

    private void selecionarMelhoria(ComandoTurno comando) {
        List<ItemMelhoria> opcoes = new ArrayList<>();
        for (Terreno terreno : terrenos()) {
            int i = 1;
            for (Melhoria melhoria : terreno.getMelhorias()) opcoes.add(new ItemMelhoria(terreno, melhoria, i++));
        }
        escolher("Vender melhoria", "Escolha a melhoria:", opcoes,
                item -> item.terreno().getNome() + " — " + NOMES_MELHORIAS.getOrDefault(item.melhoria().getClass(), "Melhoria")
                        + " " + item.numero() + " (" + Recursos.moeda(item.melhoria().getCusto().multiply(new BigDecimal("0.50"))) + ")")
                .ifPresent(item -> executar(comando, DadosComando.comMelhoria(item.terreno(), item.melhoria())));
    }

    private void confirmarFalencia(ComandoTurno comando) {
        if (confirmar("Declarar falência", "Esta ação liquida os bens restantes e elimina o jogador. Confirma?"))
            executar(comando, DadosComando.vazio());
    }

    private void selecionarNegociacao(ComandoTurno comando) {
        Jogador proponente = atual();
        List<Jogador> outros = service.getPartida().getJogadoresAtivos().stream().filter(j -> j != proponente).toList();
        escolher("Negociação", "Selecione o outro jogador:", outros, Jogador::getNome).ifPresent(destinatario -> {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.initOwner(stage);
            dialog.setTitle("Proposta de negociação");
            dialog.setHeaderText(proponente.getNome() + " → " + destinatario.getNome());
            TextField oferece = new TextField("0");
            TextField solicita = new TextField("0");
            ListView<Opcao<Propriedade>> oferecidas = listaPropriedades(propriedadesDe(proponente));
            ListView<Opcao<Propriedade>> solicitadas = listaPropriedades(propriedadesDe(destinatario));
            GridPane grid = new GridPane();
            grid.setHgap(12); grid.setVgap(8); grid.setPadding(new Insets(12));
            grid.addRow(0, new Label("Dinheiro oferecido"), oferece, new Label("Dinheiro solicitado"), solicita);
            grid.add(new Label("Propriedades oferecidas"), 0, 1, 2, 1);
            grid.add(new Label("Propriedades solicitadas"), 2, 1, 2, 1);
            grid.add(oferecidas, 0, 2, 2, 1); grid.add(solicitadas, 2, 2, 2, 1);
            grid.add(new Label("Ctrl/Cmd + clique para selecionar várias propriedades."), 0, 3, 4, 1);
            dialog.getDialogPane().setContent(grid);
            ButtonType propor = new ButtonType("Enviar proposta", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(propor, ButtonType.CANCEL);
            if (dialog.showAndWait().orElse(ButtonType.CANCEL) != propor) return;
            Proposta proposta = new Proposta(valor(oferece.getText()), valor(solicita.getText()), selecionadas(oferecidas), selecionadas(solicitadas));
            Negociacao negociacao = new Negociacao(proponente, destinatario, proposta);
            String resumo = destinatario.getNome() + ", você aceita esta proposta?\n\n"
                    + "Recebe: " + Recursos.moeda(proposta.dinheiroOferecido()) + " + " + nomes(proposta.propriedadesOferecidas())
                    + "\nEntrega: " + Recursos.moeda(proposta.dinheiroSolicitado()) + " + " + nomes(proposta.propriedadesSolicitadas());
            if (confirmar("Consentimento do destinatário", resumo)) {
                negociacao.aceitar(destinatario);
                executar(comando, DadosComando.comNegociacao(negociacao));
            } else {
                negociacao.recusar(destinatario);
                mensagem = "Proposta recusada por " + destinatario.getNome() + ".";
                mostrarPartida();
            }
        });
    }

    private static String nomes(List<Propriedade> propriedades) {
        return propriedades.isEmpty() ? "nenhuma propriedade" : String.join(", ", propriedades.stream().map(Propriedade::getNome).toList());
    }

    private static BigDecimal valor(String texto) {
        try { return new BigDecimal(texto.trim().replace(',', '.')); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Informe um valor numérico válido (ex.: 150,50)."); }
    }

    private ListView<Opcao<Propriedade>> listaPropriedades(List<Propriedade> propriedades) {
        ListView<Opcao<Propriedade>> lista = new ListView<>(FXCollections.observableArrayList(
                propriedades.stream().map(p -> new Opcao<>(p, p.getNome())).toList()));
        lista.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lista.setPrefSize(260, 160);
        return lista;
    }

    private List<Propriedade> selecionadas(ListView<Opcao<Propriedade>> lista) {
        return lista.getSelectionModel().getSelectedItems().stream().map(Opcao::valor).toList();
    }

    private record Opcao<T>(T valor, String rotulo) {
        @Override public String toString() { return rotulo; }
    }

    private <T> Optional<T> escolher(String titulo, String instrucao, List<T> itens, Function<T, String> rotulo) {
        if (itens.isEmpty()) { informar(titulo, "Nenhuma opção disponível."); return Optional.empty(); }
        List<Opcao<T>> opcoes = itens.stream().map(i -> new Opcao<>(i, rotulo.apply(i))).toList();
        ChoiceDialog<Opcao<T>> dialog = new ChoiceDialog<>(opcoes.getFirst(), opcoes);
        dialog.initOwner(stage); dialog.setTitle(titulo); dialog.setHeaderText(null); dialog.setContentText(instrucao);
        return dialog.showAndWait().map(Opcao::valor);
    }

    private void mostrarPropriedades(Jogador jogador, List<Propriedade> propriedades) {
        String texto = String.join("\n", propriedades.stream().map(p -> p.getNome()
                + " | aluguel " + Recursos.moeda(p.calcularAluguel())
                + " | patrimônio " + Recursos.moeda(p.calcularValorPatrimonial())).toList());
        informar("Propriedades de " + jogador.getNome(), texto);
    }

    private void mostrarResultado(Partida partida) {
        var resultado = partida.getResultado();
        VBox painel = new VBox(13);
        painel.getStyleClass().add("config-card");
        painel.setAlignment(Pos.CENTER_LEFT);
        painel.setMaxWidth(710);
        painel.getChildren().addAll(texto("PARTIDA ENCERRADA", "eyebrow"),
                texto("Vencedor: " + resultado.vencedor().nome(), "result-title"),
                Recursos.icone(resultado.vencedor().personagem().caminhoImagem(), 75),
                texto("Patrimônio: " + Recursos.moeda(resultado.vencedor().patrimonio()), "section-title"), new Separator());
        for (ResultadoJogador j : resultado.jogadores()) {
            Label linha = texto(j.nome() + " · " + j.status() + " · " + j.quantidadePropriedades() + " propriedades · " + Recursos.moeda(j.patrimonio()), "result-row");
            linha.setWrapText(true);
            painel.getChildren().add(linha);
        }
        Button voltar = botao("Jogar novamente", "primary");
        voltar.setOnAction(e -> mostrarConfiguracao());
        painel.getChildren().add(voltar);
        VBox root = new VBox(painel);
        root.getStyleClass().add("config-root");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        tela(root);
    }

    private static Label texto(String texto, String estilo) {
        Label label = new Label(texto); label.getStyleClass().add(estilo); return label;
    }
    private static Button botao(String texto, String estilo) {
        Button button = new Button(texto); button.getStyleClass().add(estilo); return button;
    }
    private boolean confirmar(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alert.initOwner(stage); alert.setTitle(titulo); alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
    private void informar(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alert.initOwner(stage); alert.setTitle(titulo); alert.setHeaderText(null); alert.showAndWait();
    }
    private void erro(RuntimeException ex) {
        String texto = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        Alert alert = new Alert(Alert.AlertType.ERROR, texto, ButtonType.OK);
        alert.initOwner(stage); alert.setTitle("Operação não realizada"); alert.setHeaderText(null); alert.showAndWait();
    }
}
