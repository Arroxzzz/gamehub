package br.edu.iftm.gamehub.falso;

import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.FonteCatalogoExterno;
import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.JogoEncontrado;

import java.util.List;

// DIP: o serviço não sabe que esta busca é de mentira (não vai à internet)
public class FonteCatalogoExternoFalsa implements FonteCatalogoExterno {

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
        return List.of(new JogoEncontrado(titulo, "2017", "Switch", "Aventura", "Nintendo", "Nintendo EPD", null));
    }

    public String getUltimoTituloPesquisado() {
        return ultimoTituloPesquisado;
    }
}
