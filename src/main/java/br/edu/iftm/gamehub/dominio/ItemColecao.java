package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_midia")
public abstract class ItemColecao {

    // O servidor roda em UTC; a data de início tem de ser a do dia do jogador
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    private Jogo jogo;

    @Enumerated(EnumType.STRING)
    private Plataforma plataforma;

    @Enumerated(EnumType.STRING)
    private StatusProgresso statusProgresso;

    private LocalDate dataInicio;
    private LocalDate dataConclusao;
    private double horasJogadas;

    // Acréscimo ao diagrama: quando o contador "Jogar agora" foi ligado; nulo = desligado
    private Instant inicioSessao;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Avaliacao avaliacao;

    protected ItemColecao() {
    }

    protected ItemColecao(Usuario usuario, Jogo jogo, Plataforma plataforma,
                          StatusProgresso statusProgresso, LocalDate dataInicio) {
        this.usuario = usuario;
        this.jogo = jogo;
        this.plataforma = plataforma;
        this.statusProgresso = statusProgresso;
        this.dataInicio = dataInicio;
        this.horasJogadas = 0;
    }

    public void atualizarProgresso(StatusProgresso novoStatus, double horas, LocalDate data) {
        LocalDate dataInformada = data != null ? data : LocalDate.now();
        // Valida tudo antes de alterar: um erro nunca deixa o item pela metade
        validarHoras(horas);
        if (novoStatus.ehConclusao()) {
            validarConclusao(dataInformada);
        }

        // Só horas novas num jogo já concluído não mudam a data de conclusão
        boolean mantemConclusao = data == null && dataConclusao != null && statusProgresso.ehConclusao();
        registrarHoras(horas);
        statusProgresso = novoStatus;
        if (novoStatus == StatusProgresso.JOGANDO && dataInicio == null) {
            dataInicio = dataInformada;
        }
        if (novoStatus.ehConclusao()) {
            if (!mantemConclusao) {
                registrarConclusao(dataInformada);
            }
        } else {
            dataConclusao = null; // fluxo A1: sai da conclusão
        }
    }

    // Acréscimo ao diagrama: contador "Jogar agora"; ligar já coloca o jogo como "Jogando"
    public void iniciarSessao(Instant agora) {
        if (temSessaoAtiva()) {
            throw new RegraNegocioException("O contador deste jogo já está ligado");
        }
        inicioSessao = agora;
        if (statusProgresso == StatusProgresso.QUERO_JOGAR) {
            statusProgresso = StatusProgresso.JOGANDO;
            if (dataInicio == null) {
                dataInicio = LocalDate.ofInstant(agora, FUSO);
            }
        }
    }

    // GRASP Especialista: o item conhece as suas horas e a sua sessão, então ele soma o tempo jogado
    public double encerrarSessao(Instant agora) {
        if (!temSessaoAtiva()) {
            throw new RegraNegocioException("O contador deste jogo não está ligado");
        }
        double horas = Math.max(0, Duration.between(inicioSessao, agora).toSeconds() / 3600.0);
        registrarHoras(horas);
        inicioSessao = null;
        return horas;
    }

    // Para quem esqueceu o contador ligado: nada é somado
    public void descartarSessao() {
        inicioSessao = null;
    }

    // Acréscimo ao diagrama: polimorfismo; por padrão qualquer item pode sair da estante.
    // Quem tem uma regra diferente (o ItemFisico) sobrescreve este método
    public boolean podeSairDaEstante() {
        return true;
    }

    public boolean temSessaoAtiva() {
        return inicioSessao != null;
    }

    private void registrarHoras(double horas) {
        horasJogadas += horas;
    }

    private void registrarConclusao(LocalDate data) {
        dataConclusao = data;
    }

    // FE01 (UC04)
    private void validarHoras(double horas) {
        if (horas < 0) {
            throw new RegraNegocioException("O tempo jogado deve ser igual ou superior a zero");
        }
    }

    // RN1: a conclusão não pode ser anterior ao início
    private void validarConclusao(LocalDate dataConclusao) {
        if (dataInicio != null && dataConclusao.isBefore(dataInicio)) {
            throw new RegraNegocioException("A data de conclusão não pode ser anterior à data de início");
        }
    }

    // GRASP Criador: o item agrega a avaliação, então ele a cria
    public Avaliacao avaliar(double nota, String resenha) {
        Avaliacao nova = new Avaliacao(nota, resenha);
        if (!nova.notaEhValida()) {
            throw new RegraNegocioException("Nota fora da faixa permitida");
        }
        if (avaliacao == null) {
            avaliacao = nova;
        } else {
            avaliacao.atualizar(nota, resenha);
        }
        return avaliacao;
    }

    // Acréscimo ao diagrama: substitui o enum TipoMidia removido (P5); só para exibir, filtrar e exportar
    public abstract String getTipoMidia();

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Jogo getJogo() {
        return jogo;
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public StatusProgresso getStatusProgresso() {
        return statusProgresso;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataConclusao() {
        return dataConclusao;
    }

    public double getHorasJogadas() {
        return horasJogadas;
    }

    public Instant getInicioSessao() {
        return inicioSessao;
    }

    public Avaliacao getAvaliacao() {
        return avaliacao;
    }
}
