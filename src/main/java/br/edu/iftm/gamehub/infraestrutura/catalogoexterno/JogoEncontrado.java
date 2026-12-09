package br.edu.iftm.gamehub.infraestrutura.catalogoexterno;

// Acréscimo ao diagrama: um resultado da busca externa, ainda fora do catálogo.
// Ano e plataformas só ajudam o administrador a escolher a versão certa; o Jogo não os guarda.
public class JogoEncontrado {

    private final String titulo;
    private final String ano;
    private final String plataformas;
    private final String genero;
    private final String publicadora;
    private final String desenvolvedora;
    private final String urlCapa;

    public JogoEncontrado(String titulo, String ano, String plataformas, String genero,
                          String publicadora, String desenvolvedora, String urlCapa) {
        this.titulo = titulo;
        this.ano = ano;
        this.plataformas = plataformas;
        this.genero = genero;
        this.publicadora = publicadora;
        this.desenvolvedora = desenvolvedora;
        this.urlCapa = urlCapa;
    }

    // Mesmo nome do Jogo: a tela usa o mesmo fragmento de capa para os dois
    public boolean temCapa() {
        return urlCapa != null;
    }

    // Ano e plataformas numa linha só, sem "·" sobrando quando falta um dos dois
    public String getResumo() {
        if (ano.isEmpty()) {
            return plataformas;
        }
        if (plataformas.isEmpty()) {
            return ano;
        }
        return ano + " · " + plataformas;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAno() {
        return ano;
    }

    public String getPlataformas() {
        return plataformas;
    }

    public String getGenero() {
        return genero;
    }

    public String getPublicadora() {
        return publicadora;
    }

    public String getDesenvolvedora() {
        return desenvolvedora;
    }

    public String getUrlCapa() {
        return urlCapa;
    }
}
