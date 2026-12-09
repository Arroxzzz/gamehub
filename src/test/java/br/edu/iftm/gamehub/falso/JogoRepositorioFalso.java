package br.edu.iftm.gamehub.falso;

import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.repositorio.JogoRepositorio;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// DIP: o serviço não sabe que este repositório é de mentira
public class JogoRepositorioFalso implements JogoRepositorio {

    private final Map<Long, Jogo> jogos = new HashMap<>();
    private long proximoId = 1;

    @Override
    public List<Jogo> buscarPorTitulo(String titulo) {
        return listarTodos().stream()
                .filter(j -> j.getTitulo().toLowerCase().contains(titulo.toLowerCase()))
                .toList();
    }

    @Override
    public Optional<Jogo> buscar(Long id) {
        return Optional.ofNullable(jogos.get(id));
    }

    @Override
    public List<Jogo> listarTodos() {
        return jogos.values().stream()
                .filter(j -> !j.ehPessoal())
                .sorted(Comparator.comparing(Jogo::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public List<Jogo> listarPagina(int pagina, int tamanho) {
        return listarTodos().stream().skip((long) pagina * tamanho).limit(tamanho).toList();
    }

    @Override
    public long contar() {
        return listarTodos().size();
    }

    @Override
    public Optional<Jogo> buscarPorIdExterno(Long idExterno) {
        return jogos.values().stream().filter(j -> idExterno.equals(j.getIdExterno())).findFirst();
    }

    @Override
    public void salvar(Jogo jogo) {
        if (jogo.getId() == null) {
            ReflectionTestUtils.setField(jogo, "id", proximoId++);
        }
        jogos.put(jogo.getId(), jogo);
    }

    @Override
    public void remover(Jogo jogo) {
        jogos.remove(jogo.getId());
    }
}
