package br.edu.iftm.gamehub.dominio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AvaliacaoTest {

    @Test
    void nota_nos_limites_eh_valida() {
        assertTrue(new Avaliacao(0.0, "").notaEhValida());
        assertTrue(new Avaliacao(10.0, "").notaEhValida());
    }

    @Test
    void nota_fora_da_faixa_eh_invalida() {
        assertFalse(new Avaliacao(-0.1, "").notaEhValida());
        assertFalse(new Avaliacao(10.1, "").notaEhValida());
    }
}
