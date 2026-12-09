package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.Jogo;

import java.util.List;
import java.util.Optional;

// DIP: o serviço depende desta interface, não do Spring Data
// Busca, lista e contagem trazem só os jogos do catálogo: os jogos pessoais ficam de fora
public interface JogoRepositorio {

    List<Jogo> buscarPorTitulo(String titulo);

    // Acréscimo ao diagrama: UC03, UC12 e UC13 localizam o jogo pelo id
    Optional<Jogo> buscar(Long id);

    // Acréscimo ao diagrama: UC02 lista o catálogo inteiro quando a busca vem vazia
    List<Jogo> listarTodos();

    // Acréscimo ao diagrama: o catálogo grande é mostrado em páginas, em ordem de título
    List<Jogo> listarPagina(int pagina, int tamanho);

    long contar();

    // Acréscimo ao diagrama: acha o jogo que já veio da IGDB, para não repetir
    Optional<Jogo> buscarPorIdExterno(Long idExterno);

    void salvar(Jogo jogo);

    // Acréscimo ao diagrama: UC13 remove jogo do catálogo
    void remover(Jogo jogo);
}
