package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.repositorio.JogoRepositorio;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// DIP: implementa a interface do repositório usando o Spring Data
@Repository
public class JogoRepositorioJpa implements JogoRepositorio {

    private final JogoSpringData springData;

    public JogoRepositorioJpa(JogoSpringData springData) {
        this.springData = springData;
    }

    @Override
    public List<Jogo> buscarPorTitulo(String titulo) {
        return springData.findByTituloContainingIgnoreCaseOrderByTituloAsc(titulo);
    }

    @Override
    public Optional<Jogo> buscar(Long id) {
        return springData.findById(id);
    }

    @Override
    public List<Jogo> listarTodos() {
        return springData.findAllByOrderByTituloAsc();
    }

    @Override
    public List<Jogo> listarPagina(int pagina, int tamanho) {
        return springData.findAll(PageRequest.of(pagina, tamanho, Sort.by("titulo"))).getContent();
    }

    @Override
    public long contar() {
        return springData.count();
    }

    @Override
    public Optional<Jogo> buscarPorIdExterno(Long idExterno) {
        return springData.findByIdExterno(idExterno);
    }

    @Override
    public void salvar(Jogo jogo) {
        springData.save(jogo);
    }

    @Override
    public void remover(Jogo jogo) {
        springData.delete(jogo);
    }
}
