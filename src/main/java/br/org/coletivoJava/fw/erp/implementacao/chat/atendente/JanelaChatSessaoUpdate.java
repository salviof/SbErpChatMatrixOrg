package br.org.coletivoJava.fw.erp.implementacao.chat.atendente;

import br.org.coletivoJava.fw.erp.implementacao.chat.atendente.AtualizacaoSalaAtendente;
import br.org.coletivoJava.integracoes.matrixChat.config.FabConfigApiMatrixChat;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.chat.ComoJanelaChat;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dados de uma janela de chat com notificação pendente, para exibição na sessão
 * do atendente.
 *
 * Montada a partir de
 * {@link EscutaAtendenteMatrixAbst#getNotificacoesPendentes()}: existe uma
 * janela por sala, com a última mensagem relevante do contato e a quantidade de
 * mensagens desde que a notificação foi criada.
 *
 * O e-mail e o telefone do remetente são resolvidos na criação, portanto os
 * getters não consultam o Matrix.
 *
 * @author salvio
 */
public class JanelaChatSessaoUpdate implements ComoJanelaChat {

    private final String codigoSala;
    private final String aliasSala;
    private final String nomeSala;
    private int quantidadeNotificacoes;
    private String textoUltimaMensagem;
    private String eventIdUltimaMensagem;
    private long dataHoraUltimaMensagem;
    private String codigoRemetente;
    private String nomeRemetente;
    private String emailRemetente;
    private String telefoneRemetente;

    public JanelaChatSessaoUpdate(AtualizacaoSalaAtendente pPendente) {
        codigoSala = pPendente.getCodigoSala();
        aliasSala = pPendente.getAliasSala();
        nomeSala = pPendente.getNomeSala();
        quantidadeNotificacoes = pPendente.getQuantidadeMensagens();
        textoUltimaMensagem = pPendente.getTextoUltimaMensagem();
        eventIdUltimaMensagem = pPendente.getEventId();
        dataHoraUltimaMensagem = pPendente.getDataHora();
        codigoRemetente = pPendente.getCodigoRemetente();
        nomeRemetente = pPendente.getNomeRemetente();
        emailRemetente = pPendente.getEmailRemetente();
        // quem não tem e-mail é contato do Whatsapp, e tem telefone
        telefoneRemetente = emailRemetente == null ? pPendente.getTelefoneRemetente() : null;
    }

    public void incluirNovaAtualizacao(AtualizacaoSalaAtendente p) {

        quantidadeNotificacoes = quantidadeNotificacoes + 1;
        textoUltimaMensagem = p.getTextoUltimaMensagem();
        eventIdUltimaMensagem = p.getEventId();
        dataHoraUltimaMensagem = p.getDataHora();
        codigoRemetente = p.getCodigoRemetente();
        nomeRemetente = p.getNomeRemetente();
        emailRemetente = p.getEmailRemetente();
        telefoneRemetente = p.getTelefoneRemetente();
    }

    /**
     * @return código interno da sala, ex: !abcdef:dominio.com.br
     */
    @Override
    public String getCodigoSala() {
        return codigoSala;
    }

    /**
     * @return alias canônico da sala, ou null quando a sala não possui alias
     */
    @Override
    public String getAliasSala() {
        return aliasSala;
    }

    /**
     * @return o alias da sala quando existir, senão o código da sala
     */
    @Override
    public String getIdentificadorSala() {
        return aliasSala != null ? aliasSala : codigoSala;
    }

    /**
     * @return nome da sala; quando a sala não tem nome, o nome do remetente
     */
    @Override
    public String getNomeSala() {
        return nomeSala != null ? nomeSala : nomeRemetente;
    }

    /**
     * @return mensagens do contato na sala desde que a notificação foi criada
     */
    @Override
    public int getQuantidadeNotificacoes() {
        return quantidadeNotificacoes;
    }

    @Override
    public String getTextoUltimaMensagem() {
        return textoUltimaMensagem;
    }

    @Override
    public String getEventIdUltimaMensagem() {
        return eventIdUltimaMensagem;
    }

    /**
     * @return origin_server_ts da última mensagem em milissegundos
     */
    @Override
    public long getDataHoraUltimaMensagemMillis() {
        return dataHoraUltimaMensagem;
    }

    @Override
    public Date getDataHoraUltimaMensagem() {
        return new Date(dataHoraUltimaMensagem);
    }

    @Override
    public String getCodigoRemetente() {
        return codigoRemetente;
    }

    @Override
    public String getNomeRemetente() {
        return nomeRemetente;
    }

    /**
     * @return e-mail do remetente, ou null quando não disponível
     */
    @Override
    public String getEmailRemetente() {
        return emailRemetente;
    }

    /**
     * @return telefone do remetente, preenchido apenas quando ele não tem
     * e-mail
     */
    @Override
    public String getTelefoneRemetente() {
        return telefoneRemetente;
    }

    /**
     * @return o e-mail do remetente quando disponível, senão o telefone
     */
    @Override
    public String getContatoRemetente() {
        return emailRemetente != null ? emailRemetente : telefoneRemetente;
    }

    /**
     * @param pUrlBaseElement ex: https://element.dominio.com.br
     * @return ex:
     * https://element.dominio.com.br/#/room/#chamadocliente169_ct:dominio.com.br
     */
    @Override
    public String getLinkSala() {

        //Valor ficticio
        StringBuilder salaUrlPatchBuilder = new StringBuilder();
        if (getAliasSala() != null) {
            salaUrlPatchBuilder.append("&salaConversa=");
            try {
                salaUrlPatchBuilder.append(URLEncoder.encode(getAliasSala(), StandardCharsets.UTF_8.toString()));

            } catch (UnsupportedEncodingException ex) {

            }
        }
        return "https://chat." + FabConfigApiMatrixChat.DOMINIO_FEDERADO.getValorParametroSistema() + "?modokiosk=true&sso=1" + salaUrlPatchBuilder;

    }

}
