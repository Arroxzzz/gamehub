package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// DIP: implementa a interface do repositório usando o Spring Data
@Repository
public class ItemColecaoRepositorioJpa implements ItemColecaoRepositorio {

    private final ItemColecaoSpringData springData;

    public ItemColecaoRepositorioJpa(ItemColecaoSpringData springData) {
        this.springData = springData;
    }

    @Override
    public Optional<ItemColecao> buscar(Long id) {
        return springData.findById(id);
    }

    @Override
    public void salvar(ItemColecao item) {
        springData.save(item);
    }

    @Override
    public void remover(ItemColecao item) {
        springData.delete(item);
    }

    @Override
    public List<ItemColecao> listarDoUsuario(Long idUsuario, FiltroColecao filtro) {
        return springData.findByUsuarioIdOrderByJogoTituloAsc(idUsuario).stream()
                .filter(filtro::aceita)
                .toList();
    }

    @Override
    public boolean existeItem(Long idUsuario, Long idJogo, Plataforma plataforma, String tipoMidia) {
        return springData.findByUsuarioIdAndJogoIdAndPlataforma(idUsuario, idJogo, plataforma).stream()
                .anyMatch(i -> i.getTipoMidia().equals(tipoMidia));
    }

    @Override
    public Optional<ItemColecao> buscarSessaoAtiva(Long idUsuario) {
        return springData.findFirstByUsuarioIdAndInicioSessaoIsNotNull(idUsuario);
    }

    @Override
    public boolean existeItemDoJogo(Long idJogo) {
        return springData.existsByJogoId(idJogo);
    }
}
