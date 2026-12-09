package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.JogoEncontrado;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.falso.JogoRepositorioFalso;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static br.edu.iftm.gamehub.falso.FonteCatalogoExternoFalsa.HADES;
import static br.edu.iftm.gamehub.falso.FonteCatalogoExternoFalsa.ZELDA;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @Test
    void importar_cadastra_o_jogo_da_igdb_com_capa() {
        Jogo jogo = servico.importar(ZELDA);

        assertEquals("The Legend of Zelda: Ocarina of Time", jogo.getTitulo());
        assertEquals(1029L, jogo.getIdExterno());
        assertEquals("https://images.igdb.com/zelda.jpg", jogo.getUrlCapa());
        assertEquals(1, servico.contarJogos());
    }

    @Test
    void importar_duas_vezes_nao_repete_o_jogo() {
        Jogo primeiro = servico.importar(ZELDA);
        Jogo segundo = servico.importar(ZELDA);

        assertSame(primeiro, segundo);
        assertEquals(1, servico.contarJogos());
    }

    @Test
    void importar_liga_o_jogo_cadastrado_a_mao_com_o_mesmo_titulo() {
        Jogo aMao = servico.cadastrar("hades", "Roguelike", "Supergiant", "Supergiant", "https://exemplo.com/minha.jpg");

        Jogo importado = servico.importar(HADES);

        assertSame(aMao, importado);
        assertEquals(113112L, importado.getIdExterno());
        assertEquals("https://exemplo.com/minha.jpg", importado.getUrlCapa()); // a capa escolhida fica
        assertEquals(1, servico.contarJogos());
    }

    @Test
    void separarNovos_tira_o_que_ja_esta_no_catalogo() {
        servico.importar(ZELDA);

        List<JogoEncontrado> novos = servico.separarNovos(List.of(ZELDA, HADES));

        assertEquals(List.of(HADES), novos);
    }

    @Test
    void catalogo_grande_vem_em_paginas_de_48() {
        for (int i = 1; i <= 50; i++) {
            servico.cadastrar(String.format("Jogo %02d", i), "Ação", "Pub", "Dev", null);
        }

        assertEquals(2, servico.contarPaginas());
        assertEquals(48, servico.listarPagina(0).size());
        assertEquals(2, servico.listarPagina(1).size());
        assertEquals("Jogo 49", servico.listarPagina(1).get(0).getTitulo());
    }

    @Test
    void jogo_pessoal_nao_aparece_no_catalogo_nem_para_o_administrador() {
        JogoRepositorioFalso jogos = new JogoRepositorioFalso();
        servico = new ServicoCatalogo(jogos, itens);
        servico.cadastrar("Alex Kidd in Miracle World", "Plataforma", "Sega", "Sega", null);
        Jogo pessoal = new Jogo("Alex Kidd: o meu", "Plataforma", "Sega", "Sega");
        Usuario ana = new Usuario("Ana", "ana@mail.com", "hash");
        ReflectionTestUtils.setField(ana, "id", 7L);
        pessoal.definirDono(ana);
        jogos.salvar(pessoal);

        assertEquals(1, servico.pesquisar("Alex").size());
        assertEquals(1, servico.pesquisar("").size());
        assertEquals(1, servico.contarJogos());
        assertEquals(1, servico.listarPagina(0).size());
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.buscar(pessoal.getId())); // UC12 e UC13 não alcançam o jogo pessoal
        assertEquals("Jogo não encontrado no catálogo", erro.getMessage());
    }
}
