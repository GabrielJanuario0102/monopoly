package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.negociacao.Negociacao;
import br.edu.ifpb.monopoly.domain.partida.turno.command.ComandoTurno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.DadosComando;
import br.edu.ifpb.monopoly.domain.partida.turno.dado.Dado;
import br.edu.ifpb.monopoly.domain.partida.turno.dado.ResultadoDados;
import br.edu.ifpb.monopoly.domain.partida.turno.state.*;
import br.edu.ifpb.monopoly.domain.tabuleiro.Tabuleiro;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Terreno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.Melhoria;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Getter
public class Turno {

    private final Jogador jogador;
    private final Tabuleiro tabuleiro;
    private final Banco banco;

    private final Dado primeiroDado;
    private final Dado segundoDado;

    private EstadoTurno estado;
    private ResultadoDados resultadoDados;

    private Propriedade propriedadeOferecida;
    private PagamentoPendente pagamentoPendente;

    private boolean encerrado;
    private boolean executandoComando;
    private boolean executandoCasa;

    public Turno(
            Jogador jogador,
            Tabuleiro tabuleiro,
            Banco banco
    ) {
        this.jogador = Objects.requireNonNull(jogador);
        this.tabuleiro = Objects.requireNonNull(tabuleiro);
        this.banco = Objects.requireNonNull(banco);

        if (jogador.estaFalido()) {
            throw new IllegalStateException(
                    "Jogador falido não pode iniciar um turno."
            );
        }

        this.primeiroDado = new Dado(6);
        this.segundoDado = new Dado(6);

        this.encerrado = false;

        if (jogador.estaPenalizado()) {
            jogador.cumprirPenalidade();
            this.estado = new AguardandoEncerramento();
        } else {
            this.estado = new AguardandoDados();
        }
    }

    // State e Command

    public List<ComandoTurno> getComandosDisponiveis() {
        if (encerrado) {
            return List.of();
        }

        return estado.getComandos();
    }

    public void executarComando(ComandoTurno comando) {
        executarComando(comando, DadosComando.vazio());
    }

    public void executarComando(
            ComandoTurno comando,
            DadosComando dados
    ) {
        validarTurnoAtivo();

        Objects.requireNonNull(comando);
        Objects.requireNonNull(dados);

        if (executandoComando) {
            throw new IllegalStateException(
                    "Já existe um comando em execução."
            );
        }

        executandoComando = true;

        try {
            estado.executarComando(this, comando, dados);
        } finally {
            executandoComando = false;
        }
    }

    // Dados e movimentação

    public void lancarDados() {
        validarExecucaoComando();

        if (resultadoDados != null) {
            throw new IllegalStateException(
                    "Os dados já foram lançados."
            );
        }

        this.resultadoDados = new ResultadoDados(
                primeiroDado.lancar(),
                segundoDado.lancar()
        );

        movimentarJogador(resultadoDados.soma());

        executarCasaAtual();
    }

    private void movimentarJogador(int passos) {
        int posicaoAtual = jogador.getPosicao();
        int quantidadeCasas = tabuleiro.getQuantidadeCasas();

        int deslocamento = posicaoAtual + passos;

        int voltasCompletas = deslocamento / quantidadeCasas;
        int novaPosicao = deslocamento % quantidadeCasas;

        if (voltasCompletas > 0) {
            BigDecimal recompensa = tabuleiro
                    .getRecompensaVolta()
                    .multiply(BigDecimal.valueOf(voltasCompletas));

            banco.recompensar(jogador, recompensa);
        }

        jogador.moverPara(novaPosicao);
    }

    private void executarCasaAtual() {
        Casa casa = tabuleiro.getCasa(jogador.getPosicao());

        executandoCasa = true;

        try {
            casa.executarAcao(this);
        } finally {
            executandoCasa = false;
        }
    }

    // Compra de propriedades

    public void oferecerPropriedade(Propriedade propriedade) {
        validarExecucaoCasa();

        Objects.requireNonNull(propriedade);

        if (!propriedade.isDisponivel()) {
            throw new IllegalStateException(
                    "Propriedade indisponível."
            );
        }

        this.propriedadeOferecida = propriedade;
        this.estado = new AguardandoAcao();
    }

    public void comprarPropriedade() {
        validarExecucaoComando();
        validarOferta();

        propriedadeOferecida.comprar(jogador);

        this.propriedadeOferecida = null;

        prepararEncerramento();
    }

    public void recusarCompra() {
        validarExecucaoComando();
        validarOferta();

        this.propriedadeOferecida = null;

        prepararEncerramento();
    }

    private void validarOferta() {
        if (propriedadeOferecida == null) {
            throw new IllegalStateException(
                    "Não existe propriedade oferecida."
            );
        }
    }

    // Obrigações financeiras

    public void registrarImposto(BigDecimal valor) {
        validarExecucaoCasa();

        registrarPagamento(
                new PagamentoPendente(
                        "Imposto",
                        valor,
                        null
                )
        );
    }

    public void registrarPenalidade(BigDecimal valor) {
        validarExecucaoCasa();

        registrarPagamento(
                new PagamentoPendente(
                        "Penalidade",
                        valor,
                        null
                )
        );
    }

    public void registrarAluguel(Propriedade propriedade) {
        validarExecucaoCasa();

        Objects.requireNonNull(propriedade);

        Jogador proprietario = propriedade.getProprietario();

        if (proprietario == null || proprietario == jogador) {
            throw new IllegalStateException(
                    "Não existe aluguel a pagar."
            );
        }

        BigDecimal aluguel = propriedade.calcularAluguel();

        if (aluguel.signum() == 0) {
            prepararEncerramento();
            return;
        }

        registrarPagamento(
                new PagamentoPendente(
                        "Aluguel: " + propriedade.getNome(),
                        aluguel,
                        proprietario
                )
        );
    }

