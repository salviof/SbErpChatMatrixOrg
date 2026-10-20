/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.fw.erp.implementacao.chat.atendente.janelaChat;

import br.org.coletivoJava.fw.erp.implementacao.chat.atendente.EscutaAtendenteMatrixAbst;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;

/**
 *
 * @author salvio
 */
public class EscutaChatWebappPadrao extends EscutaAtendenteMatrixAbst {

    private final GestaoNotificacaoJanelaChat gestao;

    public EscutaChatWebappPadrao(GestaoNotificacaoJanelaChat pGestao, String pEmailAtendente) {
        super(pEmailAtendente);
        gestao = pGestao;
    }

    @Override
    public void atualizacaoSalaSessaoUsuario() {
        //RepositorioJanelasChatAtendimento.
        //CarameloCode.getServicoSessao().getSessaoAtual().getNotificacoesJanelasChat().setJanelas(janelas);
        gestao.atualizarNotificacoes();
        CarameloCode.getServicoSessao().getSessaoAtual().atualizarJanelasChat(this);
    }

}
