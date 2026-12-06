package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Emprestimo;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
import br.edu.iftm.gamehub.dominio.StatusEmprestimo;
import br.edu.iftm.gamehub.dominio.StatusProgresso;
import br.edu.iftm.gamehub.dominio.Usuario;
import br.edu.iftm.gamehub.repositorio.FiltroColecao;
import br.edu.iftm.gamehub.repositorio.ItemColecaoRepositorio;
import br.edu.iftm.gamehub.repositorio.JogoRepositorio;
import br.edu.iftm.gamehub.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ServicoColecao {

    private final ItemColecaoRepositorio itens;
    private final UsuarioRepositorio usuarios;
    private final JogoRepositorio jogos;

    public ServicoColecao(ItemColecaoRepositorio itens, UsuarioRepositorio usuarios, JogoRepositorio jogos) {
        this.itens = itens;
        this.usuarios = usuarios;
        this.jogos = jogos;
    }

    public List<ItemColecao> filtrar(Long idUsuario, FiltroColecao filtro) {
        List<ItemColecao> encontrados = itens.listarDoUsuario(idUsuario, filtro);
        for (ItemColecao item : encontrados) {
            atualizarAtraso(item);
        }
        return encontrados;
    }

    // Acréscimo ao diagrama: UC03 (adicionar jogo à coleção)
    public ItemColecao adicionar(Long idUsuario, Long idJogo, Plataforma plataforma, String tipoMidia,
                                 StatusProgresso status, LocalDate dataInicio, String loja) {
        String midia = tipoMidia == null ? "" : tipoMidia.trim().toUpperCase();
        if (plataforma == null || !(midia.equals("FISICA") || midia.equals("DIGITAL"))) {
            throw new RegraNegocioException("Informe a plataforma e o tipo de mídia"); // FE02 (UC03)
        }
        Jogo jogo = jogos.buscar(idJogo)
                .orElseThrow(() -> new RegraNegocioException("Jogo não encontrado no catálogo")); // RN5
        if (itens.existeItem(idUsuario, idJogo, plataforma, midia)) {
            throw new RegraNegocioException("Este jogo já está na sua coleção nesta plataforma"); // RN4
        }
        Usuario usuario = usuarios.buscar(idUsuario)
                .orElseThrow(() -> new RegraNegocioException("E-mail ou senha inválidos"));
        StatusProgresso statusInicial = status != null ? status : StatusProgresso.QUERO_JOGAR;
        ItemColecao item = criarItem(usuario, jogo, plataforma, midia, statusInicial, dataInicio, loja);
        itens.salvar(item);
        return item;
    }

    // Acréscimo ao diagrama: o item precisa ser do dono
    public ItemColecao buscarDoUsuario(Long idUsuario, Long idItem) {
        ItemColecao item = itens.buscar(idItem)
                .filter(encontrado -> encontrado.getUsuario().getId().equals(idUsuario))
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado"));
        atualizarAtraso(item);
        return item;
    }

    // GRASP Criador: o serviço tem os dados para criar o item
    private ItemColecao criarItem(Usuario usuario, Jogo jogo, Plataforma plataforma, String tipoMidia,
                                  StatusProgresso status, LocalDate dataInicio, String loja) {
        if (tipoMidia.equals("FISICA")) {
            return new ItemFisico(usuario, jogo, plataforma, status, dataInicio);
        }
        return new ItemDigital(usuario, jogo, plataforma, status, dataInicio, loja);
    }

    // Diagrama de Atividades: o Sistema verifica o prazo
    private void atualizarAtraso(ItemColecao item) {
        if (item instanceof ItemFisico fisico && fisico.getEmprestimoAtivo() != null) {
            Emprestimo emprestimo = fisico.getEmprestimoAtivo();
            StatusEmprestimo antes = emprestimo.getStatus();
            emprestimo.verificarAtraso();
            if (emprestimo.getStatus() != antes) {
                itens.salvar(item);
            }
        }
    }
}
