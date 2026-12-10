package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.servico.ServicoAutenticacao;
import br.edu.iftm.gamehub.servico.ServicoProgresso;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Entrega o usuário logado a todas as telas, para o menu mostrar o nome
@ControllerAdvice
public class DadosDoMenu {

    private final ServicoAutenticacao servico;
    private final ServicoProgresso servicoProgresso;

    public DadosDoMenu(ServicoAutenticacao servico, ServicoProgresso servicoProgresso) {
        this.servico = servico;
        this.servicoProgresso = servicoProgresso;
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

    // Acréscimo ao diagrama: como o "Jogando agora" da Steam, o menu mostra o jogo com o contador ligado
    @ModelAttribute("jogandoAgora")
    public ItemColecao jogandoAgora(HttpSession sessao) {
        Long idUsuario = (Long) sessao.getAttribute("idUsuario");
        if (idUsuario == null) {
            return null;
        }
        return servicoProgresso.jogandoAgora(idUsuario);
    }
}
