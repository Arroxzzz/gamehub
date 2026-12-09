package br.edu.iftm.gamehub.infraestrutura.catalogoexterno;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

// Busca jogos de todas as plataformas (PlayStation, Xbox, Nintendo, PC, retrô) na IGDB, a base de jogos da Twitch.
// As chaves vêm das variáveis IGDB_CLIENT_ID e IGDB_CLIENT_SECRET, nunca do código.
@Component
public class ClienteIgdb implements FonteCatalogoExterno {

    private static final String ENDERECO_TOKEN = "https://id.twitch.tv/oauth2/token";
    private static final String ENDERECO_JOGOS = "https://api.igdb.com/v4/games";
    private static final String CAMPOS = "name,first_release_date,cover.image_id,genres.name,platforms.abbreviation,"
            + "involved_companies.company.name,involved_companies.publisher,involved_companies.developer,"
            + "total_rating_count";
    // Só jogos de verdade: principal, remake, remaster, expansão completa e versão para outro console.
    // Ficam de fora edições especiais, coletâneas, DLCs e mods de fã.
    private static final String FILTRO = "game_type = (0,8,9,10,11) & version_parent = null";
    // A IGDB não ordena a busca por fama: pede 50, o leitor ordena e a tela mostra os 12 mais conhecidos
    private static final int LIMITE_BUSCA = 50;
    private static final int LIMITE_RESULTADOS = 12;
    // A IGDB entrega no máximo 500 jogos por consulta
    private static final int LIMITE_IGDB = 500;

    private final String clientId;
    private final String clientSecret;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final LeitorRespostaIgdb leitor = new LeitorRespostaIgdb();

    // O token de acesso vale por semanas: é guardado e só pedido de novo quando vence
    private String token;
    private Instant validadeToken = Instant.MIN;

    public ClienteIgdb(@Value("${gamehub.igdb.client-id}") String clientId,
                       @Value("${gamehub.igdb.client-secret}") String clientSecret) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Override
    public boolean estaDisponivel() {
        return !clientId.isBlank() && !clientSecret.isBlank();
    }

    @Override
    public List<JogoEncontrado> pesquisar(String titulo) {
        // Aspas e barras sairiam da busca e virariam comando na consulta da IGDB
        String termo = titulo.replace("\"", "").replace("\\", "").trim();
        List<JogoEncontrado> encontrados = consultar("search \"" + termo + "\"; fields " + CAMPOS
                + "; where " + FILTRO + "; limit " + LIMITE_BUSCA + ";");
        return encontrados.subList(0, Math.min(LIMITE_RESULTADOS, encontrados.size()));
    }

    @Override
    public JogoEncontrado buscarPorId(Long idExterno) {
        List<JogoEncontrado> encontrados = consultar("fields " + CAMPOS + "; where id = " + idExterno + ";");
        if (encontrados.isEmpty()) {
            throw new RegraNegocioException("Jogo não encontrado na IGDB");
        }
        return encontrados.get(0);
    }

    // Os mais avaliados pelo público da IGDB, só os que têm capa
    @Override
    public List<JogoEncontrado> listarPopulares(int quantidade) {
        return consultar("fields " + CAMPOS + "; where " + FILTRO + " & cover != null & total_rating_count > 0;"
                + " sort total_rating_count desc; limit " + Math.min(quantidade, LIMITE_IGDB) + ";");
    }

    private List<JogoEncontrado> consultar(String consulta) {
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create(ENDERECO_JOGOS))
                .timeout(Duration.ofSeconds(15))
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + tokenValido())
                .POST(HttpRequest.BodyPublishers.ofString(consulta))
                .build();
        return leitor.ler(enviar(requisicao));
    }

    private synchronized String tokenValido() {
        if (token == null || Instant.now().isAfter(validadeToken)) {
            String parametros = "client_id=" + codificar(clientId) + "&client_secret=" + codificar(clientSecret)
                    + "&grant_type=client_credentials";
            HttpRequest requisicao = HttpRequest.newBuilder(URI.create(ENDERECO_TOKEN + "?" + parametros))
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            JsonNode resposta = mapper.readTree(enviar(requisicao));
            token = resposta.path("access_token").asString();
            // Pede um token novo um minuto antes de o atual vencer
            validadeToken = Instant.now().plusSeconds(resposta.path("expires_in").asLong() - 60);
        }
        return token;
    }

    private String enviar(HttpRequest requisicao) {
        try {
            HttpResponse<String> resposta = http.send(requisicao, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() != 200) {
                throw new RegraNegocioException("A IGDB recusou a busca (código " + resposta.statusCode() + ")");
            }
            return resposta.body();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new RegraNegocioException("Não foi possível falar com a IGDB agora. Tente de novo mais tarde");
        }
    }

    private String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }
}
