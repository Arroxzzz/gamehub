package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Jogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String genero;
    private String publicadora;
    private String desenvolvedora;
    // Acréscimo ao diagrama: link da imagem da capa (opcional; sem ela a tela mostra uma capa reserva)
    private String urlCapa;
    // Acréscimo ao diagrama: número do jogo na IGDB, para o mesmo jogo não entrar duas vezes no catálogo
    @Column(unique = true)
    private Long idExterno;

    protected Jogo() {
    }

    public Jogo(String titulo, String genero, String publicadora, String desenvolvedora) {
        atualizarDados(titulo, genero, publicadora, desenvolvedora);
    }

    public void atualizarDados(String titulo, String genero, String publicadora, String desenvolvedora) {
        this.titulo = titulo;
        this.genero = genero;
        this.publicadora = publicadora;
        this.desenvolvedora = desenvolvedora;
    }

    // Acréscimo ao diagrama: guarda o link da capa; texto em branco significa "sem capa"
    public void definirCapa(String urlCapa) {
        this.urlCapa = urlCapa == null || urlCapa.isBlank() ? null : urlCapa.trim();
    }

    public boolean temCapa() {
        return urlCapa != null;
    }

    // Acréscimo ao diagrama: liga o jogo ao cadastro dele na IGDB
    public void definirIdExterno(Long idExterno) {
        this.idExterno = idExterno;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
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

    public Long getIdExterno() {
        return idExterno;
    }
}
