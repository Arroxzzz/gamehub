package br.edu.iftm.gamehub.infraestrutura.exportacao;

import br.edu.iftm.gamehub.dominio.Avaliacao;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ExportadorJson implements ExportadorColecao {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Override
    public String formato() {
        return "json";
    }

    @Override
    public String tipoConteudo() {
        return "application/json";
    }

    @Override
    public byte[] exportar(List<ItemColecao> itens) {
        List<Map<String, Object>> linhas = new ArrayList<>();
        for (ItemColecao item : itens) {
            linhas.add(montarLinha(item));
        }
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(linhas);
        return json.getBytes(StandardCharsets.UTF_8);
    }

    private Map<String, Object> montarLinha(ItemColecao item) {
        Avaliacao avaliacao = item.getAvaliacao();
        Map<String, Object> linha = new LinkedHashMap<>();
        linha.put("titulo", item.getJogo().getTitulo());
        linha.put("plataforma", item.getPlataforma().name());
        linha.put("tipoMidia", item.getTipoMidia());
        linha.put("statusProgresso", item.getStatusProgresso().name());
        linha.put("horasJogadas", item.getHorasJogadas());
        linha.put("dataInicio", item.getDataInicio() == null ? null : item.getDataInicio().toString());
        linha.put("dataConclusao", item.getDataConclusao() == null ? null : item.getDataConclusao().toString());
        linha.put("nota", avaliacao == null ? null : avaliacao.getNota());
        linha.put("resenha", avaliacao == null ? null : avaliacao.getResenha());
        return linha;
    }
}
