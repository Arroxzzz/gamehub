package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.falso.JogoRepositorioFalso;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoCatalogoTest {

    private ItemColecaoRepositorioFalso itens;
    private ServicoCatalogo servico;

    @BeforeEach
    void preparar() {
        itens = new ItemColecaoRepositorioFalso();
        servico = new ServicoCatalogo(new JogoRepositorioFalso(), itens);
    }

    @Test
    void pesquisar_vazio_lista_todos() {
        servico.cadastrar("Zelda", "Aventura", "Nintendo", "Nintendo", null);
        servico.cadastrar("Hades", "Roguelike", "Supergiant", "Supergiant", null);

        assertEquals(2, servico.pesquisar("  ").size());
    }

    @Test
    void pesquisar_por_parte_do_titulo() {
        servico.cadastrar("Zelda", "Aventura", "Nintendo", "Nintendo", null);
        servico.cadastrar("Hades", "Roguelike", "Supergiant", "Supergiant", null);

        List<Jogo> achados = servico.pesquisar("zel");

        assertEquals(1, achados.size());
        assertEquals("Zelda", achados.get(0).getTitulo());
    }

    @Test
    void cadastrar_sem_titulo_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar(" ", "Aventura", "Nintendo", "Nintendo", null));

        assertEquals("Informe o título do jogo", erro.getMessage());
    }

    @Test
    void editar_altera_dados() {
        Jogo jogo = servico.cadastrar("Zelda", "Aventura", "Nintendo", "Nintendo", null);

        servico.editar(jogo.getId(), "Zelda BOTW", "Mundo aberto", "Nintendo", "Nintendo EPD", null);

        Jogo editado = servico.buscar(jogo.getId());
        assertEquals("Zelda BOTW", editado.getTitulo());
        assertEquals("Nintendo EPD", editado.getDesenvolvedora());
    }

    @Test
    void remover_jogo_em_uso_falha() {
        Jogo jogo = servico.cadastrar("Zelda", "Aventura", "Nintendo", "Nintendo", null);
        Usuario usuario = new Usuario("Ana", "ana@email.com", "hash");
        new UsuarioRepositorioFalso().salvar(usuario);
        itens.salvar(new ItemFisico(usuario, jogo, Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.remover(jogo.getId()));

        assertEquals("Este jogo está na coleção de algum jogador e não pode ser removido", erro.getMessage());
    }

    @Test
    void remover_jogo_livre_remove() {
        Jogo jogo = servico.cadastrar("Zelda", "Aventura", "Nintendo", "Nintendo", null);

        servico.remover(jogo.getId());

        assertTrue(servico.pesquisar("").isEmpty());
    }

    @Test
    void cadastrar_com_capa_guarda_o_link() {
        Jogo jogo = servico.cadastrar("Hades", "Roguelike", "Supergiant", "Supergiant", " https://exemplo.com/hades.jpg ");

        assertTrue(jogo.temCapa());
        assertEquals("https://exemplo.com/hades.jpg", jogo.getUrlCapa());
    }

    @Test
    void capa_em_branco_fica_sem_capa() {
        Jogo jogo = servico.cadastrar("Hades", "Roguelike", "Supergiant", "Supergiant", "  ");

        assertFalse(jogo.temCapa());
    }

    @Test
    void capa_que_nao_e_link_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.cadastrar("Hades", "Roguelike", "Supergiant", "Supergiant", "javascript:alert(1)"));

        assertEquals("O link da capa precisa começar com http:// ou https://", erro.getMessage());
    }

    @Test
    void editar_pode_tirar_a_capa() {
        Jogo jogo = servico.cadastrar("Hades", "Roguelike", "Supergiant", "Supergiant", "https://exemplo.com/hades.jpg");

        servico.editar(jogo.getId(), "Hades", "Roguelike", "Supergiant", "Supergiant", "");

        assertFalse(servico.buscar(jogo.getId()).temCapa());
    }
}
