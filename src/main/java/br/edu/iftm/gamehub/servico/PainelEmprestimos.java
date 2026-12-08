package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.StatusEmprestimo;

import java.util.Comparator;
import java.util.List;

// Acréscimo ao diagrama: dados da tela de empréstimos.
// Especialista na Informação: quem tem a lista sabe separar, ordenar e contar.
public class PainelEmprestimos {

    private final List<RegistroEmprestimo> emprestadosAgora;
    private final List<RegistroEmprestimo> historico;

    public PainelEmprestimos(List<RegistroEmprestimo> registros) {
        // Atrasados primeiro; depois quem tem que devolver antes
        this.emprestadosAgora = registros.stream()
                .filter(registro -> registro.getEmprestimo().estaAtivo())
                .sorted(Comparator.comparing((RegistroEmprestimo registro) -> !estaAtrasado(registro))
                        .thenComparing(registro -> registro.getEmprestimo().getDataPrevistaDevolucao()))
                .toList();
        // Histórico do mais recente para o mais antigo
        this.historico = registros.stream()
                .sorted(Comparator.comparing(
                        (RegistroEmprestimo registro) -> registro.getEmprestimo().getDataEmprestimo()).reversed())
                .toList();
    }

    public List<RegistroEmprestimo> getEmprestadosAgora() {
        return emprestadosAgora;
    }

    public List<RegistroEmprestimo> getHistorico() {
        return historico;
    }

    public long getQuantidadeAtrasados() {
        return emprestadosAgora.stream().filter(PainelEmprestimos::estaAtrasado).count();
    }

    public long getQuantidadeDevolvidos() {
        return historico.size() - emprestadosAgora.size();
    }

    private static boolean estaAtrasado(RegistroEmprestimo registro) {
        return registro.getEmprestimo().getStatus() == StatusEmprestimo.ATRASADO;
    }
}