    private void registrarPagamento(PagamentoPendente pagamento) {
        Objects.requireNonNull(pagamento);

        if (pagamentoPendente != null) {
            throw new IllegalStateException(
                    "Já existe um pagamento pendente."
            );
        }

        this.pagamentoPendente = pagamento;
        this.estado = new AguardandoPagamento();
    }

    public void pagar() {
        validarExecucaoComando();
        validarPagamentoPendente();

        pagamentoPendente.pagar(jogador, banco);

        this.pagamentoPendente = null;

        prepararEncerramento();
    }

    private void validarPagamentoPendente() {
        if (pagamentoPendente == null) {
            throw new IllegalStateException(
                    "Não existe pagamento pendente."
            );
        }
    }

    // Venda e negociação

    public void venderPropriedade(Propriedade propriedade) {
        validarExecucaoComando();

        Objects.requireNonNull(propriedade);

        if (!propriedade.pertenceA(jogador)) {
            throw new IllegalStateException(
                    "A propriedade não pertence ao jogador."
            );
        }

        if (!tabuleiro.getCasas().contains(propriedade)) {
            throw new IllegalArgumentException(
                    "A propriedade não pertence ao tabuleiro."
            );
        }

        propriedade.vender(jogador);
    }

    public void negociar(Negociacao negociacao) {
        validarExecucaoComando();

        Objects.requireNonNull(negociacao);

        if (negociacao.getProponente() != jogador
                && negociacao.getDestinatario() != jogador) {
            throw new IllegalStateException(
                    "O jogador não participa da negociação."
            );
        }

        negociacao.efetivar();
    }

    // Encerramento

    public void aguardarEncerramento() {
        validarExecucaoCasa();

        prepararEncerramento();
    }

    private void prepararEncerramento() {
        validarAusenciaPendencias();

        this.estado = new AguardandoEncerramento();
    }

    public void encerrar() {
        validarExecucaoComando();
        validarAusenciaPendencias();

        this.encerrado = true;
    }

    private void validarAusenciaPendencias() {
        if (pagamentoPendente != null) {
            throw new IllegalStateException(
                    "Existe um pagamento pendente."
            );
        }

        if (propriedadeOferecida != null) {
            throw new IllegalStateException(
                    "Existe uma oferta de compra pendente."
            );
        }
    }

    // Validações

    private void validarTurnoAtivo() {
        if (encerrado) {
            throw new IllegalStateException(
                    "O turno já foi encerrado."
            );
        }

        if (jogador.estaFalido()) {
            throw new IllegalStateException(
                    "O jogador está falido."
            );
        }
    }

    private void validarExecucaoComando() {
        validarTurnoAtivo();

        if (!executandoComando) {
            throw new IllegalStateException(
                    "A operação deve ser executada por um comando."
            );
        }
    }

    private void validarExecucaoCasa() {
        validarExecucaoComando();

        if (!executandoCasa) {
            throw new IllegalStateException(
                    "Nenhuma ação de casa está em execução."
            );
        }
    }

    public boolean consegueLiquidarDivida() {
        validarPagamentoPendente();

        BigDecimal recursosDisponiveis = tabuleiro
                .getPropriedadesDe(jogador)
                .stream()
                .map(Propriedade::calcularValorVenda)
                .reduce(jogador.getSaldo(), BigDecimal::add);

        return recursosDisponiveis.compareTo(
                pagamentoPendente.valor()
        ) >= 0;
    }

    public void declararFalencia() {
        validarExecucaoComando();
        validarPagamentoPendente();

        if (consegueLiquidarDivida()) {
            throw new IllegalStateException(
                    "O jogador ainda possui recursos para pagar a dívida."
            );
        }

        liquidarPropriedades();

        pagarSaldoRestante();

        this.pagamentoPendente = null;

        jogador.declararFalencia();

        this.encerrado = true;
    }

    private void liquidarPropriedades() {
        List<Propriedade> propriedades =
                tabuleiro.getPropriedadesDe(jogador);

        for (Propriedade propriedade : propriedades) {
            propriedade.vender(jogador);
        }
    }

    private void pagarSaldoRestante() {
        BigDecimal saldo = jogador.getSaldo();

        if (saldo.signum() == 0) {
            return;
        }

        Jogador credor = pagamentoPendente.credor();

        if (credor == null) {
            banco.cobrar(jogador, saldo);
        } else {
            banco.transferir(jogador, credor, saldo);
        }
    }

    public void construirCasa(Terreno terreno) {
        validarExecucaoComando();
        validarAusenciaPendencias();
        validarTerreno(terreno);

        terreno.construirCasa(jogador);
    }

    public void construirHotel(Terreno terreno) {
        validarExecucaoComando();
        validarAusenciaPendencias();
        validarTerreno(terreno);

        terreno.construirHotel(jogador);
    }

    public void venderMelhoria(
            Terreno terreno,
            Melhoria melhoria
    ) {
        validarExecucaoComando();
        validarTerreno(terreno);

        terreno.removerMelhoria(jogador, melhoria);
    }

    private void validarTerreno(Terreno terreno) {
        Objects.requireNonNull(terreno);

        if (!tabuleiro.getPropriedades().contains(terreno)) {
            throw new IllegalArgumentException(
                    "O terreno não pertence ao tabuleiro."
            );
        }

        if (!terreno.pertenceA(jogador)) {
            throw new IllegalStateException(
                    "O jogador não é proprietário do terreno."
            );
        }
    }
}