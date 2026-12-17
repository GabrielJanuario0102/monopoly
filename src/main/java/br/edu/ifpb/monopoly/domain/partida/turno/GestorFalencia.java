package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.tabuleiro.Tabuleiro;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class GestorFalencia {

    public boolean consegueLiquidarDivida(
            Jogador jogador,
            Tabuleiro tabuleiro,
            PagamentoPendente pagamentoPendente
    ) {
        Objects.requireNonNull(jogador);
        Objects.requireNonNull(tabuleiro);
        Objects.requireNonNull(pagamentoPendente);

        BigDecimal recursosDisponiveis = tabuleiro
                .getPropriedadesDe(jogador)
                .stream()
                .map(Propriedade::calcularValorVenda)
                .reduce(jogador.getSaldo(), BigDecimal::add);

        return recursosDisponiveis.compareTo(pagamentoPendente.valor()) >= 0;
    }

    public void declararFalencia(
            Jogador jogador,
            Tabuleiro tabuleiro,
            Banco banco,
            GestorPagamentos gestorPagamentos
    ) {
        Objects.requireNonNull(jogador);
        Objects.requireNonNull(tabuleiro);
        Objects.requireNonNull(banco);
        Objects.requireNonNull(gestorPagamentos);

        PagamentoPendente pagamento = gestorPagamentos.exigirPagamentoPendente();
        if (consegueLiquidarDivida(jogador, tabuleiro, pagamento)) {
            throw new IllegalStateException(
                    "O jogador ainda possui recursos para pagar a dívida."
            );
        }

        liquidarPropriedades(jogador, tabuleiro);
        gestorPagamentos.pagarSaldoRestante(jogador, banco);
        gestorPagamentos.limparPagamentoPendente();
        jogador.declararFalencia();
    }

    private void liquidarPropriedades(Jogador jogador, Tabuleiro tabuleiro) {
        List<Propriedade> propriedades = tabuleiro.getPropriedadesDe(jogador);
        for (Propriedade propriedade : propriedades) {
            propriedade.vender(jogador);
        }
    }
}
