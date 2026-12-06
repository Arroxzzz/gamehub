package br.edu.iftm.gamehub.dominio;

import java.time.LocalDate;
import java.util.List;

// P5 (LSP/ISP): só quem pode ser emprestado implementa esta interface
public interface Emprestavel {

    boolean estaDisponivelParaEmprestimo();

    Emprestimo emprestar(Contato contato, LocalDate dataPrevista);

    void registrarDevolucao(LocalDate data);

    List<Emprestimo> getHistorico();
}
