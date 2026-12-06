package br.edu.iftm.gamehub.dominio;

public enum StatusProgresso {
    QUERO_JOGAR("Quero jogar", false),
    JOGANDO("Jogando", false),
    ZERADO("Zerado", true),
    PLATINADO("Platinado", true),
    PAUSADO("Pausado", false),
    ABANDONADO("Abandonado", false);

    private final String rotulo;
    private final boolean conclusao;

    StatusProgresso(String rotulo, boolean conclusao) {
        this.rotulo = rotulo;
        this.conclusao = conclusao;
    }

    public String getRotulo() {
        return rotulo;
    }

    // Quem sabe se o status encerra o jogo é o próprio status (GRASP Especialista)
    public boolean ehConclusao() {
        return conclusao;
    }
}
