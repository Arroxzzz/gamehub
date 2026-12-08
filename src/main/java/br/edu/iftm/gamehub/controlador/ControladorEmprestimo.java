package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.servico.ServicoColecao;
import br.edu.iftm.gamehub.servico.ServicoEmprestimo;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

// GRASP Controlador: empréstimo (UC06) e devolução (UC07) de itens físicos
@Controller
public class ControladorEmprestimo {

    private final ServicoEmprestimo servico;
    // Acréscimo ao diagrama: confere se o item é do usuário logado
    private final ServicoColecao servicoColecao;

    public ControladorEmprestimo(ServicoEmprestimo servico, ServicoColecao servicoColecao) {
        this.servico = servico;
        this.servicoColecao = servicoColecao;
    }

    // Acréscimo ao diagrama: tela de empréstimos, com o que está emprestado agora e o histórico
    @GetMapping("/emprestimos")
    public String listar(@SessionAttribute("idUsuario") Long idUsuario, Model modelo) {
        modelo.addAttribute("painel", servico.montarPainel(idUsuario));
        return "emprestimos";
    }

    @PostMapping("/itens/{id}/emprestimo")
    public String emprestar(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                            @RequestParam(required = false) Long idContato,
                            @RequestParam(required = false) String nome,
                            @RequestParam(required = false) String telefone,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataPrevista,
                            RedirectAttributes flash) {
        if (!itemEhDoUsuario(idUsuario, id)) {
            return itemNaoEncontrado(flash);
        }
        try {
            // UC06 A1: contato já usado; senão o serviço cria o contato novo
            if (idContato != null) {
                servico.emprestar(id, idContato, dataPrevista);
            } else {
                servico.emprestarParaContatoNovo(id, nome, telefone, dataPrevista);
            }
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        return voltarComMensagem(id, "sucesso", "Empréstimo registrado", flash);
    }

    @PostMapping("/itens/{id}/devolucao")
    public String devolver(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                           @RequestParam(required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                           @RequestParam(required = false) String origem,
                           RedirectAttributes flash) {
        if (!itemEhDoUsuario(idUsuario, id)) {
            return itemNaoEncontrado(flash);
        }
        // A devolução pode vir da página do jogo ou da tela de empréstimos: volta para onde estava
        String destino = "emprestimos".equals(origem) ? "redirect:/emprestimos" : "redirect:/itens/" + id;
        try {
            servico.devolver(id, data);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return destino;
        }
        flash.addFlashAttribute("sucesso", "Devolução registrada");
        return destino;
    }

    // Item precisa ser do usuário logado
    private boolean itemEhDoUsuario(Long idUsuario, Long idItem) {
        try {
            servicoColecao.buscarDoUsuario(idUsuario, idItem);
            return true;
        } catch (RegraNegocioException e) {
            return false;
        }
    }

    private String voltarComMensagem(Long id, String tipo, String mensagem, RedirectAttributes flash) {
        flash.addFlashAttribute(tipo, mensagem);
        return "redirect:/itens/" + id;
    }

    private String itemNaoEncontrado(RedirectAttributes flash) {
        flash.addFlashAttribute("erro", "Item não encontrado");
        return "redirect:/colecao";
    }
}
