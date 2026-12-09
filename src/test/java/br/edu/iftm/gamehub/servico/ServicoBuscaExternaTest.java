package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.falso.FonteCatalogoExternoFalsa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoBuscaExternaTest {

    @Test
    void pesquisar_repassa_o_titulo_sem_espacos_nas_pontas() {
        FonteCatalogoExternoFalsa fonte = new FonteCatalogoExternoFalsa(true);
        ServicoBuscaExterna servico = new ServicoBuscaExterna(fonte);

        assertEquals(1, servico.pesquisar("  Zelda  ").size());
        assertEquals("Zelda", fonte.getUltimoTituloPesquisado());
    }

    @Test
    void pesquisar_sem_titulo_falha() {
        ServicoBuscaExterna servico = new ServicoBuscaExterna(new FonteCatalogoExternoFalsa(true));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> servico.pesquisar(" "));

        assertEquals("Informe o nome do jogo para buscar", erro.getMessage());
    }

    @Test
    void pesquisar_sem_chaves_configuradas_falha() {
        ServicoBuscaExterna servico = new ServicoBuscaExterna(new FonteCatalogoExternoFalsa(false));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> servico.pesquisar("Zelda"));

        assertEquals("A busca na IGDB ainda não foi configurada", erro.getMessage());
    }

    @Test
    void buscarPorId_acha_o_jogo_escolhido() {
        ServicoBuscaExterna servico = new ServicoBuscaExterna(new FonteCatalogoExternoFalsa(true));

        assertEquals("Hades", servico.buscarPorId(113112L).getTitulo());
    }

    @Test
    void buscarPorId_e_populares_sem_chaves_falham() {
        ServicoBuscaExterna servico = new ServicoBuscaExterna(new FonteCatalogoExternoFalsa(false));

        assertThrows(RegraNegocioException.class, () -> servico.buscarPorId(113112L));
        assertThrows(RegraNegocioException.class, () -> servico.listarPopulares(500));
    }
}
