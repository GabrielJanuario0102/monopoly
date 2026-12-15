package br.edu.ifpb.monopoly.domain.partida;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.tabuleiro.Tabuleiro;

import java.util.List;

public class Partida {
    private List<Jogador> jogadores;
    private Tabuleiro tabuleiro;
    private Banco banco;
    private ConfiguracaoPartida configuracaoPartida;

    private Turno turnoAtual;
    private StatusPartida statusPartida;
}
