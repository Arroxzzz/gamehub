package br.edu.iftm.gamehub.servico;

import br.edu.iftm.gamehub.dominio.Emprestavel;
import br.edu.iftm.gamehub.dominio.ItemColecao;
import br.edu.iftm.gamehub.dominio.ItemDigital;
import br.edu.iftm.gamehub.dominio.ItemFisico;
import br.edu.iftm.gamehub.dominio.Jogo;
import br.edu.iftm.gamehub.dominio.Plataforma;
import br.edu.iftm.gamehub.dominio.RegraNegocioException;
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

    private static final String NAO_INFORMADO = "Não informado";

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
        String midia = validarMidia(plataforma, tipoMidia);
        // RN5: o jogo precisa estar no catálogo ou ser um jogo pessoal do próprio jogador
        Jogo jogo = jogos.buscar(idJogo)
                .filter(encontrado -> encontrado.podeSerUsadoPor(idUsuario))
                .orElseThrow(() -> new RegraNegocioException("Jogo não encontrado no catálogo"));
        if (itens.existeItem(idUsuario, idJogo, plataforma, midia)) {
            throw new RegraNegocioException("Este jogo já está na sua coleção nesta plataforma"); // RN4
        }
        return guardarNaEstante(buscarUsuario(idUsuario), jogo, plataforma, midia, status, dataInicio, loja);
    }

    // Acréscimo ao diagrama: o jogador cadastra um jogo que não achou no catálogo.
    // GRASP Criador: o serviço cria o jogo e o item juntos; o jogo fica só na estante de quem cadastrou
    public ItemColecao adicionarJogoPessoal(Long idUsuario, String titulo, String genero, String publicadora,
                                            String urlCapa, Plataforma plataforma, String tipoMidia,
                                            StatusProgresso status, LocalDate dataInicio, String loja) {
        String midia = validarMidia(plataforma, tipoMidia);
        Usuario usuario = buscarUsuario(idUsuario);
        Jogo jogo = new Jogo(titulo, textoOuNaoInformado(genero), textoOuNaoInformado(publicadora), NAO_INFORMADO);
        jogo.definirCapa(urlCapa);
        jogo.definirDono(usuario);
        jogos.salvar(jogo);
        return guardarNaEstante(usuario, jogo, plataforma, midia, status, dataInicio, loja);
    }

    // Acréscimo ao diagrama: o item precisa ser do dono
    public ItemColecao buscarDoUsuario(Long idUsuario, Long idItem) {
        ItemColecao item = itens.buscar(idItem)
                .filter(encontrado -> encontrado.getUsuario().getId().equals(idUsuario))
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado"));
        atualizarAtraso(item);
        return item;
    }

    // Acréscimo ao diagrama: o jogador tira o jogo da estante
    public void remover(Long idUsuario, Long idItem) {
        ItemColecao item = buscarDoUsuario(idUsuario, idItem);
        // ISP/polimorfismo: a regra pergunta à interface Emprestavel, sem olhar o tipo concreto
        if (item instanceof Emprestavel emprestavel && !emprestavel.estaDisponivelParaEmprestimo()) {
            throw new RegraNegocioException(
                    "Este jogo está emprestado: registre a devolução antes de tirá-lo da estante");
        }
        itens.remover(item);
        removerJogoPessoalSemUso(item.getJogo());
    }

    // Um jogo pessoal que não está em nenhuma estante ficaria perdido para sempre
    private void removerJogoPessoalSemUso(Jogo jogo) {
        if (jogo.ehPessoal() && !itens.existeItemDoJogo(jogo.getId())) {
            jogos.remover(jogo);
        }
    }

    // Acréscimo ao diagrama: o dono corrige a capa do jogo que cadastrou
    public void trocarCapa(Long idUsuario, Long idItem, String urlCapa) {
        Jogo jogo = buscarDoUsuario(idUsuario, idItem).getJogo();
        if (!jogo.ehPessoal()) {
            throw new RegraNegocioException("Só dá para trocar a capa de um jogo cadastrado por você");
        }
        jogo.definirCapa(urlCapa);
        jogos.salvar(jogo);
    }

    private ItemColecao guardarNaEstante(Usuario usuario, Jogo jogo, Plataforma plataforma, String midia,
                                         StatusProgresso status, LocalDate dataInicio, String loja) {
        StatusProgresso statusInicial = status != null ? status : StatusProgresso.QUERO_JOGAR;
        ItemColecao item = criarItem(usuario, jogo, plataforma, midia, statusInicial, dataInicio, loja);
        itens.salvar(item);
        return item;
    }

    // FE02 (UC03): plataforma e tipo de mídia são obrigatórios
    private String validarMidia(Plataforma plataforma, String tipoMidia) {
        String midia = tipoMidia == null ? "" : tipoMidia.trim().toUpperCase();
        if (plataforma == null || !(midia.equals("FISICA") || midia.equals("DIGITAL"))) {
            throw new RegraNegocioException("Informe a plataforma e o tipo de mídia");
        }
        return midia;
    }

    private Usuario buscarUsuario(Long idUsuario) {
        return usuarios.buscar(idUsuario)
                .orElseThrow(() -> new RegraNegocioException("E-mail ou senha inválidos"));
    }

    private String textoOuNaoInformado(String texto) {
        return texto == null || texto.isBlank() ? NAO_INFORMADO : texto.trim();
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
        if (item instanceof ItemFisico fisico && fisico.atualizarAtraso()) {
            itens.salvar(item);
        }
    }
}
