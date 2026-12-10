package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.ConditionalFormattingRule;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.XDDFColor;
import org.apache.poi.xddf.usermodel.XDDFSolidFillProperties;
import org.apache.poi.xddf.usermodel.chart.AxisOrientation;
import org.apache.poi.xddf.usermodel.chart.AxisPosition;
import org.apache.poi.xddf.usermodel.chart.BarDirection;
import org.apache.poi.xddf.usermodel.chart.ChartTypes;
import org.apache.poi.xddf.usermodel.chart.XDDFBarChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFCategoryAxis;
import org.apache.poi.xddf.usermodel.chart.XDDFChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSourcesFactory;
import org.apache.poi.xddf.usermodel.chart.XDDFNumericalDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFValueAxis;
import org.apache.poi.xssf.usermodel.XSSFChart;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// SRP: ExportadorPlanilha monta a lista da estante; esta classe monta só a aba de resumo (UC10)
public class AbaResumo {

    private static final int[] LARGURAS = {34, 22, 12, 4, 24, 12};
    private static final int TOTAL_MAIS_JOGADOS = 10;
    private static final int LINHA_TITULO_TABELAS = 6;
    private static final byte[] ROSA = {(byte) 0xFF, (byte) 0x4F, (byte) 0x7B};

    private final XSSFWorkbook planilha;
    private final CellStyle estiloCabecalho;
    private final XSSFSheet aba;
    private final CellStyle estiloTitulo;
    private final CellStyle estiloData;
    private final CellStyle estiloRotulo;
    private final CellStyle estiloValor;
    private final CellStyle estiloHoras;
    private final CellStyle estiloMedia;
    private final CellStyle estiloNumero;
    private final CellStyle estiloInteiro;
    private final CellStyle estiloSubtitulo;

    public AbaResumo(XSSFWorkbook planilha, CellStyle estiloCabecalho) {
        this.planilha = planilha;
        this.estiloCabecalho = estiloCabecalho;
        this.aba = planilha.createSheet("Resumo");
        this.estiloTitulo = estiloTexto(16, true, null);
        this.estiloData = estiloTexto(10, false, new XSSFColor(new byte[]{(byte) 0x75, (byte) 0x75, (byte) 0x75}));
        this.estiloRotulo = estiloTexto(10, false, new XSSFColor(new byte[]{(byte) 0x61, (byte) 0x61, (byte) 0x61}));
        this.estiloValor = estiloTexto(18, true, new XSSFColor(new byte[]{(byte) 0xC2, (byte) 0x18, (byte) 0x5B}));
        this.estiloHoras = estiloComFormato(estiloValor, "0.0\" h\"");
        this.estiloMedia = estiloComFormato(estiloValor, "0.0");
        this.estiloNumero = estiloComFormato(planilha.createCellStyle(), "0.0");
        this.estiloInteiro = estiloComFormato(planilha.createCellStyle(), "0");
        this.estiloSubtitulo = estiloTexto(11, true, null);
    }

    public void preencher(List<ItemColecao> itens) {
        escreverTitulo();
        escreverTotais(itens);
        escreverMaisJogados(itens);
        int proximaLinha = escreverPorStatus(itens);
        escreverHorasPorPlataforma(itens, proximaLinha + 1);
        ajustarColunas();
        caberNumaFolha();
    }

    // Se a pessoa imprimir, o resumo sai inteiro numa folha deitada
    private void caberNumaFolha() {
        aba.getPrintSetup().setLandscape(true);
        aba.setFitToPage(true);
        aba.getPrintSetup().setFitWidth((short) 1);
        aba.getPrintSetup().setFitHeight((short) 1);
    }

    private void escreverTitulo() {
        texto(0, 0, "Resumo da minha estante", estiloTitulo);
        String hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        texto(1, 0, "Exportado do GameHub em " + hoje, estiloData);
    }

    // Linha 4 com os rótulos e linha 5 com os valores
    private void escreverTotais(List<ItemColecao> itens) {
        indicador(0, "Jogos na estante", estiloValor).setCellValue(itens.size());
        indicador(1, "Horas jogadas", estiloHoras).setCellValue(somaDeHoras(itens));
        escreverMedia(indicador(2, "Média das notas", estiloValor), itens);
        indicador(4, "Zerados / platinados", estiloValor).setCellValue(contarConcluidos(itens));
    }

