package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.negociacao.Negociacao;
import br.edu.ifpb.monopoly.domain.partida.turno.command.ComandoTurno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.DadosComando;
import br.edu.ifpb.monopoly.domain.partida.turno.dado.Dado;
import br.edu.ifpb.monopoly.domain.partida.turno.dado.ResultadoDados;
import br.edu.ifpb.monopoly.domain.partida.turno.state.AguardandoAcao;
import br.edu.ifpb.monopoly.domain.partida.turno.state.AguardandoDados;
import br.edu.ifpb.monopoly.domain.partida.turno.state.AguardandoEncerramento;
import br.edu.ifpb.monopoly.domain.partida.turno.state.AguardandoPagamento;
import br.edu.ifpb.monopoly.domain.partida.turno.state.EstadoTurno;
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

    private final GestorPagamentos gestorPagamentos = new GestorPagamentos();

    private final GestorFalencia gestorFalencia = new GestorFalencia();

    private final GestorPropriedades gestorPropriedades = new GestorPropriedades();

    private final MovimentadorTurno movimentadorTurno = new MovimentadorTurno();

    private final Dado primeiroDado;
    private final Dado segundoDado;

    private EstadoTurno estado;
    private ResultadoDados resultadoDados;

    private Propriedade propriedadeOferecida;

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

    public PagamentoPendente getPagamentoPendente() {
        return gestorPagamentos.getPagamentoPendente();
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

        movimentadorTurno.movimentar(
                jogador,
                tabuleiro,
                banco,
                resultadoDados.soma()
        );

        executarCasaAtual();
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

        gestorPropriedades.comprar(propriedadeOferecida, jogador);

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
        gestorPagamentos.registrarImposto(valor);
        this.estado = new AguardandoPagamento();
    }

    public void registrarPenalidade(BigDecimal valor) {
        validarExecucaoCasa();
        gestorPagamentos.registrarPenalidade(valor);
        this.estado = new AguardandoPagamento();
    }

    public void registrarAluguel(Propriedade propriedade) {
        validarExecucaoCasa();
        Objects.requireNonNull(propriedade);

        boolean pagamentoRegistrado =
                gestorPagamentos.registrarAluguel(propriedade, jogador);

        if (pagamentoRegistrado) {
            this.estado = new AguardandoPagamento();
        } else {
            prepararEncerramento();
        }
    }

    public void pagar() {
        validarExecucaoComando();
        gestorPagamentos.pagar(jogador, banco);
        prepararEncerramento();
    }

    // Venda e negociação

    public void venderPropriedade(Propriedade propriedade) {
        validarExecucaoComando();
        gestorPropriedades.vender(propriedade, jogador, tabuleiro);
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
        if (getPagamentoPendente() != null) {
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
        PagamentoPendente pagamento = gestorPagamentos.exigirPagamentoPendente();
        return gestorFalencia.consegueLiquidarDivida(
                jogador,
                tabuleiro,
                pagamento
        );
    }

    public void declararFalencia() {
        validarExecucaoComando();
        gestorFalencia.declararFalencia(
                jogador,
                tabuleiro,
                banco,
                gestorPagamentos
        );
        this.encerrado = true;
    }

    public void construirCasa(Terreno terreno) {
        validarExecucaoComando();
        validarAusenciaPendencias();
        gestorPropriedades.construirCasa(terreno, jogador, tabuleiro);
    }

    public void construirHotel(Terreno terreno) {
        validarExecucaoComando();
        validarAusenciaPendencias();
        gestorPropriedades.construirHotel(terreno, jogador, tabuleiro);
    }

    public void venderMelhoria(
            Terreno terreno,
            Melhoria melhoria
    ) {
        validarExecucaoComando();
        gestorPropriedades.venderMelhoria(
                terreno,
                melhoria,
                jogador,
                tabuleiro
        );
    }

}
