package br.edu.iftm.gamehub.falso;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// DIP: o serviço não sabe que este repositório é de mentira
public class ItemColecaoRepositorioFalso implements ItemColecaoRepositorio {

    private final Map<Long, ItemColecao> itens = new HashMap<>();
    private long proximoId = 1;

    @Override
    public Optional<ItemColecao> buscar(Long id) {
        return Optional.ofNullable(itens.get(id));
    }

    @Override
    public void salvar(ItemColecao item) {
        if (item.getId() == null) {
            ReflectionTestUtils.setField(item, "id", proximoId++);
        }
        itens.put(item.getId(), item);
    }

    @Override
    public void remover(ItemColecao item) {
        itens.remove(item.getId());
    }

    @Override
    public List<ItemColecao> listarDoUsuario(Long idUsuario, FiltroColecao filtro) {
        return itens.values().stream()
                .filter(i -> i.getUsuario().getId().equals(idUsuario))
                .sorted(Comparator.comparing(i -> i.getJogo().getTitulo(), String.CASE_INSENSITIVE_ORDER))
                .filter(filtro::aceita)
                .toList();
    }

    @Override
    public boolean existeItem(Long idUsuario, Long idJogo, Plataforma plataforma, String tipoMidia) {
        return itens.values().stream()
                .anyMatch(i -> i.getUsuario().getId().equals(idUsuario)
                        && i.getJogo().getId().equals(idJogo)
                        && i.getPlataforma() == plataforma
                        && i.getTipoMidia().equals(tipoMidia));
    }

    @Override
    public Optional<ItemColecao> buscarSessaoAtiva(Long idUsuario) {
        return itens.values().stream()
                .filter(i -> i.getUsuario().getId().equals(idUsuario) && i.temSessaoAtiva())
                .findFirst();
    }

    @Override
    public boolean existeItemDoJogo(Long idJogo) {
        return itens.values().stream().anyMatch(i -> i.getJogo().getId().equals(idJogo));
    }
}
