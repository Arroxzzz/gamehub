package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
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

    private XSSFWorkbook lerPlanilha(List<ItemColecao> itens) throws IOException {
        return new XSSFWorkbook(new ByteArrayInputStream(exportador.exportar(itens)));
    }

    private ItemColecao itemJogado(String titulo, StatusProgresso status, double horas, Double nota) {
        ItemColecao item = novoItem(titulo);
        item.atualizarProgresso(status, horas, LocalDate.of(2026, 3, 1));
        if (nota != null) {
            item.avaliar(nota, "");
        }
        return item;
    }

    private List<ItemColecao> estanteDeExemplo() {
        return List.of(
                itemJogado("Zelda", StatusProgresso.ZERADO, 50, 9.0),
                itemJogado("Mario", StatusProgresso.PLATINADO, 20, 7.0),
                itemJogado("Metroid", StatusProgresso.JOGANDO, 30, null));
    }

    @Test
    void planilha_tem_a_aba_minha_estante_primeiro_e_resumo_depois() throws IOException {
        XSSFWorkbook planilha = lerPlanilha(estanteDeExemplo());

        assertEquals("Minha estante", planilha.getSheetName(0));
        assertEquals("Resumo", planilha.getSheetName(1));
    }

    @Test
    void resumo_tem_os_totais_da_estante() throws IOException {
        Row valores = lerPlanilha(estanteDeExemplo()).getSheet("Resumo").getRow(4);

        assertEquals(3, valores.getCell(0).getNumericCellValue());
        assertEquals(100, valores.getCell(1).getNumericCellValue());
        assertEquals(8.0, valores.getCell(2).getNumericCellValue());
        assertEquals(2, valores.getCell(4).getNumericCellValue());
    }

    @Test
    void resumo_lista_os_mais_jogados_por_horas_decrescentes() throws IOException {
        Sheet resumo = lerPlanilha(estanteDeExemplo()).getSheet("Resumo");

        assertEquals("Zelda", resumo.getRow(7).getCell(0).getStringCellValue());
        assertEquals("Metroid", resumo.getRow(8).getCell(0).getStringCellValue());
        assertEquals("Mario", resumo.getRow(9).getCell(0).getStringCellValue());
        assertEquals(50, resumo.getRow(7).getCell(2).getNumericCellValue());
    }

    @Test
    void resumo_conta_os_jogos_por_status() throws IOException {
        Sheet resumo = lerPlanilha(estanteDeExemplo()).getSheet("Resumo");

        assertEquals("Jogando", resumo.getRow(7).getCell(4).getStringCellValue());
        assertEquals(1, resumo.getRow(7).getCell(5).getNumericCellValue());
        assertEquals("Platinado", resumo.getRow(9).getCell(4).getStringCellValue());
    }

    @Test
    void resumo_tem_um_grafico_quando_ha_jogos() throws IOException {
        Sheet resumo = lerPlanilha(estanteDeExemplo()).getSheet("Resumo");

        assertEquals(1, ((XSSFSheet) resumo).getDrawingPatriarch().getCharts().size());
    }

    @Test
    void estante_vazia_gera_resumo_zerado_sem_grafico() throws IOException {
        Sheet resumo = lerPlanilha(List.of()).getSheet("Resumo");

        assertEquals(0, resumo.getRow(4).getCell(0).getNumericCellValue());
        assertEquals(0, resumo.getRow(4).getCell(1).getNumericCellValue());
        assertEquals("—", resumo.getRow(4).getCell(2).getStringCellValue());
        assertEquals(0, resumo.getRow(4).getCell(4).getNumericCellValue());
        assertNull(((XSSFSheet) resumo).getDrawingPatriarch());
    }
}
