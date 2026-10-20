/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.fw.erp.implementacao.chat.atendente;

import br.org.coletivoJava.fw.api.erp.chat.ErroConexaoServicoChat;
import br.org.coletivoJava.fw.api.erp.chat.model.ItfEventoMatix;
import br.org.coletivoJava.fw.erp.implementacao.chat.atendente.janelaChat.ListenerEscutaSalaJanelaAtendimento;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;

/**
 *
 * @author salvio
 */
public class ListenerSalasJanelaNotificaoAtendente extends ListenerEscutaSalaJanelaAtendimento {

    public ListenerSalasJanelaNotificaoAtendente(String pCodigoSala) throws ErroConexaoServicoChat {
        super(pCodigoSala);
    }

    @Override
    public void eventoMensagem(ItfEventoMatix pEvento) {
        super.eventoMensagem(pEvento); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        CentralAtendentesMatrixTest.ATUALIZACAO_JANELAS_ACONTECEU = true;
    }

    @Override
    public boolean isSalaComAutoMonitoramento(String pAliasSala) {

        if (CarameloCode.isEmModoDesenvolvimento()) {

            if (pAliasSala == null) {
                return false;
            }
            if (pAliasSala.equals("#5531984178550wv:casanovadigital.com.br")) {
                return true;
            }
            if (pAliasSala.equals("#chamadocliente131_ct:casanovadigital.com.br")) {
                return true;
            }
            if (pAliasSala.equals("#5531986831481wv:casanovadigital.com.br")) {
                return true;
            }
            return pAliasSala.equals("#5531984178550wc:casanovadigital.com.br");
        } else {
            return super.isSalaComAutoMonitoramento(pAliasSala);
        }
    }

}
