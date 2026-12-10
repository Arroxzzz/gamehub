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

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoProgressoTest {

    private ServicoProgresso servico;
    private ItemFisico item;
    private ItemColecaoRepositorioFalso itens;
    private Usuario usuario;

    @BeforeEach
    void preparar() {
        itens = new ItemColecaoRepositorioFalso();
        servico = new ServicoProgresso(itens);
        usuario = new Usuario("Ana", "ana@email.com", "hash");
        new UsuarioRepositorioFalso().salvar(usuario);
        Jogo jogo = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");
        new JogoRepositorioFalso().salvar(jogo);
        item = new ItemFisico(usuario, jogo, Plataforma.NINTENDO_SWITCH, StatusProgresso.JOGANDO,
                LocalDate.of(2026, 10, 1));
        itens.salvar(item);
    }

    @Test
    void atualizar_zerado_salva_conclusao() {
        servico.atualizar(item.getId(), StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 10, 29));

        assertEquals(StatusProgresso.ZERADO, item.getStatusProgresso());
        assertEquals(5.0, item.getHorasJogadas());
        assertEquals(LocalDate.of(2026, 10, 29), item.getDataConclusao());
    }

    @Test
    void atualizar_item_inexistente_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.atualizar(99L, StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 10, 29)));

        assertEquals("Item não encontrado", erro.getMessage());
    }

    @Test
    void avaliar_salva_nota_e_resenha() {
        servico.avaliar(item.getId(), 9.0, "Obra-prima");

        assertEquals(9.0, item.getAvaliacao().getNota());
        assertEquals("Obra-prima", item.getAvaliacao().getResenha());
    }

    @Test
    void jogar_agora_liga_o_contador() {
        servico.jogarAgora(item.getId());

        assertTrue(item.temSessaoAtiva());
    }

    @Test
    void jogar_agora_com_outro_jogo_ligado_e_recusado() {
        Jogo outroJogo = new Jogo("Hades", "Roguelike", "Supergiant", "Supergiant");
        new JogoRepositorioFalso().salvar(outroJogo);
        ItemFisico outro = new ItemFisico(usuario, outroJogo, Plataforma.NINTENDO_SWITCH,
                StatusProgresso.JOGANDO, LocalDate.of(2026, 10, 1));
        itens.salvar(outro);
        servico.jogarAgora(item.getId());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.jogarAgora(outro.getId()));

        assertEquals("Você já está jogando Zelda: pare aquele contador antes", erro.getMessage());
        assertFalse(outro.temSessaoAtiva());
    }

    @Test
    void jogar_agora_no_mesmo_jogo_duas_vezes_falha() {
        servico.jogarAgora(item.getId());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> servico.jogarAgora(item.getId()));

        assertEquals("O contador deste jogo já está ligado", erro.getMessage());
    }

    @Test
    void parar_de_jogar_desliga_o_contador_e_devolve_as_horas() {
        servico.jogarAgora(item.getId());

        double horas = servico.pararDeJogar(item.getId());

        assertTrue(horas >= 0);
        assertFalse(item.temSessaoAtiva());
    }

    @Test
    void jogando_agora_devolve_o_item_com_contador_ou_nulo() {
        Long idUsuario = usuario.getId();
        assertNull(servico.jogandoAgora(idUsuario));

        servico.jogarAgora(item.getId());

        assertSame(item, servico.jogandoAgora(idUsuario));
    }
}
