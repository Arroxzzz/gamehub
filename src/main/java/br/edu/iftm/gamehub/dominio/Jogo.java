package br.edu.iftm.gamehub.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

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
    // Acréscimo ao diagrama: quem cadastrou um jogo que não achou no catálogo; sem dono, o jogo é do catálogo
    @ManyToOne
    private Usuario dono;

    protected Jogo() {
    }

    public Jogo(String titulo, String genero, String publicadora, String desenvolvedora) {
        atualizarDados(titulo, genero, publicadora, desenvolvedora);
    }

    public void atualizarDados(String titulo, String genero, String publicadora, String desenvolvedora) {
        validarTitulo(titulo);
        this.titulo = titulo.trim();
        this.genero = genero;
        this.publicadora = publicadora;
        this.desenvolvedora = desenvolvedora;
    }

    // Acréscimo ao diagrama: guarda o link da capa; texto em branco significa "sem capa"
    public void definirCapa(String urlCapa) {
        if (urlCapa == null || urlCapa.isBlank()) {
            this.urlCapa = null;
            return;
        }
        String link = urlCapa.trim();
        if (!link.startsWith("https://") && !link.startsWith("http://")) {
            throw new RegraNegocioException("O link da capa precisa começar com http:// ou https://");
        }
        this.urlCapa = link;
    }

    public boolean temCapa() {
        return urlCapa != null;
    }

    // Acréscimo ao diagrama: liga o jogo ao cadastro dele na IGDB
    public void definirIdExterno(Long idExterno) {
        this.idExterno = idExterno;
    }

    // Acréscimo ao diagrama: o jogo passa a ser só da estante de quem o cadastrou
    public void definirDono(Usuario dono) {
        this.dono = dono;
    }

    public boolean ehPessoal() {
        return dono != null;
    }

    // RN5: jogo do catálogo serve para todos; jogo pessoal, só para o dono
    public boolean podeSerUsadoPor(Long idUsuario) {
        return dono == null || dono.getId().equals(idUsuario);
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("Informe o título do jogo");
        }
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
