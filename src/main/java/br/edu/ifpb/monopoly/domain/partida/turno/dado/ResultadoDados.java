package br.edu.ifpb.monopoly.domain.partida.turno.dado;

public record ResultadoDados(
        int primeiroValor,
        int segundoValor
) {

    public ResultadoDados {
        if (primeiroValor < 1 || segundoValor < 1) {
            throw new IllegalArgumentException(
                    "Resultado dos dados inválido."
            );
        }
    }

    public int soma() {
        return primeiroValor + segundoValor;
    }
}