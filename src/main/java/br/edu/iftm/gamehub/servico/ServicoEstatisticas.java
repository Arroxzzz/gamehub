package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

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

    // Acréscimo ao diagrama: retrospectiva da estante (cada cálculo é um método pequeno)
    public Retrospectiva gerarRetrospectiva(Long idUsuario) {
        List<ItemColecao> colecao = itens.listarDoUsuario(idUsuario, FiltroColecao.vazio());
        return new Retrospectiva(
                colecao.size(),
                calcularHorasTotais(colecao),
                contarConcluidos(colecao),
                calcularMediaOuNulo(colecao),
                selecionarMaisJogados(colecao),
                somarHorasPorPlataforma(colecao),
                contarPorStatus(colecao),
                encontrarMelhorAvaliado(colecao),
                encontrarGeneroFavorito(colecao),
                contarEmprestadosAgora(colecao));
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

    private long contarConcluidos(List<ItemColecao> colecao) {
        return colecao.stream()
                .filter(item -> item.getStatusProgresso().ehConclusao())
                .count();
    }

    // Diferente da tela de estatísticas, aqui "sem nota" fica nulo para a tela mostrar "—"
    private Double calcularMediaOuNulo(List<ItemColecao> colecao) {
        OptionalDouble media = colecao.stream()
                .filter(item -> item.getAvaliacao() != null)
                .mapToDouble(item -> item.getAvaliacao().getNota())
                .average();
        return media.isPresent() ? media.getAsDouble() : null;
    }

    private List<ItemColecao> selecionarMaisJogados(List<ItemColecao> colecao) {
        return colecao.stream()
                .filter(item -> item.getHorasJogadas() > 0)
                .sorted(Comparator.comparingDouble(ItemColecao::getHorasJogadas).reversed())
                .limit(5)
                .toList();
    }

    // Da plataforma com mais horas para a com menos; plataforma sem horas não entra
    private Map<Plataforma, Double> somarHorasPorPlataforma(List<ItemColecao> colecao) {
        Map<Plataforma, Double> soma = new EnumMap<>(Plataforma.class);
        for (ItemColecao item : colecao) {
            soma.merge(item.getPlataforma(), item.getHorasJogadas(), Double::sum);
        }
        return ordenarPorHoras(soma);
    }

    private <T> Map<T, Double> ordenarPorHoras(Map<T, Double> horas) {
        Map<T, Double> ordenado = new LinkedHashMap<>();
        horas.entrySet().stream()
                .filter(par -> par.getValue() > 0)
                .sorted(Map.Entry.<T, Double>comparingByValue().reversed())
                .forEach(par -> ordenado.put(par.getKey(), par.getValue()));
        return ordenado;
    }

    private ItemColecao encontrarMelhorAvaliado(List<ItemColecao> colecao) {
        return colecao.stream()
                .filter(item -> item.getAvaliacao() != null)
                .max(Comparator.comparingDouble(item -> item.getAvaliacao().getNota()))
                .orElse(null);
    }

    // Gênero com mais horas somadas; em empate fica o primeiro que apareceu; gênero em branco é ignorado
    private String encontrarGeneroFavorito(List<ItemColecao> colecao) {
        Map<String, Double> horasPorGenero = new LinkedHashMap<>();
        for (ItemColecao item : colecao) {
            String genero = item.getJogo().getGenero();
            if (genero != null && !genero.isBlank()) {
                horasPorGenero.merge(genero.trim(), item.getHorasJogadas(), Double::sum);
            }
        }
        return ordenarPorHoras(horasPorGenero).keySet().stream().findFirst().orElse(null);
    }

    // Mesmo critério do painel de empréstimos: item físico com empréstimo ativo
    private long contarEmprestadosAgora(List<ItemColecao> colecao) {
        return colecao.stream()
                .filter(item -> item instanceof ItemFisico fisico && fisico.getEmprestimoAtivo() != null)
                .count();
    }
}
