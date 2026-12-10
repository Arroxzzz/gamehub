package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.Avaliacao;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;

// OCP / Strategy: este formato novo é só esta classe; ServicoExportacao não mudou (UC10)
@Component
public class ExportadorPlanilha implements ExportadorColecao {

    private static final String[] COLUNAS =
            {"Jogo", "Plataforma", "Mídia", "Status", "Horas", "Início", "Conclusão", "Nota", "Resenha"};
    // Largura de cada coluna, em caracteres. Larguras fixas: medir o texto exigiria as fontes
    // do sistema, que o servidor (Docker) pode não ter
    private static final int[] LARGURAS = {34, 22, 10, 14, 9, 12, 12, 8, 60};
    private static final int COLUNA_RESENHA = 8;

    @Override
    public String formato() {
        return "xlsx";
    }

    @Override
    public String tipoConteudo() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public byte[] exportar(List<ItemColecao> itens) {
        try (XSSFWorkbook planilha = new XSSFWorkbook(); ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            Sheet aba = planilha.createSheet("Minha estante");
            Estilos estilos = new Estilos(planilha);
            criarCabecalho(aba, estilos);
            int numeroLinha = 1;
            for (ItemColecao item : itens) {
                preencherLinha(aba.createRow(numeroLinha++), item, estilos);
            }
            ajustarColunas(aba);
            new AbaResumo(planilha, estilos.cabecalho).preencher(itens);
            planilha.write(saida);
            return saida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void criarCabecalho(Sheet aba, Estilos estilos) {
        Row linha = aba.createRow(0);
        for (int coluna = 0; coluna < COLUNAS.length; coluna++) {
            Cell celula = linha.createCell(coluna);
            celula.setCellValue(COLUNAS[coluna]);
            celula.setCellStyle(estilos.cabecalho);
        }
        aba.createFreezePane(0, 1);
        aba.setAutoFilter(new CellRangeAddress(0, 0, 0, COLUNAS.length - 1));
    }

    private void preencherLinha(Row linha, ItemColecao item, Estilos estilos) {
        Avaliacao avaliacao = item.getAvaliacao();
        linha.createCell(0).setCellValue(item.getJogo().getTitulo());
        linha.createCell(1).setCellValue(item.getPlataforma().getRotulo());
        linha.createCell(2).setCellValue(item.getTipoMidia().equals("DIGITAL") ? "Digital" : "Física");
        linha.createCell(3).setCellValue(item.getStatusProgresso().getRotulo());
        preencherNumero(linha.createCell(4), item.getHorasJogadas(), estilos);
        preencherData(linha.createCell(5), item.getDataInicio(), estilos);
        preencherData(linha.createCell(6), item.getDataConclusao(), estilos);
        if (avaliacao != null) {
            preencherNumero(linha.createCell(7), avaliacao.getNota(), estilos);
            preencherResenha(linha.createCell(COLUNA_RESENHA), avaliacao.getResenha(), estilos);
        }
    }

    private void preencherNumero(Cell celula, double valor, Estilos estilos) {
        celula.setCellValue(valor);
        celula.setCellStyle(estilos.numero);
    }

    // Data de verdade (não texto): o Excel pode ordenar e filtrar por ela
    private void preencherData(Cell celula, LocalDate data, Estilos estilos) {
        if (data != null) {
            celula.setCellValue(data);
            celula.setCellStyle(estilos.data);
        }
    }

    private void preencherResenha(Cell celula, String resenha, Estilos estilos) {
        celula.setCellValue(resenha == null ? "" : resenha);
        celula.setCellStyle(estilos.resenha);
    }

    // A unidade de largura do Excel é 1/256 de caractere
    private void ajustarColunas(Sheet aba) {
        for (int coluna = 0; coluna < LARGURAS.length; coluna++) {
            aba.setColumnWidth(coluna, LARGURAS[coluna] * 256);
        }
    }

    // Os estilos são criados uma vez por planilha e reaproveitados pelas células
    private static class Estilos {
        final CellStyle cabecalho;
        final CellStyle numero;
        final CellStyle data;
        final CellStyle resenha;

        Estilos(XSSFWorkbook planilha) {
            CreationHelper ajuda = planilha.getCreationHelper();
            cabecalho = criarCabecalho(planilha);
            numero = planilha.createCellStyle();
            numero.setDataFormat(ajuda.createDataFormat().getFormat("0.0"));
            data = planilha.createCellStyle();
            data.setDataFormat(ajuda.createDataFormat().getFormat("dd/mm/yyyy"));
            resenha = planilha.createCellStyle();
            resenha.setWrapText(true);
        }

        private static CellStyle criarCabecalho(XSSFWorkbook planilha) {
            Font fonte = planilha.createFont();
            fonte.setBold(true);
            fonte.setColor(IndexedColors.WHITE.getIndex());
            CellStyle estilo = planilha.createCellStyle();
            estilo.setFont(fonte);
            estilo.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());
            estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            estilo.setBorderBottom(BorderStyle.THIN);
            return estilo;
        }
    }
}
