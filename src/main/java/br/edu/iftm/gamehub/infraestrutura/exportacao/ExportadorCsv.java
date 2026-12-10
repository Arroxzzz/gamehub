package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.Avaliacao;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Component
public class ExportadorCsv implements ExportadorColecao {

    // O Excel em português espera ponto e vírgula como separador
    private static final String SEPARADOR = ";";
    private static final String CABECALHO = "Jogo;Plataforma;Mídia;Status;Horas;Início;Conclusão;Nota;Resenha";
    // Marca de UTF-8 (BOM): sem ela o Excel mostra os acentos errados
    private static final String BOM_UTF8 = "﻿";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    @Override
    public String formato() {
        return "csv";
    }

    @Override
    public String tipoConteudo() {
        return "text/csv; charset=UTF-8";
    }

    @Override
    public byte[] exportar(List<ItemColecao> itens) {
        return montarTexto(itens).getBytes(StandardCharsets.UTF_8);
    }

    private String montarTexto(List<ItemColecao> itens) {
        StringBuilder csv = new StringBuilder(BOM_UTF8).append(CABECALHO).append("\n");
        for (ItemColecao item : itens) {
            csv.append(montarLinha(item)).append("\n");
        }
        return csv.toString();
    }

    private String montarLinha(ItemColecao item) {
        Avaliacao avaliacao = item.getAvaliacao();
        return String.join(SEPARADOR,
                escapar(item.getJogo().getTitulo()),
                escapar(item.getPlataforma().getRotulo()),
                item.getTipoMidia().equals("DIGITAL") ? "Digital" : "Física",
                escapar(item.getStatusProgresso().getRotulo()),
                formatarNumero(item.getHorasJogadas()),
                formatarData(item.getDataInicio()),
                formatarData(item.getDataConclusao()),
                avaliacao == null ? "" : formatarNumero(avaliacao.getNota()),
                avaliacao == null ? "" : escapar(avaliacao.getResenha()));
    }

    // Vírgula como separador decimal, como o Excel brasileiro espera
    private String formatarNumero(double numero) {
        return String.format(BRASIL, "%.1f", numero);
    }

    private String formatarData(LocalDate data) {
        return data == null ? "" : data.format(FORMATO_DATA);
    }

    // Campo com ponto e vírgula, aspas ou quebra de linha vai entre aspas; aspas internas são dobradas
    private String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        if (texto.contains(SEPARADOR) || texto.contains("\"") || texto.contains("\n") || texto.contains("\r")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
