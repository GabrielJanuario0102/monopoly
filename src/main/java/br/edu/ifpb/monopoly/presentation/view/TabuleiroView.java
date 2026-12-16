package br.edu.ifpb.monopoly.presentation.view;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.partida.Partida;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.CasaInicial;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.CasaImposto;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.CasaPrisao;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.CasaDescanso;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.CasaSorteReves;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;

import java.util.IdentityHashMap;
import java.util.Map;

public final class TabuleiroView extends GridPane {
    private static final Map<Class<?>, String> TIPOS = Map.of(
            CasaInicial.class, "inicio", CasaImposto.class, "imposto",
            CasaPrisao.class, "prisao", CasaDescanso.class, "descanso",
            CasaSorteReves.class, "sorte");
    private static final String[] GRUPOS = {"marrom", "azul", "rosa", "laranja", "vermelho", "amarelo", "verde", "roxo"};

    public TabuleiroView(Partida partida, Node centro) {
        if (partida.getTabuleiro().getQuantidadeCasas() != 40) {
            throw new IllegalArgumentException("Esta interface utiliza o tabuleiro padrão de 40 casas.");
        }
        getStyleClass().add("tabuleiro");
        setHgap(2);
        setVgap(2);
        setPadding(new Insets(5));
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        for (int i = 0; i < 11; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(i == 0 || i == 10 ? 11 : 78.0 / 9);
            c.setFillWidth(true);
            getColumnConstraints().add(c);
            RowConstraints r = new RowConstraints();
            r.setPercentHeight(i == 0 || i == 10 ? 11 : 78.0 / 9);
            r.setFillHeight(true);
            getRowConstraints().add(r);
        }
        add(centro, 1, 1, 9, 9);
        Map<Casa, Propriedade> propriedades = new IdentityHashMap<>();
        for (Propriedade p : partida.getTabuleiro().getPropriedades()) propriedades.put(p, p);
        Jogador atual = partida.getTurnoAtual().getJogador();
        for (int i = 0; i < 40; i++) {
            Casa casa = partida.getTabuleiro().getCasa(i);
            int coluna = i <= 10 ? 10 - i : i <= 20 ? 0 : i <= 30 ? i - 20 : 10;
            int linha = i <= 10 ? 10 : i <= 20 ? 20 - i : i <= 30 ? 0 : i - 30;
            add(criarCasa(partida, atual, casa, propriedades.get(casa), i), coluna, linha);
        }
    }

    private VBox criarCasa(Partida partida, Jogador atual, Casa casa, Propriedade propriedade, int indice) {
        VBox tile = new VBox(2);
        tile.getStyleClass().add("casa");
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setFillWidth(true);
        tile.setMinSize(0, 0);
        tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        String tipo = TIPOS.getOrDefault(casa.getClass(), "neutro");
        Region faixa = new Region();
        faixa.getStyleClass().addAll("faixa", propriedade == null ? tipo : GRUPOS[Math.min(indice / 5, 7)]);
        faixa.setMinHeight(5);
        faixa.setPrefHeight(5);
        faixa.setMaxHeight(5);
        Label nome = new Label(casa.getNome());
        nome.getStyleClass().add("casa-nome");
        nome.setWrapText(true);
        nome.setAlignment(Pos.CENTER);
        nome.setMaxWidth(Double.MAX_VALUE);
        nome.setMinHeight(0);
        String detalhes = propriedade == null ? "Casa " + indice : Recursos.moeda(propriedade.getPrecoCompra());
        if (propriedade != null && propriedade.getProprietario() != null) {
            detalhes = propriedade.getProprietario().getNome();
            tile.getStyleClass().add("ocupada");
        }
        Label info = new Label(detalhes);
        info.getStyleClass().add("casa-info");
        info.setMaxWidth(Double.MAX_VALUE);
        info.setAlignment(Pos.CENTER);
        info.setMinHeight(0);
        FlowPane tokens = new FlowPane(1, 1);
        tokens.setAlignment(Pos.CENTER);
        tokens.setMinHeight(0);
        for (Jogador jogador : partida.getJogadoresAtivos()) {
            if (jogador.getPosicao() == indice) {
                var imagem = Recursos.icone(jogador.getPersonagem().caminhoImagem(), 18);
                Tooltip.install(imagem, new Tooltip(jogador.getNome()));
                tokens.getChildren().add(imagem);
            }
        }
        if (atual.getPosicao() == indice) tile.getStyleClass().add("casa-atual");
        tile.getChildren().addAll(faixa, nome, info, tokens);
        String tooltip = casa.getNome() + " • posição " + indice;
        if (propriedade != null) tooltip += "\nPreço: " + Recursos.moeda(propriedade.getPrecoCompra())
                + "\nAluguel atual: " + Recursos.moeda(propriedade.calcularAluguel())
                + "\nProprietário: " + (propriedade.isDisponivel() ? "Banco" : propriedade.getProprietario().getNome());
        Tooltip.install(tile, new Tooltip(tooltip));
        return tile;
    }
}
