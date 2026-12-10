package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.Emprestavel;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.servico.ServicoColecao;
import br.edu.iftm.gamehub.servico.ServicoEmprestimo;
import br.edu.iftm.gamehub.servico.ServicoProgresso;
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

// GRASP Controlador: detalhe do item, progresso (UC04) e avaliação (UC05)
@Controller
public class ControladorProgresso {

    private final ServicoProgresso servico;
    // Acréscimo ao diagrama: confere se o item é do usuário logado
    private final ServicoColecao servicoColecao;
    // Acréscimo ao diagrama: a tela do item lista os contatos já usados (UC06 A1)
    private final ServicoEmprestimo servicoEmprestimo;
    // Acréscimo ao diagrama: escreve o tempo da sessão na mensagem
    private final FormatoHoras formatoHoras;

    public ControladorProgresso(ServicoProgresso servico, ServicoColecao servicoColecao,
                                ServicoEmprestimo servicoEmprestimo, FormatoHoras formatoHoras) {
        this.servico = servico;
        this.servicoColecao = servicoColecao;
        this.servicoEmprestimo = servicoEmprestimo;
        this.formatoHoras = formatoHoras;
    }

    // Acréscimo ao diagrama: tela de detalhe do item, onde ficam UC04, UC05 e UC06
    @GetMapping("/itens/{id}")
    public String detalhar(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                           Model modelo, RedirectAttributes flash) {
        ItemColecao item;
        try {
            // Item precisa ser do usuário logado
            item = servicoColecao.buscarDoUsuario(idUsuario, id);
        } catch (RegraNegocioException e) {
            return itemNaoEncontrado(flash);
        }
        modelo.addAttribute("item", item);
        modelo.addAttribute("statusPossiveis", StatusProgresso.values());
        if (item instanceof Emprestavel) {
            modelo.addAttribute("contatosUsados", servicoEmprestimo.contatosUsados(idUsuario));
        }
        return "item";
    }

    @PostMapping("/itens/{id}/progresso")
    public String atualizar(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                            @RequestParam StatusProgresso status,
                            @RequestParam(defaultValue = "0") double horas,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                            RedirectAttributes flash) {
        if (!itemEhDoUsuario(idUsuario, id)) {
            return itemNaoEncontrado(flash);
        }
        try {
            servico.atualizar(id, status, horas, data);
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        return voltarComMensagem(id, "sucesso", "Progresso atualizado", flash);
    }

    @PostMapping("/itens/{id}/avaliacao")
    public String avaliar(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                          @RequestParam double nota, @RequestParam(required = false) String resenha,
                          RedirectAttributes flash) {
        if (!itemEhDoUsuario(idUsuario, id)) {
            return itemNaoEncontrado(flash);
        }
        try {
            servico.avaliar(id, nota, resenha);
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        return voltarComMensagem(id, "sucesso", "Avaliação registrada", flash);
    }

    // Acréscimo ao diagrama: contador "Jogar agora" (soma horas ao UC04)
    @PostMapping("/itens/{id}/jogar")
    public String jogar(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                        RedirectAttributes flash) {
        if (!itemEhDoUsuario(idUsuario, id)) {
            return itemNaoEncontrado(flash);
        }
        try {
            servico.jogarAgora(id);
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        return voltarComMensagem(id, "sucesso", "Contador ligado. Bom jogo!", flash);
    }

    @PostMapping("/itens/{id}/parar")
    public String parar(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                        RedirectAttributes flash) {
        if (!itemEhDoUsuario(idUsuario, id)) {
            return itemNaoEncontrado(flash);
        }
        double horas;
        try {
            horas = servico.pararDeJogar(id);
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        return voltarComMensagem(id, "sucesso",
                "Sessão encerrada: " + formatoHoras.formatarSessao(horas) + " somados às horas", flash);
    }

    @PostMapping("/itens/{id}/descartar-sessao")
    public String descartarSessao(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                                  RedirectAttributes flash) {
        if (!itemEhDoUsuario(idUsuario, id)) {
            return itemNaoEncontrado(flash);
        }
        try {
            servico.descartarSessao(id);
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        return voltarComMensagem(id, "sucesso", "Contador descartado; nada foi somado", flash);
    }

    // Acréscimo ao diagrama: o jogador tira o jogo da estante
    @PostMapping("/itens/{id}/remover")
    public String remover(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                          RedirectAttributes flash) {
        try {
            servicoColecao.remover(idUsuario, id);
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        flash.addFlashAttribute("sucesso", "Jogo removido da estante");
        return "redirect:/colecao";
    }

    // Acréscimo ao diagrama: o dono corrige a capa do jogo que cadastrou
    @PostMapping("/itens/{id}/capa")
    public String trocarCapa(@PathVariable Long id, @SessionAttribute("idUsuario") Long idUsuario,
                             @RequestParam(required = false) String urlCapa, RedirectAttributes flash) {
        try {
            servicoColecao.trocarCapa(idUsuario, id, urlCapa);
        } catch (RegraNegocioException e) {
            return voltarComMensagem(id, "erro", e.getMessage(), flash);
        }
        return voltarComMensagem(id, "sucesso", "Capa atualizada", flash);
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
