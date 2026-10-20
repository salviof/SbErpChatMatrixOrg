/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.fw.erp.implementacao.chat.atendente.janelaChat;

import br.org.coletivoJava.fw.api.erp.chat.ErroConexaoServicoChat;
import br.org.coletivoJava.fw.api.erp.chat.ErroMtxParalizacaoDeProcessamento;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoChatSalaBean;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoUsuarioChat;
import static br.org.coletivoJava.fw.api.erp.chat.model.FabTipoPacoteDeAcaoMatrix.ATUALIZACAO_MEMBROS;
import static br.org.coletivoJava.fw.api.erp.chat.model.FabTipoPacoteDeAcaoMatrix.DIGITANDO;
import static br.org.coletivoJava.fw.api.erp.chat.model.FabTipoPacoteDeAcaoMatrix.LEITURA;
import static br.org.coletivoJava.fw.api.erp.chat.model.FabTipoPacoteDeAcaoMatrix.MENSAGEM;
import static br.org.coletivoJava.fw.api.erp.chat.model.FabTipoPacoteDeAcaoMatrix.REACAO;
import br.org.coletivoJava.fw.api.erp.chat.model.ItfEventoMatix;
import br.org.coletivoJava.fw.erp.implementacao.chat.atendente.RepositorioJanelasChatAtendimento;
import br.org.coletivoJava.fw.erp.implementacao.chat.model.model.FabTipoSalaMatrix;
import br.org.coletivoJava.fw.erp.implementacao.chat.sessaoMatrix.listeners.EscutaSalaMatrixAbst;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCDataHora;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 *
 * @author salvio
 */
public class ListenerEscutaSalaJanelaAtendimento extends EscutaSalaMatrixAbst {

    private ComoChatSalaBean sala;

    private final Date dataExpira;

    private final Date datainicial;

    private String codigoUsuarioEvento;

    public ListenerEscutaSalaJanelaAtendimento(String pSala) throws ErroConexaoServicoChat {
        super(pSala);
        datainicial = new Date();
        dataExpira = UtilCRCDataHora.incrementaHoras(datainicial, 24);

    }

    @Override
    public boolean isElegivel(ItfEventoMatix pEvento) {

        if (!super.isElegivel(pEvento)) {
            return false;
        }

        switch (pEvento.getTipoEvento()) {
            case LEITURA:
                return true;

            case MENSAGEM:

                codigoUsuarioEvento = pEvento.getSender();

                //Evento sem usuário ignora
                if (codigoUsuarioEvento == null) {
                    return false;
                }
                //evento do usuário de atendimento, ignora

                //Evento Do usuário admin Ignora
                if (codigoUsuarioEvento.equals(RepositorioJanelasChatAtendimento.getServico().getUsuarioAdmin().getCodigoUsuario())) {
                    return false;
                }
                //se for um contato ok.
                if (RepositorioJanelasChatAtendimento.getServico().isUmUsuarioContato(codigoUsuarioEvento)) {
                    return true;
                }

                 {
                    try {
                        //se for um colega de trabalho ok
                        if (RepositorioJanelasChatAtendimento.getServico().isUmUsuarioAtendimento(RepositorioJanelasChatAtendimento.getServico().getUsuarioByCodigo(codigoUsuarioEvento))) {
                            return false;
                        }
                    } catch (ErroConexaoServicoChat ex) {
                        return false;
                    }
                }

                break;

            case REACAO:
            case DIGITANDO:

                return false;

            case ATUALIZACAO_MEMBROS:
                atualizarDtoSala();
                return false;

            default:
                return false;
        }

        return false;

    }

    @Override
    public ComoChatSalaBean atualizarDtoSala() {
        try {

            return RepositorioJanelasChatAtendimento.getServico().getSalaByCodigo(getCodigoSala());
        } catch (ErroConexaoServicoChat ex) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha atualizando dta de sala ", ex);
            return null;
        }
    }

    @Override
    public void eventoDigitando(ItfEventoMatix pEvento) {
        //Nada a Fazer
    }

    @Override
    public void eventoMensagem(ItfEventoMatix pEvento) {
        String textoAtendimento = pEvento.getContent().has("body") ? pEvento.getContent().getString("body") : null;
        if (textoAtendimento != null) {
            //TODO: pegar a datahora no pEvento
            long longdataHora = pEvento.getRaw().getLong("origin_server_ts");
            //  Date dataHoraEvento = new Date(longdataHora);
            RepositorioJanelasChatAtendimento.mensagemRecebida(pEvento.getRoom_id(), pEvento.getSender(), pEvento.getEvent_id(), textoAtendimento, longdataHora);

        }
    }

    @Override
    public void eventoLeitura(ItfEventoMatix pEvento) {
        RepositorioJanelasChatAtendimento.removerSala(pEvento.getRoom_id(), pEvento.getSender());
    }

    @Override
    public void eventoReacao(ItfEventoMatix pEvento) {

    }

    @Override
    public void inicioProcessamento(ItfEventoMatix pEvento) throws ErroMtxParalizacaoDeProcessamento {
        System.out.println("Inicio Processamento, usar para definir a sala..");
    }

    @Override
    public void finalProcessamento(ItfEventoMatix pEvento) {

    }

    @Override
    public boolean isEventoAtivaMonitoramento(String pCodigoSala, ItfEventoMatix pEvento) {
        System.out.println(pEvento.getContent().toString(5));
        if (!pEvento.getRaw().has("origin_server_ts")) {
            return false;
        }
        long longdataHora = pEvento.getRaw().getLong("origin_server_ts");
        Date dataHoraEvento = new Date(longdataHora);
        long intervalo = UtilCRCDataHora.intervaloTempoHoras(dataHoraEvento, new Date());
        if (intervalo > 5) {
            return false;
        }
        try {
            List<ComoUsuarioChat> usuarios = RepositorioJanelasChatAtendimento.getServico().getSalaByCodigo(pCodigoSala).getUsuarios();
            if (usuarios.stream().filter(usr -> RepositorioJanelasChatAtendimento.isUsuarioAtendimentoNaEscuta(usr.getCodigoUsuario())).findFirst().isPresent()) {
                return true;
            } else {
                return false;
            }

        } catch (ErroConexaoServicoChat ex) {
            return false;
        }

    }

    @Override
    public boolean isSalaComAutoMonitoramento(String pNomeSAla) {
        if (FabTipoSalaMatrix.getTipoByAlias(pNomeSAla) != null) {
            return true;
        }
        return false;
    }

}
