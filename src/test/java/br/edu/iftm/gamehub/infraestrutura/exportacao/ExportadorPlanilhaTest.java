package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExportadorPlanilhaTest {

    private final ExportadorPlanilha exportador = new ExportadorPlanilha();

    private ItemColecao novoItem(String titulo) {
        return new ItemDigital(new Usuario("Ana", "ana@email.com", "hash"),
                new Jogo(titulo, "Aventura", "Nintendo", "Nintendo"),
                Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null, "eShop");
    }

    private Sheet lerAba(List<ItemColecao> itens) throws IOException {
        XSSFWorkbook planilha = new XSSFWorkbook(new ByteArrayInputStream(exportador.exportar(itens)));
        return planilha.getSheet("Minha estante");
    }

    @Test
    void cabecalho_tem_as_colunas_em_portugues() throws IOException {
        Row cabecalho = lerAba(List.of()).getRow(0);

        assertEquals("Jogo", cabecalho.getCell(0).getStringCellValue());
        assertEquals("Mídia", cabecalho.getCell(2).getStringCellValue());
        assertEquals("Conclusão", cabecalho.getCell(6).getStringCellValue());
        assertEquals("Resenha", cabecalho.getCell(8).getStringCellValue());
    }

    @Test
    void linha_tem_valores_e_tipos_certos() throws IOException {
        ItemColecao item = novoItem("Zelda");
        item.avaliar(9.5, "Ótimo");
        item.atualizarProgresso(StatusProgresso.JOGANDO, 12.5, LocalDate.of(2026, 3, 1));

        Row linha = lerAba(List.of(item)).getRow(1);

        assertEquals("Zelda", linha.getCell(0).getStringCellValue());
        assertEquals("Nintendo Switch", linha.getCell(1).getStringCellValue());
        assertEquals("Digital", linha.getCell(2).getStringCellValue());
        assertEquals("Jogando", linha.getCell(3).getStringCellValue());
        assertEquals(12.5, linha.getCell(4).getNumericCellValue());
        assertEquals(LocalDate.of(2026, 3, 1), linha.getCell(5).getLocalDateTimeCellValue().toLocalDate());
        assertEquals(9.5, linha.getCell(7).getNumericCellValue());
        assertEquals("Ótimo", linha.getCell(8).getStringCellValue());
    }

    @Test
    void item_sem_avaliacao_deixa_a_nota_vazia() throws IOException {
        Row linha = lerAba(List.of(novoItem("Zelda"))).getRow(1);

        assertNull(linha.getCell(7));
    }
}
