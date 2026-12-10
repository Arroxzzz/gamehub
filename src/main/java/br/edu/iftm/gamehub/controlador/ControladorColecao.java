package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.infraestrutura.exportacao.ExportadorColecao;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.servico.ServicoColecao;
import br.edu.iftm.gamehub.servico.ServicoEstatisticas;
import br.edu.iftm.gamehub.servico.ServicoExportacao;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.nio.charset.StandardCharsets;

// GRASP Controlador: recebe a requisição, chama o serviço e escolhe a tela (UC08, UC09, UC10)
@Controller
public class ControladorColecao {

    private final ServicoColecao colecao;
    private final ServicoEstatisticas estatisticas;
    private final ServicoExportacao exportacao;

    public ControladorColecao(ServicoColecao colecao, ServicoEstatisticas estatisticas,
                              ServicoExportacao exportacao) {
        this.colecao = colecao;
        this.estatisticas = estatisticas;
        this.exportacao = exportacao;
    }

    // UC09: parâmetro vazio vira null, que significa "sem filtro"
    @GetMapping("/colecao")
    public String filtrar(@SessionAttribute("idUsuario") Long idUsuario,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String tipoMidia,
                          @RequestParam(required = false) String plataforma,
                          @RequestParam(required = false) String notaMinima,
                          @RequestParam(required = false) String notaMaxima,
                          Model modelo) {
        FiltroColecao filtro = new FiltroColecao(paraStatus(status), vazioParaNulo(tipoMidia),
                paraPlataforma(plataforma), paraNota(notaMinima), paraNota(notaMaxima));
        modelo.addAttribute("itens", colecao.filtrar(idUsuario, filtro));
        modelo.addAttribute("filtro", filtro);
        modelo.addAttribute("statusDisponiveis", StatusProgresso.values());
        modelo.addAttribute("plataformasPorFamilia", Plataforma.agruparPorFamilia());
        return "colecao";
    }

    // UC08
    @GetMapping("/estatisticas")
    public String estatisticas(@SessionAttribute("idUsuario") Long idUsuario, Model modelo) {
        modelo.addAttribute("estatisticas", estatisticas.gerar(idUsuario));
        return "estatisticas";
    }

    // Acréscimo ao diagrama: retrospectiva da estante (resumo visual, pode ser salvo em PDF pelo navegador)
    @GetMapping("/retrospectiva")
    public String retrospectiva(@SessionAttribute("idUsuario") Long idUsuario, Model modelo) {
        modelo.addAttribute("retrospectiva", estatisticas.gerarRetrospectiva(idUsuario));
        return "retrospectiva";
    }

    // UC10
    @GetMapping("/colecao/exportar")
    public ResponseEntity<byte[]> exportar(@SessionAttribute("idUsuario") Long idUsuario,
                                         @RequestParam(defaultValue = "json") String formato) {
        String formatoNormalizado = formato.trim().toLowerCase();
        try {
            ExportadorColecao exportador = exportacao.exportadorPara(formatoNormalizado);
            byte[] conteudo = exportacao.exportar(idUsuario, formatoNormalizado);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"gamehub-colecao." + formatoNormalizado + "\"")
                    .contentType(MediaType.parseMediaType(exportador.tipoConteudo()))
                    .body(conteudo);
        } catch (RegraNegocioException e) {
            // Só acontece se alguém digitar um formato na URL: os botões oferecem apenas Excel, CSV e JSON
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body(e.getMessage().getBytes(StandardCharsets.UTF_8));
        }
    }

    private String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto;
    }

    private StatusProgresso paraStatus(String texto) {
        String valor = vazioParaNulo(texto);
        if (valor == null) {
            return null;
        }
        try {
            return StatusProgresso.valueOf(valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Plataforma paraPlataforma(String texto) {
        String valor = vazioParaNulo(texto);
        if (valor == null) {
            return null;
        }
        try {
            return Plataforma.valueOf(valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Double paraNota(String texto) {
        String valor = vazioParaNulo(texto);
        if (valor == null) {
            return null;
        }
        try {
            return Double.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
