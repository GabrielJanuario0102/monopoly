package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;

import java.math.BigDecimal;
import java.util.Objects;

public record PagamentoPendente(
        String descricao,
        BigDecimal valor,
        Jogador credor
) {

    public PagamentoPendente {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException(
                    "Descrição inválida."
            );
        }

        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Valor inválido."
            );
        }
    }

    public void pagar(Jogador devedor, Banco banco) {
        Objects.requireNonNull(devedor);
        Objects.requireNonNull(banco);

        if (credor == null) {
            banco.cobrar(devedor, valor);
        } else {
            banco.transferir(devedor, credor, valor);
        }
    }
}