    private Cell indicador(int coluna, String rotulo, CellStyle estilo) {
        texto(3, coluna, rotulo, estiloRotulo);
        Cell valor = linha(4).createCell(coluna);
        valor.setCellStyle(estilo);
        return valor;
    }

    private void escreverMedia(Cell celula, List<ItemColecao> itens) {
        List<Double> notas = itens.stream()
                .filter(item -> item.getAvaliacao() != null)
                .map(item -> item.getAvaliacao().getNota())
                .toList();
        if (notas.isEmpty()) {
            celula.setCellValue("—");
            return;
        }
        celula.setCellStyle(estiloMedia);
        celula.setCellValue(notas.stream().mapToDouble(Double::doubleValue).average().orElse(0));
    }

    private double somaDeHoras(List<ItemColecao> itens) {
        return itens.stream().mapToDouble(ItemColecao::getHorasJogadas).sum();
    }

    // RN2: quem decide se o status é de conclusão é o próprio status
    private long contarConcluidos(List<ItemColecao> itens) {
        return itens.stream().filter(item -> item.getStatusProgresso().ehConclusao()).count();
    }

    private void escreverMaisJogados(List<ItemColecao> itens) {
        cabecalho(LINHA_TITULO_TABELAS, 0, "Mais jogados");
        cabecalho(LINHA_TITULO_TABELAS, 1, "Plataforma");
        cabecalho(LINHA_TITULO_TABELAS, 2, "Horas");
        List<ItemColecao> maisJogados = itens.stream()
                .sorted(Comparator.comparingDouble(ItemColecao::getHorasJogadas).reversed())
                .limit(TOTAL_MAIS_JOGADOS)
                .toList();
        int numeroLinha = LINHA_TITULO_TABELAS + 1;
        for (ItemColecao item : maisJogados) {
            texto(numeroLinha, 0, item.getJogo().getTitulo(), null);
            texto(numeroLinha, 1, item.getPlataforma().getRotulo(), null);
            numero(numeroLinha, 2, item.getHorasJogadas());
            numeroLinha++;
        }
        if (!maisJogados.isEmpty()) {
            adicionarBarrasDeDados(LINHA_TITULO_TABELAS + 1, numeroLinha - 1);
        }
    }

    // Barra dentro da célula: dá para comparar as horas só olhando
    private void adicionarBarrasDeDados(int primeiraLinha, int ultimaLinha) {
        ConditionalFormattingRule regra =
                aba.getSheetConditionalFormatting().createConditionalFormattingRule(new XSSFColor(ROSA));
        CellRangeAddress[] faixa = {new CellRangeAddress(primeiraLinha, ultimaLinha, 2, 2)};
        aba.getSheetConditionalFormatting().addConditionalFormatting(faixa, regra);
    }

    // Devolve a próxima linha livre
    private int escreverPorStatus(List<ItemColecao> itens) {
        cabecalho(LINHA_TITULO_TABELAS, 4, "Por status");
        cabecalho(LINHA_TITULO_TABELAS, 5, "Jogos");
        int numeroLinha = LINHA_TITULO_TABELAS + 1;
        for (StatusProgresso status : StatusProgresso.values()) {
            long total = itens.stream().filter(item -> item.getStatusProgresso() == status).count();
            if (total > 0) {
                texto(numeroLinha, 4, status.getRotulo(), null);
                numero(numeroLinha, 5, total).setCellStyle(estiloInteiro);
                numeroLinha++;
            }
        }
        return numeroLinha;
    }

    private void escreverHorasPorPlataforma(List<ItemColecao> itens, int linhaTitulo) {
        texto(linhaTitulo, 4, "Horas por plataforma", estiloSubtitulo);
        cabecalho(linhaTitulo + 1, 4, "Plataforma");
        cabecalho(linhaTitulo + 1, 5, "Horas");
        Map<Plataforma, Double> horas = horasPorPlataforma(itens);
        List<Plataforma> ordenadas = new ArrayList<>(horas.keySet());
        ordenadas.sort(Comparator.comparingDouble((Plataforma p) -> horas.get(p)).reversed());
        int numeroLinha = linhaTitulo + 2;
        for (Plataforma plataforma : ordenadas) {
            texto(numeroLinha, 4, plataforma.getRotulo(), null);
            numero(numeroLinha, 5, horas.get(plataforma));
            numeroLinha++;
        }
        if (!ordenadas.isEmpty()) {
            criarGrafico(linhaTitulo + 2, numeroLinha - 1);
        }
    }

