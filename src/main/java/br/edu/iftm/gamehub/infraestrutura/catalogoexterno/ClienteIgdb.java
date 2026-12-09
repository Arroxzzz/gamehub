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
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Busca jogos de todas as plataformas (PlayStation, Xbox, Nintendo, PC, retrô) na IGDB, a base de jogos da Twitch.
// As chaves vêm das variáveis IGDB_CLIENT_ID e IGDB_CLIENT_SECRET, nunca do código.
@Component
public class ClienteIgdb implements FonteCatalogoExterno {

    private static final String ENDERECO_TOKEN = "https://id.twitch.tv/oauth2/token";
    private static final String ENDERECO_JOGOS = "https://api.igdb.com/v4/games";
    private static final String ENDERECO_CAPA = "https://images.igdb.com/igdb/image/upload/t_cover_big_2x/";
    private static final String CAMPOS = "name,first_release_date,cover.image_id,genres.name,platforms.abbreviation,"
            + "involved_companies.company.name,involved_companies.publisher,involved_companies.developer,"
            + "total_rating_count";
    // Só jogos de verdade: principal, remake, remaster, expansão completa e versão para outro console.
    // Ficam de fora edições especiais, coletâneas, DLCs e mods de fã.
    private static final String FILTRO = "game_type = (0,8,9,10,11) & version_parent = null";
    // A IGDB não ordena a busca por fama: pede 50, ordena aqui e mostra os 12 mais conhecidos
    private static final int LIMITE_BUSCA = 50;
    private static final int LIMITE_RESULTADOS = 12;
    private static final String NAO_INFORMADO = "Não informado";

    private final String clientId;
    private final String clientSecret;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final JsonMapper mapper = JsonMapper.builder().build();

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
        String consulta = "search \"" + termo + "\"; fields " + CAMPOS + "; where " + FILTRO
                + "; limit " + LIMITE_BUSCA + ";";
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create(ENDERECO_JOGOS))
                .timeout(Duration.ofSeconds(10))
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + tokenValido())
                .POST(HttpRequest.BodyPublishers.ofString(consulta))
                .build();
        return converter(enviar(requisicao));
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
            throw new RegraNegocioException("Não foi possível falar com a IGDB agora. Tente de novo ou cadastre à mão");
        }
    }

    // Transforma a resposta da IGDB (uma lista em JSON) nos resultados que a tela mostra
    List<JogoEncontrado> converter(String json) {
        List<JsonNode> jogos = new ArrayList<>();
        for (JsonNode jogo : mapper.readTree(json)) {
            jogos.add(jogo);
        }
        // Mais avaliado primeiro: o original famoso aparece antes dos relançamentos e dos jogos obscuros
        jogos.sort(Comparator.comparingLong((JsonNode jogo) -> jogo.path("total_rating_count").asLong()).reversed());
        List<JogoEncontrado> encontrados = new ArrayList<>();
        for (JsonNode jogo : jogos.subList(0, Math.min(LIMITE_RESULTADOS, jogos.size()))) {
            encontrados.add(new JogoEncontrado(
                    jogo.path("name").asString(),
                    lerAno(jogo),
                    lerPlataformas(jogo),
                    lerGenero(jogo),
                    lerEmpresa(jogo, "publisher"),
                    lerEmpresa(jogo, "developer"),
                    lerCapa(jogo)));
        }
        return encontrados;
    }

    // A data vem em segundos desde 1970
    private String lerAno(JsonNode jogo) {
        if (!jogo.has("first_release_date")) {
            return "";
        }
        long segundos = jogo.path("first_release_date").asLong();
        return String.valueOf(Instant.ofEpochSecond(segundos).atZone(ZoneOffset.UTC).getYear());
    }

    private String lerPlataformas(JsonNode jogo) {
        List<String> siglas = new ArrayList<>();
        for (JsonNode plataforma : jogo.path("platforms")) {
            siglas.add(plataforma.path("abbreviation").asString());
        }
        return String.join(", ", siglas);
    }

    // O Jogo guarda um gênero só: fica o primeiro da lista
    private String lerGenero(JsonNode jogo) {
        for (JsonNode genero : jogo.path("genres")) {
            return genero.path("name").asString();
        }
        return NAO_INFORMADO;
    }

    // Cada empresa do jogo diz se foi publicadora, desenvolvedora ou as duas coisas
    private String lerEmpresa(JsonNode jogo, String papel) {
        for (JsonNode empresa : jogo.path("involved_companies")) {
            if (empresa.path(papel).asBoolean()) {
                return empresa.path("company").path("name").asString();
            }
        }
        return NAO_INFORMADO;
    }

    private String lerCapa(JsonNode jogo) {
        JsonNode capa = jogo.path("cover").path("image_id");
        if (capa.isMissingNode()) {
            return null;
        }
        return ENDERECO_CAPA + capa.asString() + ".jpg";
    }

    private String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }
}
