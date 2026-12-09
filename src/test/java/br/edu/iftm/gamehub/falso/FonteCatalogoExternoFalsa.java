package br.edu.iftm.gamehub.falso;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.FonteCatalogoExterno;
import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.JogoEncontrado;

import java.util.List;

// DIP: o serviço não sabe que esta busca é de mentira (não vai à internet)
public class FonteCatalogoExternoFalsa implements FonteCatalogoExterno {

    public static final JogoEncontrado ZELDA = new JogoEncontrado(1029L, "The Legend of Zelda: Ocarina of Time",
            "1998", "N64", "Aventura", "Nintendo", "Nintendo EAD", "https://images.igdb.com/zelda.jpg");
    public static final JogoEncontrado HADES = new JogoEncontrado(113112L, "Hades",
            "2020", "PC, Switch", "RPG", "Supergiant Games", "Supergiant Games", "https://images.igdb.com/hades.jpg");

    private final boolean disponivel;
    private String ultimoTituloPesquisado;

    public FonteCatalogoExternoFalsa(boolean disponivel) {
        this.disponivel = disponivel;
    }

    @Override
    public boolean estaDisponivel() {
        return disponivel;
    }

    @Override
    public List<JogoEncontrado> pesquisar(String titulo) {
        ultimoTituloPesquisado = titulo;
        return List.of(ZELDA);
    }

    @Override
    public JogoEncontrado buscarPorId(Long idExterno) {
        return listarPopulares(2).stream()
                .filter(jogo -> jogo.getIdExterno().equals(idExterno))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Jogo não encontrado na IGDB"));
    }

    @Override
    public List<JogoEncontrado> listarPopulares(int quantidade) {
        return List.of(ZELDA, HADES);
    }

    public String getUltimoTituloPesquisado() {
        return ultimoTituloPesquisado;
    }
}
