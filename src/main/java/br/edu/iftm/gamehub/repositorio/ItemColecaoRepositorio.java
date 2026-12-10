package br.edu.iftm.gamehub.repositorio;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;

import java.util.List;
import java.util.Optional;

// DIP: o serviço depende desta interface, não do Spring Data
public interface ItemColecaoRepositorio {

    Optional<ItemColecao> buscar(Long id);

    void salvar(ItemColecao item);

    // Acréscimo ao diagrama: o jogador tira o jogo da estante
    void remover(ItemColecao item);

    List<ItemColecao> listarDoUsuario(Long idUsuario, FiltroColecao filtro);

    // Acréscimo ao diagrama: verificar a RN4 (jogo repetido na mesma plataforma e mídia)
    boolean existeItem(Long idUsuario, Long idJogo, Plataforma plataforma, String tipoMidia);

    // Acréscimo ao diagrama: o jogo com o contador ligado (um por vez)
    Optional<ItemColecao> buscarSessaoAtiva(Long idUsuario);

    // Acréscimo ao diagrama: o UC13 não remove jogo que está em alguma coleção
    boolean existeItemDoJogo(Long idJogo);
}
