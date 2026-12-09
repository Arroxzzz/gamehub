package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Jogo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface JogoSpringData extends JpaRepository<Jogo, Long> {

    List<Jogo> findByTituloContainingIgnoreCaseOrderByTituloAsc(String titulo);

    List<Jogo> findAllByOrderByTituloAsc();
    Optional<Jogo> findByIdExterno(Long idExterno);
}
