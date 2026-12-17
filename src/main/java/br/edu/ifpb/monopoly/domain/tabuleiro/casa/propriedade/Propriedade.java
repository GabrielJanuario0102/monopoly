package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;

import java.math.BigDecimal;
import java.util.Objects;

public class Propriedade extends Casa {

    private static final BigDecimal TAXA_REVENDA =
            new BigDecimal("0.50");

    private final BigDecimal precoCompra;
    private final BigDecimal aluguelBase;

    private Jogador proprietario;
    private AcaoPropriedade acao = AcaoPropriedade.DISPONIVEL;

    public Propriedade(
            String nome,
            BigDecimal precoCompra,
            BigDecimal aluguelBase
    ) {
        super(nome);

        if (precoCompra == null || precoCompra.signum() <= 0) {
            throw new IllegalArgumentException("Preço inválido.");
        }

        if (aluguelBase == null || aluguelBase.signum() < 0) {
            throw new IllegalArgumentException("Aluguel inválido.");
        }

        this.precoCompra = precoCompra;
        this.aluguelBase = aluguelBase;
    }

    public BigDecimal getPrecoCompra() {
        return precoCompra;
    }

    public BigDecimal getAluguelBase() {
        return aluguelBase;
    }

    public Jogador getProprietario() {
        return proprietario;
    }

    public boolean isDisponivel() {
        return proprietario == null;
    }

    public boolean pertenceA(Jogador jogador) {
        return proprietario != null && proprietario == jogador;
    }

    public BigDecimal calcularAluguel() {
        return aluguelBase;
    }

    public BigDecimal calcularValorVenda() {
        return calcularValorPatrimonial()
                .multiply(TAXA_REVENDA);
    }

    public BigDecimal calcularValorPatrimonial() {
        return precoCompra;
    }

    public void comprar(Jogador jogador) {
        validarJogadorAtivo(jogador);

        if (!isDisponivel()) {
            throw new IllegalStateException(
                    "Propriedade indisponível."
            );
        }

        jogador.pagar(precoCompra);

        this.proprietario = jogador;
        this.acao = AcaoPropriedade.PROPRIA;
    }

    public void vender(Jogador jogador) {
        validarJogadorAtivo(jogador);
        validarProprietario(jogador);

        jogador.receber(calcularValorVenda());

        this.proprietario = null;
        this.acao = AcaoPropriedade.DISPONIVEL;
    }

    public void transferir(
            Jogador origem,
            Jogador destino
    ) {
        validarJogadorAtivo(origem);
        validarJogadorAtivo(destino);
        validarProprietario(origem);

        if (origem == destino) {
            throw new IllegalArgumentException(
                    "Os jogadores devem ser diferentes."
            );
        }

        this.proprietario = destino;
        this.acao = AcaoPropriedade.PROPRIA;
    }

    protected final void validarProprietario(Jogador jogador) {
        if (!pertenceA(jogador)) {
            throw new IllegalStateException(
                    "O jogador não é proprietário."
            );
        }
    }

    protected final void validarJogadorAtivo(Jogador jogador) {
        Objects.requireNonNull(jogador);

        if (jogador.estaFalido()) {
            throw new IllegalStateException(
                    "O jogador está falido."
            );
        }
    }

    @Override
    public void executarAcao(Turno turno) {
        if (isDisponivel()) {
            acao = AcaoPropriedade.DISPONIVEL;
        } else if (pertenceA(turno.getJogador())) {
            acao = AcaoPropriedade.PROPRIA;
        } else {
            acao = AcaoPropriedade.DE_OUTRO_JOGADOR;
        }

        acao.executar(this, turno);
    }
}