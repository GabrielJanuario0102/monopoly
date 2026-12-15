package br.edu.ifpb.monopoly.domain.jogador;

import br.edu.ifpb.monopoly.domain.jogador.financeiro.Carteira;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
public class Jogador {

    private final String nome;
    private final Personagem personagem;
    private final Carteira carteira;

    private int posicao;
    private int turnosPenalidade;
    private StatusJogador status;

    public Jogador(
            String nome,
            Personagem personagem,
            BigDecimal saldoInicial
    ) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }

        this.nome = nome;
        this.personagem = Objects.requireNonNull(personagem);
        this.carteira = new Carteira(saldoInicial);
        this.posicao = 0;
        this.turnosPenalidade = 0;
        this.status = StatusJogador.ATIVO;
    }

    public BigDecimal getSaldo() {
        return carteira.getSaldo();
    }

    public void receber(BigDecimal valor) {
        carteira.creditar(valor);
    }

    public void pagar(BigDecimal valor) {
        carteira.debitar(valor);
    }

    public boolean possuiSaldoSuficiente(BigDecimal valor) {
        return carteira.possuiSaldoSuficiente(valor);
    }

    public void moverPara(int posicao) {
        if (posicao < 0) {
            throw new IllegalArgumentException("Posição inválida.");
        }

        this.posicao = posicao;
    }

    public void penalizar(int turnos) {
        if (turnos <= 0) {
            throw new IllegalArgumentException("Penalidade inválida.");
        }

        this.turnosPenalidade += turnos;
    }

    public boolean estaPenalizado() {
        return turnosPenalidade > 0;
    }

    public void cumprirPenalidade() {
        if (estaPenalizado()) {
            turnosPenalidade--;
        }
    }

    public void declararFalencia() {
        this.status = StatusJogador.FALIDO;
    }

    public boolean estaFalido() {
        return status == StatusJogador.FALIDO;
    }
}