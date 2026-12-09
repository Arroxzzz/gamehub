package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Jogo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface JogoSpringData extends JpaRepository<Jogo, Long> {

    // "DonoIsNull": só os jogos do catálogo, sem os jogos pessoais dos jogadores
    List<Jogo> findByDonoIsNullAndTituloContainingIgnoreCaseOrderByTituloAsc(String titulo);

    List<Jogo> findByDonoIsNullOrderByTituloAsc();

    List<Jogo> findByDonoIsNull(Pageable pagina);

    long countByDonoIsNull();

    Optional<Jogo> findByIdExterno(Long idExterno);
}
