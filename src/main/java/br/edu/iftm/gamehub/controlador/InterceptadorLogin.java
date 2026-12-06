package br.edu.iftm.gamehub.controlador;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

// Quem não fez login é mandado para a tela de login
public class InterceptadorLogin implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest requisicao, HttpServletResponse resposta, Object manipulador)
            throws Exception {
        HttpSession sessao = requisicao.getSession(false);
        boolean logado = sessao != null && sessao.getAttribute("idUsuario") != null;
        if (!logado) {
            resposta.sendRedirect(requisicao.getContextPath() + "/login");
        }
        return logado;
    }
}
