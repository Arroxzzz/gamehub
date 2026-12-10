package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Visível só neste pacote: o resto do sistema só conhece a interface do repositório
interface ItemColecaoSpringData extends JpaRepository<ItemColecao, Long> {

    List<ItemColecao> findByUsuarioIdOrderByJogoTituloAsc(Long idUsuario);

    List<ItemColecao> findByUsuarioIdAndJogoIdAndPlataforma(Long idUsuario, Long idJogo, Plataforma plataforma);

    Optional<ItemColecao> findFirstByUsuarioIdAndInicioSessaoIsNotNull(Long idUsuario);

    boolean existsByJogoId(Long idJogo);
}
