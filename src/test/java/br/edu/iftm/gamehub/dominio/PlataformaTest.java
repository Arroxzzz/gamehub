package br.edu.iftm.gamehub.dominio;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlataformaTest {

    @Test
    void agrupa_por_familia_na_ordem_da_lista() {
        Map<String, List<Plataforma>> grupos = Plataforma.agruparPorFamilia();

        assertEquals(List.of("PlayStation", "Xbox", "Nintendo", "PC", "Outras"), List.copyOf(grupos.keySet()));
        assertEquals(Plataforma.PLAYSTATION_5, grupos.get("PlayStation").get(0));
        assertEquals(List.of(Plataforma.XBOX_SERIES, Plataforma.XBOX_ONE, Plataforma.XBOX_360,
                Plataforma.XBOX_CLASSICO), grupos.get("Xbox"));
        assertEquals("Xbox Series X|S", Plataforma.XBOX_SERIES.getRotulo());
    }
}
