package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.ItemColecao;

import java.util.List;

// OCP / P4: um novo formato é uma nova classe que implementa esta interface
public interface ExportadorColecao {

    String formato();

    // Acréscimo ao diagrama: o tipo HTTP do arquivo também varia com o formato (OCP)
    String tipoConteudo();

    // byte[] porque o .xlsx é binário; os formatos de texto devolvem o texto em UTF-8
    byte[] exportar(List<ItemColecao> itens);
}
