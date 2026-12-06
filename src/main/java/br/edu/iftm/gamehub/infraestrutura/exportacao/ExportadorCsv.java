package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.Avaliacao;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExportadorCsv implements ExportadorColecao {

    private static final String CABECALHO =
            "titulo,plataforma,tipoMidia,statusProgresso,horasJogadas,dataInicio,dataConclusao,nota,resenha";

    @Override
    public String formato() {
        return "csv";
    }

    @Override
    public String tipoConteudo() {
        return "text/csv; charset=UTF-8";
    }

    @Override
    public String exportar(List<ItemColecao> itens) {
        StringBuilder csv = new StringBuilder(CABECALHO).append("\n");
        for (ItemColecao item : itens) {
            csv.append(montarLinha(item)).append("\n");
        }
        return csv.toString();
    }

    private String montarLinha(ItemColecao item) {
        Avaliacao avaliacao = item.getAvaliacao();
        return String.join(",",
                escapar(item.getJogo().getTitulo()),
                item.getPlataforma().name(),
                item.getTipoMidia(),
                item.getStatusProgresso().name(),
                String.valueOf(item.getHorasJogadas()),
                item.getDataInicio() == null ? "" : item.getDataInicio().toString(),
                item.getDataConclusao() == null ? "" : item.getDataConclusao().toString(),
                avaliacao == null ? "" : String.valueOf(avaliacao.getNota()),
                avaliacao == null ? "" : escapar(avaliacao.getResenha()));
    }

    // Campo com vírgula, aspas ou quebra de linha vai entre aspas; aspas internas são dobradas
    private String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        if (texto.contains(",") || texto.contains("\"") || texto.contains("\n") || texto.contains("\r")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
