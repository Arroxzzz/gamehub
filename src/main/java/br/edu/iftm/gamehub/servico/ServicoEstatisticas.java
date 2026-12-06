package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Cada caso de uso roda em uma transação
@Service
@Transactional
public class ServicoEstatisticas {

    private final ItemColecaoRepositorio itens;

    public ServicoEstatisticas(ItemColecaoRepositorio itens) {
        this.itens = itens;
    }

    public Estatisticas gerar(Long idUsuario) {
        List<ItemColecao> colecao = itens.listarDoUsuario(idUsuario, FiltroColecao.vazio());
        return new Estatisticas(
                colecao.size(),
                calcularPercentualConcluido(colecao),
                calcularMediaNotas(colecao),
                calcularHorasTotais(colecao),
                contarPorPlataforma(colecao),
                contarPorStatus(colecao));
    }

    // RN2: quem diz se o status é de conclusão é o próprio status (GRASP Especialista)
    private double calcularPercentualConcluido(List<ItemColecao> colecao) {
        if (colecao.isEmpty()) {
            return 0;
        }
        long concluidos = colecao.stream()
                .filter(item -> item.getStatusProgresso().ehConclusao())
                .count();
        return concluidos * 100.0 / colecao.size();
    }

    private double calcularMediaNotas(List<ItemColecao> colecao) {
        return colecao.stream()
                .filter(item -> item.getAvaliacao() != null)
                .mapToDouble(item -> item.getAvaliacao().getNota())
                .average()
                .orElse(0);
    }

    private double calcularHorasTotais(List<ItemColecao> colecao) {
        return colecao.stream().mapToDouble(ItemColecao::getHorasJogadas).sum();
    }

    private Map<Plataforma, Long> contarPorPlataforma(List<ItemColecao> colecao) {
        Map<Plataforma, Long> contagem = new EnumMap<>(Plataforma.class);
        for (ItemColecao item : colecao) {
            contagem.merge(item.getPlataforma(), 1L, Long::sum);
        }
        return contagem;
    }

    private Map<StatusProgresso, Long> contarPorStatus(List<ItemColecao> colecao) {
        Map<StatusProgresso, Long> contagem = new EnumMap<>(StatusProgresso.class);
        for (ItemColecao item : colecao) {
            contagem.merge(item.getStatusProgresso(), 1L, Long::sum);
        }
        return contagem;
    }
}
