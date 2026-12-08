package br.edu.iftm.gamehub;

import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.repositorio.JogoRepositorio;
import br.edu.iftm.gamehub.repositorio.UsuarioRepositorio;
import br.edu.iftm.gamehub.servico.ServicoAutenticacao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

// Dados iniciais para a demonstração: usuários e jogos só com o banco vazio; capas a cada start, se faltarem
@Component
public class CargaInicial implements CommandLineRunner {

    private static final String EMAIL_ADMIN = "admin@gamehub.com";

    // Capas da demonstração: imagens públicas da loja Steam (o Zelda não está lá e fica com a capa reserva)
    private static final String STEAM = "https://cdn.cloudflare.steamstatic.com/steam/apps/";
    private static final Map<String, String> CAPAS = Map.of(
            "The Witcher 3: Wild Hunt", STEAM + "292030/library_600x900.jpg",
            "God of War", STEAM + "1593500/library_600x900.jpg",
            "Hades", STEAM + "1145360/library_600x900.jpg",
            "Celeste", STEAM + "504230/library_600x900.jpg",
            "Stardew Valley", STEAM + "413150/library_600x900.jpg",
            "Hollow Knight", STEAM + "367520/library_600x900.jpg",
            "Forza Horizon 5", STEAM + "1551360/library_600x900.jpg");

    private final ServicoAutenticacao servico;
    private final UsuarioRepositorio usuarios;
    private final JogoRepositorio jogos;
    // Segurança: em produção a senha do admin vem da variável ADMIN_SENHA (no computador local vale admin123)
    private final String senhaAdmin;

    public CargaInicial(ServicoAutenticacao servico, UsuarioRepositorio usuarios, JogoRepositorio jogos,
                        @Value("${gamehub.admin.senha}") String senhaAdmin) {
        this.servico = servico;
        this.usuarios = usuarios;
        this.jogos = jogos;
        this.senhaAdmin = senhaAdmin;
    }

    @Override
    public void run(String... args) {
        if (usuarios.buscarPorEmail(EMAIL_ADMIN).isEmpty()) {
            criarUsuarios();
            criarJogos();
        }
        completarCapas();
    }

    private void criarUsuarios() {
        Usuario admin = servico.cadastrar("Administrador", EMAIL_ADMIN, senhaAdmin);
        admin.tornarAdministrador();
        usuarios.salvar(admin);
        servico.cadastrar("Jogador", "jogador@gamehub.com", "jogador123");
    }

    private void criarJogos() {
        jogos.salvar(new Jogo("The Legend of Zelda: Breath of the Wild", "Aventura", "Nintendo", "Nintendo EPD"));
        jogos.salvar(new Jogo("The Witcher 3: Wild Hunt", "RPG", "CD Projekt", "CD Projekt RED"));
        jogos.salvar(new Jogo("God of War", "Ação", "Sony Interactive Entertainment", "Santa Monica Studio"));
        jogos.salvar(new Jogo("Hades", "Roguelike", "Supergiant Games", "Supergiant Games"));
        jogos.salvar(new Jogo("Celeste", "Plataforma", "Maddy Makes Games", "Maddy Makes Games"));
        jogos.salvar(new Jogo("Stardew Valley", "Simulação", "ConcernedApe", "ConcernedApe"));
        jogos.salvar(new Jogo("Hollow Knight", "Metroidvania", "Team Cherry", "Team Cherry"));
        jogos.salvar(new Jogo("Forza Horizon 5", "Corrida", "Xbox Game Studios", "Playground Games"));
    }

    // Bancos criados antes das capas existirem ganham as capas da demonstração; capa já escolhida fica como está
    private void completarCapas() {
        for (Jogo jogo : jogos.listarTodos()) {
            String capa = CAPAS.get(jogo.getTitulo());
            if (capa != null && !jogo.temCapa()) {
                jogo.definirCapa(capa);
                jogos.salvar(jogo);
            }
        }
    }
}
