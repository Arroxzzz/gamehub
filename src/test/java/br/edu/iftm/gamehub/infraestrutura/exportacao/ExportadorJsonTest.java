package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportadorJsonTest {

    private final ExportadorJson exportador = new ExportadorJson();

    private String texto(List<ItemColecao> itens) {
        return new String(exportador.exportar(itens), StandardCharsets.UTF_8);
    }

    @Test
    void lista_vazia_vira_colchetes() {
        assertEquals("[]", texto(List.of()).replaceAll("\\s", ""));
    }

    @Test
    void exporta_campos_do_item() {
        ItemColecao item = new ItemDigital(new Usuario("Ana", "ana@email.com", "hash"),
                new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo"),
                Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null, "eShop");
        item.avaliar(9.5, "Ótimo");

        String json = texto(List.of(item)).replaceAll("\\s", "");

        assertTrue(json.contains("\"titulo\":\"Zelda\""));
        assertTrue(json.contains("\"plataforma\":\"NINTENDO_SWITCH\""));
        assertTrue(json.contains("\"dataInicio\":null"));
        assertTrue(json.contains("\"nota\":9.5"));
    }
}
