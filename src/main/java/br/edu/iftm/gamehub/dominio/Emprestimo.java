package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

@Entity
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;

    @Enumerated(EnumType.STRING)
    private StatusEmprestimo status;

    @ManyToOne(optional = false)
    private Contato contato;

    protected Emprestimo() {
    }

    public Emprestimo(Contato contato, LocalDate dataPrevistaDevolucao) {
        this.contato = contato;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        this.dataEmprestimo = LocalDate.now();
        this.status = StatusEmprestimo.ATIVO;
    }

    public void registrarDevolucao(LocalDate data) {
        LocalDate dataInformada = data != null ? data : LocalDate.now();
        if (dataInformada.isBefore(dataEmprestimo)) {
            throw new RegraNegocioException("A data de devolução não pode ser anterior à data do empréstimo");
        }
        this.dataDevolucao = dataInformada;
        this.status = StatusEmprestimo.DEVOLVIDO;
    }

    public boolean verificarAtraso() {
        if (status == StatusEmprestimo.ATIVO && LocalDate.now().isAfter(dataPrevistaDevolucao)) {
            status = StatusEmprestimo.ATRASADO;
        }
        return status == StatusEmprestimo.ATRASADO;
    }

    public boolean estaAtivo() {
        return status == StatusEmprestimo.ATIVO || status == StatusEmprestimo.ATRASADO;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public Contato getContato() {
        return contato;
    }
}
