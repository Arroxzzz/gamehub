package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.ItemColecao;

import java.util.List;

// OCP / P4: um novo formato é uma nova classe que implementa esta interface
public interface ExportadorColecao {

    String formato();

    String exportar(List<ItemColecao> itens);
}
