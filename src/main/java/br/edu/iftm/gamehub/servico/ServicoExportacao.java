package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.infraestrutura.exportacao.ExportadorColecao;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Cada caso de uso roda em uma transação
@Service
@Transactional
public class ServicoExportacao {

    private final ItemColecaoRepositorio itens;
    private final List<ExportadorColecao> exportadores;

    public ServicoExportacao(ItemColecaoRepositorio itens, List<ExportadorColecao> exportadores) {
        this.itens = itens;
        this.exportadores = exportadores;
    }

    // OCP / P4: sem if por formato; um formato novo entra como um novo exportador na lista
    public byte[] exportar(Long idUsuario, String formato) {
        return exportadorPara(formato).exportar(itens.listarDoUsuario(idUsuario, FiltroColecao.vazio()));
    }

    // Acréscimo ao diagrama: o controlador também precisa do exportador escolhido (tipo do arquivo)
    public ExportadorColecao exportadorPara(String formato) {
        return exportadores.stream()
                .filter(e -> e.formato().equalsIgnoreCase(formato))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Formato de exportação não suportado"));
    }
}
