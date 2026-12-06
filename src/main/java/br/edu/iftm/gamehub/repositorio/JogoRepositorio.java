package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.Jogo;

import java.util.List;
import java.util.Optional;

// DIP: o serviço depende desta interface, não do Spring Data
public interface JogoRepositorio {

    List<Jogo> buscarPorTitulo(String titulo);

    // Acréscimo ao diagrama: UC03, UC12 e UC13 localizam o jogo pelo id
    Optional<Jogo> buscar(Long id);

    // Acréscimo ao diagrama: UC02 lista o catálogo inteiro quando a busca vem vazia
    List<Jogo> listarTodos();

    void salvar(Jogo jogo);

    // Acréscimo ao diagrama: UC13 remove jogo do catálogo
    void remover(Jogo jogo);
}
