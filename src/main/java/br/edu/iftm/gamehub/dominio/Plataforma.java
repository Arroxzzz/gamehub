package br.edu.iftm.gamehub.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Cada plataforma tem o nome que aparece na tela e a família, que agrupa a lista de escolha
public enum Plataforma {
    PLAYSTATION_5("PlayStation 5", "PlayStation"),
    PLAYSTATION_4("PlayStation 4", "PlayStation"),
    PLAYSTATION_3("PlayStation 3", "PlayStation"),
    PLAYSTATION_2("PlayStation 2", "PlayStation"),
    PLAYSTATION_1("PlayStation 1", "PlayStation"),
    PS_VITA("PS Vita", "PlayStation"),
    PSP("PSP", "PlayStation"),
    XBOX_SERIES("Xbox Series X|S", "Xbox"),
    XBOX_ONE("Xbox One", "Xbox"),
    XBOX_360("Xbox 360", "Xbox"),
    XBOX_CLASSICO("Xbox (clássico)", "Xbox"),
    NINTENDO_SWITCH_2("Nintendo Switch 2", "Nintendo"),
    NINTENDO_SWITCH("Nintendo Switch", "Nintendo"),
    WII_U("Wii U", "Nintendo"),
    WII("Wii", "Nintendo"),
    NINTENDO_3DS("Nintendo 3DS", "Nintendo"),
    NINTENDO_DS("Nintendo DS", "Nintendo"),
    GAMECUBE("GameCube", "Nintendo"),
    NINTENDO_64("Nintendo 64", "Nintendo"),
    PC_STEAM("PC (Steam)", "PC"),
    PC_EPIC("PC (Epic)", "PC"),
    PC_OUTRA_LOJA("PC (outra loja)", "PC"),
    RETRO("Retrô", "Outras");

    private final String rotulo;
    private final String familia;

    Plataforma(String rotulo, String familia) {
        this.rotulo = rotulo;
        this.familia = familia;
    }

    // Para as telas: PlayStation, Xbox, Nintendo, PC e Outras, cada uma com as suas plataformas, na ordem acima
    public static Map<String, List<Plataforma>> agruparPorFamilia() {
        Map<String, List<Plataforma>> grupos = new LinkedHashMap<>();
        for (Plataforma plataforma : values()) {
            grupos.computeIfAbsent(plataforma.familia, familia -> new ArrayList<>()).add(plataforma);
        }
        return grupos;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getFamilia() {
        return familia;
    }
}
