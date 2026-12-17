package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;

import java.math.BigDecimal;
import java.util.Objects;

public record PagamentoPendente(
        String descricao,
        BigDecimal valor,
        DestinatarioPagamento destinatario
) {

    public PagamentoPendente {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição inválida.");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor inválido.");
        }
        Objects.requireNonNull(destinatario);
    }

    public void pagar(Jogador devedor, Banco banco) {
        pagar(devedor, banco, valor);
    }

    public void pagar(Jogador devedor, Banco banco, BigDecimal valorPagamento) {
        Objects.requireNonNull(devedor);
        Objects.requireNonNull(banco);
        if (valorPagamento == null || valorPagamento.signum() < 0) {
            throw new IllegalArgumentException("Valor de pagamento inválido.");
        }
        if (valorPagamento.signum() > 0) {
            destinatario.receber(devedor, valorPagamento, banco);
        }
    }
}
