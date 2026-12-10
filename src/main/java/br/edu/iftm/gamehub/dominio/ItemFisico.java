package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@DiscriminatorValue("FISICA")
public class ItemFisico extends ItemColecao implements Emprestavel {

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "item_id")
    private List<Emprestimo> emprestimos = new ArrayList<>();

    protected ItemFisico() {
    }

    public ItemFisico(Usuario usuario, Jogo jogo, Plataforma plataforma,
                      StatusProgresso statusProgresso, LocalDate dataInicio) {
        super(usuario, jogo, plataforma, statusProgresso, dataInicio);
    }

    @Override
    public boolean estaDisponivelParaEmprestimo() {
        return getEmprestimoAtivo() == null;
    }

    // Polimorfismo: o item físico só sai da estante se não estiver emprestado
    @Override
    public boolean podeSairDaEstante() {
        return estaDisponivelParaEmprestimo();
    }

    // GRASP Criador: o item agrega os empréstimos, então ele os cria
    @Override
    public Emprestimo emprestar(Contato contato, LocalDate dataPrevista) {
        if (!estaDisponivelParaEmprestimo()) {
            throw new RegraNegocioException("Este item já está emprestado"); // RN3
        }
        if (dataPrevista == null || !dataPrevista.isAfter(LocalDate.now())) {
            throw new RegraNegocioException(
                    "A data de previsão para devolução deve ser posterior à data do empréstimo"); // FE02 (UC06)
        }
        Emprestimo emprestimo = new Emprestimo(contato, dataPrevista);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    @Override
    public void registrarDevolucao(LocalDate data) {
        Emprestimo ativo = getEmprestimoAtivo();
        if (ativo == null) {
            throw new RegraNegocioException("Este item não está emprestado");
        }
        ativo.registrarDevolucao(data);
    }

    // Encapsulamento: quem recebe o histórico só lê; empréstimo novo só entra por emprestar()
    @Override
    public List<Emprestimo> getHistorico() {
        return Collections.unmodifiableList(emprestimos);
    }

    // Diagrama de Atividades: o Sistema verifica o prazo.
    // Devolve true quando o empréstimo acabou de ficar atrasado, para o serviço saber que precisa salvar.
    public boolean atualizarAtraso() {
        Emprestimo ativo = getEmprestimoAtivo();
        if (ativo == null) {
            return false;
        }
        StatusEmprestimo antes = ativo.getStatus();
        ativo.verificarAtraso();
        return ativo.getStatus() != antes;
    }

    // Acréscimo ao diagrama: a tela precisa saber com quem o item está
    public Emprestimo getEmprestimoAtivo() {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.estaAtivo()) {
                return emprestimo;
            }
        }
        return null;
    }

    @Override
    public String getTipoMidia() {
        return "FISICA";
    }
}
