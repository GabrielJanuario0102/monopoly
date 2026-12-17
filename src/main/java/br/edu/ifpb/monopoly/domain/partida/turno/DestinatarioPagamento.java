package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;

import java.math.BigDecimal;
import java.util.Objects;

@FunctionalInterface
public interface DestinatarioPagamento {

    void receber(Jogador devedor, BigDecimal valor, Banco banco);

    static DestinatarioPagamento banco() {
        return (devedor, valor, banco) -> banco.cobrar(devedor, valor);
    }

    static DestinatarioPagamento jogador(Jogador credor) {
        Objects.requireNonNull(credor);
        return (devedor, valor, banco) -> banco.transferir(devedor, credor, valor);
    }
}
