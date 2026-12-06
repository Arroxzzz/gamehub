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
import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_midia")
public abstract class ItemColecao {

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

    public Avaliacao getAvaliacao() {
        return avaliacao;
    }
}
