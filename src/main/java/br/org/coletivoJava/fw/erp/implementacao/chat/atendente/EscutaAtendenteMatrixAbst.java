package br.org.coletivoJava.fw.erp.implementacao.chat.atendente;

import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.chat.ComoEscutaJanelasChatNotificacao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.chat.ComoJanelaChat;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Escuta das salas de um atendente, identificado pelo e-mail.Feita para ficar
 * em um bean de sessão: guarda apenas o e-mail e o código do usuário no
 * Matrix.A sincronização com o Matrix (usuário admin) e o estado das salas
 * ficam em {@link RepositorioJanelasChatAtendimento}, compartilhados por todas
 * as sessões da JVM.A central guarda apenas uma referência fraca desta escuta,
 * portanto quem criar a escuta precisa manter uma referência a ela enquanto a
 * sessão existir.
 *
 * Se a sessão expirar sem {@link #encerrar()}, o GC recolhe a escuta e a
 * central remove o registro.
 *
 * Todas as chamadas de {@link #atualizacaoSala} são feitas em uma única thread
 * de despacho, nunca na thread da sessão.
 *
 * @author salvio
 */
public abstract class EscutaAtendenteMatrixAbst implements ComoEscutaJanelasChatNotificacao {

    private final String emailAtendente;
    private volatile String codigoAtendente;
    private volatile boolean ativo;
    /**
     * Sempre a mesma lista: quem exibe as janelas guarda esta referência, e a
     * thread de despacho a atualiza antes de cada {@link #atualizacaoSala}.
     */
    private final List<JanelaChatSessaoUpdate> janelasChat = new CopyOnWriteArrayList<>();
    private boolean janelasCarregadas;

    public EscutaAtendenteMatrixAbst(String pEmailAtendente) {
        emailAtendente = pEmailAtendente;
    }

    /**
     * Localiza o usuário do Matrix pelo e-mail e registra a escuta. Na primeira
     * escuta da JVM, também inicia a sincronização com o Matrix.
     *
     * @return false quando o e-mail não corresponde a um usuário do Matrix
     */
    @Override
    public final boolean iniciar() {
        if (ativo) {
            return true;
        }

        if (codigoAtendente == null) {
            codigoAtendente = RepositorioJanelasChatAtendimento.getCodigoUsuarioPorEmail(emailAtendente);
        }
        if (codigoAtendente == null) {
            return false;
        }
        ativo = true;
        RepositorioJanelasChatAtendimento.registrar(this);
        return true;
    }

    @Override
    public final void encerrar() {
        if (!ativo) {
            return;
        }
        ativo = false;
        RepositorioJanelasChatAtendimento.remover(this);
    }

    @Override
    public boolean isAtivo() {
        return ativo;
    }

    @Override
    public String getEmailAtendente() {
        return emailAtendente;
    }

    /**
     * @return código do usuário no Matrix, ex: @joao.at:dominio.com.br, ou null
     * antes de {@link #iniciar()}
     */
    @Override
    public String getCodigoAtendente() {
        return codigoAtendente;
    }

    /**
     * @return true se o atendente já foi notificado da sala e ainda não leu nem
     * respondeu
     */
    @Override
    public boolean isNotificadoNaSala(String pCodigoSala) {
        return RepositorioJanelasChatAtendimento.isNotificadoNaSala(codigoAtendente, pCodigoSala);
    }

    /**
     * Notificações pendentes do atendente, com os dados da última mensagem de
     * cada sala. Útil para uma sessão nova do mesmo usuário, que não recebe
     * novamente as notificações já enviadas.
     */
    public List<AtualizacaoSalaAtendente> getNotificacoesPendentes() {
        return RepositorioJanelasChatAtendimento.getNotificacoesPendentes(codigoAtendente);
    }

    /**
     * Janelas de chat com notificação pendente, da mensagem mais recente para a
     * mais antiga.
     *
     * Retorna sempre a mesma lista, mantida atualizada pela central: antes de
     * cada {@link #atualizacaoSala} a janela da sala já foi incluída,
     * atualizada ou retirada. A lista pode ser percorrida enquanto é
     * atualizada.
     *
     * Na primeira chamada monta as janelas das notificações pendentes, e pode
     * consultar o Matrix (e-mail e telefone dos remetentes).
     */
    @Override
    public synchronized List<ComoJanelaChat> getJanelasChat() {
        if (!janelasCarregadas && codigoAtendente != null) {
            List<AtualizacaoSalaAtendente> pendentes = getNotificacoesPendentes();
            pendentes.sort((a, b) -> Long.compare(b.getDataHora(), a.getDataHora()));
            for (AtualizacaoSalaAtendente pendente : pendentes) {
                janelasChat.add(new JanelaChatSessaoUpdate(pendente));
            }
            janelasCarregadas = true;
        }
        return (List) janelasChat;
    }

    /**
     * Aplica a atualização na lista de janelas. Chamado pela thread de despacho
     * antes de {@link #atualizacaoSala}.
     *
     * @return false quando a lista não mudou (remoção de sala sem janela)
     */
    final synchronized boolean atualizarJanelas(AtualizacaoSalaAtendente pAtualizacao) {
        if (!janelasCarregadas) {
            // a carga já inclui o estado atual das pendências
            getJanelasChat();
        }
        String sala = pAtualizacao.getCodigoSala();
        JanelaChatSessaoUpdate anterior = null;
        for (JanelaChatSessaoUpdate janela : janelasChat) {
            if (janela.getCodigoSala().equals(sala)) {
                anterior = janela;
                break;
            }
        }
        if (pAtualizacao.isRemoverNotificacao()) {
            return anterior != null && janelasChat.remove(anterior);
        }
        // a atualização traz a última mensagem e a quantidade acumulada
        JanelaChatSessaoUpdate atualizada = new JanelaChatSessaoUpdate(pAtualizacao);
        if (anterior != null) {
            janelasChat.remove(anterior);
        }
        janelasChat.add(0, atualizada);
        return true;
    }

}
