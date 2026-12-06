package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportadorCsvTest {

    private final ExportadorCsv exportador = new ExportadorCsv();

    @Test
    void lista_vazia_so_cabecalho() {
        assertEquals("titulo,plataforma,tipoMidia,statusProgresso,horasJogadas,dataInicio,dataConclusao,nota,resenha",
                exportador.exportar(List.of()).trim());
    }

    @Test
    void resenha_com_virgula_e_aspas_eh_escapada() {
        ItemColecao item = new ItemDigital(new Usuario("Ana", "ana@email.com", "hash"),
                new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo"),
                Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null, "eShop");
        item.avaliar(9.5, "Bom, mas \"curto\"");

        String csv = exportador.exportar(List.of(item));

        assertTrue(csv.contains("\"Bom, mas \"\"curto\"\"\""));
        assertTrue(csv.contains("Zelda,NINTENDO_SWITCH,DIGITAL,QUERO_JOGAR,0.0,,,9.5,"));
    }
}
