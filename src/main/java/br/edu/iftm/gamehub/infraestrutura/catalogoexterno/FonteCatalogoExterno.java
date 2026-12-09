package br.edu.iftm.gamehub.infraestrutura.catalogoexterno;

import java.util.List;

// Acréscimo ao diagrama: busca de jogos fora do sistema, para o administrador cadastrar com capa (UC11)
// DIP / P6 (Variações Protegidas): o serviço depende desta interface; trocar a IGDB por outra base é só uma nova classe
public interface FonteCatalogoExterno {

    // Sem as chaves de acesso a busca fica escondida na tela
    boolean estaDisponivel();

    List<JogoEncontrado> pesquisar(String titulo);
}
