package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FiltroColecaoTest {

    private final Usuario usuario = new Usuario("Ana", "ana@teste.com", "hash");
    private final Jogo jogo = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");

    private ItemFisico fisico(Plataforma plataforma, StatusProgresso status) {
        return new ItemFisico(usuario, jogo, plataforma, status, null);
    }

    private ItemDigital digital() {
        return new ItemDigital(usuario, jogo, Plataforma.PC_STEAM, StatusProgresso.JOGANDO, null, "Steam");
    }

    @Test
    void filtro_vazio_aceita_tudo() {
        assertTrue(FiltroColecao.vazio().aceita(fisico(Plataforma.RETRO, StatusProgresso.PAUSADO)));
        assertTrue(FiltroColecao.vazio().aceita(digital()));
    }

    @Test
    void filtra_por_status() {
        FiltroColecao filtro = new FiltroColecao(StatusProgresso.ZERADO, null, null, null, null);

        assertTrue(filtro.aceita(fisico(Plataforma.RETRO, StatusProgresso.ZERADO)));
        assertFalse(filtro.aceita(fisico(Plataforma.RETRO, StatusProgresso.JOGANDO)));
    }

    @Test
    void filtra_por_tipo_midia() {
        FiltroColecao filtro = new FiltroColecao(null, "FISICA", null, null, null);

        assertTrue(filtro.aceita(fisico(Plataforma.RETRO, StatusProgresso.JOGANDO)));
        assertFalse(filtro.aceita(digital()));
    }

    @Test
    void filtra_por_plataforma() {
        FiltroColecao filtro = new FiltroColecao(null, null, Plataforma.RETRO, null, null);

        assertTrue(filtro.aceita(fisico(Plataforma.RETRO, StatusProgresso.JOGANDO)));
        assertFalse(filtro.aceita(fisico(Plataforma.PLAYSTATION_5, StatusProgresso.JOGANDO)));
    }

    @Test
    void faixa_de_nota_recusa_item_sem_avaliacao() {
        ItemColecao semAvaliacao = fisico(Plataforma.RETRO, StatusProgresso.JOGANDO);

        assertFalse(new FiltroColecao(null, null, null, 5.0, null).aceita(semAvaliacao));
        assertFalse(new FiltroColecao(null, null, null, null, 9.0).aceita(semAvaliacao));
    }

    @Test
    void faixa_de_nota_inclusiva() {
        FiltroColecao filtro = new FiltroColecao(null, null, null, 7.0, 9.5);
        ItemColecao item = fisico(Plataforma.RETRO, StatusProgresso.JOGANDO);

        item.avaliar(9.5, "ótimo");
        assertTrue(filtro.aceita(item));
        item.avaliar(9.6, "quase");
        assertFalse(filtro.aceita(item));
        item.avaliar(7.0, "ok");
        assertTrue(filtro.aceita(item));
    }
}
