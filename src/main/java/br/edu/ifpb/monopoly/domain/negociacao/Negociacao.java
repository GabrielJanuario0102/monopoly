package br.edu.ifpb.monopoly.domain.negociacao;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.exceptions.NegociacaoInvalidaException;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Getter
public class Negociacao {

    private final Jogador proponente;
    private final Jogador destinatario;
    private final Proposta proposta;

    private StatusNegociacao status;

    public Negociacao(
            Jogador proponente,
            Jogador destinatario,
            Proposta proposta
    ) {
        this.proponente = Objects.requireNonNull(proponente);
        this.destinatario = Objects.requireNonNull(destinatario);
        this.proposta = Objects.requireNonNull(proposta);

        if (proponente == destinatario) {
            throw new NegociacaoInvalidaException(
                    "Os jogadores devem ser diferentes."
            );
        }

        this.status = StatusNegociacao.PENDENTE;

        validarCondicoes();
    }

    public void aceitar(Jogador jogador) {
        validarStatus(StatusNegociacao.PENDENTE);
        validarDestinatario(jogador);

        validarCondicoes();

        this.status = StatusNegociacao.ACEITA;
    }

    public void recusar(Jogador jogador) {
        validarStatus(StatusNegociacao.PENDENTE);
        validarDestinatario(jogador);

        this.status = StatusNegociacao.RECUSADA;
    }

    public void cancelar(Jogador jogador) {
        validarStatus(StatusNegociacao.PENDENTE);

        if (jogador != proponente) {
            throw new NegociacaoInvalidaException(
                    "Somente o proponente pode cancelar."
            );
        }

        this.status = StatusNegociacao.CANCELADA;
    }

    public void efetivar() {
        validarStatus(StatusNegociacao.ACEITA);

        validarCondicoes();

        transferirDinheiro(
                proponente,
                destinatario,
                proposta.dinheiroOferecido()
        );

        transferirDinheiro(
                destinatario,
                proponente,
                proposta.dinheiroSolicitado()
        );

        transferirPropriedades(
                proponente,
                destinatario,
                proposta.propriedadesOferecidas()
        );

        transferirPropriedades(
                destinatario,
                proponente,
                proposta.propriedadesSolicitadas()
        );

        this.status = StatusNegociacao.EFETIVADA;
    }

    private void validarCondicoes() {
        validarJogadores();

        validarSaldo(
                proponente,
                proposta.dinheiroOferecido()
        );

        validarSaldo(
                destinatario,
                proposta.dinheiroSolicitado()
        );

        validarPropriedades(
                proponente,
                proposta.propriedadesOferecidas()
        );

        validarPropriedades(
                destinatario,
                proposta.propriedadesSolicitadas()
        );
    }

    private void validarJogadores() {
        if (proponente.estaFalido()
                || destinatario.estaFalido()) {

            throw new NegociacaoInvalidaException(
                    "Jogadores falidos não podem negociar."
            );
        }
    }

    private void validarSaldo(
            Jogador jogador,
            BigDecimal valor
    ) {
        if (!jogador.possuiSaldoSuficiente(valor)) {
            throw new NegociacaoInvalidaException(
                    jogador.getNome() + " possui saldo insuficiente."
            );
        }
    }

    private void validarPropriedades(
            Jogador jogador,
            List<Propriedade> propriedades
    ) {
        for (Propriedade propriedade : propriedades) {

            if (!propriedade.pertenceA(jogador)) {
                throw new NegociacaoInvalidaException(
                        "O jogador não possui a propriedade "
                                + propriedade.getNome()
                );
            }
        }
    }

    private void validarDestinatario(Jogador jogador) {
        if (jogador != destinatario) {
            throw new NegociacaoInvalidaException(
                    "Somente o destinatário pode responder."
            );
        }
    }

    private void validarStatus(StatusNegociacao esperado) {
        if (status != esperado) {
            throw new NegociacaoInvalidaException(
                    "Operação incompatível com o status atual."
            );
        }
    }

    private void transferirDinheiro(
            Jogador origem,
            Jogador destino,
            BigDecimal valor
    ) {
        if (valor.signum() == 0) {
            return;
        }

        origem.pagar(valor);
        destino.receber(valor);
    }

    private void transferirPropriedades(
            Jogador origem,
            Jogador destino,
            List<Propriedade> propriedades
    ) {
        for (Propriedade propriedade : propriedades) {
            propriedade.transferir(origem, destino);
        }
    }
}