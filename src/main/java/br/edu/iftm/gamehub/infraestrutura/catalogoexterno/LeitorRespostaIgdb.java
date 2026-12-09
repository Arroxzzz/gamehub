package br.edu.iftm.gamehub.infraestrutura.catalogoexterno;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

// SRP: só lê a resposta da IGDB (uma lista em JSON) e monta os JogoEncontrado; quem fala com a internet é o ClienteIgdb
public class LeitorRespostaIgdb {

    private static final String ENDERECO_CAPA = "https://images.igdb.com/igdb/image/upload/t_cover_big_2x/";
    private static final String NAO_INFORMADO = "Não informado";

    // Os gêneros da IGDB vêm em inglês; os que não estão aqui ficam como vieram
    private static final Map<String, String> GENEROS = Map.ofEntries(
            Map.entry("Adventure", "Aventura"),
            Map.entry("Fighting", "Luta"),
            Map.entry("Shooter", "Tiro"),
            Map.entry("Music", "Música"),
            Map.entry("Platform", "Plataforma"),
            Map.entry("Puzzle", "Quebra-cabeça"),
            Map.entry("Racing", "Corrida"),
            Map.entry("Real Time Strategy (RTS)", "Estratégia em tempo real"),
            Map.entry("Role-playing (RPG)", "RPG"),
            Map.entry("Simulator", "Simulação"),
            Map.entry("Sport", "Esporte"),
            Map.entry("Strategy", "Estratégia"),
            Map.entry("Turn-based strategy (TBS)", "Estratégia por turnos"),
            Map.entry("Tactical", "Tático"),
            Map.entry("Hack and slash/Beat 'em up", "Hack and slash"),
            Map.entry("Quiz/Trivia", "Quiz"),
            Map.entry("Card & Board Game", "Cartas e tabuleiro"));

    private final JsonMapper mapper = JsonMapper.builder().build();

    // Mais avaliado primeiro: o original famoso aparece antes dos relançamentos e dos jogos obscuros
    public List<JogoEncontrado> ler(String json) {
        List<JsonNode> jogos = new ArrayList<>();
        for (JsonNode jogo : mapper.readTree(json)) {
            jogos.add(jogo);
        }
        jogos.sort(Comparator.comparingLong((JsonNode jogo) -> jogo.path("total_rating_count").asLong()).reversed());
        List<JogoEncontrado> encontrados = new ArrayList<>();
        for (JsonNode jogo : jogos) {
            encontrados.add(lerJogo(jogo));
        }
        return encontrados;
    }

    private JogoEncontrado lerJogo(JsonNode jogo) {
        return new JogoEncontrado(
                jogo.path("id").asLong(),
                jogo.path("name").asString(),
                lerAno(jogo),
                lerPlataformas(jogo),
                lerGenero(jogo),
                lerEmpresa(jogo, "publisher"),
                lerEmpresa(jogo, "developer"),
                lerCapa(jogo));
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

    // O Jogo guarda um gênero só: fica o primeiro da lista, traduzido
    private String lerGenero(JsonNode jogo) {
        for (JsonNode genero : jogo.path("genres")) {
            String nome = genero.path("name").asString();
            return GENEROS.getOrDefault(nome, nome);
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
}
