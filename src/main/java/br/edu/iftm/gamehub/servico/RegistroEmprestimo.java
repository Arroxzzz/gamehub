package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Emprestimo;
import br.edu.iftm.gamehub.dominio.ItemFisico;

// Acréscimo ao diagrama: o Emprestimo não conhece o item, então a tela de empréstimos
// recebe os dois juntos para mostrar a capa e o nome do jogo
public class RegistroEmprestimo {

    private final ItemFisico item;
    private final Emprestimo emprestimo;

    public RegistroEmprestimo(ItemFisico item, Emprestimo emprestimo) {
        this.item = item;
        this.emprestimo = emprestimo;
    }

    public ItemFisico getItem() {
        return item;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }
}
