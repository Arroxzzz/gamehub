package br.edu.iftm.gamehub.infraestrutura.catalogoexterno;

import java.util.List;

// Acréscimo ao diagrama: busca de jogos fora do sistema, para o catálogo ter todos os jogos com capa (UC02, UC03, UC11)
// DIP / P6 (Variações Protegidas): o serviço depende desta interface; trocar a IGDB por outra base é só uma nova classe
public interface FonteCatalogoExterno {

    // Sem as chaves de acesso a busca fica escondida na tela
    boolean estaDisponivel();

    List<JogoEncontrado> pesquisar(String titulo);

    // O jogo escolhido na tela é buscado de novo pelo número: o sistema não confia nos dados vindos do navegador
    JogoEncontrado buscarPorId(Long idExterno);

    // Os jogos mais conhecidos, para o catálogo não começar vazio
    List<JogoEncontrado> listarPopulares(int quantidade);
}
