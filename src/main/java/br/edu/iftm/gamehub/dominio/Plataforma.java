package br.edu.iftm.gamehub.dominio;

public enum Plataforma {
    PLAYSTATION_5("PlayStation 5"),
    XBOX_SERIES("Xbox Series"),
    NINTENDO_SWITCH("Nintendo Switch"),
    PC_STEAM("PC (Steam)"),
    PC_EPIC("PC (Epic)"),
    RETRO("Retrô");

    private final String rotulo;

    Plataforma(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
