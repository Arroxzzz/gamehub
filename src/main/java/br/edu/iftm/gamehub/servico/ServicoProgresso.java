package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

// Cada caso de uso roda em uma transação
// SRP: o serviço só orquestra (buscar, chamar o domínio, salvar); as regras estão no ItemColecao
@Service
@Transactional
public class ServicoProgresso {

    private final ItemColecaoRepositorio itens;

    public ServicoProgresso(ItemColecaoRepositorio itens) {
        this.itens = itens;
    }

    // UC04
    public void atualizar(Long idItem, StatusProgresso status, double horas, LocalDate data) {
        ItemColecao item = buscarItem(idItem);
        item.atualizarProgresso(status, horas, data);
        itens.salvar(item);
    }

    public void avaliar(Long idItem, double nota, String resenha) {
        ItemColecao item = buscarItem(idItem);
        item.avaliar(nota, resenha);
        itens.salvar(item);
    }

    // Acréscimo ao diagrama: contador "Jogar agora"; ao parar, o tempo é somado às horas (UC04)
    public void jogarAgora(Long idItem) {
        ItemColecao item = buscarItem(idItem);
        verificarOutroJogoLigado(item);
        item.iniciarSessao(Instant.now());
        itens.salvar(item);
    }

    // Um jogo por vez, como num console
    private void verificarOutroJogoLigado(ItemColecao item) {
        ItemColecao ligado = jogandoAgora(item.getUsuario().getId());
        if (ligado != null && !ligado.getId().equals(item.getId())) {
            throw new RegraNegocioException(
                    "Você já está jogando " + ligado.getJogo().getTitulo() + ": pare aquele contador antes");
        }
    }

    public double pararDeJogar(Long idItem) {
        ItemColecao item = buscarItem(idItem);
        double horas = item.encerrarSessao(Instant.now());
        itens.salvar(item);
        return horas;
    }

    public void descartarSessao(Long idItem) {
        ItemColecao item = buscarItem(idItem);
        item.descartarSessao();
        itens.salvar(item);
    }

    // O menu mostra este jogo; nulo quando não há contador ligado
    public ItemColecao jogandoAgora(Long idUsuario) {
        return itens.buscarSessaoAtiva(idUsuario).orElse(null);
    }

    private ItemColecao buscarItem(Long idItem) {
        return itens.buscar(idItem)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado"));
    }
}
