package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.servico.ServicoAutenticacao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

// Quem não fez login (ou cujo usuário não existe mais) é mandado para a tela de login
public class InterceptadorLogin implements HandlerInterceptor {

    private final ServicoAutenticacao servico;

    public InterceptadorLogin(ServicoAutenticacao servico) {
        this.servico = servico;
    }

    @Override
    public boolean preHandle(HttpServletRequest requisicao, HttpServletResponse resposta, Object manipulador)
            throws Exception {
        HttpSession sessao = requisicao.getSession(false);
        if (usuarioExiste(sessao)) {
            return true;
        }
        if (sessao != null) {
            sessao.invalidate();
        }
        resposta.sendRedirect(requisicao.getContextPath() + "/login");
        return false;
    }

    private boolean usuarioExiste(HttpSession sessao) {
        if (sessao == null || sessao.getAttribute("idUsuario") == null) {
            return false;
        }
        try {
            servico.buscar((Long) sessao.getAttribute("idUsuario"));
            return true;
        } catch (RegraNegocioException e) {
            return false;
        }
    }
}
