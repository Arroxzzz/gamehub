package br.edu.iftm.gamehub.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EmprestimoTest {

    private final LocalDate hoje = LocalDate.now();
    private final Contato contato = new Contato("Ana", "3499999-0000");

    @Test
    void novo_emprestimo_esta_ativo() {
        Emprestimo emprestimo = new Emprestimo(contato, hoje.plusDays(7));

        assertEquals(StatusEmprestimo.ATIVO, emprestimo.getStatus());
        assertEquals(hoje, emprestimo.getDataEmprestimo());
        assertTrue(emprestimo.estaAtivo());
    }

    @Test
    void verificarAtraso_com_prazo_vencido_marca_atrasado() {
        Emprestimo emprestimo = new Emprestimo(contato, hoje.minusDays(1));

        assertTrue(emprestimo.verificarAtraso());
        assertEquals(StatusEmprestimo.ATRASADO, emprestimo.getStatus());
        assertTrue(emprestimo.estaAtivo());
    }

    @Test
    void verificarAtraso_no_prazo_nao_muda() {
        Emprestimo emprestimo = new Emprestimo(contato, hoje.plusDays(1));

        assertFalse(emprestimo.verificarAtraso());
        assertEquals(StatusEmprestimo.ATIVO, emprestimo.getStatus());
    }

    @Test
    void registrarDevolucao_marca_devolvido() {
        Emprestimo emprestimo = new Emprestimo(contato, hoje.plusDays(7));

        emprestimo.registrarDevolucao(hoje);

        assertEquals(StatusEmprestimo.DEVOLVIDO, emprestimo.getStatus());
        assertEquals(hoje, emprestimo.getDataDevolucao());
        assertFalse(emprestimo.estaAtivo());
    }

    @Test
    void registrarDevolucao_antes_do_emprestimo_falha() {
        Emprestimo emprestimo = new Emprestimo(contato, hoje.plusDays(7));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> emprestimo.registrarDevolucao(hoje.minusDays(1)));

        assertEquals("A data de devolução não pode ser anterior à data do empréstimo", erro.getMessage());
    }
}
