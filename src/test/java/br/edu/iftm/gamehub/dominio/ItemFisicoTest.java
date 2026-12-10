package br.edu.iftm.gamehub.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ItemFisicoTest {

    private final LocalDate hoje = LocalDate.now();
    private final Usuario usuario = new Usuario("Paulo", "paulo@email.com", "hash");
    private final Jogo jogo = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");
    private final Contato contato = new Contato("Ana", "3499999-0000");
    private final ItemFisico item = new ItemFisico(usuario, jogo, Plataforma.NINTENDO_SWITCH,
            StatusProgresso.QUERO_JOGAR, null);

    @Test
    void item_novo_esta_disponivel() {
        assertTrue(item.estaDisponivelParaEmprestimo());
    }

    @Test
    void item_fisico_so_sai_da_estante_se_nao_estiver_emprestado() {
        assertTrue(item.podeSairDaEstante());

        item.emprestar(contato, hoje.plusDays(7));

        assertFalse(item.podeSairDaEstante());
    }

    @Test
    void item_digital_sempre_pode_sair_da_estante() {
        ItemDigital digital = new ItemDigital(usuario, jogo, Plataforma.PC_STEAM, StatusProgresso.QUERO_JOGAR, null, "Steam");

        assertTrue(digital.podeSairDaEstante());
    }

    @Test
    void emprestar_cria_emprestimo_ativo() {
        Emprestimo emprestimo = item.emprestar(contato, hoje.plusDays(7));

        assertFalse(item.estaDisponivelParaEmprestimo());
        assertEquals(1, item.getHistorico().size());
        assertSame(emprestimo, item.getEmprestimoAtivo());
    }

    @Test
    void emprestar_item_emprestado_falha() {
        item.emprestar(contato, hoje.plusDays(7));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.emprestar(contato, hoje.plusDays(3)));

        assertEquals("Este item já está emprestado", erro.getMessage());
    }

    @Test
    void emprestar_com_data_hoje_ou_passada_falha() {
        String mensagem = "A data de previsão para devolução deve ser posterior à data do empréstimo";

        RegraNegocioException comHoje = assertThrows(RegraNegocioException.class,
                () -> item.emprestar(contato, hoje));
        RegraNegocioException comPassada = assertThrows(RegraNegocioException.class,
                () -> item.emprestar(contato, hoje.minusDays(1)));

        assertEquals(mensagem, comHoje.getMessage());
        assertEquals(mensagem, comPassada.getMessage());
        assertTrue(item.getHistorico().isEmpty());
    }

    @Test
    void devolver_libera_o_item() {
        item.emprestar(contato, hoje.plusDays(7));

        item.registrarDevolucao(hoje);

        assertTrue(item.estaDisponivelParaEmprestimo());
        assertNull(item.getEmprestimoAtivo());
        assertEquals(1, item.getHistorico().size());
        assertEquals(StatusEmprestimo.DEVOLVIDO, item.getHistorico().get(0).getStatus());
    }

    @Test
    void devolver_sem_emprestimo_falha() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.registrarDevolucao(hoje));

        assertEquals("Este item não está emprestado", erro.getMessage());
    }

    @Test
    void item_digital_nao_eh_emprestavel() {
        ItemColecao digital = new ItemDigital(usuario, jogo, Plataforma.PC_STEAM,
                StatusProgresso.QUERO_JOGAR, null, "Steam");

        // P5 (LSP/ISP): só o item físico implementa Emprestavel
        assertFalse(digital instanceof Emprestavel);
    }

    @Test
    void historico_nao_aceita_alteracao_por_fora() {
        item.emprestar(contato, hoje.plusDays(7));

        assertThrows(UnsupportedOperationException.class, () -> item.getHistorico().clear());
        assertEquals(1, item.getHistorico().size());
    }

    @Test
    void atualizarAtraso_com_prazo_vencido_avisa_que_mudou() {
        Emprestimo emprestimo = item.emprestar(contato, hoje.plusDays(7));
        ReflectionTestUtils.setField(emprestimo, "dataPrevistaDevolucao", hoje.minusDays(1));

        assertTrue(item.atualizarAtraso());
        assertEquals(StatusEmprestimo.ATRASADO, emprestimo.getStatus());
        assertFalse(item.atualizarAtraso()); // já estava atrasado: nada novo para salvar
    }

    @Test
    void atualizarAtraso_no_prazo_ou_sem_emprestimo_nao_muda() {
        assertFalse(item.atualizarAtraso());

        item.emprestar(contato, hoje.plusDays(7));

        assertFalse(item.atualizarAtraso());
    }
}
