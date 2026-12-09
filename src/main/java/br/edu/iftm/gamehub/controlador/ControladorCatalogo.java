package br.edu.iftm.gamehub.controlador;

import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.servico.ServicoAutenticacao;
import br.edu.iftm.gamehub.servico.ServicoBuscaExterna;
import br.edu.iftm.gamehub.servico.ServicoCatalogo;
import br.edu.iftm.gamehub.servico.ServicoColecao;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Acréscimo ao diagrama: controlador do catálogo (UC02, UC03, UC11–UC13)
// GRASP Controlador: telas do catálogo (UC02, UC03, UC11, UC12, UC13)
@Controller
public class ControladorCatalogo {

    private final ServicoCatalogo servicoCatalogo;
    private final ServicoColecao servicoColecao;
    private final ServicoAutenticacao servicoAutenticacao;
    // Acréscimo ao diagrama: busca na IGDB para o catálogo ter todos os jogos (UC02, UC03, UC11)
    private final ServicoBuscaExterna servicoBuscaExterna;

    public ControladorCatalogo(ServicoCatalogo servicoCatalogo, ServicoColecao servicoColecao,
                               ServicoAutenticacao servicoAutenticacao, ServicoBuscaExterna servicoBuscaExterna) {
        this.servicoCatalogo = servicoCatalogo;
        this.servicoColecao = servicoColecao;
        this.servicoAutenticacao = servicoAutenticacao;
        this.servicoBuscaExterna = servicoBuscaExterna;
    }

    // UC02: pesquisar jogo no catálogo. Sem título, mostra o catálogo em páginas;
    // com título, mostra também os jogos da IGDB que ainda não estão no catálogo
    @GetMapping("/catalogo")
    public String pesquisar(@RequestParam(required = false) String titulo,
                            @RequestParam(defaultValue = "0") int pagina, Model modelo) {
        if (titulo == null || titulo.isBlank()) {
            int totalPaginas = servicoCatalogo.contarPaginas();
            // Página digitada fora da faixa (ex.: -3 ou 99) vira a mais próxima que existe
            int paginaValida = Math.max(0, Math.min(pagina, totalPaginas - 1));
            modelo.addAttribute("jogos", servicoCatalogo.listarPagina(paginaValida));
            modelo.addAttribute("pagina", paginaValida);
            modelo.addAttribute("totalPaginas", totalPaginas);
        } else {
            modelo.addAttribute("jogos", servicoCatalogo.pesquisar(titulo));
            mostrarEncontradosNaIgdb(titulo, modelo);
        }
        modelo.addAttribute("totalJogos", servicoCatalogo.contarJogos());
        modelo.addAttribute("titulo", titulo);
        modelo.addAttribute("plataformasPorFamilia", Plataforma.agruparPorFamilia());
        modelo.addAttribute("statusPossiveis", StatusProgresso.values());
        return "catalogo";
    }