    private Map<Plataforma, Double> horasPorPlataforma(List<ItemColecao> itens) {
        Map<Plataforma, Double> horas = new EnumMap<>(Plataforma.class);
        for (ItemColecao item : itens) {
            horas.merge(item.getPlataforma(), item.getHorasJogadas(), Double::sum);
        }
        return horas;
    }

    // Gráfico de barras nativo do Excel, lendo a tabela "Horas por plataforma"
    private void criarGrafico(int primeiraLinha, int ultimaLinha) {
        XSSFDrawing desenho = aba.createDrawingPatriarch();
        XSSFClientAnchor posicao = desenho.createAnchor(0, 0, 0, 0, 7, 2, 15, 19);
        posicao.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
        XSSFChart grafico = desenho.createChart(posicao);
        grafico.setTitleText("Horas por plataforma");
        grafico.setTitleOverlay(false);

        XDDFCategoryAxis eixoCategorias = grafico.createCategoryAxis(AxisPosition.LEFT);
        eixoCategorias.setOrientation(AxisOrientation.MAX_MIN); // maior barra no topo
        XDDFValueAxis eixoValores = grafico.createValueAxis(AxisPosition.BOTTOM);

        XDDFDataSource<String> categorias = XDDFDataSourcesFactory.fromStringCellRange(
                aba, new CellRangeAddress(primeiraLinha, ultimaLinha, 4, 4));
        XDDFNumericalDataSource<Double> valores = XDDFDataSourcesFactory.fromNumericCellRange(
                aba, new CellRangeAddress(primeiraLinha, ultimaLinha, 5, 5));

        XDDFBarChartData dados = (XDDFBarChartData) grafico.createData(ChartTypes.BAR, eixoCategorias, eixoValores);
        dados.setBarDirection(BarDirection.BAR);
        XDDFChartData.Series serie = dados.addSeries(categorias, valores);
        serie.setTitle("Horas", null);
        serie.setFillProperties(new XDDFSolidFillProperties(XDDFColor.from(ROSA)));
        grafico.plot(dados);
        grafico.setAutoTitleDeleted(false);
    }

    private void cabecalho(int linha, int coluna, String texto) {
        texto(linha, coluna, texto, estiloCabecalho);
    }

    private void texto(int linha, int coluna, String valor, CellStyle estilo) {
        Cell celula = linha(linha).createCell(coluna);
        celula.setCellValue(valor);
        if (estilo != null) {
            celula.setCellStyle(estilo);
        }
    }

    private Cell numero(int linha, int coluna, double valor) {
        Cell celula = linha(linha).createCell(coluna);
        celula.setCellValue(valor);
        celula.setCellStyle(estiloNumero);
        return celula;
    }

    // Reaproveita a linha se outra tabela já a criou
    private Row linha(int numero) {
        Row linha = aba.getRow(numero);
        return linha != null ? linha : aba.createRow(numero);
    }

    private CellStyle estiloTexto(int tamanho, boolean negrito, XSSFColor cor) {
        XSSFFont fonte = planilha.createFont();
        fonte.setFontHeightInPoints((short) tamanho);
        fonte.setBold(negrito);
        if (cor != null) {
            fonte.setColor(cor);
        }
        CellStyle estilo = planilha.createCellStyle();
        estilo.setFont(fonte);
        estilo.setAlignment(HorizontalAlignment.LEFT);
        return estilo;
    }

    private CellStyle estiloComFormato(CellStyle base, String formato) {
        CellStyle estilo = planilha.createCellStyle();
        estilo.cloneStyleFrom(base);
        estilo.setDataFormat(planilha.getCreationHelper().createDataFormat().getFormat(formato));
        return estilo;
    }

    // Larguras fixas: o servidor (Docker) não tem fontes para medir o texto
    private void ajustarColunas() {
        for (int coluna = 0; coluna < LARGURAS.length; coluna++) {
            aba.setColumnWidth(coluna, LARGURAS[coluna] * 256);
        }
    }
}
