package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.Jogo;

import java.util.List;
import java.util.Optional;

// DIP: o serviço depende desta interface, não do Spring Data
public interface JogoRepositorio {

    List<Jogo> buscarPorTitulo(String titulo);

    Optional<Jogo> buscar(Long id);

    List<Jogo> listarTodos();

    void salvar(Jogo jogo);

    void remover(Jogo jogo);
}