    // UC03: adicionar jogo à coleção
    @PostMapping("/catalogo/{id}/adicionar")
    public String adicionar(@SessionAttribute("idUsuario") Long idUsuario, @PathVariable Long id,
                            @RequestParam(required = false) Plataforma plataforma,
                            @RequestParam(required = false) String tipoMidia,
                            @RequestParam(defaultValue = "QUERO_JOGAR") StatusProgresso status,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                            @RequestParam(required = false) String loja,
                            RedirectAttributes flash) {
        try {
            servicoColecao.adicionar(idUsuario, id, plataforma, tipoMidia, status, dataInicio, loja);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        flash.addFlashAttribute("sucesso", "Jogo adicionado à sua coleção");
        return "redirect:/colecao";
    }

    // UC03 com a IGDB: o jogo entra no catálogo (se ainda não estiver) e logo depois na estante do jogador
    @PostMapping("/catalogo/igdb/{idExterno}/adicionar")
    public String adicionarDaIgdb(@SessionAttribute("idUsuario") Long idUsuario, @PathVariable Long idExterno,
                                  @RequestParam(required = false) Plataforma plataforma,
                                  @RequestParam(required = false) String tipoMidia,
                                  @RequestParam(defaultValue = "QUERO_JOGAR") StatusProgresso status,
                                  @RequestParam(required = false)
                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                                  @RequestParam(required = false) String loja,
                                  RedirectAttributes flash) {
        try {
            Jogo jogo = servicoCatalogo.importar(servicoBuscaExterna.buscarPorId(idExterno));
            servicoColecao.adicionar(idUsuario, jogo.getId(), plataforma, tipoMidia, status, dataInicio, loja);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        flash.addFlashAttribute("sucesso", "Jogo adicionado à sua coleção");
        return "redirect:/colecao";
    }

    // UC03 com jogo pessoal: o jogador não achou o jogo e o cadastra só para a estante dele
    @PostMapping("/catalogo/jogo-pessoal")
    public String adicionarJogoPessoal(@SessionAttribute("idUsuario") Long idUsuario,
                                       @RequestParam String titulo,
                                       @RequestParam(required = false) String genero,
                                       @RequestParam(required = false) String publicadora,
                                       @RequestParam(required = false) String urlCapa,
                                       @RequestParam(required = false) Plataforma plataforma,
                                       @RequestParam(required = false) String tipoMidia,
                                       @RequestParam(defaultValue = "QUERO_JOGAR") StatusProgresso status,
                                       @RequestParam(required = false)
                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                                       @RequestParam(required = false) String loja,
                                       RedirectAttributes flash) {
        try {
            servicoColecao.adicionarJogoPessoal(idUsuario, titulo, genero, publicadora, urlCapa,
                    plataforma, tipoMidia, status, dataInicio, loja);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            flash.addAttribute("titulo", titulo);
            return "redirect:/catalogo";
        }
        flash.addFlashAttribute("sucesso", titulo.trim() + " entrou na sua estante (só você vê este jogo)");
        return "redirect:/colecao";
    }

    // UC11: cadastrar jogo (administrador); com "busca", mostra também os jogos achados na IGDB
    @GetMapping("/catalogo/novo")
    public String formularioNovo(@SessionAttribute("idUsuario") Long idUsuario,
                                 @RequestParam(required = false) String busca,
                                 Model modelo, RedirectAttributes flash) {
        try {
            exigirAdministrador(idUsuario);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        modelo.addAttribute("buscaDisponivel", servicoBuscaExterna.estaDisponivel());
        modelo.addAttribute("busca", busca);
        if (busca != null && !busca.isBlank()) {
            mostrarEncontradosNaIgdb(busca, modelo);
        }
        return "jogo-form";
    }

    // UC11 com a IGDB: o administrador traz o jogo escolhido para o catálogo, já com capa
    @PostMapping("/catalogo/igdb/{idExterno}/importar")
    public String importar(@SessionAttribute("idUsuario") Long idUsuario, @PathVariable Long idExterno,
                           RedirectAttributes flash) {
        Jogo jogo;
        try {
            exigirAdministrador(idUsuario);
            jogo = servicoCatalogo.importar(servicoBuscaExterna.buscarPorId(idExterno));
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        flash.addFlashAttribute("sucesso", jogo.getTitulo() + " entrou no catálogo");
        flash.addAttribute("titulo", jogo.getTitulo());
        return "redirect:/catalogo";
    }

    @PostMapping("/catalogo")
    public String cadastrar(@SessionAttribute("idUsuario") Long idUsuario,
                            @RequestParam String titulo, @RequestParam String genero,
                            @RequestParam String publicadora, @RequestParam String desenvolvedora,
                            @RequestParam(required = false) String urlCapa,
                            RedirectAttributes flash) {
        try {
            exigirAdministrador(idUsuario);
            servicoCatalogo.cadastrar(titulo, genero, publicadora, desenvolvedora, urlCapa);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        flash.addFlashAttribute("sucesso", "Jogo cadastrado no catálogo");
        return "redirect:/catalogo";
    }

    // UC12: editar jogo (administrador)
    @GetMapping("/catalogo/{id}/editar")
    public String formularioEdicao(@SessionAttribute("idUsuario") Long idUsuario,
                                   @PathVariable Long id, Model modelo, RedirectAttributes flash) {
        try {
            exigirAdministrador(idUsuario);
            modelo.addAttribute("jogo", servicoCatalogo.buscar(id));
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        return "jogo-form";
    }

    @PostMapping("/catalogo/{id}")
    public String editar(@SessionAttribute("idUsuario") Long idUsuario, @PathVariable Long id,
                         @RequestParam String titulo, @RequestParam String genero,
                         @RequestParam String publicadora, @RequestParam String desenvolvedora,
                         @RequestParam(required = false) String urlCapa,
                         RedirectAttributes flash) {
        try {
            exigirAdministrador(idUsuario);
            servicoCatalogo.editar(id, titulo, genero, publicadora, desenvolvedora, urlCapa);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        flash.addFlashAttribute("sucesso", "Jogo atualizado");
        return "redirect:/catalogo";
    }

    // UC13: remover jogo (administrador); o serviço recusa jogo em uso
    @PostMapping("/catalogo/{id}/remover")
    public String remover(@SessionAttribute("idUsuario") Long idUsuario, @PathVariable Long id,
                          RedirectAttributes flash) {
        try {
            exigirAdministrador(idUsuario);
            servicoCatalogo.remover(id);
        } catch (RegraNegocioException e) {
            flash.addFlashAttribute("erro", e.getMessage());
            return "redirect:/catalogo";
        }
        flash.addFlashAttribute("sucesso", "Jogo removido do catálogo");
        return "redirect:/catalogo";
    }

    // Só os jogos da IGDB que ainda não estão no catálogo; se a IGDB falhar, a tela mostra só o catálogo
    private void mostrarEncontradosNaIgdb(String titulo, Model modelo) {
        if (!servicoBuscaExterna.estaDisponivel()) {
            return;
        }
        try {
            modelo.addAttribute("encontrados", servicoCatalogo.separarNovos(servicoBuscaExterna.pesquisar(titulo)));
        } catch (RegraNegocioException e) {
            modelo.addAttribute("erroIgdb", e.getMessage());
        }
    }

    private void exigirAdministrador(Long idUsuario) {
        if (!servicoAutenticacao.buscar(idUsuario).isAdministrador()) {
            throw new RegraNegocioException("Apenas o administrador pode alterar o catálogo");
        }
    }
}
