package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.falso.ItemColecaoRepositorioFalso;
import br.edu.iftm.gamehub.falso.JogoRepositorioFalso;
import br.edu.iftm.gamehub.falso.UsuarioRepositorioFalso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServicoEstatisticasTest {

    private ItemColecaoRepositorioFalso itens;
    private ServicoEstatisticas servico;
    private Usuario usuario;
    private Jogo jogo;

    @BeforeEach
    void preparar() {
        itens = new ItemColecaoRepositorioFalso();
        servico = new ServicoEstatisticas(itens);
        UsuarioRepositorioFalso usuarios = new UsuarioRepositorioFalso();
        usuario = new Usuario("Ana", "ana@email.com", "hash");
        usuarios.salvar(usuario);
        JogoRepositorioFalso jogos = new JogoRepositorioFalso();
        jogo = new Jogo("Zelda", "Aventura", "Nintendo", "Nintendo");
        jogos.salvar(jogo);
    }

    private ItemDigital novoItem(Plataforma plataforma, StatusProgresso status, double horas) {
        ItemDigital item = new ItemDigital(usuario, jogo, plataforma,
                StatusProgresso.QUERO_JOGAR, null, "Steam");
        item.atualizarProgresso(status, horas, null);
        itens.salvar(item);
        return item;
    }

    @Test
    void gerar_colecaoVazia_retornaZeros() {
        Estatisticas e = servico.gerar(usuario.getId());

        assertEquals(0, e.getTotalItens());
        assertEquals(0.0, e.getPercentualConcluido());
        assertEquals(0.0, e.getMediaNotas());
        assertEquals(0.0, e.getHorasTotais());
        assertTrue(e.getQuantidadePorPlataforma().isEmpty());
        assertTrue(e.getQuantidadePorStatus().isEmpty());
    }

    @Test
    void percentual_conta_so_zerado_e_platinado() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.PLATINADO, 0);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 0);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ABANDONADO, 0);

        assertEquals(50.0, servico.gerar(usuario.getId()).getPercentualConcluido());
    }

    @Test
    void media_ignora_itens_sem_avaliacao() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0).avaliar(8, "");
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 0).avaliar(10, "");
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 0);

        assertEquals(9.0, servico.gerar(usuario.getId()).getMediaNotas());
    }

    @Test
    void horas_e_contagens() {
        novoItem(Plataforma.PC_STEAM, StatusProgresso.JOGANDO, 10);
        novoItem(Plataforma.PC_STEAM, StatusProgresso.ZERADO, 5.5);
        novoItem(Plataforma.RETRO, StatusProgresso.JOGANDO, 2);

        Estatisticas e = servico.gerar(usuario.getId());

        assertEquals(3, e.getTotalItens());
        assertEquals(17.5, e.getHorasTotais());
        assertEquals(2L, e.getQuantidadePorPlataforma().get(Plataforma.PC_STEAM));
        assertEquals(1L, e.getQuantidadePorPlataforma().get(Plataforma.RETRO));
        assertEquals(2L, e.getQuantidadePorStatus().get(StatusProgresso.JOGANDO));
        assertEquals(1L, e.getQuantidadePorStatus().get(StatusProgresso.ZERADO));
        assertEquals(2, e.getQuantidadePorPlataforma().size());
    }
}
