package br.edu.iftm.gamehub.infraestrutura.catalogoexterno;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

// Testa só a leitura da resposta da IGDB, sem ir à internet
class LeitorRespostaIgdbTest {

    private final LeitorRespostaIgdb leitor = new LeitorRespostaIgdb();

    @Test
    void converte_jogo_completo() {
        String json = """
                [{"id": 14593, "name": "Hollow Knight",
                  "first_release_date": 1488499200,
                  "cover": {"image_id": "co93cr"},
                  "genres": [{"name": "Platform"}, {"name": "Adventure"}],
                  "platforms": [{"abbreviation": "PC"}, {"abbreviation": "Switch"}],
                  "involved_companies": [
                    {"company": {"name": "Team Cherry"}, "publisher": true, "developer": true}]}]
                """;

        List<JogoEncontrado> encontrados = leitor.ler(json);

        assertEquals(1, encontrados.size());
        JogoEncontrado jogo = encontrados.get(0);
        assertEquals(14593L, jogo.getIdExterno());
        assertEquals("Hollow Knight", jogo.getTitulo());
        assertEquals("2017", jogo.getAno());
        assertEquals("PC, Switch", jogo.getPlataformas());
        assertEquals("2017 · PC, Switch", jogo.getResumo());
        assertEquals("Plataforma", jogo.getGenero()); // traduzido do inglês
        assertEquals("Team Cherry", jogo.getPublicadora());
        assertEquals("Team Cherry", jogo.getDesenvolvedora());
        assertEquals("https://images.igdb.com/igdb/image/upload/t_cover_big_2x/co93cr.jpg", jogo.getUrlCapa());
    }

    @Test
    void publicadora_e_desenvolvedora_diferentes() {
        String json = """
                [{"name": "God of War",
                  "involved_companies": [
                    {"company": {"name": "Santa Monica Studio"}, "publisher": false, "developer": true},
                    {"company": {"name": "Sony Interactive Entertainment"}, "publisher": true, "developer": false}]}]
                """;

        JogoEncontrado jogo = leitor.ler(json).get(0);

        assertEquals("Sony Interactive Entertainment", jogo.getPublicadora());
        assertEquals("Santa Monica Studio", jogo.getDesenvolvedora());
    }

    @Test
    void jogo_antigo_sem_dados_fica_com_padroes() {
        List<JogoEncontrado> encontrados = leitor.ler("[{\"name\": \"Pong\"}]");

        JogoEncontrado jogo = encontrados.get(0);
        assertEquals("", jogo.getAno());
        assertEquals("", jogo.getPlataformas());
        assertEquals("", jogo.getResumo());
        assertEquals("Não informado", jogo.getGenero());
        assertEquals("Não informado", jogo.getPublicadora());
        assertNull(jogo.getUrlCapa());
        assertFalse(jogo.temCapa());
    }

    @Test
    void mais_avaliado_aparece_primeiro() {
        String json = """
                [{"name": "Super Mario World (GBA)", "total_rating_count": 7},
                 {"name": "Super Mario World", "total_rating_count": 2073},
                 {"name": "Super Mario World (fã)"}]
                """;

        List<JogoEncontrado> encontrados = leitor.ler(json);

        assertEquals("Super Mario World", encontrados.get(0).getTitulo());
        assertEquals("Super Mario World (GBA)", encontrados.get(1).getTitulo());
        assertEquals("Super Mario World (fã)", encontrados.get(2).getTitulo());
    }

    @Test
    void genero_sem_traducao_fica_como_veio() {
        JogoEncontrado jogo = leitor.ler("[{\"name\": \"Hades\", \"genres\": [{\"name\": \"Indie\"}]}]").get(0);

        assertEquals("Indie", jogo.getGenero());
    }
}
