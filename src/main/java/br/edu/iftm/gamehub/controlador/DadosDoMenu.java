package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.servico.ServicoAutenticacao;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Entrega o usuário logado a todas as telas, para o menu mostrar o nome
@ControllerAdvice
public class DadosDoMenu {

    private final ServicoAutenticacao servico;

    public DadosDoMenu(ServicoAutenticacao servico) {
        this.servico = servico;
    }

    @ModelAttribute("usuarioLogado")
    public Usuario usuarioLogado(HttpSession sessao) {
        Long idUsuario = (Long) sessao.getAttribute("idUsuario");
        if (idUsuario == null) {
            return null;
        }
        try {
            return servico.buscar(idUsuario);
        } catch (RegraNegocioException e) {
            return null; // usuário removido: o interceptador manda para o login
        }
    }
}
