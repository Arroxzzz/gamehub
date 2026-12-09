package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Emprestimo;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusEmprestimo;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.falso.JogoRepositorioFalso;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoColecaoTest {

    private ItemColecaoRepositorioFalso itens;
    private JogoRepositorioFalso jogos;
    private UsuarioRepositorioFalso usuarios;
    private Usuario ana;
    private Jogo zelda;
    private ServicoColecao servico;

    @BeforeEach
    void preparar() {
        itens = new ItemColecaoRepositorioFalso();
        usuarios = new UsuarioRepositorioFalso();
        jogos = new JogoRepositorioFalso();
        ana = new Usuario("Ana", "ana@mail.com", "hash");
        usuarios.salvar(ana);
        zelda = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");
        jogos.salvar(zelda);
        servico = new ServicoColecao(itens, usuarios, jogos);
    }

    @Test
    void adicionar_cria_item_fisico_com_quero_jogar() {
        ItemColecao item = servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH,
                "FISICA", null, null, null);

        assertInstanceOf(ItemFisico.class, item);
        assertEquals(StatusProgresso.QUERO_JOGAR, item.getStatusProgresso());
        assertEquals(0, item.getHorasJogadas());
    }

    @Test
    void adicionar_digital_guarda_loja() {
        ItemColecao item = servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH,
                "DIGITAL", StatusProgresso.JOGANDO, LocalDate.now(), "eShop");

        ItemDigital digital = assertInstanceOf(ItemDigital.class, item);
        assertEquals("eShop", digital.getLoja());
    }

    @Test
    void adicionar_tipo_de_midia_em_minuscula_e_aceito() {
        ItemColecao item = servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH,
                " digital ", null, null, "eShop");

        assertInstanceOf(ItemDigital.class, item);
    }

    @Test
    void adicionar_tipo_de_midia_desconhecido_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH,
                        "xyz", null, null, null));

        assertEquals("Informe a plataforma e o tipo de mídia", erro.getMessage());
    }

    @Test
    void adicionar_sem_plataforma_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionar(ana.getId(), zelda.getId(), null, "FISICA", null, null, null));
        assertEquals("Informe a plataforma e o tipo de mídia", erro.getMessage());
    }

    @Test
    void adicionar_jogo_inexistente_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionar(ana.getId(), 999L, Plataforma.NINTENDO_SWITCH, "FISICA", null, null, null));
        assertEquals("Jogo não encontrado no catálogo", erro.getMessage());
    }

    @Test
    void adicionar_duplicado_falha() {
        servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH, "FISICA", null, null, null);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH, "FISICA", null, null, null));
        assertEquals("Este jogo já está na sua coleção nesta plataforma", erro.getMessage());
    }

    @Test
    void mesmo_jogo_em_outra_midia_pode() {
        servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH, "FISICA", null, null, null);
        servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH, "DIGITAL", null, null, "eShop");

        assertEquals(2, servico.filtrar(ana.getId(), FiltroColecao.vazio()).size());
    }

    @Test
    void filtrar_marca_emprestimo_vencido_como_atrasado() {
        ItemFisico item = new ItemFisico(ana, zelda, Plataforma.NINTENDO_SWITCH, StatusProgresso.QUERO_JOGAR, null);
        Emprestimo emprestimo = item.emprestar(null, LocalDate.now().plusDays(5));
        itens.salvar(item);
        ReflectionTestUtils.setField(emprestimo, "dataPrevistaDevolucao", LocalDate.now().minusDays(1));

        servico.filtrar(ana.getId(), FiltroColecao.vazio());

        assertEquals(StatusEmprestimo.ATRASADO, emprestimo.getStatus());
    }

    @Test
    void buscarDoUsuario_deOutroUsuario_falha() {
        ItemColecao item = servico.adicionar(ana.getId(), zelda.getId(), Plataforma.NINTENDO_SWITCH,
                "FISICA", null, null, null);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.buscarDoUsuario(ana.getId() + 1, item.getId()));
        assertEquals("Item não encontrado", erro.getMessage());
    }

    @Test
    void jogo_pessoal_vai_para_a_estante_e_nao_para_o_catalogo() {
        ItemColecao item = servico.adicionarJogoPessoal(ana.getId(), " Alex Kidd ", "Plataforma", "Sega",
                "https://exemplo.com/alex.jpg", Plataforma.RETRO, "FISICA", null, null, null);

        assertTrue(item.getJogo().ehPessoal());
        assertEquals("Alex Kidd", item.getJogo().getTitulo());
        assertEquals("https://exemplo.com/alex.jpg", item.getJogo().getUrlCapa());
        assertEquals(StatusProgresso.QUERO_JOGAR, item.getStatusProgresso());
        assertEquals(1, itens.listarDoUsuario(ana.getId(), FiltroColecao.vazio()).size());
        assertTrue(jogos.buscarPorTitulo("Alex").isEmpty()); // não aparece na busca do catálogo
        assertEquals(1, jogos.contar()); // só o Zelda continua no catálogo
    }

    @Test
    void jogo_pessoal_sem_genero_nem_capa_fica_nao_informado() {
        ItemColecao item = servico.adicionarJogoPessoal(ana.getId(), "Alex Kidd", " ", null, "",
                Plataforma.RETRO, "DIGITAL", null, null, "Loja Sega");

        assertEquals("Não informado", item.getJogo().getGenero());
        assertEquals("Não informado", item.getJogo().getPublicadora());
        assertFalse(item.getJogo().temCapa());
    }

    @Test
    void jogo_pessoal_sem_titulo_falha_e_nada_e_salvo() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionarJogoPessoal(ana.getId(), "  ", null, null, null,
                        Plataforma.RETRO, "FISICA", null, null, null));

        assertEquals("Informe o título do jogo", erro.getMessage());
        assertTrue(itens.listarDoUsuario(ana.getId(), FiltroColecao.vazio()).isEmpty());
    }

    @Test
    void jogo_pessoal_com_capa_que_nao_e_link_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionarJogoPessoal(ana.getId(), "Alex Kidd", null, null, "alex.jpg",
                        Plataforma.RETRO, "FISICA", null, null, null));

        assertEquals("O link da capa precisa começar com http:// ou https://", erro.getMessage());
        assertTrue(itens.listarDoUsuario(ana.getId(), FiltroColecao.vazio()).isEmpty());
    }

    @Test
    void jogo_pessoal_sem_midia_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionarJogoPessoal(ana.getId(), "Alex Kidd", null, null, null,
                        Plataforma.RETRO, null, null, null, null));

        assertEquals("Informe a plataforma e o tipo de mídia", erro.getMessage()); // FE02
    }

    @Test
    void dono_pode_guardar_o_jogo_pessoal_em_outra_plataforma() {
        ItemColecao item = servico.adicionarJogoPessoal(ana.getId(), "Alex Kidd", null, null, null,
                Plataforma.RETRO, "FISICA", null, null, null);

        ItemColecao outro = servico.adicionar(ana.getId(), item.getJogo().getId(), Plataforma.PC_STEAM,
                "DIGITAL", null, null, null);

        assertEquals(item.getJogo(), outro.getJogo());
    }

    @Test
    void outro_jogador_nao_pode_usar_o_jogo_pessoal() {
        ItemColecao item = servico.adicionarJogoPessoal(ana.getId(), "Alex Kidd", null, null, null,
                Plataforma.RETRO, "FISICA", null, null, null);
        Usuario bia = new Usuario("Bia", "bia@mail.com", "hash");
        usuarios.salvar(bia);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.adicionar(bia.getId(), item.getJogo().getId(), Plataforma.RETRO,
                        "FISICA", null, null, null));

        assertEquals("Jogo não encontrado no catálogo", erro.getMessage()); // RN5
    }
}
