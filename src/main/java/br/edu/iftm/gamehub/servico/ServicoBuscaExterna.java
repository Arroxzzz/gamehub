package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.FonteCatalogoExterno;
import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.JogoEncontrado;
import org.springframework.stereotype.Service;

import java.util.List;

// Acréscimo ao diagrama: procura jogos numa base externa (IGDB) para completar o catálogo (UC02, UC03, UC11).
// SRP: separado do ServicoCatalogo porque não mexe no banco, só consulta a internet.
@Service
public class ServicoBuscaExterna {

    private final FonteCatalogoExterno fonte;

    public ServicoBuscaExterna(FonteCatalogoExterno fonte) {
        this.fonte = fonte;
    }

    public boolean estaDisponivel() {
        return fonte.estaDisponivel();
    }

    public List<JogoEncontrado> pesquisar(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("Informe o nome do jogo para buscar");
        }
        exigirDisponivel();
        return fonte.pesquisar(titulo.trim());
    }

    public JogoEncontrado buscarPorId(Long idExterno) {
        exigirDisponivel();
        return fonte.buscarPorId(idExterno);
    }

    public List<JogoEncontrado> listarPopulares(int quantidade) {
        exigirDisponivel();
        return fonte.listarPopulares(quantidade);
    }

    private void exigirDisponivel() {
        if (!fonte.estaDisponivel()) {
            throw new RegraNegocioException("A busca na IGDB ainda não foi configurada");
        }
    }
}
