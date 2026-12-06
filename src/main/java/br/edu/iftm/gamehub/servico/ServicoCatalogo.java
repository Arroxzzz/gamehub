package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import br.edu.iftm.gamehub.repositorio.JogoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Acréscimo ao diagrama: serviço do catálogo (UC02, UC11–UC13)
// Cada caso de uso roda em uma transação
@Service
@Transactional
public class ServicoCatalogo {

    private final JogoRepositorio jogos;
    private final ItemColecaoRepositorio itens;

    public ServicoCatalogo(JogoRepositorio jogos, ItemColecaoRepositorio itens) {
        this.jogos = jogos;
        this.itens = itens;
    }

    public List<Jogo> pesquisar(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return jogos.listarTodos();
        }
        return jogos.buscarPorTitulo(titulo.trim());
    }

    public Jogo buscar(Long id) {
        return jogos.buscar(id)
                .orElseThrow(() -> new RegraNegocioException("Jogo não encontrado no catálogo"));
    }

    public Jogo cadastrar(String titulo, String genero, String publicadora, String desenvolvedora) {
        validarTitulo(titulo);
        Jogo jogo = new Jogo(titulo, genero, publicadora, desenvolvedora);
        jogos.salvar(jogo);
        return jogo;
    }

    public void editar(Long id, String titulo, String genero, String publicadora, String desenvolvedora) {
        validarTitulo(titulo);
        Jogo jogo = buscar(id);
        jogo.atualizarDados(titulo, genero, publicadora, desenvolvedora);
        jogos.salvar(jogo);
    }

    public void remover(Long id) {
        Jogo jogo = buscar(id);
        if (itens.existeItemDoJogo(id)) {
            throw new RegraNegocioException(
                    "Este jogo está na coleção de algum jogador e não pode ser removido"); // UC13
        }
        jogos.remover(jogo);
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("Informe o título do jogo");
        }
    }
}
