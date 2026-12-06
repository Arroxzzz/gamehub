package br.edu.iftm.gamehub.infraestrutura.seguranca;

// DIP: o serviço de autenticação depende desta interface, não do algoritmo
public interface CodificadorSenha {

    String codificar(String senha);

    boolean confere(String senha, String hash);
}
