package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Contato;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.repositorio.ContatoRepositorio;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import br.edu.iftm.gamehub.repositorio.JogoRepositorio;
import br.edu.iftm.gamehub.repositorio.UsuarioRepositorio;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class RepositoriosJpaTest {

    @Autowired
    private ItemColecaoRepositorio itens;
    @Autowired
    private UsuarioRepositorio usuarios;
    @Autowired
    private ContatoRepositorio contatos;
    @Autowired
    private JogoRepositorio jogos;
    @Autowired
    private EntityManager entityManager;

    private Usuario novoUsuario() {
        Usuario usuario = new Usuario("Ana", "ana" + System.nanoTime() + "@teste.com", "hash");
        usuarios.salvar(usuario);
        return usuario;
    }

    private Jogo novoJogo(String titulo) {
        Jogo jogo = new Jogo(titulo, "Aventura", "Pub", "Dev");
        jogos.salvar(jogo);
        return jogo;
    }

    @Test
    void salva_e_lista_itens_do_usuario_com_heranca() {
        Usuario usuario = novoUsuario();
        Jogo zelda = novoJogo("Zelda");
        Jogo celeste = novoJogo("Celeste");
        itens.salvar(new ItemFisico(usuario, zelda, Plataforma.NINTENDO_SWITCH, StatusProgresso.JOGANDO, null));
        itens.salvar(new ItemDigital(usuario, celeste, Plataforma.PC_STEAM, StatusProgresso.QUERO_JOGAR, null, "Steam"));

        List<ItemColecao> lista = itens.listarDoUsuario(usuario.getId(), FiltroColecao.vazio());

        assertEquals(2, lista.size());
        assertInstanceOf(ItemDigital.class, lista.get(0));
        assertEquals("Celeste", lista.get(0).getJogo().getTitulo());
        assertInstanceOf(ItemFisico.class, lista.get(1));
    }

    @Test
    void emprestimo_e_avaliacao_sao_salvos_em_cascata() {
        Usuario usuario = novoUsuario();
        Jogo jogo = novoJogo("Zelda");
        Contato contato = new Contato("Beto", "9999");
        contatos.salvar(contato);
        ItemFisico item = new ItemFisico(usuario, jogo, Plataforma.NINTENDO_SWITCH, StatusProgresso.JOGANDO, null);
        item.emprestar(contato, LocalDate.now().plusDays(7));
        item.avaliar(9.5, "Excelente");
        itens.salvar(item);
        entityManager.flush();
        entityManager.clear();

        ItemFisico salvo = (ItemFisico) itens.buscar(item.getId()).orElseThrow();

        assertEquals(1, salvo.getHistorico().size());
        assertEquals(9.5, salvo.getAvaliacao().getNota());
    }

    @Test
    void existeItem_respeita_tipo_midia() {
        Usuario usuario = novoUsuario();
        Jogo jogo = novoJogo("Zelda");
        itens.salvar(new ItemFisico(usuario, jogo, Plataforma.NINTENDO_SWITCH, StatusProgresso.JOGANDO, null));

        assertTrue(itens.existeItem(usuario.getId(), jogo.getId(), Plataforma.NINTENDO_SWITCH, "FISICA"));
        assertFalse(itens.existeItem(usuario.getId(), jogo.getId(), Plataforma.NINTENDO_SWITCH, "DIGITAL"));
    }

    @Test
    void buscarPorTitulo_ignora_maiusculas() {
        novoJogo("The Legend of Zelda");

        List<Jogo> encontrados = jogos.buscarPorTitulo("zelda");

        assertTrue(encontrados.stream().anyMatch(j -> j.getTitulo().equals("The Legend of Zelda")));
    }

    @Test
    void consultas_do_catalogo_deixam_o_jogo_pessoal_de_fora() {
        long antes = jogos.contar();
        Jogo pessoal = new Jogo("Jogo Pessoal Raro", "Aventura", "Pub", "Dev");
        pessoal.definirDono(novoUsuario());
        jogos.salvar(pessoal);

        assertTrue(jogos.buscarPorTitulo("Pessoal Raro").isEmpty());
        assertFalse(jogos.listarTodos().contains(pessoal));
        assertEquals(antes, jogos.contar());
        assertTrue(jogos.buscar(pessoal.getId()).isPresent()); // a estante do dono ainda o encontra
    }

    @Test
    void banco_aceita_as_plataformas_novas() {
        Usuario usuario = novoUsuario();
        Jogo jogo = novoJogo("Bloodborne");
        itens.salvar(new ItemFisico(usuario, jogo, Plataforma.PLAYSTATION_4, StatusProgresso.ZERADO, null));
        itens.salvar(new ItemFisico(usuario, jogo, Plataforma.XBOX_360, StatusProgresso.JOGANDO, null));
        entityManager.flush(); // envia ao banco agora: a trava antiga recusaria PLAYSTATION_4

        assertTrue(itens.existeItem(usuario.getId(), jogo.getId(), Plataforma.PLAYSTATION_4, "FISICA"));
    }
}
