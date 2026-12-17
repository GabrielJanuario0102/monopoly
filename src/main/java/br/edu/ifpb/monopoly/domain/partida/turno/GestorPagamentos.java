package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

import java.math.BigDecimal;
import java.util.Objects;

public class GestorPagamentos {

    private PagamentoPendente pagamentoPendente;

    public PagamentoPendente getPagamentoPendente() {
        return pagamentoPendente;
    }

    public void registrarImposto(BigDecimal valor) {
        registrar(new PagamentoPendente(
                "Imposto",
                valor,
                DestinatarioPagamento.banco()
        ));
    }

    public void registrarPenalidade(BigDecimal valor) {
        registrar(new PagamentoPendente(
                "Penalidade",
                valor,
                DestinatarioPagamento.banco()
        ));
    }

    public boolean registrarAluguel(Propriedade propriedade, Jogador devedor) {
        Objects.requireNonNull(propriedade);
        Objects.requireNonNull(devedor);

        Jogador proprietario = propriedade.getProprietario();
        if (proprietario == null || proprietario == devedor) {
            throw new IllegalStateException("Não existe aluguel a pagar.");
        }

        BigDecimal aluguel = propriedade.calcularAluguel();
        if (aluguel.signum() == 0) {
            return false;
        }

        registrar(new PagamentoPendente(
                "Aluguel: " + propriedade.getNome(),
                aluguel,
                DestinatarioPagamento.jogador(proprietario)
        ));
        return true;
    }

    public void pagar(Jogador devedor, Banco banco) {
        PagamentoPendente pendente = exigirPagamentoPendente();
        pendente.pagar(devedor, banco);
        pagamentoPendente = null;
    }

    public void pagarSaldoRestante(Jogador devedor, Banco banco) {
        PagamentoPendente pendente = exigirPagamentoPendente();
        BigDecimal saldo = devedor.getSaldo();

        if (saldo.signum() > 0) {
            pendente.pagar(devedor, banco, saldo);
        }
    }

    public PagamentoPendente exigirPagamentoPendente() {
        if (pagamentoPendente == null) {
            throw new IllegalStateException("Não existe pagamento pendente.");
        }
        return pagamentoPendente;
    }

    public void limparPagamentoPendente() {
        pagamentoPendente = null;
    }

    private void registrar(PagamentoPendente pagamento) {
        Objects.requireNonNull(pagamento);

        if (pagamentoPendente != null) {
            throw new IllegalStateException("Já existe um pagamento pendente.");
        }

        pagamentoPendente = pagamento;
    }
}
