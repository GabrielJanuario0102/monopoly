package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.negociacao.Negociacao;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Terreno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.Melhoria;

import java.util.Objects;

public record DadosComando(
        Propriedade propriedade,
        Negociacao negociacao,
        Terreno terreno,
        Melhoria melhoria
) {

    public DadosComando {
        int quantidade = 0;

        if (propriedade != null) quantidade++;
        if (negociacao != null) quantidade++;
        if (terreno != null) quantidade++;

        if (quantidade > 1) {
            throw new IllegalArgumentException(
                    "Parâmetros de comando incompatíveis."
            );
        }

        if (melhoria != null && terreno == null) {
            throw new IllegalArgumentException(
                    "É necessário informar o terreno."
            );
        }
    }

    public DadosComando(
            Propriedade propriedade,
            Negociacao negociacao
    ) {
        this(propriedade, negociacao, null, null);
    }

    public static DadosComando vazio() {
        return new DadosComando(null, null, null, null);
    }

    public static DadosComando comPropriedade(
            Propriedade propriedade
    ) {
        return new DadosComando(
                Objects.requireNonNull(propriedade),
                null,
                null,
                null
        );
    }

    public static DadosComando comNegociacao(
            Negociacao negociacao
    ) {
        return new DadosComando(
                null,
                Objects.requireNonNull(negociacao),
                null,
                null
        );
    }

    public static DadosComando comTerreno(Terreno terreno) {
        return new DadosComando(
                null,
                null,
                Objects.requireNonNull(terreno),
                null
        );
    }

    public static DadosComando comMelhoria(
            Terreno terreno,
            Melhoria melhoria
    ) {
        return new DadosComando(
                null,
                null,
                Objects.requireNonNull(terreno),
                Objects.requireNonNull(melhoria)
        );
    }
}