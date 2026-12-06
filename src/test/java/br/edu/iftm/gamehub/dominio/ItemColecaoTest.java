package br.edu.iftm.gamehub.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ItemColecaoTest {

    private final Usuario usuario = new Usuario("Paulo", "paulo@email.com", "hash");
    private final Jogo jogo = new Jogo("Hades", "Roguelike", "Supergiant", "Supergiant");

    private ItemColecao itemComInicioEHoras() {
        ItemColecao item = new ItemDigital(usuario, jogo, Plataforma.PC_STEAM,
                StatusProgresso.JOGANDO, LocalDate.of(2026, 10, 1), "Steam");
        item.atualizarProgresso(StatusProgresso.JOGANDO, 10.0, null);
        return item;
    }

    @Test
    void zerar_grava_conclusao_e_soma_horas() {
        ItemColecao item = itemComInicioEHoras();

        item.atualizarProgresso(StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 10, 29));

        assertEquals(15.0, item.getHorasJogadas());
        assertEquals(LocalDate.of(2026, 10, 29), item.getDataConclusao());
        assertEquals(StatusProgresso.ZERADO, item.getStatusProgresso());
    }

    @Test
    void atualizar_jogo_ja_zerado_sem_data_mantem_conclusao() {
        ItemColecao item = itemComInicioEHoras();
        item.atualizarProgresso(StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 10, 29));

        item.atualizarProgresso(StatusProgresso.ZERADO, 2.0, null);

        assertEquals(LocalDate.of(2026, 10, 29), item.getDataConclusao());
        assertEquals(17.0, item.getHorasJogadas());
    }

    @Test
    void horas_negativas_falham_e_nada_muda() {
        ItemColecao item = itemComInicioEHoras();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.atualizarProgresso(StatusProgresso.ZERADO, -1.0, LocalDate.of(2026, 10, 29)));

        assertEquals("O tempo jogado deve ser igual ou superior a zero", erro.getMessage());
        assertEquals(StatusProgresso.JOGANDO, item.getStatusProgresso());
        assertEquals(10.0, item.getHorasJogadas());
        assertNull(item.getDataConclusao());
    }

    @Test
    void conclusao_antes_do_inicio_falha() {
        ItemColecao item = itemComInicioEHoras();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.atualizarProgresso(StatusProgresso.ZERADO, 5.0, LocalDate.of(2026, 9, 30)));

        assertEquals("A data de conclusão não pode ser anterior à data de início", erro.getMessage());
        assertEquals(StatusProgresso.JOGANDO, item.getStatusProgresso());
        assertEquals(10.0, item.getHorasJogadas());
    }

    @Test
    void pausar_deixa_conclusao_nula() {
        ItemColecao item = itemComInicioEHoras();
        item.atualizarProgresso(StatusProgresso.ZERADO, 0, LocalDate.of(2026, 10, 29));

        item.atualizarProgresso(StatusProgresso.PAUSADO, 0, null);

        assertNull(item.getDataConclusao());
    }

    @Test
    void jogando_sem_inicio_define_inicio() {
        ItemColecao item = new ItemDigital(usuario, jogo, Plataforma.PC_STEAM,
                StatusProgresso.QUERO_JOGAR, null, "Steam");

        item.atualizarProgresso(StatusProgresso.JOGANDO, 1.0, LocalDate.of(2026, 11, 2));

        assertEquals(LocalDate.of(2026, 11, 2), item.getDataInicio());
    }

    @Test
    void avaliar_cria_avaliacao() {
        ItemColecao item = itemComInicioEHoras();

        Avaliacao avaliacao = item.avaliar(9.5, "Excelente campanha");

        assertEquals(9.5, avaliacao.getNota());
        assertEquals("Excelente campanha", avaliacao.getResenha());
        assertSame(avaliacao, item.getAvaliacao());
    }

    @Test
    void avaliar_de_novo_atualiza_a_mesma() {
        ItemColecao item = itemComInicioEHoras();
        Avaliacao primeira = item.avaliar(9.5, "Excelente campanha");

        Avaliacao segunda = item.avaliar(7.0, "Cansou no fim");

        assertSame(primeira, segunda);
        assertEquals(7.0, item.getAvaliacao().getNota());
    }

    @Test
    void avaliar_com_nota_invalida_falha() {
        ItemColecao item = itemComInicioEHoras();

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> item.avaliar(11.0, "Nota alta demais"));

        assertEquals("Nota fora da faixa permitida", erro.getMessage());
        assertNull(item.getAvaliacao());
    }
}
