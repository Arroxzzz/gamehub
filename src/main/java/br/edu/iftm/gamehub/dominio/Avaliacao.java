package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Avaliacao {

    private static final double NOTA_MINIMA = 0.0;
    private static final double NOTA_MAXIMA = 10.0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double nota;

    @Column(length = 2000)
    private String resenha;

    private LocalDate dataAvaliacao;

    protected Avaliacao() {
    }

    public Avaliacao(double nota, String resenha) {
        atualizar(nota, resenha);
    }

    public void atualizar(double nota, String resenha) {
        this.nota = nota;
        this.resenha = resenha;
        this.dataAvaliacao = LocalDate.now();
    }

    public boolean notaEhValida() {
        return nota >= NOTA_MINIMA && nota <= NOTA_MAXIMA;
    }

    public Long getId() {
        return id;
    }

    public double getNota() {
        return nota;
    }

    public String getResenha() {
        return resenha;
    }

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }
}
