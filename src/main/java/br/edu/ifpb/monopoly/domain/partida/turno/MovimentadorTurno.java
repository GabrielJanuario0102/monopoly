package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.tabuleiro.Tabuleiro;

import java.math.BigDecimal;
import java.util.Objects;

public class MovimentadorTurno {

    public void movimentar(
            Jogador jogador,
            Tabuleiro tabuleiro,
            Banco banco,
            int passos
    ) {
        Objects.requireNonNull(jogador);
        Objects.requireNonNull(tabuleiro);
        Objects.requireNonNull(banco);

        int deslocamento = jogador.getPosicao() + passos;
        int quantidadeCasas = tabuleiro.getQuantidadeCasas();
        int voltasCompletas = deslocamento / quantidadeCasas;
        int novaPosicao = deslocamento % quantidadeCasas;

        if (voltasCompletas > 0) {
            BigDecimal recompensa = tabuleiro
                    .getRecompensaVolta()
                    .multiply(BigDecimal.valueOf(voltasCompletas));
            banco.recompensar(jogador, recompensa);
        }

        jogador.moverPara(novaPosicao);
    }
}
