package br.edu.iftm.gamehub.infraestrutura.catalogoexterno;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Sem ir à internet: só confere quando a busca fica ligada
class ClienteIgdbTest {

    @Test
    void sem_chaves_nao_esta_disponivel() {
        assertFalse(new ClienteIgdb("", "").estaDisponivel());
    }

    @Test
    void com_chaves_esta_disponivel() {
        assertTrue(new ClienteIgdb("id", "segredo").estaDisponivel());
    }
}
