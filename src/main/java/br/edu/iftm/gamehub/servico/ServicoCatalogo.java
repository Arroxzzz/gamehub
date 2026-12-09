package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.infraestrutura.catalogoexterno.JogoEncontrado;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import br.edu.iftm.gamehub.repositorio.JogoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// Acréscimo ao diagrama: serviço do catálogo (UC02, UC11–UC13)
// Cada caso de uso roda em uma transação
@Service
@Transactional
public class ServicoCatalogo {

    private static final int TAMANHO_PAGINA = 48;

    private final JogoRepositorio jogos;
    private final ItemColecaoRepositorio itens;

    public ServicoCatalogo(JogoRepositorio jogos, ItemColecaoRepositorio itens) {
        this.jogos = jogos;
        this.itens = itens;
    }

    // Acréscimo ao diagrama: com o catálogo grande, a lista sem busca vem em páginas
    public List<Jogo> listarPagina(int pagina) {
        return jogos.listarPagina(pagina, TAMANHO_PAGINA);
    }

    public int contarPaginas() {
        return (int) Math.ceil(jogos.contar() / (double) TAMANHO_PAGINA);
    }

    public long contarJogos() {
        return jogos.contar();
    }

    public List<Jogo> pesquisar(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return jogos.listarTodos();
        }
        return jogos.buscarPorTitulo(titulo.trim());
    }

    public Jogo buscar(Long id) {
        return jogos.buscar(id)
                .orElseThrow(() -> new RegraNegocioException("Jogo não encontrado no catálogo"));
    }

    public Jogo cadastrar(String titulo, String genero, String publicadora, String desenvolvedora,
                          String urlCapa) {
        validarTitulo(titulo);
        validarCapa(urlCapa);
        Jogo jogo = new Jogo(titulo, genero, publicadora, desenvolvedora);
        jogo.definirCapa(urlCapa);
        jogos.salvar(jogo);
        return jogo;
    }

    public void editar(Long id, String titulo, String genero, String publicadora, String desenvolvedora,
                       String urlCapa) {
        validarTitulo(titulo);
        validarCapa(urlCapa);
        Jogo jogo = buscar(id);
        jogo.atualizarDados(titulo, genero, publicadora, desenvolvedora);
        jogo.definirCapa(urlCapa);
        jogos.salvar(jogo);
    }

    // Acréscimo ao diagrama: traz um jogo da IGDB para o catálogo, sem repetir.
    // Se ele já veio antes, devolve o mesmo; senão cadastra com capa (GRASP Criador: o serviço tem os dados).
    public Jogo importar(JogoEncontrado encontrado) {
        return jogos.buscarPorIdExterno(encontrado.getIdExterno())
                .orElseGet(() -> cadastrarDaIgdb(encontrado));
    }

    // Acréscimo ao diagrama: na busca, só interessam os jogos da IGDB que ainda não estão no catálogo
    public List<JogoEncontrado> separarNovos(List<JogoEncontrado> encontrados) {
        return encontrados.stream()
                .filter(encontrado -> jogos.buscarPorIdExterno(encontrado.getIdExterno()).isEmpty())
                .toList();
    }

    public void remover(Long id) {
        Jogo jogo = buscar(id);
        if (itens.existeItemDoJogo(id)) {
            throw new RegraNegocioException(
                    "Este jogo está na coleção de algum jogador e não pode ser removido"); // UC13
        }
        jogos.remover(jogo);
    }

    private Jogo cadastrarDaIgdb(JogoEncontrado encontrado) {
        // Jogo cadastrado à mão com o mesmo título ganha o vínculo, em vez de virar um repetido
        Jogo jogo = mesmoTituloSemVinculo(encontrado.getTitulo())
                .orElseGet(() -> new Jogo(encontrado.getTitulo(), encontrado.getGenero(),
                        encontrado.getPublicadora(), encontrado.getDesenvolvedora()));
        jogo.definirIdExterno(encontrado.getIdExterno());
        if (!jogo.temCapa()) {
            jogo.definirCapa(encontrado.getUrlCapa());
        }
        jogos.salvar(jogo);
        return jogo;
    }

    private Optional<Jogo> mesmoTituloSemVinculo(String titulo) {
        return jogos.buscarPorTitulo(titulo).stream()
                .filter(jogo -> jogo.getIdExterno() == null && jogo.getTitulo().equalsIgnoreCase(titulo))
                .findFirst();
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("Informe o título do jogo");
        }
    }

    // A capa é opcional; quando vier, precisa ser um endereço de imagem na internet
    private void validarCapa(String urlCapa) {
        if (urlCapa == null || urlCapa.isBlank()) {
            return;
        }
        String link = urlCapa.trim();
        if (!link.startsWith("https://") && !link.startsWith("http://")) {
            throw new RegraNegocioException("O link da capa precisa começar com http:// ou https://");
        }
    }
}
