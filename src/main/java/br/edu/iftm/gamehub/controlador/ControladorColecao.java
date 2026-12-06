package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.servico.ServicoColecao;
import br.edu.iftm.gamehub.servico.ServicoEstatisticas;
import br.edu.iftm.gamehub.servico.ServicoExportacao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.support.RequestContextUtils;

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

    // UC08: parâmetro vazio vira null, que significa "sem filtro"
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
        modelo.addAttribute("plataformasDisponiveis", Plataforma.values());
        return "colecao";
    }

    // UC09
    @GetMapping("/estatisticas")
    public String estatisticas(@SessionAttribute("idUsuario") Long idUsuario, Model modelo) {
        modelo.addAttribute("estatisticas", estatisticas.gerar(idUsuario));
        return "estatisticas";
    }

    // UC10
    @GetMapping("/colecao/exportar")
    public ResponseEntity<String> exportar(@SessionAttribute("idUsuario") Long idUsuario,
                                           @RequestParam String formato,
                                           HttpServletRequest requisicao,
                                           HttpServletResponse resposta) {
        try {
            String conteudo = exportacao.exportar(idUsuario, formato);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"gamehub-colecao." + formato + "\"")
                    .contentType(tipoDoFormato(formato))
                    .body(conteudo);
        } catch (RegraNegocioException e) {
            return voltarParaColecaoComErro(e.getMessage(), requisicao, resposta);
        }
    }

    // Guarda a mensagem como flash (PRG) e manda o navegador de volta para a estante
    private ResponseEntity<String> voltarParaColecaoComErro(String mensagem, HttpServletRequest requisicao,
                                                            HttpServletResponse resposta) {
        RequestContextUtils.getOutputFlashMap(requisicao).put("erro", mensagem);
        RequestContextUtils.saveOutputFlashMap("/colecao", requisicao, resposta);
        return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, "/colecao").build();
    }

    private MediaType tipoDoFormato(String formato) {
        if (formato.equals("csv")) {
            return MediaType.parseMediaType("text/csv; charset=UTF-8");
        }
        return MediaType.APPLICATION_JSON;
    }

    private String vazioParaNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto;
    }

    private StatusProgresso paraStatus(String texto) {
        try {
            return StatusProgresso.valueOf(texto);
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

    private Plataforma paraPlataforma(String texto) {
        try {
            return Plataforma.valueOf(texto);
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

    private Double paraNota(String texto) {
        try {
            return Double.valueOf(texto);
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }
}
