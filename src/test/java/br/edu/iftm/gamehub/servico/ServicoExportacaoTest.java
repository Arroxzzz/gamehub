package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.infraestrutura.exportacao.ExportadorColecao;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoExportacaoTest {

    private static class ExportadorXml implements ExportadorColecao {
        @Override
        public String formato() {
            return "xml";
        }

        @Override
        public String tipoConteudo() {
            return "application/xml";
        }

        @Override
        public byte[] exportar(List<ItemColecao> itens) {
            return "<colecao/>".getBytes(StandardCharsets.UTF_8);
        }
    }

    private final ServicoExportacao servico =
            new ServicoExportacao(new ItemColecaoRepositorioFalso(), List.of(new ExportadorXml()));

    @Test
    void escolhe_exportador_pelo_formato() {
        assertEquals("<colecao/>", new String(servico.exportar(1L, "XML"), StandardCharsets.UTF_8));
    }

    @Test
    void exportadorPara_devolve_o_tipo_do_conteudo() {
        assertEquals("application/xml", servico.exportadorPara("xml").tipoConteudo());
    }

    @Test
    void formato_desconhecido_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.exportar(1L, "pdf"));
        assertEquals("Formato de exportação não suportado", erro.getMessage());
    }
}
