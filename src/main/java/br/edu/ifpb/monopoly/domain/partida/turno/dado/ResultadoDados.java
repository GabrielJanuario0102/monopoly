package br.edu.ifpb.monopoly.domain.partida.turno.dado;

public record ResultadoDados(
        int primeiroValor,
        int segundoValor
) {
    public int soma() {
        return primeiroValor + segundoValor;
    }
}