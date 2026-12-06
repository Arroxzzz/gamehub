package br.edu.iftm.gamehub.dominio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StatusProgressoTest {

    @Test
    void zerado_e_platinado_concluem() {
        assertTrue(StatusProgresso.ZERADO.ehConclusao());
        assertTrue(StatusProgresso.PLATINADO.ehConclusao());
    }

    @Test
    void demais_nao_concluem() {
        assertFalse(StatusProgresso.QUERO_JOGAR.ehConclusao());
        assertFalse(StatusProgresso.JOGANDO.ehConclusao());
        assertFalse(StatusProgresso.PAUSADO.ehConclusao());
        assertFalse(StatusProgresso.ABANDONADO.ehConclusao());
    }
}
