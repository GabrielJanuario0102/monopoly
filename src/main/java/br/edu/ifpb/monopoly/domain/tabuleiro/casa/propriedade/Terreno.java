package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Terreno extends Propriedade {

    private static final int LIMITE_CASAS = 4;

    private static final BigDecimal TAXA_REVENDA =
            new BigDecimal("0.50");

    private final List<ConstrucaoCasa> casas;

    private ConstrucaoHotel hotel;

    public Terreno(
            String nome,
            BigDecimal precoCompra,
            BigDecimal aluguelBase
    ) {
        super(nome, precoCompra, aluguelBase);

        this.casas = new ArrayList<>();
    }

    public int getQuantidadeCasas() {
        return casas.size();
    }

    public boolean possuiHotel() {
        return hotel != null;
    }

    public BigDecimal getCustoCasa() {
        return getPrecoCompra().multiply(TAXA_REVENDA);
    }

    public BigDecimal getCustoHotel() {
        return getPrecoCompra().multiply(TAXA_REVENDA);
    }

    public List<Melhoria> getMelhorias() {
        List<Melhoria> melhorias = new ArrayList<>(casas);

        if (possuiHotel()) {
            melhorias.add(hotel);
        }

        return List.copyOf(melhorias);
    }

    public boolean podeConstruirCasa() {
        return !possuiHotel()
                && casas.size() < LIMITE_CASAS;
    }

    public boolean podeConstruirHotel() {
        return !possuiHotel()
                && casas.size() == LIMITE_CASAS;
    }

    public void construirCasa(Jogador jogador) {
        validarJogadorAtivo(jogador);
        validarProprietario(jogador);

        if (!podeConstruirCasa()) {
            throw new IllegalStateException(
                    "Não é possível construir outra casa."
            );
        }

        ConstrucaoCasa casa = new ConstrucaoCasa(
                getCustoCasa(),
                getAluguelBase()
        );

        jogador.pagar(casa.getCusto());

        casas.add(casa);
    }

    public void construirHotel(Jogador jogador) {
        validarJogadorAtivo(jogador);
        validarProprietario(jogador);

        if (!podeConstruirHotel()) {
            throw new IllegalStateException(
                    "São necessárias quatro casas para construir um hotel."
            );
        }

        BigDecimal investimentoCasas = casas.stream()
                .map(ConstrucaoCasa::getCusto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal custoTotal = investimentoCasas
                .add(getCustoHotel());

        ConstrucaoHotel novoHotel = new ConstrucaoHotel(
                custoTotal,
                getAluguelBase().multiply(BigDecimal.valueOf(5))
        );

        jogador.pagar(getCustoHotel());

        casas.clear();

        this.hotel = novoHotel;
    }

    public void removerMelhoria(
            Jogador jogador,
            Melhoria melhoria
    ) {
        validarJogadorAtivo(jogador);
        validarProprietario(jogador);

        Objects.requireNonNull(melhoria);

        BigDecimal valorVenda = melhoria.getCusto()
                .multiply(TAXA_REVENDA);

        if (!melhoria.removerDe(this)) {
            throw new IllegalStateException(
                    "A melhoria não pertence ao terreno."
            );
        }

        jogador.receber(valorVenda);
    }

    public boolean removerCasa(ConstrucaoCasa casa) {
        return casas.remove(casa);
    }

    public boolean removerHotel(ConstrucaoHotel melhoria) {
        if (hotel != melhoria) {
            return false;
        }

        hotel = null;
        return true;
    }

    @Override
    public BigDecimal calcularAluguel() {
        BigDecimal adicional = getMelhorias().stream()
                .map(Melhoria::getAdicionalAluguel)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return super.calcularAluguel().add(adicional);
    }

    @Override
    public BigDecimal calcularValorPatrimonial() {
        BigDecimal investimento = getMelhorias().stream()
                .map(Melhoria::getCusto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return super.calcularValorPatrimonial()
                .add(investimento);
    }

    @Override
    public void vender(Jogador jogador) {
        super.vender(jogador);

        casas.clear();

        hotel = null;
    }
}