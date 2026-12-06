package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.servico.ServicoAutenticacao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Acréscimo ao diagrama: controlador de autenticação (UC01)
// GRASP Controlador: lê o formulário, chama o serviço e escolhe a tela (UC01)
@Controller
public class ControladorAutenticacao {

    private final ServicoAutenticacao servico;

    public ControladorAutenticacao(ServicoAutenticacao servico) {
        this.servico = servico;
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/colecao";
    }

    @GetMapping("/login")
    public String formularioLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String entrar(@RequestParam String email, @RequestParam String senha,
                         HttpServletRequest requisicao, Model modelo) {
        if (!servico.autenticar(email, senha)) {
            modelo.addAttribute("erro", "E-mail ou senha inválidos");
            return "login";
        }
        Usuario usuario = servico.buscarPorEmail(email);
        // Segurança: troca o id da sessão no login (evita fixação de sessão)
        requisicao.getSession();
        requisicao.changeSessionId();
        requisicao.getSession().setAttribute("idUsuario", usuario.getId());
        return "redirect:/colecao";
    }

    @GetMapping("/cadastro")
    public String formularioCadastro() {
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome, @RequestParam String email,
                            @RequestParam String senha, Model modelo, RedirectAttributes flash) {
        try {
            servico.cadastrar(nome, email, senha);
        } catch (RegraNegocioException e) {
            modelo.addAttribute("erro", e.getMessage());
            return "cadastro";
        }
        flash.addFlashAttribute("sucesso", "Conta criada. Entre com seu e-mail e senha");
        return "redirect:/login";
    }

    @GetMapping("/recuperar")
    public String formularioRecuperacao() {
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String recuperar(@RequestParam String email, RedirectAttributes flash) {
        servico.recuperarCredenciais(email);
        // Mesma resposta para qualquer e-mail: não revela quais contas existem
        flash.addFlashAttribute("sucesso",
                "Se o e-mail estiver cadastrado, uma senha temporária foi enviada");
        return "redirect:/login";
    }

    @PostMapping("/sair")
    public String sair(HttpSession sessao) {
        sessao.invalidate();
        return "redirect:/login";
    }
}
