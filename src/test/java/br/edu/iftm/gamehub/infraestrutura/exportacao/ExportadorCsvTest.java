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

class ExportadorCsvTest {

    private final ExportadorCsv exportador = new ExportadorCsv();

    @Test
    void lista_vazia_so_cabecalho() {
        assertEquals("\uFEFFJogo;Plataforma;Mídia;Status;Horas;Início;Conclusão;Nota;Resenha",
                texto(List.of()).trim());
    }

    private String texto(List<ItemColecao> itens) {
        return new String(exportador.exportar(itens), StandardCharsets.UTF_8);
    }

    @Test
    void resenha_com_ponto_e_virgula_e_aspas_eh_escapada() {
        ItemColecao item = new ItemDigital(new Usuario("Ana", "ana@email.com", "hash"),
                new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo"),
                Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null, "eShop");
        item.avaliar(9.5, "Bom; mas \"curto\"");

        String csv = texto(List.of(item));

        assertTrue(csv.contains("\"Bom; mas \"\"curto\"\"\""));
        assertTrue(csv.contains("Zelda;Nintendo Switch;Digital;Quero jogar;0,0;;;9,5;"));
    }
}
